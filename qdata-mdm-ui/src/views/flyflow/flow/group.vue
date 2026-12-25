<!--
  This file is part of qData-mdm.

  Copyright (c) 2026-present Jiangsu Qiantong Technology Co., Ltd.

  Use, reproduction, modification, and distribution of this file are
  subject to the terms of the LICENSE file in the project root directory.

  For both commercial and non-commercial use, you must comply with the
  requirements in LICENSE to retain the qData-mdm logo, copyright notices,
  license notices, and attribution information. Any removal, concealment,
  obscuring, replacement, or modification of such marks or notices requires
  a separate commercial license obtained in advance from
  Jiangsu Qiantong Technology Co., Ltd.

  When reproducing, modifying, or distributing this file or derivative
  source code, you must retain this file header notice in its entirety.

  This notice is a summary of the license terms. The LICENSE file governs
  the specific rights and obligations.

  Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
-->

<template>
  <div ref="dialogContainer" class="app-container">
    <guide-tip tip-id="flyflow/flow/group.list" />
    <el-container>
      <qt-tree ref="groupTree" v-model:dept-name="groupKeyword" :data="treeData" :root-node-value="rootId" title="流程组"
               placeholder="请输入分组名称" editable disable-auto-refresh :api="groupApi"
               :menu-config="{ deleteConfirmText: () => '确定要删除流程组吗？' }" @node-click="selectGroup" />
      <el-main class="main-content">
        <qt-wrap :columns="tableStore.columns" :table-ref="tableRef" :config="tableStore.config">
          <template #search>
            <qt-search-bar :items="searchItems" :params="tableStore.params" @query="resetPage" @reset="resetFilters" />
          </template>
          <template #actions-data>
            <el-button type="primary" plain icon="Plus" @click="openDesigner(selectedGroupId === rootId ? {} : { groupId: selectedGroupId })">创建流程</el-button>
            <el-button type="primary" plain :disabled="!selected.length || flowActionPending" @click="openMove(selected, true)">
              <template #icon><svg-icon icon-class="group-flow-move" /></template>
              批量移动
            </el-button>
            <el-button type="danger" plain :disabled="!selected.length || flowActionPending" @click="clearFlows(selected, true)">
              <template #icon><svg-icon icon-class="group-flow-clear" /></template>
              批量清理
            </el-button>
            <el-button type="danger" plain icon="Delete" :disabled="!selected.length || flowActionPending" @click="removeFlows(selected)">批量删除</el-button>
          </template>
          <qt-table ref="tableRef" v-bind="tableStore" :context-key="selectedGroupId">
            <template #flowIcon="{ row }">
              <flow-info-icon :src="row.logo" />
            </template>
            <template #business="{ row }">
              <source-relation-tags v-if="row.businesses.length" :items="row.businesses" />
              <span v-else>-</span>
            </template>
            <template #admin="{ row }">
              <div v-if="row.adminId || row.adminName" class="flex-column">
                <span>{{ getResponsibleName(row.adminId) || row.adminName || '-' }}</span>
                <span class="desc-text">{{ getResponsiblePhone(row.adminId) || '-' }}</span>
              </div>
              <span v-else>-</span>
            </template>
            <template #createTime="{ row }">{{ parseTime(row.createTime, '{y}-{m}-{d} {h}:{i}') || '-' }}</template>
            <template #published="{ row }">
              <el-tag :type="row.published ? 'success' : 'info'">{{ publishLabel(row.published) }}</el-tag>
            </template>
            <template #action="{ row }">
              <el-space :size="12">
                <el-button type="primary" link icon="View" @click="openDetail(row)">详情</el-button>
                <el-button type="primary" link
                           @click="openDesigner({ id: row.uniqueId, flowId: row.flowId })">
                  <template #icon><svg-icon icon-class="group-flow-edit" /></template>
                  修改
                </el-button>
                <el-popover v-model:visible="row.menuOpen" :width="100" placement="bottom"
                            popper-class="table-action-popover handle-popover" trigger="click">
                  <template #reference>
                    <el-button type="primary" link :icon="ArrowDown">更多</el-button>
                  </template>
                  <div class="butgdlist task-action-list">
                    <el-button link type="primary" :disabled="row.published || publishing.has(row.uniqueId)"
                               @click="rowAction('publish', row)">
                      <template #icon><svg-icon icon-class="group-flow-publish" /></template>
                      发布流程
                    </el-button>
                    <el-button link type="primary" @click="rowAction('copy', row)">
                      <template #icon><svg-icon icon-class="group-flow-copy" /></template>
                      复制流程
                    </el-button>
                    <el-button link type="primary" :disabled="flowActionPending" @click="rowAction('move', row)">
                      <template #icon><svg-icon icon-class="group-flow-move" /></template>
                      移动流程
                    </el-button>
                    <el-button link type="danger" :disabled="flowActionPending" @click="rowAction('clear', row)">
                      <template #icon><svg-icon icon-class="group-flow-clear" /></template>
                      清理流程
                    </el-button>
                    <el-button link type="danger" :disabled="flowActionPending" @click="rowAction('delete', row)">
                      <template #icon><svg-icon icon-class="group-flow-delete" /></template>
                      删除流程
                    </el-button>
                  </div>
                </el-popover>
              </el-space>
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>
    <el-dialog
      v-if="dialogContainer"
      :model-value="!!moving"
      :title="moving?.batch ? '批量移动' : '移动流程'"
      width="800px"
      :append-to="dialogContainer"
      draggable
      :close-on-click-modal="!savingMove"
      :close-on-press-escape="!savingMove"
      :show-close="!savingMove"
      @update:model-value="moving = null"
    >
      <el-form class="column-form" label-width="130px" @submit.prevent>
        <qt-form-item class="row-full" label="目标分组">
          <el-select v-model="targetGroup" placeholder="请选择分组" :disabled="savingMove">
            <el-option v-for="group in groups" :key="group.id" :value="group.id" :label="group.name"
                       :disabled="moving?.rows.every(row => row.groupId === group.id)" />
          </el-select>
        </qt-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button :disabled="savingMove" @click="moving = null">取 消</el-button>
          <el-button type="primary" :disabled="!targetGroup" :loading="savingMove" @click="moveFlows">确 定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onActivated, reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import { ArrowDown } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { useUserDirectory } from '@/store/system/userDirectory';
