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
import {computed, onMounted, reactive, ref} from 'vue'
import {useWindowSize} from '@vueuse/core'
import {useDictWithLoading} from '@/utils/dict'
import {getMasterApprovalDetail} from '@/api/master/change/request'
import DescriptionsInfo from '@/components/DescriptionsInfo/index.vue'
import {selectDictLabel} from '@/utils/anivia.js'
import ApprovalApplicationInfo from '@/views/flyflow/components/task/business/ApprovalApplicationInfo.vue'
import RequestSnapshotContent from '../detail/components/RequestSnapshotContent.vue'
import {
  batchRuleRows,
  displayRequestFieldValue,
  importModeLabels,
  requestBusinessFields,
  requestChangeRows,
  requestItemRows,
  sortApprovalRowsByNumber
} from '../utils/requestDetail.js'

const props = defineProps({
  bizId: {type: [String, Number], required: true},
  processInstanceId: {type: String, default: undefined},
  requestDetail: {type: Object, default: null},
  recordOnly: Boolean,
  taskId: {type: String, default: undefined},
  standalone: Boolean,
  mode: {type: String, default: 'todo'}
})

const emit = defineEmits(['reload'])
const {dicts: {master_change_type, master_data_status}, loading: dictLoading} =
    useDictWithLoading('master_change_type', 'master_data_status')
const loading = ref(false)
const failed = ref(false)
const detail = ref(null)
const isCreate = computed(() => detail.value?.changeType === 'CREATE')
const isUpdate = computed(() => detail.value?.changeType === 'UPDATE')
const maintenanceAction = computed(() => isUpdate.value ? '修改' : '新增')
const isImport = computed(() => detail.value?.changeType === 'BATCH_IMPORT')
const isStatus = computed(() => detail.value?.changeType === 'STATUS_CHANGE')
const isBatchUpdate = computed(() => detail.value?.changeType === 'BATCH_UPDATE')
const usesBatchTable = computed(() => isBatchUpdate.value || isImport.value || isStatus.value)
const showApprovalForm = computed(() => usesBatchTable.value ||
    ((props.standalone || props.mode === 'todo') && (isCreate.value || isUpdate.value)))
// 导入更新时原值仅用于差异对比，不补齐文件中未提交的字段。
const rows = computed(() => requestItemRows(detail.value || {}, {proposedOnly: isImport.value}))
const requestItem = computed(() => rows.value[0])
const batchFields = computed(() => requestBusinessFields(detail.value || {}))
// 批量修改标签只汇总所有明细赋值一致且允许展示的业务字段。
const batchUpdateTags = computed(() => {
  const codes = new Set(batchFields.value.map(field => field.code.toUpperCase()))
  return batchRuleRows(detail.value)
      .filter(rule => codes.has(rule.fieldCode.toUpperCase()))
      .map(rule => `${rule.fieldName}：${displayRequestFieldValue(detail.value, rule.fieldCode, rule.value)}`)
})
const modelLabel = computed(() => detail.value?.modelName || detail.value?.modelId || '—')
const applicantName = computed(() => detail.value?.applicantName || '—')
const importInfo = computed(() => detail.value?.importInfo || {})
const importCount = computed(() => importInfo.value.totalCount ?? detail.value?.itemCount ?? rows.value.length)
const {width} = useWindowSize()
const applicationColumns = computed(() => {
  if (isImport.value) return width.value < 800 ? 1 : width.value < 1200 ? 2 : 3
  return width.value < 800 ? 1 : 2
})
const approvalImportModes = {...importModeLabels, CREATE_ONLY: '新增', UPDATE_ONLY: '更新'}
const applicationFields = computed(() => {
  const fields = []
  if (isUpdate.value) {
    fields.push({label: '主数据ID', value: requestItem.value?.recordId ?? '—'})
  }
  if (isStatus.value) {
    // 同一申请使用同一个操作。解冻和恢复的目标状态均为有效，优先显示申请时的操作。
    const {changeType, targetStatus} = requestItem.value || {}
    const hasAction = changeType && changeType !== 'STATUS_CHANGE'
    const options = (hasAction ? master_change_type.value : master_data_status.value) || []
    const code = hasAction ? changeType : targetStatus
    fields.push(
        {label: '目标状态操作', options, code, value: selectDictLabel(options, code) || '—'},
        {label: '数据量', value: `${detail.value.itemCount ?? rows.value.length} 条`}
    )
  }
  if (isBatchUpdate.value) {
    const tags = batchUpdateTags.value
    fields.push(
        {label: '数据量', value: `${detail.value.itemCount ?? rows.value.length} 条`},
        {label: '修改字段', tags, value: tags.join('、') || '—'}
    )
  }
  if (isImport.value) {
    const {fileName, importMode} = importInfo.value
    fields.push(
        {label: '文件名称', value: fileName || '—', span: applicationColumns.value === 2 ? 2 : 1},
        {label: '导入方式', value: approvalImportModes[importMode] || importMode || '—'},
        {label: '导入数量', value: `${importCount.value} 条`}
    )
  }
  return fields
})
const approvalHeadings = computed(() => {
  if (isBatchUpdate.value) return {title: '主数据批量修改审批', info: '变更明细', content: '待审批修改数据'}
  if (isImport.value) return {title: '主数据批量导入审批', info: '批量导入信息', content: '导入明细'}
  if (isStatus.value) return {title: '主数据状态变更审批', info: '状态变更信息', content: '待审批变更数据'}
  return {title: `主数据${maintenanceAction.value}审批`, content: isUpdate.value ? '变更明细' : '新增内容'}
})
// 从单条主数据查看批量申请时，当前明细只代表这条记录，不代表整个批次。
const contentTitle = computed(() => {
  if (props.recordOnly && usesBatchTable.value) return '当前主数据明细'
  return props.standalone && isCreate.value ? '新增基础数据信息' : approvalHeadings.value.content
})
const dialogLabels = computed(() => {
  if (!showApprovalForm.value) return undefined
  return {
    title: approvalHeadings.value.title,
    commentTitle: '审批处理'
  }
})

