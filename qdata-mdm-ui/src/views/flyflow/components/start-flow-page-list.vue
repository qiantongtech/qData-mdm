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
  <div class="app-container">
    <guide-tip tip-id="flyflow/flow/start.list" />
    <el-container>
      <qt-tree ref="groupTree" v-model:dept-name="groupKeyword" :data="treeData" :root-node-value="rootId" title="流程组"
               placeholder="请输入分组名称" disable-auto-refresh @node-click="selectGroup" />
      <el-main class="main-content">
        <qt-wrap :columns="columns" :table-ref="refreshActions">
          <template #search>
            <qt-search-bar :items="searchItems" :params="params" @query="resetPage" @reset="resetFilters" />
          </template>
          <template #actions-data>
            <span class="start-hint">发起前请核对流程信息。提交后，可在「我的发起」中查看审批进度。</span>
          </template>
          <qt-table ref="tableRef" :columns="columns" :config="config" :func="loadRows" :params="params" :context-key="selectedGroup">
            <template #business="{ row }">
              <source-relation-tags v-if="row.businesses?.length" :items="row.businesses" />
              <span v-else>{{ row.businesses ? '-' : '加载失败' }}</span>
            </template>
            <template #admin="{ row }">
              <div v-if="row.adminId || row.adminName" class="flex-column">
                <span>{{ userDirectory?.getResponsibleName(row.adminId) || row.adminName || '-' }}</span>
                <span v-if="userDirectory" class="desc-text">{{ userDirectory.getResponsiblePhone(row.adminId) || '-' }}</span>
              </div>
              <span v-else>-</span>
            </template>
            <template #action="{ row }">
              <el-button link type="primary" icon="View" @click="openDetail(row)">详情</el-button>
              <el-button link type="primary" @click="startRef.handle(row)">
                <template #icon><svg-icon icon-class="start-flow" /></template>
                发起流程
              </el-button>
            </template>
            <template v-if="loadFailed" #empty-description>
              <p>流程列表加载失败，<el-button link type="primary" @click="refresh">重新加载</el-button></p>
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>
    <start-flow ref="startRef" />
  </div>
</template>

