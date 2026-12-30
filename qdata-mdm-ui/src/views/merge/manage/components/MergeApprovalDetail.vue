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
import {getMergePending} from '@/api/merge/manage';
import {displaySnapshotValue, sortApprovalRowsByNumber} from '@/views/master/change/request/utils/requestDetail';

const props = defineProps({
  bizId: {type: String, required: true},
  processInstanceId: {type: String, required: true},
  taskId: {type: String, default: ''},
  mode: {type: String, default: 'todo'},
  initialDetail: {type: Object, default: null},
});

const loading = ref(false);
const detail = ref(null);
const failed = computed(() => !loading.value && !detail.value);
const dialogLabels = {title: '合并管理审批'};
defineExpose({loading, failed, detail, dialogLabels});

const {width} = useWindowSize();
const summaryColumns = computed(() => width.value < 800 ? 1 : width.value < 1200 ? 2 : 3);
const fields = computed(() => (detail.value?.fields || [])
    .filter(field => String(field.columnCategory || '').toUpperCase() !== 'SYSTEM'));
const sources = computed(() => detail.value?.sources || []);
// 来源条数与来源系统数不同，同一系统的多条记录分别参与字段比对。
const systemCounts = computed(() => {
  const counts = new Map();
  for (const source of sources.value) {
    const system = source.systemCode || source.systemName;
    if (system) counts.set(system, (counts.get(system) || 0) + 1);
  }
  return counts;
});
const sourceCount = computed(() => detail.value?.sourceCount ?? sources.value.length);
const systemCount = computed(() => {
  // 旧接口没有来源快照时，不能把最终值命中的系统数当作全部来源系统数。
  if (!sources.value.length && sourceCount.value) return '—';
  return `${systemCounts.value.size} 个`;
});

// 同一系统多条记录时，表头和取值来源均带上来源表编号，分页和排序不改变编号。
function sourceLabel(source) {
  const system = source.systemCode || source.systemName;
  if (!system) return `来源 #${source.number}`;
  return systemCounts.value.get(system) > 1 ? `${system} #${source.number}` : system;
}

const sourceTable = ref();
const resultTable = ref();
const cell = {minWidth: 150, align: 'left', showOverflowTooltip: {effect: 'light'}};
const sourceConfig = reactive({
  fullContent: false,
  actions: {table: {search: false}},
  autoPagination: true,
  table: {rowKey: 'number', stripe: true, highlightCurrentRow: true},
  pagination: {
    params: {pageNum: 1, pageSize: 20},
    layout: computed(() => width.value < 800 ? 'total, prev, pager, next' : 'total, sizes, prev, pager, next, jumper'),
    pagerCount: 5,
    notAutoScroll: true,
  },
});
const sourceColumns = ref([]);

// 按送审快照中的业务字段生成来源表列，刷新后保留审批人已隐藏的列。
function updateSourceColumns() {
  const hidden = new Set(sourceColumns.value.filter(column => column.hide).map(column => column.prop));
  sourceColumns.value = [
    {prop: 'number', label: '编号', width: 80, align: 'center', fixed: 'left', sortable: 'custom'},
    {...cell, prop: 'system', label: '来源系统', slot: 'system'},
    ...fields.value.map(field => ({
      ...cell, prop: `field_${field.fieldPath}`, label: field.columnName || field.fieldPath,
      slot: 'value', fieldPath: field.fieldPath,
    })),
  ].map(column => ({...column, hide: hidden.has(column.prop)}));
}

async function loadSources(params) {
  return {data: sortApprovalRowsByNumber(sources.value, params)};
}

const resultConfig = {notPagination: true, table: {stripe: true}};
const resultFixed = computed(() => width.value >= 1200 ? 'right' : false);
const resultColumns = computed(() => [
  {...cell, prop: 'name', label: '字段', fixed: 'left'},
  ...sources.value.map(source => ({...cell, prop: `source_${source.number}`, label: sourceLabel(source)})),
  {...cell, prop: 'finalValue', label: '最终值', slot: 'finalValue', fixed: resultFixed.value},
  {...cell, prop: 'origin', label: '取值来源', fixed: resultFixed.value},
]);