import { parseTime } from '@/utils/anivia';
import QtTree from '@/components/QtTree/index.vue';
import SourceRelationTags from '@/views/ingest/source/sourceRelationTags.vue';
import { checkPermi } from '@/utils/permission';
import { listApprovalBizTypes } from '@/api/flow/approval';
import { addGroup, clearProcess, deleteProcessMain, delGroup, editGroup, moveProcess, queryGroupMainFlowList } from '../api/group';
import { setMainProcess } from '../api/flow';
import FlowInfoIcon from '../components/flow/FlowInfoIcon.vue';

const defaultFlowSort = { prop: 'id', order: 'descending' };

function getSortValue(value, sortById) {
  if (sortById) {
    return /^\d+$/.test(String(value)) ? BigInt(value) : null;
  }
  const timestamp = Date.parse(value);
  return Number.isNaN(timestamp) ? null : timestamp;
}

function sortFlowRows(rows, { orderByColumn = defaultFlowSort.prop, isAsc = defaultFlowSort.order }) {
  if (!['id', 'updated', 'createTime'].includes(orderByColumn) ||
      !['ascending', 'descending'].includes(isAsc)) {
    return rows;
  }

  const direction = isAsc === 'ascending' ? 1 : -1;
  const sortById = orderByColumn === 'id';
  return rows.map(row => ({ row, value: getSortValue(row[orderByColumn], sortById) }))
    .sort(({ value: left }, { value: right }) => {
      if (left === right) return 0;
      if (left === null) return 1;
      if (right === null) return -1;
      return left < right ? -direction : direction;
    })
    .map(({ row }) => row);
}

