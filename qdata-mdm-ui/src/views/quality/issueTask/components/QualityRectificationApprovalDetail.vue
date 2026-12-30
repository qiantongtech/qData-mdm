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

<script setup>
import {computed, reactive, ref, watch} from 'vue';
import {useWindowSize} from '@vueuse/core';
import {useDictWithLoading} from '@/utils/dict';
import {getQualityIssueTaskApprovalDetail} from '@/api/quality/issueTask/issueTask';
import DescriptionsInfo from '@/components/DescriptionsInfo/index.vue';
import RectificationProgress from './RectificationProgress.vue';
import {
  getRectificationProgress,
  rectificationItemStatusOptions,
  rectificationPriorityOptions,
  sortIssueRowsById,
} from '@/views/quality/issue/issueView';

const props = defineProps({
  bizId: {type: [String, Number], required: true},
  processInstanceId: {type: String, required: true},
  taskId: {type: String, default: undefined},
  mode: {type: String, default: 'todo'},
  initialDetail: {type: Object, default: null},
});
const {dicts: {rule_rulequality_type: ruleTypes}, loading: dictLoading} = useDictWithLoading('rule_rulequality_type');
const tableRef = ref();
const loading = ref(true);
const detail = ref(null);
const failed = computed(() => !loading.value && !detail.value);
const dialogLabels = {title: '数据整改审批'};
defineExpose({loading, dictLoading, failed, detail, dialogLabels});

const {width} = useWindowSize();
const summaryColumns = computed(() => width.value < 800 ? 1 : width.value < 1200 ? 2 : 3);
const rows = computed(() => (detail.value?.items || []).map((row, index) => ({...row, rowNumber: index + 1})));
// 以本次提交的全部明细统计，同一主数据的多个问题分别计入进度，但数据量只计一次。
const masterCount = computed(() => new Set(rows.value.map(row => row.masterRecordId).filter(id => id != null)).size);
// 按问题明细统计已完成数（状态 3）。旧快照缺少任一明细状态时，完成数未知，不能计为零。
const progress = computed(() => getRectificationProgress({
  issueDataCount: rows.value.length,
  completedIssueCount: rows.value.some(row => row.taskStatus == null) ? null
      : rows.value.filter(row => String(row.taskStatus) === '3').length,
}));
const summaryItems = computed(() => [
  {label: '整改任务', key: 'taskName'},
  {label: '质量任务', key: 'qualityTaskNames', formatter: names => names?.filter(Boolean).join('、')},
  {label: '优先级', key: 'priority', dictOptions: rectificationPriorityOptions},
  {label: '问题数据量', value: `${masterCount.value} 条`},
  {label: '问题项数', value: `${rows.value.length} 项`},
  {label: '整改进度', slot: 'progress'},
  {label: '整改负责人', formatter: (_, task) => [task.assigneeName, task.assigneePhone].filter(Boolean).join(' / ')},
  {label: '下发时间', key: 'createTime', type: 'time'},
  {label: '整改期限', key: 'rectificationTime', type: 'time'},
]);

const tableConfig = reactive({
  fullContent: false,
  actions: {table: {search: false}},
  autoPagination: true,
  table: {rowKey: 'rowNumber', stripe: true, class: 'rectification-approval-table'},
  pagination: {
    params: {pageNum: 1, pageSize: 20},
    layout: computed(() => width.value < 800 ? 'total, prev, pager, next' : 'total, sizes, prev, pager, next, jumper'),
    pagerCount: 5,
    notAutoScroll: true,
  },
});
const cell = {slot: 'value', minWidth: 120, align: 'left', showOverflowTooltip: {effect: 'light'}};
const columns = reactive([
  {label: '编号', prop: 'rowNumber', width: 80, fixed: 'left', sortable: 'custom'},
  {...cell, label: '主数据ID', prop: 'masterRecordId', minWidth: 100},
  {...cell, label: computed(() => detail.value?.masterNameLabel || '主数据名称'), prop: 'masterName', minWidth: 170},
  {...cell, label: '问题字段', prop: 'fieldName'},
  {...cell, label: '问题类型', prop: 'ruleType', slot: 'ruleType'},
  {...cell, label: '问题描述', prop: 'failReason', minWidth: 160},
  {label: '整改状态', prop: 'taskStatus', slot: 'status', width: 110, align: 'left'},
  {...cell, label: '整改前数据值', prop: 'beforeValue', minWidth: 140},
  {...cell, label: '整改后数据值', prop: 'afterValue', minWidth: 140},
  {...cell, label: '整改说明', prop: 'requirement', minWidth: 180},
]);

function displayValue(value) {
  return value == null || value === '' ? '—' : value;
}

async function loadRows(params) {
  return {data: sortIssueRowsById(rows.value, params, 'rowNumber')};
}

let requestVersion = 0;

// 同一整改任务可多次送审，切换流程后旧请求无论成功或失败都不能覆盖当前快照。
async function loadDetail() {
  const version = ++requestVersion;
  loading.value = true;
  try {
    const {data} = await getQualityIssueTaskApprovalDetail(props.bizId, {
      processInstanceId: props.processInstanceId,
      taskId: props.taskId,
      readOnly: props.mode === 'view',
    });
    if (version !== requestVersion) return;
    detail.value = data;
    tableRef.value?.getList();
  } catch {
    if (version === requestVersion) detail.value = null;
  } finally {
    if (version === requestVersion) loading.value = false;
  }
}

// 首次进入复用历史入口已查询的快照，切换任务或模式后按新的查看范围重新加载。
watch(() => [props.bizId, props.processInstanceId, props.taskId, props.mode], (_, previous) => {
  if (!previous && props.initialDetail) {
    detail.value = props.initialDetail;
    loading.value = false;
    return;
  }
  detail.value = null;
  loadDetail();
}, {immediate: true});
</script>

<template>
  <section v-loading="loading">
    <template v-if="detail">
      <slot name="application-info" :model-name="detail.modelName" :model-code="detail.modelCode"/>
      <div class="mb15">
        <div class="h2-titles mb15">整改任务信息</div>
        <DescriptionsInfo class="app-container m0" :data="detail" :items="summaryItems" :column="summaryColumns"
                          time-format="{y}-{m}-{d} {h}:{i}:{s}" placeholder="—"
        >
          <template #progress>
            <el-row>
              <RectificationProgress :progress="progress"/>
            </el-row>
          </template>
        </DescriptionsInfo>
      </div>
      <qt-wrap class="app-container m0" :columns="columns" :config="tableConfig" :table-ref="{ getList: loadDetail }">
        <template #actions-data>
          <div class="h2-titles">问题数据及整改明细</div>
        </template>
        <qt-table ref="tableRef" :columns="columns" :config="tableConfig" :func="loadRows">
          <template #value="{ row, column_data }">{{ displayValue(row[column_data.prop]) }}</template>
          <template #ruleType="{ row }">
            {{
              ruleTypes.find(option => String(option.value) === String(row.ruleType))?.label || displayValue(row.ruleType)
            }}
          </template>
          <template #status="{ row }">
            <dict-tag v-if="row.taskStatus != null" :options="rectificationItemStatusOptions" :value="row.taskStatus"/>
            <template v-else>—</template>
          </template>
          <template #empty-description><p>暂无问题数据及整改明细</p></template>
        </qt-table>
      </qt-wrap>
    </template>
    <el-empty v-else-if="failed" description="整改内容加载失败">
      <el-button @click="loadDetail">重试</el-button>
    </el-empty>
  </section>
</template>

<style scoped>
:deep(.rectification-approval-table .el-table .cell) {
  white-space: nowrap;
}
</style>
