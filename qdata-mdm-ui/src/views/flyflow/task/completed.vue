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
    <guide-tip tip-id="flyflow/task/completed.list"/>
    <qt-wrap :columns="tableStore.columns" :table-ref="tableRef" :config="tableStore.config">
      <template #search>
        <qt-search-bar :items="searchItems" :params="tableStore.params" :table-ref="tableRef"/>
      </template>
      <!-- “我的任务”页把四个页签放在这里，与列表同在一个卡片内 -->
      <template v-if="$slots.tabs" #tabs>
        <slot name="tabs"/>
      </template>
      <template #actions-data>
        <guide-tip-panel type="plain" title="这里显示你已办理的任务。点击“详情”查看办理结果和后续审批进度。"/>
      </template>
      <qt-table ref="tableRef" v-bind="tableStore">
        <template #flowIcon="{ row }">
          <flow-info-icon :src="row.flowLogo"/>
        </template>
        <template #business="{ row }">
          <source-relation-tags v-if="row.businesses.length" :items="row.businesses"/>
          <span v-else>-</span>
        </template>
        <template #node="{ row }">
          <el-tag v-if="row.taskName" type="info">{{ row.taskName }}</el-tag>
          <span v-else>-</span>
        </template>
        <template #taskResult="{ row }">
          <el-tag v-if="row.taskResult" :type="row.taskResult.type">{{ row.taskResult.label }}</el-tag>
          <span v-else>-</span>
        </template>
        <template #status="{ row }">
          <el-tag v-if="row.flowStatus" :type="row.flowStatus.type">{{ row.flowStatus.label }}</el-tag>
          <span v-else>-</span>
        </template>
        <template #handle="{ row }">
          <el-button type="primary" link :icon="View" @click="taskHandler.deal(row)">详情</el-button>
        </template>
      </qt-table>
    </qt-wrap>
    <task-detail-dialog ref="taskHandler" task-tab="completed" read-only show-application-info/>
  </div>
</template>

<script setup>
import {computed, reactive, ref} from 'vue';
import {useEventListener} from '@vueuse/core';
import {FLOW_TASK_CHANGED_EVENT} from '../utils/taskEvent';
import {View} from '@element-plus/icons-vue';
import GuideTipPanel from '@/components/GuideTip/GuideTipPanel.vue';
import {useUserDirectory} from '@/store/system/userDirectory';
import SourceRelationTags from '@/views/ingest/source/sourceRelationTags.vue';
import TaskDetailDialog from '../components/task/TaskDetailDialog.vue';
import {queryMineEndTask, queryTaskStarterOptions} from '../api/task';
import {listApprovalBizTypes} from '@/api/flow/approval';
import {checkPermi} from '@/utils/permission';
import FlowInfoIcon from '../components/flow/FlowInfoIcon.vue';
import {getFlowStatus} from '../utils/flowStatus';

const tableRef = ref();
useEventListener(window, FLOW_TASK_CHANGED_EVENT, () => tableRef.value?.getList());
const taskHandler = ref();
const canViewBindings = checkPermi(['flow:approval:config:list']);
const bindingsByFlow = ref(new Map());
const businessTypeOptions = computed(() => Array.from(bindingsByFlow.value.values()).flat()
    .map(({bizType, bizName}) => ({value: bizType, label: bizName || bizType})));

function getFlowBusinesses(flowCode) {
  return bindingsByFlow.value.get(flowCode) || [];
}

function formatRow(row) {
  const code = row.flowUniqueId;
  const businesses = getFlowBusinesses(code);
  const name = row.processName || row.name;
  return {
    ...row,
    taskResult: getTaskResult(row),
    flowTitle: name && code ? `${name}（${code}）` : name || code,
    flowRemark: row.flowRemark?.trim() || '-',
    businesses: businesses.map(({bizType, bizName}) => ({
      value: bizType,
      label: bizName || bizType,
      elTagType: 'primary',
    })),
  };
}

const catalogRequest = Promise.allSettled([
  canViewBindings && listApprovalBizTypes({keepOnRouteChange: true}).then(({data}) => {
    const bindings = new Map();
    for (const binding of data || []) {
      if (!binding.flowUniqueId) continue;
      if (!bindings.has(binding.flowUniqueId)) bindings.set(binding.flowUniqueId, []);
      bindings.get(binding.flowUniqueId).push(binding);
    }
    bindingsByFlow.value = bindings;
  }),
]);
const starterOptions = ref([]);
const loadingStarters = ref(false);
const taskResultOptions = [
  {value: 'pass', label: '通过', type: 'success'},
  {value: 'refuse', label: '不通过', type: 'danger'},
];
const searchItems = computed(() => [
  {label: '流程名称', prop: 'name', component: {is: 'input'}},
  {label: '流程编码', prop: 'code', component: {is: 'input'}},
  {
    label: '发起人', prop: 'starter', component: {
      is: 'select', filterable: true, options: starterOptions.value, loading: loadingStarters.value,
      onVisibleChange: loadStarterOptions,
    }
  },
  {label: '发起时间', prop: 'startDate', component: {is: 'date-picker'}},
  {label: '接收时间', prop: 'receivedDate', component: {is: 'date-picker'}},
  {label: '办理结果', prop: 'taskResult', component: {is: 'select', options: taskResultOptions}},
  ...(canViewBindings ? [{
    label: '业务类型', prop: 'businessType',
    component: {is: 'select', filterable: true, options: businessTypeOptions.value},
  }] : []),
]);

