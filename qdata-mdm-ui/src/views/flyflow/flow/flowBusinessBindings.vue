<template>
  <el-empty v-if="!canView" description="暂无查看审批配置的权限"/>
  <qt-wrap v-else :columns="columns" :config="config" :table-ref="tableRef">
    <template #actions-data>
      <guide-tip-panel type="plain" title="查看当前流程绑定的业务及绑定状态。调整流程前，可先核对这些业务的审批配置。"/>
    </template>
    <qt-table ref="tableRef" :columns="columns" :config="config" :func="loadRows">
      <template #status="{ row }">
        <el-tag :type="row.flowAvailable ? 'success' : 'danger'">{{
            row.flowAvailable ? '已绑定' : '流程不可用'
          }}
        </el-tag>
      </template>
      <template #action="{ row }">
        <el-button link type="primary" icon="View" @click="viewConfig(row)">查看配置</el-button>
      </template>
      <template v-if="failed" #empty>关联业务加载失败，请刷新重试</template>
    </qt-table>
  </qt-wrap>
</template>

<script setup>
import {computed, ref} from 'vue';
import {useRouter} from 'vue-router';
import {listApprovalBizTypes} from '@/api/flow/approval';
import {checkPermi} from '@/utils/permission';
import GuideTipPanel from '@/components/GuideTip/GuideTipPanel.vue';

const props = defineProps({flowUniqueId: String});
const router = useRouter();
const canView = computed(() => checkPermi(['flow:approval:config:list']));
const tableRef = ref(null), failed = ref(false);
const config = {
  fullContent: false, autoPagination: true, actions: {table: {search: false}},
  table: {stripe: true, rowKey: 'bizType'}, pagination: {notAutoScroll: true}
};
const columns = ref([
  {label: '编号', prop: 'index', width: 80, sortable: 'custom'},
  {label: '业务名称', prop: 'bizName', align: 'left', minWidth: 160, showOverflowTooltip: true},
  {label: '业务类型', prop: 'bizType', align: 'left', minWidth: 200, showOverflowTooltip: true},
  {label: '绑定状态', prop: 'flowAvailable', align: 'left', slot: 'status', width: 110},
  {label: '操作', prop: 'action', slot: 'action', width: 110, fixed: 'right'},
]);

async function loadRows({orderByColumn, isAsc}) {
  failed.value = false;
  if (!props.flowUniqueId || !canView.value) return {data: []};
  try {
    const {data} = await listApprovalBizTypes();
    const rows = data.filter(row => row.flowUniqueId === props.flowUniqueId)
        .map((row, i) => ({...row, index: i + 1}));
    if (orderByColumn === 'index' && isAsc === 'descending') rows.reverse();
    return {data: rows};
  } catch (err) {
    failed.value = true;
    throw err;
  }
}

function viewConfig(row) {
  router.push({name: 'ApprovalConfig', query: {bizType: row.bizType}});
}
</script>
