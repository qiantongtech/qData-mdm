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
  <el-descriptions v-if="approvalPage && kind === 'create'" border :column="columns" class="approval-fields">
    <el-descriptions-item v-for="field in businessItems" :key="field.fieldCode"
                          :label="field.label" :span="field.longText ? columns : 1"
    >
      {{ displaySnapshotValue(field.value) }}
    </el-descriptions-item>
    <el-descriptions-item label="申请说明" :span="columns">{{ detail.applyReason || '—' }}</el-descriptions-item>
  </el-descriptions>
  <qt-table
      v-else-if="showApprovalTable"
      :columns="approvalColumns"
      :config="approvalTableConfig"
      :func="loadApprovalRows"
  >
    <template #beforeValue="{ row }">
      <dict-tag v-if="row.status && row.beforeValue != null" :value="row.beforeValue" :options="statusOptions"/>
      <span v-else>{{ displayRequestFieldValue(detail, row.fieldCode, row.beforeValue) }}</span>
    </template>
    <template #afterValue="{ row }">
      <dict-tag v-if="row.status && row.afterValue != null" :value="row.afterValue" :options="statusOptions"/>
      <el-text v-else type="primary">
        {{ displayRequestFieldValue(detail, row.fieldCode, row.afterValue) }}
      </el-text>
    </template>
  </qt-table>
  <div v-else-if="kind === 'create' || detail.changeType === 'BATCH_IMPORT'" class="mb15">
    <qt-wrap :config="descriptionConfig">
      <template #actions-data>
        <div class="h2-titles">基础信息</div>
      </template>
      <el-form v-if="businessItems.length" :model="item.businessValues || {}" label-width="120px" class="column-form"
               @submit.prevent
>
        <qt-form-item v-for="field in businessItems" :key="field.fieldCode" :label="field.label"
                      :prop="field.fieldCode" :class="{ 'row-full': field.longText }"
        >
          <div class="form-readonly" :class="{ textarea: field.longText }">{{ displaySnapshotValue(field.value) }}</div>
        </qt-form-item>
      </el-form>
      <el-empty v-else description="暂无业务字段"/>
    </qt-wrap>
  </div>
  <RequestDetailTable v-else :title="kind === 'status' ? '状态变更明细' : '字段变更明细'"
                      :rows="changeRows" :columns="changeColumns" :show-title="false" :show-toolbar="false" plain stripe
  >
    <template #beforeValue="{ row }">
      <dict-tag v-if="row.status && row.beforeValue != null" :value="row.beforeValue" :options="statusOptions"/>
      <span v-else>{{ displayRequestFieldValue(detail, row.fieldCode, row.beforeValue) }}</span>
    </template>
    <template #afterValue="{ row }">
      <dict-tag v-if="row.status && row.afterValue != null" :value="row.afterValue" :options="statusOptions"/>
      <span v-else>{{ displayRequestFieldValue(detail, row.fieldCode, row.afterValue) }}</span>
    </template>
  </RequestDetailTable>

  <template v-for="group in submodelGroups" :key="group.id">
    <RequestDetailTable :title="submodelTitle(group)" :rows="group.rows" :columns="group.columns"
                        row-key="snapshotKey" :pagination="approvalPage" :plain="!approvalPage" :stripe="submodelStripe"
                        :class="{ 'approval-submodel': approvalPage }"
    >
      <template #businessValue="{ row, column_data }">
        {{ displaySnapshotValue(row.businessValues[column_data.fieldCode.toUpperCase()]) }}
      </template>
    </RequestDetailTable>
  </template>
</template>

<script setup>
import {computed, reactive} from 'vue'
import {useWindowSize} from '@vueuse/core'
import RequestDetailTable from './RequestDetailTable.vue'
import {
  approvalTableAppearance,
  displayRequestFieldValue,
  displaySnapshotValue,
  requestBusinessFields,
  requestChangeRows,
  requestContentKind,
  requestSubmodelGroups,
  snapshotBusinessItems,
  sortApprovalRowsByNumber
} from '../../utils/requestDetail.js'

const props = defineProps({
  detail: {type: Object, required: true},
  item: {type: Object, required: true},
  statusOptions: {type: Array, default: () => []},
  singleRecordApproval: Boolean,
  approvalPage: Boolean,
  sortableNumber: Boolean,
  submodelStripe: Boolean
})
const descriptionConfig = {fullContent: false, actions: {table: {show: false}}}
const kind = computed(() => requestContentKind(props.detail))
const {width} = useWindowSize()
const columns = computed(() => width.value < 800 ? 1 : width.value < 1200 ? 2 : 3)