const timeFormat = '{y}-{m}-{d} {h}:{i}';
const starterDirectory = checkPermi(['system:user:list']) ? useUserDirectory() : null;
const tableStore = reactive({
  config: {
    table: {stripe: true, rowKey: 'id', highlightCurrentRow: true},
    pagination: {params: {pageNum: 1, pageSize: 20}},
  },
  columns: [
    {label: '编号', prop: 'index', width: 80},
    {
      label: '流程信息', prop: 'processName', minWidth: 360, align: 'left',
      info: {title: 'flowTitle', iconSlot: 'flowIcon', desc: 'flowRemark'}
    },
    {label: '关联业务', prop: 'businesses', minWidth: 220, align: 'left', slot: 'business'},
    {label: '节点', prop: 'taskName', minWidth: 140, align: 'left', slot: 'node', showOverflowTooltip: true},
    {
      label: '发起人', prop: 'rootUserName', minWidth: 140, align: 'left',
      info: {
        title: 'rootUserName',
        desc: starterDirectory ? row => starterDirectory.getResponsiblePhone(row.rootUserId) : undefined
      },
    },
    {label: '办理结果', prop: 'taskResult', width: 110, slot: 'taskResult'},
    {label: '流程状态', prop: 'processInstanceResult', width: 110, slot: 'status'},
    {label: '发起时间', prop: 'startTime', sortable: 'custom', width: 160, date: timeFormat},
    {label: '接收时间', prop: 'taskCreateTime', sortable: 'custom', width: 160, date: timeFormat},
    {label: '操作', slot: 'handle', fixed: 'right', width: 100},
  ],
  params: {name: '', code: '', starter: '', startDate: '', receivedDate: '', taskResult: '', businessType: ''},
  func: loadRows,
});

function resultCode(taskType) {
  if (taskType === 'resolve') return 'pass';
  if (taskType === 'reject') return 'refuse';
  return taskType;
}

function getTaskResult(row) {
  const taskResult = taskResultOptions.find(option => option.value === resultCode(row.taskType));
  if (taskResult) return taskResult;
  // Some completed-task records omit taskType; use the process outcome as a fallback.
  const processResult = Number(row.processInstanceResult);
  return taskResultOptions.find(option => option.value === ({1: 'pass', 2: 'refuse'})[processResult]);
}

// 只获取当前用户可见记录中的发起人，首次展开加载，失败后允许重试。
let starterRequest;

async function loadStarterOptions(visible) {
  if (!visible || starterRequest) return;
  loadingStarters.value = true;
  starterRequest = queryTaskStarterOptions('finished');
  try {
    const {data} = await starterRequest;
    starterOptions.value = data || [];
  } catch {
    starterRequest = null;
  } finally {
    loadingStarters.value = false;
  }
}

async function loadRows({
                          pageNum,
                          pageSize,
                          name,
                          code,
                          starter,
                          startDate,
                          receivedDate,
                          taskResult,
                          businessType,
                          ...sort
                        }) {
  let flowUniqueIdList;
  if (businessType) {
    await catalogRequest;
    flowUniqueIdList = Array.from(bindingsByFlow.value)
        .filter(([, bindings]) => bindings.some(binding => binding.bizType === businessType))
        .map(([flowCode]) => flowCode);
  }
  const {data} = await queryMineEndTask({
    ...sort, pageNum, pageSize, includeFormSummary: false,
    name: name?.trim(), code: code?.trim(), starter, startDate, receivedDate, taskResult, flowUniqueIdList,
  });
  await catalogRequest;
  const rows = (data.records || []).map(row => ({
    ...formatRow(row),
    flowStatus: getFlowStatus(row.processInstanceStatus)
  }));
  // 编号为当前查询结果中的顺序号，翻页后接着上一页往下排
  const offset = ((Number(pageNum) || 1) - 1) * (Number(pageSize) || rows.length);
  return {data: {rows: rows.map((row, i) => ({...row, index: offset + i + 1})), total: Number(data.total) || 0}};
}

</script>