defineExpose({dialogLabels, loading, dictLoading, failed, detail})

const summaryItems = computed(() => {
  const items = [
    {label: '申请编号', key: 'requestNo'},
    {label: '模型', key: 'modelName', formatter: (name, data) => name || data.modelId},
    {label: '申请人', key: 'applicantName'}
  ]
  if (requestItem.value?.recordId) {
    items.push({label: '主数据 ID', value: requestItem.value.recordId})
  }
  items.push({label: '申请原因', key: 'applyReason', span: 2})
  return items
})
const numberColumn = {
  prop: 'number', label: '编号', width: 80, align: 'center', fixed: 'left', sortable: 'custom'
}
const importOperationOptions = [
  {value: 'CREATE', label: '新增', elTagType: 'success'},
  {value: 'UPDATE', label: '更新', elTagType: 'primary'}
]
const batchTableRef = ref()
const batchTableStore = reactive({
  config: {
    fullContent: false,
    actions: {table: {search: false}},
    autoPagination: true,
    table: {rowKey: 'number', stripe: true, highlightCurrentRow: true},
    pagination: {
      params: {pageNum: 1, pageSize: 20},
      layout: computed(() => width.value < 800 ? 'total, prev, pager, next' : 'total, sizes, prev, pager, next, jumper'),
      pagerCount: 5,
      notAutoScroll: true
    }
  },
  columns: [],
  func: loadNumberedRows
})
// 按快照顺序编号，排序后仍能对照同一条明细。
const numberedRows = computed(() => rows.value.map((row, index) => {
  const record = {...row, number: index + 1}
  if (isBatchUpdate.value || (isImport.value && row.changeType === 'UPDATE')) {
    record.changes = Object.fromEntries(requestChangeRows(detail.value, row)
        .map(change => [change.fieldCode.toUpperCase(), change]))
  }
  return record
}))

function updateBatchColumns() {
  // 刷新申请快照时保留审批人已隐藏的列。
  const hidden = new Set(batchTableStore.columns.filter(column => column.hide).map(column => column.prop))
  batchTableStore.columns = [
    numberColumn,
    ...(isImport.value ? [
      {prop: 'changeType', label: '处理方式', width: 110, align: 'left', fixed: 'left', slot: 'operation'}
    ] : []),
    ...batchFields.value.map(field => ({
      prop: `businessValues.${field.code}`,
      fieldCode: field.code,
      changeKey: field.code.toUpperCase(),
      label: field.name || field.code,
      minWidth: 150,
      align: 'left',
      slot: 'businessValue',
      showOverflowTooltip: {effect: 'light'}
    })),
    ...(isStatus.value ? [
      {prop: 'beforeStatus', label: '原状态', width: 110, align: 'left', slot: 'status'},
      {prop: 'targetStatus', label: '目标状态', width: 110, align: 'left', slot: 'status'}
    ] : [])
  ].map(column => ({...column, hide: hidden.has(column.prop)}))
}

async function loadNumberedRows(params) {
  return {data: sortApprovalRowsByNumber(numberedRows.value, params)}
}

// 业务入口复用已按查看范围裁剪的申请；工作台按流程实例和任务加载本次送审内容。
async function loadDetail() {
  loading.value = true
  failed.value = false
  try {
    detail.value = props.requestDetail || (await getMasterApprovalDetail(props.bizId, {
      processInstanceId: props.processInstanceId,
      taskId: props.taskId,
      readOnly: props.mode === 'view'
    })).data
    if (usesBatchTable.value) {
      updateBatchColumns()
      batchTableRef.value?.getList()
    }
  } catch {
    failed.value = true
  } finally {
    loading.value = false
  }
}

onMounted(loadDetail)
</script>