const router = useRouter();
const rootId = '0';
const groups = ref([]);
const groupTree = ref();
const groupKeyword = ref('');
const tableRef = ref();
const dialogContainer = ref(null);
const selectedGroupId = ref(rootId);
const treeData = computed(() => [{ id: rootId, name: '流程组', children: groups.value }]);
const selected = ref([]);
const deleting = ref(false);
const clearing = ref(false);
const publishing = reactive(new Set());
const moving = ref(null);
const targetGroup = ref(null);
const savingMove = ref(false);
const flowActionPending = computed(() => deleting.value || clearing.value || !!moving.value || savingMove.value);
const canViewBindings = checkPermi(['flow:approval:config:list']);
const publishLabel = value => value ? '发布' : '草稿';
const { getResponsibleName, getResponsiblePhone } = useUserDirectory();
const adminNames = ref(new Map());
const adminOptions = computed(() => Array.from(adminNames.value, ([value, name]) => ({
  value, label: getResponsibleName(value) || name || value,
})));
const searchItems = computed(() => [
  { label: '流程名称', prop: 'name', component: { is: 'input' } },
  { label: '流程编码', prop: 'uniqueId', component: { is: 'input' } },
  { label: '状态', prop: 'published', component: { is: 'select', options: [
    { label: '发布', value: 'published' }, { label: '草稿', value: 'draft' }
  ] } },
  { label: '管理员', prop: 'adminId', component: { is: 'select', filterable: true, options: adminOptions.value } },
]);
const tableStore = reactive({
  config: {
    autoPagination: true,
    sort: true,
    table: { defaultSort: defaultFlowSort, stripe: true, rowKey: 'uniqueId', onSelectionChange: rows => { selected.value = rows; } },
  },
  columns: [
    { type: 'selection', width: 55 },
    { label: '编号', prop: 'id', sortable: 'custom', sortOrders: ['ascending', 'descending'], minWidth: 80, showOverflowTooltip: true },
    { label: '流程信息', prop: 'name', minWidth: 360, align: 'left',
      info: {
        title: row => row.name + '（' + row.uniqueId + '）',
        iconSlot: 'flowIcon',
        desc: row => row.remark || '-',
      } },
    { label: '所属分组', prop: 'groupName', align: 'left', minWidth: 140, tag: { type: 'warning', ellipsis: true } },
    { label: '发起范围', prop: 'rangeShow', align: 'left', minWidth: 160, showOverflowTooltip: true },
    ...(canViewBindings ? [{ label: '关联业务', prop: 'businesses', align: 'left', slot: 'business', minWidth: 220 }] : []),
    { label: '状态', prop: 'published', slot: 'published', width: 110 },
    { label: '管理员', prop: 'adminName', slot: 'admin', align: 'left', minWidth: 140, className: 'flow-admin-column' },
    { label: '更新时间', prop: 'updated', sortable: 'custom', width: 160, date: true },
    { label: '创建时间', prop: 'createTime', sortable: 'custom', width: 160, slot: 'createTime' },
    { label: '操作', slot: 'action', width: 220, fixed: 'right' },
  ],
  params: { name: '', uniqueId: '', published: '', adminId: '' },
  func: loadRows,
});
let latestRequest = 0;
async function loadRows(params) {
  const request = ++latestRequest;
  const [groupResult, bindingResult] = await Promise.all([
    queryGroupMainFlowList(), canViewBindings ? listApprovalBizTypes() : null,
  ]);
  if (request !== latestRequest) return { data: [] };
  const allGroups = groupResult.data || [];
  groups.value = allGroups.map(({ id, name, items }) => ({ id, name, count: items?.length || 0 }));
  if (!groups.value.some(group => group.id === selectedGroupId.value)) selectedGroupId.value = rootId;
  nextTick(() => groupTree.value?.setCurrentKey(selectedGroupId.value));
  const bindings = new Map();
  for (const binding of bindingResult?.data || []) {
    if (!binding.flowUniqueId) continue;
    if (!bindings.has(binding.flowUniqueId)) bindings.set(binding.flowUniqueId, []);
    bindings.get(binding.flowUniqueId).push({ value: binding.bizType, label: binding.bizName, elTagType: 'primary' });
  }
  const admins = new Map();
  const rows = [];
  const name = params.name?.trim().toLowerCase();
  const code = params.uniqueId?.trim().toLowerCase();
  for (const group of allGroups) {
    for (const flow of group.items || []) {
      if (flow.adminId) admins.set(flow.adminId, flow.adminName);
      if (selectedGroupId.value !== rootId && group.id !== selectedGroupId.value) continue;
      if (name && !flow.name?.toLowerCase().includes(name)) continue;
      if (code && !flow.uniqueId?.toLowerCase().includes(code)) continue;
      const published = flow.published ?? (flow.stop === false);
      if (params.published && published !== (params.published === 'published')) continue;
      if (params.adminId && flow.adminId !== params.adminId) continue;
      rows.push({ ...flow, published, groupId: group.id, groupName: group.name,
        rangeShow: flow.rangeShow || '全员', businesses: bindings.get(flow.uniqueId) || [] });
    }
  }
  adminNames.value = admins;
  return { data: sortFlowRows(rows, params) };
}

let activated = false;
onActivated(() => {
  if (activated) tableRef.value?.getList();
  activated = true;
});