// 将来源记录转为对照列，每个业务字段一行。按来源序号标识最终值出处，不按值相等推断。
async function loadResults() {
  const labels = new Map(sources.value.map(source => [source.number, sourceLabel(source)]));
  const data = fields.value.map(field => {
    const row = {
      name: field.columnName || field.fieldPath,
      finalValue: displaySnapshotValue(field.displayValue ?? field.finalValue),
      origin: labels.get(field.sourceNumber) || field.sourceSystem || '—',
    };
    // 人工录入和系统生成的结果即使与某条来源值相同，也不归属于该来源。
    if (field.valueSourceType === '5') row.origin = '人工录入';
    if (field.valueSourceType === '6') row.origin = '系统生成';
    for (const source of sources.value) {
      row[`source_${source.number}`] = displaySnapshotValue(source.values[field.fieldPath]);
    }
    return row;
  });
  return {data};
}

let requestVersion = 0;

// 仅用最后一次请求的快照同步刷新来源表和合并结果表，避免两张表展示不同批次。
async function loadDetail() {
  const version = ++requestVersion;
  const {bizId, processInstanceId, taskId, mode} = props;
  loading.value = true;
  try {
    const {data} = await getMergePending(bizId, {processInstanceId, taskId, readOnly: mode === 'view'});
    if (version !== requestVersion) return;
    detail.value = data;
    updateSourceColumns();
    sourceTable.value?.getList();
    resultTable.value?.getList();
  } catch {
    if (version === requestVersion) detail.value = null;
  } finally {
    if (version === requestVersion) loading.value = false;
  }
}

// 历史入口传入的快照只用于首次渲染，切换流程或办理模式后重新查询。
watch(
    () => [props.bizId, props.processInstanceId, props.taskId, props.mode],
    (_, previous) => {
      if (!previous && props.initialDetail) {
        detail.value = props.initialDetail;
        updateSourceColumns();
        return;
      }
      // 切换审批单清空旧快照；工具栏刷新同一张单时保留分页及显隐列。
      detail.value = null;
      sourceColumns.value = [];
      loadDetail();
    },
    {immediate: true},
);
</script>

<template>
  <div v-loading="loading" class="merge-approval-detail">
    <template v-if="detail">
      <slot name="application-info" :model-name="detail.modelName" :model-code="detail.modelCode"/>
      <div class="h2-titles">合并信息</div>
      <el-descriptions border :column="summaryColumns" class="app-container m0">
        <el-descriptions-item label="来源数据量">{{ sourceCount }} 条</el-descriptions-item>
        <el-descriptions-item label="来源系统">{{ systemCount }}</el-descriptions-item>
        <el-descriptions-item label="合并结果数据量">{{ fields.length ? 1 : 0 }} 条</el-descriptions-item>
        <el-descriptions-item v-if="detail.submitReason" label="提交原因" :span="summaryColumns">{{
            detail.submitReason
          }}
        </el-descriptions-item>
        <el-descriptions-item v-if="detail.rejectionReason" label="驳回原因" :span="summaryColumns">
          {{ detail.rejectionReason }}
        </el-descriptions-item>
      </el-descriptions>
      <qt-wrap class="app-container m0" :columns="sourceColumns" :config="sourceConfig"
               :table-ref="{ getList: loadDetail }"
>
        <template #actions-data>
          <div class="h2-titles">来源数据</div>
        </template>
        <qt-table ref="sourceTable" :columns="sourceColumns" :config="sourceConfig" :func="loadSources">
          <template #system="{ row }">{{ row.systemCode || row.systemName || '—' }}</template>
          <template #value="{ row, column_data }">{{
              displaySnapshotValue(row.values[column_data.fieldPath])
            }}
          </template>
          <template #empty-description><p>暂无来源数据</p></template>
        </qt-table>
      </qt-wrap>
      <div class="h2-titles">合并结果及取值来源</div>
      <qt-table ref="resultTable" :columns="resultColumns" :config="resultConfig" :func="loadResults">
        <template #finalValue="{ row }">
          <el-text type="primary">{{ row.finalValue }}</el-text>
        </template>
        <template #empty-description><p>暂无合并结果</p></template>
      </qt-table>
    </template>
    <el-empty v-else-if="!loading" description="无法读取合并审批详情">
      <el-button @click="loadDetail">重试</el-button>
    </el-empty>
  </div>
</template>

<style scoped>
.merge-approval-detail {
  min-height: 100px;
  display: grid;
  grid-template-columns: minmax(0, 1fr);
  gap: 12px;
  align-content: start;
}
</style>