<template>
  <section v-loading="loading">
    <el-empty v-if="failed" description="主数据审批详情加载失败">
      <el-button @click="loadDetail">重试</el-button>
    </el-empty>
    <template v-else-if="showApprovalForm">
      <template v-if="standalone">
        <div v-if="!isCreate" class="mb15">
          <div class="h2-titles mb15">{{ approvalHeadings.info || '申请信息' }}</div>
          <el-descriptions border :column="applicationColumns"
                           :class="{ 'app-container m0': isBatchUpdate || isStatus }"
          >
            <el-descriptions-item v-for="field in applicationFields" :key="field.label" :label="field.label"
                                  :span="field.span || 1"
            >
              <dict-tag v-if="field.options && field.code != null" :options="field.options" :value="field.code"/>
              <el-row v-else-if="field.tags?.length">
                <div v-for="tag in field.tags" :key="tag" class="text-ellipsis mr10" :title="tag">
                  <el-tag type="info">{{ tag }}</el-tag>
                </div>
              </el-row>
              <template v-else>{{ field.value }}</template>
            </el-descriptions-item>
            <el-descriptions-item label="申请说明" :span="applicationColumns">{{
                detail.applyReason || '—'
              }}
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </template>
      <ApprovalApplicationInfo
          v-else-if="mode === 'todo'"
          :model-name="modelLabel"
          :model-code="detail.modelName ? detail.modelCode : undefined"
          :applicant-name="applicantName"
          :applicant-phone="detail.applicantPhone?.trim() || '—'"
          :additional-fields="applicationFields"
          :description="detail.applyReason || ''"
      />
      <template v-else>
        <div class="h2-titles mb15">申请信息</div>
        <el-form :model="detail" label-width="100px" @submit.prevent>
          <el-row :gutter="20">
            <el-col :span="24" :md="12">
              <qt-form-item label="主数据模型" prop="modelName">
                <div class="form-readonly">{{ modelLabel }}</div>
              </qt-form-item>
            </el-col>
            <el-col :span="24" :md="12">
              <qt-form-item label="申请人" prop="applicantName">
                <div class="form-readonly">{{ applicantName }}</div>
              </qt-form-item>
            </el-col>
            <el-col v-for="field in applicationFields" :key="field.label" :span="24" :md="12">
              <qt-form-item :label="field.label">
                <div class="form-readonly">{{ field.value }}</div>
              </qt-form-item>
            </el-col>
            <el-col :span="24">
              <qt-form-item label="申请说明" prop="applyReason">
                <div class="form-readonly textarea">{{ detail.applyReason || '—' }}</div>
              </qt-form-item>
            </el-col>
          </el-row>
        </el-form>
      </template>

      <div v-if="!usesBatchTable" class="h2-titles mb15">{{ contentTitle }}</div>
      <qt-wrap v-if="usesBatchTable" class="app-container m0" :columns="batchTableStore.columns"
               :config="batchTableStore.config"
               :table-ref="{ getList: requestDetail ? () => emit('reload') : loadDetail }"
      >
        <template #actions-data>
          <div class="h2-titles">{{ contentTitle }}</div>
        </template>
        <qt-table ref="batchTableRef" v-bind="batchTableStore">
          <template #operation="{ row }">
            <dict-tag :options="importOperationOptions" :value="row.changeType"/>
          </template>
          <template #status="{ row, column_data }">
            <dict-tag :options="master_data_status" :value="row[column_data.prop]"/>
          </template>
          <template #businessValue="{ row, column_data }">
            <template v-if="row.changes?.[column_data.changeKey]">
              <el-text tag="del" type="info">{{
                  displayRequestFieldValue(detail, column_data.fieldCode, row.changes[column_data.changeKey].beforeValue)
                }}
              </el-text>
              →
              <el-text type="danger">
                {{ displayRequestFieldValue(detail, column_data.fieldCode, row.businessValues[column_data.fieldCode]) }}
              </el-text>
            </template>
            <template v-else>
              {{ displayRequestFieldValue(detail, column_data.fieldCode, row.businessValues[column_data.fieldCode]) }}
            </template>
          </template>
        </qt-table>
      </qt-wrap>
      <RequestSnapshotContent
          v-else-if="requestItem"
          :detail="detail"
          :item="requestItem"
          :approval-page="standalone"
          single-record-approval
          sortable-number
          submodel-stripe
      />
      <el-empty v-else :description="isUpdate ? '暂无变更明细' : '暂无新增内容'"/>
    </template>
    <template v-else-if="detail">
      <DescriptionsInfo :data="detail" :items="summaryItems" :border="false" placeholder="—" class="mb15"/>

      <template v-if="isCreate || requestItem">
        <div v-if="isCreate" class="h2-titles mb15">新增内容</div>
        <RequestSnapshotContent
            v-if="requestItem"
            :detail="detail"
            :item="requestItem"
            :single-record-approval="isCreate"
            sortable-number
            submodel-stripe
        />
        <el-empty v-else description="暂无新增内容"/>
      </template>
    </template>
  </section>
</template>
