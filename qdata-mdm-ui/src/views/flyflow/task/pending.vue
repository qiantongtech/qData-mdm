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
    <guide-tip tip-id="flyflow/task/pending.list"/>
    <qt-wrap :columns="tableStore.columns" :table-ref="tableRef" :config="tableStore.config">
      <template #search>
        <qt-search-bar :items="searchItems" :params="tableStore.params" :table-ref="tableRef"/>
      </template>
      <!-- “我的任务”页把四个页签放在这里，与列表同在一个卡片内 -->
      <template v-if="$slots.tabs" #tabs>
        <slot name="tabs"/>
      </template>
      <template #actions-data>
        <guide-tip-panel type="plain" title="待办任务需要你处理。点击“开始处理”查看申请内容并办理当前节点。"/>
      </template>
      <qt-table ref="tableRef" v-bind="tableStore">
        <template #flowIcon="{ row }">
          <flow-info-icon :src="row.flowLogo"/>
        </template>
        <template #business="{ row }">
          <source-relation-tags v-if="row.businesses.length" :items="row.businesses"/>
          <span v-else>-</span>
        </template>
        <template #handle="{ row }">
          <el-button type="primary" link @click="taskHandler.deal(row)">
            <template #icon>
              <svg-icon icon-class="manage-start-processing"/>
            </template>
            开始处理
          </el-button>
        </template>
      </qt-table>
    </qt-wrap>
    <task-detail-dialog ref="taskHandler" task-tab="pending" @task-submit-event="notifyFlowTaskChanged"/>
  </div>
</template>

<script setup>
import {computed, reactive, ref, watch} from 'vue';
import {useEventListener} from '@vueuse/core';
import GuideTipPanel from '@/components/GuideTip/GuideTipPanel.vue';
import {useUserDirectory} from '@/store/system/userDirectory';
import SourceRelationTags from '@/views/ingest/source/sourceRelationTags.vue';
import TaskDetailDialog from '../components/task/TaskDetailDialog.vue';
import {queryMineTask, queryTaskStarterOptions} from '../api/task';
import {isNotBlank} from '../utils/objutil';
import {FLOW_TASK_CHANGED_EVENT, notifyFlowTaskChanged} from '../utils/taskEvent';
import {useOpenFromRoute} from '../utils/openFromRoute';
import {flowCounts} from '../utils/flowNotify';
import {listApprovalBizTypes} from '@/api/flow/approval';
import {checkPermi} from '@/utils/permission';
import FlowInfoIcon from '../components/flow/FlowInfoIcon.vue';

const tableRef = ref();
const taskHandler = ref();

const canViewBindings = checkPermi(['flow:approval:config:list']);
const bindingsByFlow = ref(new Map());

function getFlowBusinesses(flowCode) {
  return bindingsByFlow.value.get(flowCode) || [];
}

function formatRow(row) {
  const code = row.flowUniqueId;
  const businesses = getFlowBusinesses(code);
  const name = row.processName || row.name;
  return {
    ...row,
    flowTitle: name && code ? `${name}（${code}）` : name || code,
    flowRemark: row.flowRemark?.trim() || '-',
    businesses: businesses.map(({bizType, bizName}) => ({
      value: bizType,
      label: bizName || bizType,
      elTagType: 'primary',
    })),
  };
}

const bindingsRequest = Promise.allSettled([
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
const searchItems = computed(() => [
  {label: '流程名称', prop: 'name', component: {is: 'input'}},
  {label: '流程编码', prop: 'code', component: {is: 'input'}},
  {
    label: '发起人', prop: 'starter', component: {
      is: 'select', filterable: true, loading: loadingStarters.value, options: starterOptions.value,
      onVisibleChange: loadStarterOptions,
    }
  },
  {label: '发起时间', prop: 'startDate', component: {is: 'date-picker'}},
  {label: '接收时间', prop: 'receivedDate', component: {is: 'date-picker'}},
]);

const starterDirectory = checkPermi(['system:user:list']) ? useUserDirectory() : null;
const tableStore = reactive({
  config: {
    table: {stripe: true, rowKey: 'taskId', highlightCurrentRow: true},
    pagination: {params: {pageNum: 1, pageSize: 20}},
  },
  columns: [
    {label: '编号', prop: 'index', width: 80},
    {
      label: '流程信息', prop: 'processName', minWidth: 360, align: 'left',
      info: {title: 'flowTitle', iconSlot: 'flowIcon', desc: 'flowRemark'}
    },
    {label: '关联业务', prop: 'businesses', minWidth: 220, align: 'left', slot: 'business'},
    {label: '当前节点', prop: 'taskName', minWidth: 140, align: 'left', tag: {type: 'info'}},
    {
      label: '发起人', prop: 'rootUserName', minWidth: 140, align: 'left',
      info: {
        title: 'rootUserName',
        desc: starterDirectory ? row => starterDirectory.getResponsiblePhone(row.rootUserId) : undefined
      },
    },
    {label: '发起时间', prop: 'startTime', sortable: 'custom', width: 160, date: true},
    {label: '接收时间', prop: 'taskCreateTime', sortable: 'custom', width: 160, date: true},
    {label: '操作', slot: 'handle', fixed: 'right', width: 120},
  ],
  params: {name: '', code: '', starter: '', startDate: '', receivedDate: ''},
  func: loadRows,
});

let starterRequest;

async function loadStarterOptions(visible) {
  if (!visible || loadingStarters.value) return;
  loadingStarters.value = true;
  try {
    if (!starterRequest) starterRequest = queryTaskStarterOptions('todo');
    const {data} = await starterRequest;
    starterOptions.value = data || [];
  } catch {
    starterRequest = null;
  } finally {
    loadingStarters.value = false;
  }
}

async function loadRows({pageNum, pageSize, name, code, starter, startDate, receivedDate, ...sort}) {
  const {data} = await queryMineTask({
    ...sort, pageNum, pageSize, includeFormSummary: false,
    name: name?.trim(), code: code?.trim(), starter, startDate, receivedDate,
  });
  await bindingsRequest;
  const rows = (data.records || []).map(formatRow);
  // 编号为当前查询结果中的顺序号，翻页后接着上一页往下排
  const offset = ((Number(pageNum) || 1) - 1) * (Number(pageSize) || rows.length);
  return {data: {rows: rows.map((row, i) => ({...row, index: offset + i + 1})), total: Number(data.total) || 0}};
}

// 办理后即使有新任务到达导致总量不变，也要更新当前页。
useEventListener(window, FLOW_TASK_CHANGED_EVENT, () => tableRef.value?.getList());

// 点击待办提醒时直接进入对应的审批页或流程表单。
useOpenFromRoute('pending', ({taskId, processInstanceId, flowId}) => {
  tableRef.value?.getList();
  if (typeof taskId === 'string' && isNotBlank(taskId)) taskHandler.value?.deal({taskId, processInstanceId, flowId});
});

// 待办数量变化（来了新任务，或任务被办理）时刷新列表，不需要手动刷新页面
watch(() => flowCounts.todo, () => tableRef.value?.getList());
</script>