function submodelTitle(group) {
  if (!props.approvalPage) return group.name
  const title = kind.value === 'create' ? '新增子模型数据信息' : '子模型变更信息'
  return group.name ? `${title}（${group.name}）` : title
}

// 单条新增按字段展示提交值，单条修改按字段展示差异；批量申请由外层表格按记录展示。
const showApprovalTable = computed(() => props.singleRecordApproval &&
    (kind.value === 'create' || props.detail.changeType === 'UPDATE'))
const businessItems = computed(() => snapshotBusinessItems(requestBusinessFields(props.detail),
    props.item.businessValues || {}, props.detail.fieldValueLabels))
const approvalPageSize = 20
const createFieldRows = computed(() => businessItems.value.map((field, index) => ({...field, number: index + 1})))
const createFieldColumns = [
  {prop: 'number', label: '编号', width: 65, align: 'left'},
  {prop: 'label', label: '字段名称', minWidth: 150, align: 'left', showOverflowTooltip: true},
  {prop: 'value', label: '新增数据值', minWidth: 200, align: 'left', showOverflowTooltip: true}
]
const changeRows = computed(() => requestChangeRows(props.detail, props.item))
const fieldColumns = reactive([
  {prop: 'number', label: '编号', width: 80, sortable: 'custom'},
  {prop: 'fieldName', label: '字段名称', width: 180, align: 'left', showOverflowTooltip: {effect: 'light'}},
  {
    prop: 'beforeValue',
    label: '修改前值',
    minWidth: 240,
    align: 'left',
    slot: 'beforeValue',
    showOverflowTooltip: {effect: 'light'}
  },
  {
    prop: 'afterValue',
    label: '修改后值',
    minWidth: 240,
    align: 'left',
    slot: 'afterValue',
    showOverflowTooltip: {effect: 'light'}
  }
])
const statusColumns = reactive(fieldColumns.map(column => ({
  ...column, label: {beforeValue: '变更前状态', afterValue: '变更后状态'}[column.prop] || column.label
})))
const updateColumnOptions = {
  number: {width: 65, align: 'left', sortable: false},
  fieldName: {width: 145},
  beforeValue: {minWidth: 155},
  afterValue: {minWidth: 155}
}
const updateApprovalColumns = fieldColumns.map(column => ({...column, ...updateColumnOptions[column.prop]}))
const changeColumns = computed(() => kind.value === 'status' ? statusColumns : fieldColumns)
// 仅为需要排序的入口复制并调整编号列，避免修改其他弹窗共用的列配置。
const approvalColumns = computed(() => {
  const columns = kind.value === 'create' ? createFieldColumns : updateApprovalColumns
  if (!props.sortableNumber) return columns
  const [numberColumn, ...remainingColumns] = columns
  return [{...numberColumn, width: 80, sortable: 'custom'}, ...remainingColumns]
})
const approvalRows = computed(() => kind.value === 'create' ? createFieldRows.value : changeRows.value)
const approvalTableConfig = computed(() => {
  const isCreate = kind.value === 'create'
  return {
    autoPagination: true,
    notPagination: approvalRows.value.length <= approvalPageSize,
    table: {...approvalTableAppearance, rowKey: isCreate ? 'fieldCode' : 'number'},
    pagination: {
      params: {pageNum: 1, pageSize: approvalPageSize},
      pageSizes: [10, 20, 30, 50],
      pagerCount: 5,
      notAutoScroll: true
    }
  }
})

async function loadApprovalRows(params) {
  return {data: sortApprovalRowsByNumber(approvalRows.value, params)}
}

// 生命周期操作不涉及子模型字段，不能将历史快照中的子模型内容当成这次变更。
const submodelGroups = computed(() => {
  if (kind.value === 'status') return []
  return requestSubmodelGroups(props.item).map(group => {
    return {
      ...group,
      columns: [
        {prop: 'number', label: '编号', width: 80, sortable: 'custom'},
        ...group.fields.map(field => ({
          prop: `businessValues.${field.code.toUpperCase()}`, fieldCode: field.code,
          label: field.name || field.code, minWidth: 150, align: 'left', slot: 'businessValue',
          showOverflowTooltip: {effect: 'light'}
        })),
        ...(kind.value === 'create' || props.detail.changeType === 'BATCH_IMPORT'
            ? [] : [{prop: 'operationName', label: '操作类型', width: 110}])
      ]
    }
  })
})
</script>

<style scoped>
.approval-submodel {
  margin-top: 24px;
}
</style>
