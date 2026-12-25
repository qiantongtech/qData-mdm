<template>
  <qt-wrap :columns="columns" :config="config" :table-ref="tableRef">
    <template #actions-data>
      <guide-tip-panel type="plain"
                       title="仅展示通过当前流程发起的申请。点击详情可查看该次申请的业务详情或流程表单，以及审批记录。"/>
    </template>
    <qt-table ref="tableRef" :columns="columns" :config="config" :func="loadRows">
      <template #starter="{ row }">
        <div class="flex-column">
          <span>{{ row.rootUserName || '-' }}</span>
          <span v-if="phoneFor(row.userId)" class="desc-text">{{ phoneFor(row.userId) }}</span>
        </div>
      </template>
      <template #nodes="{ row }">
        <dict-tag v-if="row.nodes" type="info" :title="row.nodes">{{ row.nodes }}</dict-tag>
        <span v-else>{{ row.nodeLoadFailed ? '加载失败' : '-' }}</span>
      </template>
      <template #assignees="{ row }">
        <div v-for="person in row.assignees" :key="person.key" class="flex-column">
          <span>{{ person.name }}</span>
          <span v-if="phoneFor(person.id)" class="desc-text">{{ phoneFor(person.id) }}</span>
        </div>
        <span v-if="!row.assignees.length">{{ row.nodeLoadFailed ? '加载失败' : '-' }}</span>
      </template>
      <template #status="{ row }">
        <dict-tag :type="row.state.type">{{ row.state.label }}</dict-tag>
      </template>
      <template #action="{ row }">
        <el-button link type="primary" icon="View"
                   @click="detailRef.deal({ processInstanceId: row.processInstanceId, flowId: row.flowId })">详情
        </el-button>
      </template>
      <template v-if="failed" #empty>运行记录加载失败，请刷新重试</template>
    </qt-table>
    <task-detail-dialog ref="detailRef" read-only/>
  </qt-wrap>
</template>

<script setup>
import {ref} from 'vue';
import GuideTipPanel from '@/components/GuideTip/GuideTipPanel.vue';
import {useUserDirectory} from '@/store/system/userDirectory';
import {checkPermi} from '@/utils/permission';
import TaskDetailDialog from '../components/task/TaskDetailDialog.vue';
import {queryList} from '../api/task';
import {queryTaskListInProgress} from '../api/processInstance';

const props = defineProps({flowId: {type: String, required: true}});
const userDirectory = checkPermi(['system:user:list']) ? useUserDirectory() : null;
const phoneFor = id => userDirectory?.getResponsiblePhone(id);
const tableRef = ref(), detailRef = ref(), failed = ref(false);
const config = {
  fullContent: false, actions: {table: {search: false}},
  table: {stripe: true, rowKey: 'processInstanceId'}, pagination: {notAutoScroll: true}
};
const columns = ref([
  {label: '编号', prop: 'index', width: 80, sortable: 'custom'},
  {
    label: '申请信息',
    prop: 'name',
    minWidth: 280,
    align: 'left',
    info: {title: 'name', desc: 'processInstanceBizCode'}
  },
  {label: '发起人', prop: 'rootUserName', slot: 'starter', minWidth: 140},
  {label: '当前节点', prop: 'nodes', slot: 'nodes', minWidth: 140, showOverflowTooltip: true},
  {label: '当前处理人', prop: 'assignees', slot: 'assignees', minWidth: 140},
  {label: '流程状态', prop: 'status', slot: 'status', width: 110},
  {label: '发起时间', prop: 'createTime', date: true, width: 160, sortable: 'custom'},
  {label: '结束时间', prop: 'endTime', date: true, width: 160, sortable: 'custom'},
  {label: '操作', prop: 'action', slot: 'action', fixed: 'right', width: 100},
]);

function runState({status, result}) {
  if (status === 1) return {label: '审批中', type: 'primary'};
  if (status === 3 || result === 3) return {label: '已撤销', type: 'info'};
  if (status === 2 && result === 1) return {label: '已通过', type: 'success'};
  if (status === 2 && result === 2) return {label: '已驳回', type: 'danger'};
  return {label: status === 2 ? '已结束' : '未知', type: 'info'};
}

async function currentTask(row) {
  if (row.status !== 1) return {nodes: '', assignees: []};
  try {
    const {data} = await queryTaskListInProgress(row.processInstanceId);
    const nodes = [...new Set(data.map(task => task.taskName).filter(Boolean))].join('、');
    const assignees = new Map();
    for (const {assign, userName} of data) {
      if (!userName) continue;
      const key = assign ? 'id:' + assign : 'name:' + userName;
      assignees.set(key, {key, id: assign, name: userName});
    }
    return {nodes, assignees: [...assignees.values()]};
  } catch {
    return {nodes: '', nodeLoadFailed: true, assignees: []};
  }
}

function timestamp(value) {
  if (typeof value === 'string' && /^\d{10,13}$/.test(value)) value = Number(value);
  if (typeof value === 'number') return value < 1e12 ? value * 1000 : value;
  return Date.parse(value);
}

async function loadRecords({pageNum, pageSize, orderByColumn, isAsc}) {
  const flowIdList = [props.flowId];
  // 默认顺序与实例接口一致，直接请求当前页。
  const reverseDefault = (orderByColumn === 'index' && isAsc === 'descending') ||
      (orderByColumn === 'createTime' && isAsc === 'ascending');
  const sortByEnd = orderByColumn === 'endTime' && !!isAsc;
  const offset = (pageNum - 1) * pageSize;
  if (!reverseDefault && !sortByEnd) {
    const {data} = await queryList({flowIdList, pageNum, pageSize});
    return {rows: data.records.map((row, i) => ({...row, index: offset + i + 1})), total: Number(data.total)};
  }

  // 实例接口只支持按发起时间倒序，其他顺序需先收集所有页，再排序分页。
  const rows = [];
  const scanPageSize = 100;
  let total;
  for (let page = 1; ; page++) {
    const {data} = await queryList({flowIdList, pageNum: page, pageSize: scanPageSize});
    total = Number(data.total);
    for (const row of data.records) rows.push({...row, index: rows.length + 1});
    if (!data.records.length || rows.length >= total) break;
  }
  if (reverseDefault) rows.reverse();
  if (sortByEnd) {
    const direction = isAsc === 'ascending' ? 1 : -1;
    rows.sort((a, b) => {
      const left = timestamp(a.endTime), right = timestamp(b.endTime);
      if (!Number.isFinite(left)) return Number.isFinite(right) ? 1 : 0;
      if (!Number.isFinite(right)) return -1;
      return (left - right) * direction;
    });
  }
  return {rows: rows.slice(offset, offset + pageSize), total};
}

async function loadRows(params) {
  failed.value = false;
  try {
    if (!props.flowId) throw new Error('缺少流程 ID');
    const {rows, total} = await loadRecords(params);
    const details = await Promise.all(rows.map(async row => ({
      ...row, state: runState(row), ...await currentTask(row),
    })));
    return {data: {rows: details, total}};
  } catch (error) {
    failed.value = true;
    throw error;
  }
}
</script>