<script setup>
import { computed, nextTick, onActivated, reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import QtTree from '@/components/QtTree/index.vue';
import SourceRelationTags from '@/views/ingest/source/sourceRelationTags.vue';
import { listApprovalBizTypes } from '@/api/flow/approval';
import { useUserDirectory } from '@/store/system/userDirectory';
import { checkPermi } from '@/utils/permission';
import { queryMineStartGroupFlowList } from '../api/group';
import StartFlow from './flow/startFlow.vue';
import defaultFlowIcon from '@/assets/modules/flow/icons/group/flow-default.png';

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

const rootId = '0';
const selectedGroup = ref(rootId);
const groups = ref([]);
const treeData = computed(() => [{ id: rootId, name: '流程组', children: groups.value }]);
const groupKeyword = ref('');
const groupTree = ref();
const tableRef = ref();
const startRef = ref();
const loadFailed = ref(false);
const canViewBindings = checkPermi(['flow:approval:config:list']);
const userDirectory = checkPermi(['system:user:list']) ? useUserDirectory() : null;
const admins = ref([]);
const adminOptions = computed(() => admins.value.map(([value, name]) => ({
  value, label: userDirectory?.getResponsibleName(value) || name || value,
})));
const params = reactive({ name: '', uniqueId: '', scope: '', adminId: '', businessName: '' });
const searchItems = computed(() => [
  { label: '流程名称', prop: 'name', component: { is: 'input' } },
  { label: '流程编码', prop: 'uniqueId', component: { is: 'input' } },
  ...(canViewBindings ? [{ label: '关联业务', prop: 'businessName', component: { is: 'input' } }] : []),
  { label: '发起范围', prop: 'scope', component: { is: 'select', options: [
    { label: '全员', value: '全员' }, { label: '指定人员', value: '指定人员' },
  ] } },
  { label: '管理员', prop: 'adminId', component: { is: 'select', filterable: true, options: adminOptions.value } },
]);
const config = {
  autoPagination: true,
  sort: true,
  table: { defaultSort: defaultFlowSort, stripe: true, rowKey: 'flowId' },
  pagination: { params: { pageNum: 1, pageSize: 20 } },
};
const columns = reactive([
  { label: '编号', prop: 'id', sortable: 'custom', sortOrders: ['ascending', 'descending'], minWidth: 80, showOverflowTooltip: true },
  { label: '流程信息', prop: 'name', minWidth: 360, align: 'left', info: {
    title: row => `${row.name}（${row.uniqueId}）`,
    // 兼容历史流程保存的默认图标地址。
    icon: row => !row.logo || /^\/flow-default\.(svg|png)$/.test(row.logo) ? defaultFlowIcon : row.logo,
    desc: 'remark',
  } },
  { label: '所属分组', prop: 'groupName', align: 'left', minWidth: 140, tag: { type: 'warning', ellipsis: true } },
  { label: '发起范围', prop: 'rangeShow', align: 'left', minWidth: 160, showOverflowTooltip: true },
  ...(canViewBindings ? [{ label: '关联业务', prop: 'businesses', align: 'left', slot: 'business', minWidth: 220 }] : []),
  { label: '管理员', prop: 'adminName', slot: 'admin', align: 'left', minWidth: 140 },
  { label: '更新时间', prop: 'updated', sortable: 'custom', date: true, width: 160 },
  { label: '创建时间', prop: 'createTime', sortable: 'custom', date: true, width: 160 },
  { label: '操作', slot: 'action', fixed: 'right', width: 180 },
]);

// 接口返回所有分组。树切换、筛选和翻页在本地完成，刷新时才重新获取。
async function fetchCatalog() {
  const [result, bindings] = await Promise.all([
    queryMineStartGroupFlowList(false),
    canViewBindings ? listApprovalBizTypes().catch(() => null) : null,
  ]);
  const byFlow = new Map();
  for (const binding of bindings?.data || []) {
    if (!binding.flowUniqueId) continue;
    if (!byFlow.has(binding.flowUniqueId)) byFlow.set(binding.flowUniqueId, []);
    byFlow.get(binding.flowUniqueId).push(binding.bizName);
  }
  const catalogGroups = result.data ?? [];
  const adminNames = new Map();
  const rows = catalogGroups.flatMap(group => (group.items || []).map(flow => {
    if (flow.adminId) adminNames.set(flow.adminId, flow.adminName);
    const scopeLabel = flow.restrictedStart == null ? '-' : flow.restrictedStart ? '指定人员' : '全员';
    return { ...flow, groupId: group.id, groupName: group.name, scopeLabel, rangeShow: flow.rangeShow || scopeLabel,
      businesses: bindings ? byFlow.get(flow.uniqueId) || [] : null };
  }));
  return { rows, groups: catalogGroups.map(({ id, name }) => ({ id, name })),
    admins: Array.from(adminNames) };
}
let catalog;
async function loadRows(query) {
  loadFailed.value = false;
  const pending = catalog ??= fetchCatalog();
  try {
    const data = await pending;
    if (pending !== catalog) return { data: [] };
    groups.value = data.groups;
    admins.value = data.admins;
    if (!data.groups.some(group => group.id === selectedGroup.value)) selectedGroup.value = rootId;
    nextTick(() => groupTree.value?.setCurrentKey(selectedGroup.value));
    const name = query.name?.trim().toLowerCase();
    const code = query.uniqueId?.trim().toLowerCase();
    const businessName = query.businessName?.trim().toLowerCase();
    const rows = data.rows.filter(row => (selectedGroup.value === rootId || row.groupId === selectedGroup.value)
      && (!name || row.name?.toLowerCase().includes(name)) && (!code || row.uniqueId?.toLowerCase().includes(code))
      && (!businessName || row.businesses?.some(name => name?.toLowerCase().includes(businessName)))
      && (!query.scope || query.scope === row.scopeLabel) && (!query.adminId || query.adminId === row.adminId));
    return { data: sortFlowRows(rows, query) };
  } catch (error) {
    if (pending === catalog) { catalog = null; loadFailed.value = true; }
    throw error;
  }
}
function resetPage() { tableRef.value?.resetQuery(); }
function resetFilters() {
  groupKeyword.value = '';
  selectedGroup.value = rootId;
  groupTree.value?.setCurrentKey(rootId);
  resetPage();
}
const router = useRouter();
function openDetail(row) {
  router.push({ name: 'FlowGroupDetail', query: { flowId: row.flowId, from: 'list', menuPath: '/processes/flowList' } });
}
function selectGroup(node) { selectedGroup.value = node.id; resetPage(); }
function refresh() { catalog = null; resetPage(); }
const refreshActions = { getList: refresh };
let activated = false;
onActivated(() => { if (activated) refresh(); activated = true; });
</script>

<style scoped>
.start-hint { font-size: 13px; line-height: 1.6; color: var(--el-text-color-secondary); }
</style>