function resetPage() { tableRef.value?.resetQuery(); }
/** 清除流程组关键字和选中状态，回到全部流程。 */
function resetFilters() {
  groupKeyword.value = '';
  selectedGroupId.value = rootId;
  groupTree.value?.setCurrentKey(rootId);
  resetPage();
}
function refresh() { tableRef.value?.getList(); }
function selectGroup(node) {
  selectedGroupId.value = node.id;
  resetPage();
}
async function saveGroup({ id, name, parentId }) {
  if (id === rootId) {
    ElMessage.warning('流程组是虚拟根节点');
    throw new Error('流程组是虚拟根节点');
  }
  if (String(parentId) !== rootId) {
    ElMessage.warning('当前流程分组仅支持一级');
    throw new Error('当前流程分组仅支持一级');
  }
  await (id ? editGroup({ id, groupName: name }) : addGroup({ groupName: name }));
  refresh();
}
const groupApi = {
  get: id => ({ data: { id, name: groups.value.find(group => group.id === id)?.name, parentId: rootId } }),
  add: saveGroup, update: saveGroup,
  async del(id) {
    if (id === rootId || groups.value.find(group => group.id === id)?.count) {
      const message = id === rootId ? '流程组是虚拟根节点' : '仅可删除空分组';
      ElMessage.warning(message);
      throw new Error(message);
    }
    await delGroup(id);
    resetPage();
  },
};
function openDetail(row) {
  router.push({ name: 'FlowGroupDetail', query: { flowId: row.flowId } });
}
function openDesigner(query) { router.push({ path: '/processes/flowCreate', query }); }
async function confirmAction(message) {
  return ElMessageBox.confirm(message, '系统提示', { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' })
    .then(() => true, () => false);
}
async function removeFlows(rows) {
  const targets = [...rows];
  if (!targets.length || flowActionPending.value) return;
  deleting.value = true;
  let removed = 0;
  try {
    if (!await confirmAction(targets.length === 1 ? '确定删除流程“' + targets[0].name + '”吗？' : '确定删除选中的 ' + targets.length + ' 个流程吗？')) return;
    for (const row of targets) {
      await deleteProcessMain(row.uniqueId);
      removed++;
    }
    ElMessage.success('删除成功');
  } catch (error) {
    ElMessage.error('已删除 ' + removed + ' 个流程，删除失败：' + (error?.message || error));
  } finally {
    deleting.value = false;
    if (removed) resetPage();
  }
}
async function publishFlow(row) {
  if (row.published || publishing.has(row.uniqueId)) return;
  publishing.add(row.uniqueId);
  try {
    if (!await confirmAction('确定发布流程“' + row.name + '”吗？')) return;
    await setMainProcess(row.flowId);
    row.published = true;
    ElMessage.success('流程发布成功');
    resetPage();
  } finally {
    publishing.delete(row.uniqueId);
  }
}

async function rowAction(command, row) {
  row.menuOpen = false;
  switch (command) {
    case 'publish': return publishFlow(row);
    case 'copy': return openDesigner({ cp: '1', flowId: row.flowId });
    case 'move': return openMove([row]);
    case 'delete': return removeFlows([row]);
    case 'clear': return clearFlows([row]);
  }
}

function openMove(rows, batch = false) {
  if (!rows.length || flowActionPending.value) return;
  targetGroup.value = null;
  moving.value = { rows: [...rows], batch };
}

async function moveFlows() {
  const groupId = targetGroup.value;
  if (!moving.value || !groupId || savingMove.value) return;
  const targets = moving.value.rows.filter(row => row.groupId !== groupId);
  if (!targets.length) return;
  savingMove.value = true;
  let moved = 0;
  try {
    for (const row of targets) {
      await moveProcess(row.uniqueId, groupId);
      moved++;
    }
    moving.value = null;
    ElMessage.success('移动成功');
  } catch (error) {
    if (moved) moving.value = null;
    ElMessage.error('已移动 ' + moved + ' 个流程，移动失败：' + (error?.message || error));
  } finally {
    savingMove.value = false;
    if (moved) resetPage();
  }
}

async function clearFlows(rows, batch = false) {
  const targets = [...rows];
  if (!targets.length || flowActionPending.value) return;
  clearing.value = true;
  let cleared = 0;
  try {
    const scope = batch ? '选中的 ' + targets.length + ' 个流程' : '流程“' + targets[0].name + '”';
    if (!await confirmAction('确定清理' + scope + '的所有实例数据吗？进行中和已完成的实例都将被清理。')) return;
    for (const row of targets) {
      await clearProcess(row.uniqueId);
      cleared++;
    }
    if (batch) ElMessage.success('已清理 ' + cleared + ' 个流程的实例数据');
  } catch (error) {
    ElMessage.error('已清理 ' + cleared + ' 个流程，清理失败：' + (error?.message || error));
  } finally {
    clearing.value = false;
    if (cleared) refresh();
  }
}
</script>

<style scoped>
:deep(.el-table .flow-admin-column > .cell) {
  padding-inline-start: 48px !important;
}
</style>
