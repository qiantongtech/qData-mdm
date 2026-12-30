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
  <el-dialog :model-value="modelValue" :title="title"
             :width="isBatchStatus ? 'min(800px, calc(100% - 24px))' : 'min(1080px, calc(100% - 24px))'"
             :top="isApprovalMode ? '15vh' : '5vh'"
             class="scrollbar"
             destroy-on-close draggable :close-on-click-modal="false" @close="close"
  >
    <div v-if="!isBatchStatus" class="batch-steps mb15">
      <Steps :steps="stepsList" :active-step="step" :is-dialog="true" :clickable="false"/>
    </div>

    <el-form v-if="step === 0" ref="batchFormRef" :model="form" :rules="batchRules" scroll-to-error
             :label-width="isBatchStatus ? '120px' : isApprovalMode ? '128px' : '110px'"
             class="column-form" :disabled="batchFormDisabled" :validate-on-rule-change="mode !== 'BATCH_UPDATE'"
             @submit.prevent
    >

      <template v-if="mode === 'BATCH_UPDATE'">
        <div class="h2-titles row-full">统一修改字段</div>
        <el-alert v-if="definitionError" :title="definitionError" type="error" show-icon
                  :closable="false" class="row-full"
        />
        <div v-if="definitionError" class="row-full">
          <el-button link type="primary" icon="Refresh" @click="loadMaintenanceDefinition">重新加载</el-button>
        </div>
        <qt-form-item label="修改字段" required class="row-full">
          <el-select v-model="checkedFields" multiple filterable clearable collapse-tags
                     collapse-tags-tooltip :max-collapse-tags="7"
                     :loading="definitionLoading" :disabled="updateUnavailable"
                     :placeholder="definitionLoading ? '字段配置加载中' : '请选择需要统一修改的字段'"
          >
            <el-option v-for="column in editableColumns" :key="column.prop"
                       :label="column.label" :value="column.prop"
            />
          </el-select>
          <el-text v-if="maintenanceDefinition && !editableColumns.length" type="info" size="small">
            当前模型没有可批量修改的字段
          </el-text>
        </qt-form-item>
        <qt-form-item v-for="column in checkedColumns" :key="column.prop" :label="column.label"
                      :prop="`values.${column.prop}`" :error="fieldLoadErrors[column.prop]" class="row-full"
        >
          <MasterFieldInput v-model="form.values[column.prop]" :column="column"
                            :placeholder="fieldPlaceholder(column.label)"
                            @load-error="fieldLoadErrors[column.prop] = $event"
          />
        </qt-form-item>
      </template>

      <qt-form-item v-else-if="isBatchStatus" label="目标状态操作" prop="action">
        <el-select v-model="form.action" placeholder="请选择状态操作">
          <el-option v-for="item in statusActions" :key="item.value" :label="item.label"
                     :value="item.value" :disabled="item.disabled"
          />
        </el-select>
      </qt-form-item>

      <template v-else>
        <div class="h2-titles row-full">导入文件</div>
        <GuideTipPanel v-if="definitionError" type="hint" allow-wrap class="row-full" role="alert">
          <template #title-append>
            <span class="tip-import-error">{{ definitionError }}</span>
          </template>
        </GuideTipPanel>
        <div v-if="definitionError" class="row-full">
          <el-button link type="primary" @click="loadMaintenanceDefinition">重新加载配置</el-button>
        </div>
        <GuideTipPanel v-if="parseError" type="hint" allow-wrap class="row-full" role="alert">
          <template #title-append>
            <span class="tip-import-error">文件解析失败：{{ parseError }}</span>
          </template>
        </GuideTipPanel>
        <div class="import-file-section row-full">
          <el-upload ref="uploadRef" class="import-file-upload" drag :limit="1" :auto-upload="false"
                     accept=".csv,.xlsx" :disabled="parsing || definitionUnavailable" :on-change="parseFile"
                     :on-remove="removeImportFile" :on-exceed="handleImportExceed"
          >
            <el-icon class="import-file-icon">
              <UploadFilled/>
            </el-icon>
            <div class="el-upload__text">
              {{ parsing ? '文件解析中，请稍候' : '将文件拖到此处，或' }}
              <em v-if="!parsing">点击选择</em>
            </div>
            <template #tip>
              <div class="import-file-tip">
                <span>仅允许导入 CSV、XLSX 格式文件。</span>
                <el-link type="primary" :underline="false"
                         :disabled="templateLoading || parsing || definitionUnavailable"
                         @click.stop="downloadTemplate"
                >
                  {{ templateLoading ? '模板生成中' : '下载模板' }}
                </el-link>
              </div>
            </template>
          </el-upload>
        </div>
        <div class="h2-titles row-full">导入设置</div>
        <qt-form-item label="导入方式" prop="importMode" required class="row-full">
          <el-radio-group v-model="form.importMode" :disabled="definitionUnavailable">
            <el-radio v-for="(label, mode) in importModeLabels" :key="mode" :value="mode">{{ label }}</el-radio>
          </el-radio-group>
        </qt-form-item>
        <el-text v-if="recordIdImport" type="info" class="row-full">
          已识别正式数据导出文件，按主数据ID匹配现有记录；新增行请留空主数据ID。
        </el-text>
        <el-text v-else-if="directCreateImport" type="info" class="row-full">
          当前模型没有可用于匹配的唯一业务字段，文件中的每行数据均按新增处理。
        </el-text>
        <qt-form-item v-else label="匹配业务键" prop="matchField" required class="row-full">
          <el-text v-if="definitionLoading" type="info">字段配置加载中</el-text>
          <el-select v-if="uniqueColumns.length" v-model="form.matchField" filterable clearable
                     placeholder="请选择匹配业务键"
          >
            <el-option v-for="column in uniqueColumns" :key="column.prop" :value="column.prop"
                       :label="`${column.label}（${column.prop}）`"
            />
          </el-select>
          <el-text v-else-if="!definitionUnavailable" type="warning" role="alert">
            当前模型没有手工唯一业务字段，无法匹配现有数据，请使用仅新增方式。
          </el-text>
        </qt-form-item>
      </template>

      <div v-if="!isBatchStatus" class="h2-titles row-full">申请信息</div>
      <qt-form-item label="申请原因" prop="applyReason" required class="row-full">
        <div class="el-textarea">
          <el-input v-model="form.applyReason"
                    type="textarea"
                    :rows="3"
                    :maxlength="MASTER_CHANGE_REASON_MAX_LENGTH"
                    placeholder="请输入本次批量操作的原因"
          />
          <span v-if="!batchFormDisabled"
                class="el-input__count"
          >{{ form.applyReason.length }} / {{ MASTER_CHANGE_REASON_MAX_LENGTH }}个字符</span>
        </div>
      </qt-form-item>
    </el-form>

    <div v-if="isBatchStatus ? validation && !validation.valid : step === 1 && (!isApprovalMode || !validation?.valid)"
         :class="{ 'mt15': isBatchStatus }"
    >
      <GuideTipPanel v-if="mode === 'BATCH_IMPORT' && !validation?.valid" type="hint" allow-wrap class="mb15"
                     role="alert"
>
        <template #title-append>
          <span class="tip-import-error">
            {{
              validationBatchErrors.length ? `校验未通过：${validationBatchErrors.join('；')}` : '校验未通过，请检查导入数据。'
            }}
          </span>
        </template>
      </GuideTipPanel>
      <el-alert v-else-if="validationBatchErrors.length || isBatchStatus" type="error" :closable="false" class="mb15">
        <template #title>{{
            validationBatchErrors.join('；') || '校验未通过，请核对所选数据的状态和操作权限。'
          }}
        </template>
      </el-alert>
      <qt-table v-if="validation?.rows?.length" ref="validationTableRef" v-bind="validationTableStore">
        <template #rowNumber="{ row }">{{ row.displayRowNo }}</template>
        <template #businessKey="{ row }">{{ validationBusinessKey(row) }}</template>
        <template #status="{ row }">
          <el-tag :type="hasValidationErrors(row) ? 'danger' : row.operation === 'SKIP' ? 'info' : 'success'">
            {{ hasValidationErrors(row) ? '失败' : row.operation === 'SKIP' ? '不处理' : '通过' }}
          </el-tag>
        </template>
        <template #operation="{ row }">
          <el-tooltip :disabled="!hasValidationErrors(row) && !row.message"
                      :content="validationFailureReason(row)" placement="top"
          >
            <dict-tag :value="row.operation" :options="importOperationOptions"/>
          </el-tooltip>
        </template>
        <template #reason="{ row }">{{ validationFailureReason(row) }}</template>
        <template #importValue="{ row, column_data }">
          <el-tooltip :disabled="!row.errors?.[column_data.prop]" :content="row.errors?.[column_data.prop] || ''"
                      placement="top"
>
            <el-text :type="row.errors?.[column_data.prop] ? 'danger' : undefined">
              {{ displayImportValue(row, column_data.prop) }}
            </el-text>
          </el-tooltip>
        </template>
      </qt-table>
    </div>

    <div v-else-if="!isBatchStatus && isApprovalMode && step === confirmStep">
      <DescriptionsInfo :column="2" :border="true" :items="confirmItems"
                        placeholder="-" class="mt15 mb15"
      >
        <template #updateSummary>
          <el-space wrap>
            <el-tag v-for="column in checkedColumns" :key="column.prop" type="info">
              {{ column.label }}：{{ displayValue(form.values[column.prop], column) }}
            </el-tag>
          </el-space>
        </template>
      </DescriptionsInfo>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button v-if="step === 0" :disabled="batchFormDisabled" @click="close">取消</el-button>
        <el-button v-if="!isBatchStatus && step > 0 && step <= confirmStep"
                   :disabled="validating || submitting" @click="step--"
        >上一步
        </el-button>
        <el-button v-if="step === 0" type="primary" :loading="validating || submitting || parsing || definitionLoading"
                   :disabled="(mode === 'BATCH_IMPORT' && importUnavailable) || (mode === 'BATCH_UPDATE' && updateUnavailable)"
                   @click="validateAndNext"
        >{{ isBatchStatus ? '提交审批' : '校验' }}
        </el-button>
        <el-button v-if="!isBatchStatus && step === confirmStep" type="primary" :loading="submitting"
                   :disabled="!validation?.valid || validating"
                   @click="confirmSubmit"
        >提交审批
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import {computed, getCurrentInstance, nextTick, reactive, ref, watch} from 'vue'
import {UploadFilled} from '@element-plus/icons-vue'
import {saveAs} from 'file-saver'
import {canLifecycleAction} from '@/views/master/data/utils/maintenanceLifecycle'
import MasterFieldInput from '@/views/master/data/components/MasterFieldInput.vue'
import {
  fieldControl,
  fieldRules,
  isAutomaticColumn,
  referenceDisplayValue
} from '@/views/master/data/utils/maintenanceField'
import Steps from '@/components/Steps/index.vue'
import {importModeLabels} from '../utils/requestDetail.js'
import DescriptionsInfo from '@/components/DescriptionsInfo/index.vue'
import GuideTipPanel from '@/components/GuideTip/GuideTipPanel.vue'
import {parseTime} from '@/utils/anivia.js'
import {trimText, validateAlphaNumUnderscore, validatePattern, validateTrimmedRequired} from '@/utils/validate.js'
import {
  downloadMasterChangeImportTemplate,
  getMaintenanceFormConfig,
  MASTER_CHANGE_REASON_MAX_LENGTH,
  parseMasterChangeImport,
  submitMasterChangeBatch,
  validateMasterChangeBatch
} from '@/api/master/change/request'

const props = defineProps({
  modelValue: Boolean,
  instanceId: {type: [String, Number], required: true},
  modelId: {type: [String, Number], default: ''},
  modelVersionId: {type: [String, Number], default: ''},
  mode: {type: String, default: 'BATCH_UPDATE'},
  selectedRows: {type: Array, default: () => []},
  recordIds: {type: Array, default: () => []},
  columns: {type: Array, default: () => []},
  modelName: {type: String, default: ''},
  modelType: {type: String, default: 'NORMAL'},
})
const emit = defineEmits(['update:modelValue', 'saved', 'submitted'])
const {proxy} = getCurrentInstance()
const {master_change_type} = proxy.useDict('master_change_type')
const importOperationOptions = computed(() => [
  {value: 'CREATE', label: '新增', elTagType: 'success'},
  {value: 'UPDATE', label: '更新', elTagType: 'primary'},
  {value: 'SKIP', label: '不处理', elTagType: 'info'}
].map(option => ({
  ...option,
  ...(master_change_type.value || []).find(item => item.value === option.value)
})))
const step = ref(0)
const checkedFields = ref([])
const fieldLoadErrors = ref({})
const maintenanceDefinition = ref(null)
const definitionLoading = ref(false)
const definitionError = ref('')
let definitionSerial = 0
const validation = ref(null)
const validating = ref(false)
const submitting = ref(false)
const parsing = ref(false)
const parseError = ref('')
const templateLoading = ref(false)
const fileName = ref('')
const importHeaders = ref([])
const uploadRef = ref(null)
const batchFormRef = ref(null)
const isBatchStatus = computed(() => props.mode === 'BATCH_STATUS')
const batchFormDisabled = computed(() => isBatchStatus.value && (validating.value || submitting.value))
const isApprovalMode = computed(() => ['BATCH_UPDATE', 'BATCH_STATUS'].includes(props.mode))
const confirmStep = 1
const stepsList = computed(() => {
  const firstStep = {
    title: props.mode === 'BATCH_IMPORT' ? '导入数据' : '选择字段'
  }
  return isApprovalMode.value
      ? [firstStep, {title: '提交审批'}]
      : [firstStep, {title: '校验确认'}]
})
const form = reactive({
  recordIds: [],
  businessKeys: {},
  values: {},
  action: '',
  rows: [],
  importMode: 'CREATE_ONLY',
  matchField: '',
  applyReason: ''
})

const validationTableRef = ref(null)
const validationTableStore = computed(() => ({
  config: {
    initResquest: false, autoPagination: true,
    pagination: {
      pageSizes: [10, 20, 50, 100], size: 'small', pagerCount: 5,
      layout: 'total, sizes, prev, pager, next', notAutoScroll: true
    },
    table: {stripe: true, ...(props.mode === 'BATCH_IMPORT' ? {maxHeight: 340} : {height: 340}), rowKey: 'rowNo'}
  },
  columns: [
    {
      label: props.mode === 'BATCH_IMPORT' ? '序号' : '行号',
      prop: 'displayRowNo',
      width: 80,
      align: 'left',
      slot: 'rowNumber',
      fixed: 'left',
      sortable: 'custom'
    },
    ...(!directCreateImport.value
        ? [{
          label: recordIdImport.value ? '主数据ID' : '业务主键',
          prop: 'businessKey',
          minWidth: 180,
          align: 'left',
          slot: 'businessKey',
          showOverflowTooltip: true
        }] : []),
    ...(props.mode !== 'BATCH_IMPORT'
        ? [{label: '校验状态', prop: 'status', width: 110, slot: 'status', align: 'left'}] : []),
    {label: '处理方式', prop: 'operation', width: 110, slot: 'operation', align: 'left'},
    ...(props.mode !== 'BATCH_IMPORT'
        ? [{
          label: '校验说明',
          prop: 'reason',
          minWidth: 260,
          align: 'left',
          slot: 'reason',
          showOverflowTooltip: true
        }] : []),
    ...(props.mode === 'BATCH_IMPORT' ? importHeaders.value.map(header => ({
      label: columnLabel(header), prop: header, minWidth: 180,
      align: 'left', slot: 'importValue', showOverflowTooltip: true
    })) : [])
  ],
  func: async (params = {}) => {
    const rows = (validation.value?.rows || []).map((row, index) => ({
      ...row,
      displayRowNo: props.mode === 'BATCH_IMPORT' ? index + 1 : row.rowNo
    }))
    if (params.orderByColumn === 'displayRowNo' && params.isAsc) {
      const direction = params.isAsc === 'descending' ? -1 : 1
      rows.sort((left, right) => direction * (left.displayRowNo - right.displayRowNo))
    }
    return {data: rows}
  }
}))

watch([step, () => form.rows, validation], async () => {
  await nextTick()
  validationTableRef.value?.resetQuery()
})

// 导入规则以维护配置为准；列表字段不包含自动编码等维护属性。
const businessColumns = computed(() => (props.mode === 'BATCH_IMPORT'
    ? maintenanceDefinition.value?.columns || [] : props.columns).filter(column =>
    column.businessField === true && column.prop && column.prop !== 'ID'))
// 批量修改只允许选择发布配置中可编辑的业务字段，自动生成和只读字段不能统一赋值。
const editableColumns = computed(() => (maintenanceDefinition.value?.columns || []).filter(column =>
    column.businessField === true && column.prop && column.prop !== 'ID'
    && !isAutomaticColumn(column) && fieldControl(column) !== 'readonly'))
const checkedColumns = computed(() => checkedFields.value
    .map(field => editableColumns.value.find(column => column.prop === field))
    .filter(Boolean))
const definitionUnavailable = computed(() => definitionLoading.value || !maintenanceDefinition.value
    || Boolean(definitionError.value))
const updateUnavailable = computed(() => definitionUnavailable.value || !editableColumns.value.length)
const uniqueColumns = computed(() => businessColumns.value.filter(column =>
    column.unique === true && !isAutomaticColumn(column)))
// 文件中带记录 ID 时按记录定位；仅新增且没有可用唯一字段时，允许不指定匹配字段。
const recordIdImport = computed(() => props.mode === 'BATCH_IMPORT'
    && form.rows.some(row => String(row.recordId || '').trim()))
const directCreateImport = computed(() => props.mode === 'BATCH_IMPORT' && form.importMode === 'CREATE_ONLY'
    && !definitionUnavailable.value && !recordIdImport.value && !uniqueColumns.value.length)
const importUnavailable = computed(() => definitionUnavailable.value
    || (!recordIdImport.value && !directCreateImport.value && !uniqueColumns.value.some(column => column.prop === form.matchField)))

// 仅有一个唯一字段时自动选中，多个候选时不能替用户决定用于匹配的业务键。
function syncMatchField() {
  if (!uniqueColumns.value.some(column => column.prop === form.matchField)) {
    form.matchField = uniqueColumns.value.length === 1 ? uniqueColumns.value[0].prop : ''
  }
}

watch(uniqueColumns, syncMatchField, {immediate: true})
watch([() => form.matchField, () => form.importMode], () => {
  validation.value = null
})
const businessKeyColumn = computed(() => {
  if (props.mode === 'BATCH_IMPORT' && form.matchField) {
    return businessColumns.value.find(column => column.prop === form.matchField)
  }
  return uniqueColumns.value[0] || businessColumns.value.find(column => column.nameField === true)
})
const title = computed(() => props.mode === 'BATCH_UPDATE'
    ? '批量修改'
    : props.mode === 'BATCH_IMPORT'
        ? '批量导入'
        : props.mode === 'BATCH_STATUS'
            ? '批量状态'
            : `${modeLabel(props.mode)}${props.modelName ? ` · ${props.modelName}` : ''}`)
const itemCount = computed(() => props.mode === 'BATCH_IMPORT' ? form.rows.length : form.recordIds.length)
const batchRules = computed(() => {
  const rules = {
    applyReason: [
      {required: true, whitespace: true, message: '请输入申请原因', trigger: 'blur'},
      {
        max: MASTER_CHANGE_REASON_MAX_LENGTH,
        message: `申请原因不能超过${MASTER_CHANGE_REASON_MAX_LENGTH}字`,
        trigger: 'blur'
      }
    ]
  }
  if (isBatchStatus.value) {
    rules.action = [{required: true, message: '请选择目标状态操作', trigger: 'change'}]
    return rules
  }
  if (props.mode === 'BATCH_IMPORT') {
    rules.importMode = [{required: true, message: '请选择导入方式', trigger: 'change'}]
    if (!recordIdImport.value && !directCreateImport.value) {
      rules.matchField = [{required: true, message: '请选择匹配业务键', trigger: 'change'}]
    }
    return rules
  }
  for (const column of checkedColumns.value) {
    const {prop: field, label} = column
    if (fieldControl(column) === 'dictionary') {
      rules[`values.${field}`] = fieldRules({...column, required: true})
      continue
    }
    if (['客户名称', '产品名称'].includes(label)) {
      rules[`values.${field}`] = [
        {required: true, validator: validateTrimmedRequired(`${label}不能为空`, 64), trigger: 'blur'},
        {
          validator: validatePattern(/^[\u4e00-\u9fffA-Za-z0-9_-]+$/, `${label}只允许中文、英文字母、数字、下划线和短横线`),
          trigger: 'blur',
          transform: trimText
        }
      ]
      continue
    }
    if (['供应商编码', '产品编码'].includes(label)) {
      rules[`values.${field}`] = [
        {required: true, validator: validateTrimmedRequired(`${label}不能为空`, 64), trigger: 'blur'},
        {
          validator: validateAlphaNumUnderscore(`${label}只允许英文字母、数字和下划线`),
          trigger: 'blur',
          transform: trimText
        }
      ]
      continue
    }
    rules[`values.${field}`] = [{
      required: true,
      validator: (_rule, value, callback) => {
        if (value === null || value === undefined || (typeof value === 'string' && !value.trim())) {
          return callback(new Error(`${label}不能为空`))
        }
        callback()
      },
      trigger: ['blur', 'change']
    }]
  }
  return rules
})
const statusActionCodes = new Set(['FREEZE', 'UNFREEZE', 'INVALIDATE', 'RECOVER', 'ARCHIVE'])
const statusActions = computed(() => (master_change_type.value || [])
    .filter(item => statusActionCodes.has(item.value))
    .map(item => ({...item, disabled: props.selectedRows.some(row => !canLifecycleAction(row, item.value))})))
const confirmItems = computed(() => {
  const items = [
    {label: '目标模型', value: props.modelName || '-'},
    {label: '数据数量', value: `${itemCount.value} 条`},
    {label: '申请类型', value: modeLabel(props.mode)},
    {label: '校验结果', value: `${validation.value?.passed || 0}/${validation.value?.total || itemCount.value} 条通过`}
  ]
  if (props.mode === 'BATCH_UPDATE') {
    items.push({label: '统一修改字段', slot: 'updateSummary', span: 2})
  } else if (props.mode === 'BATCH_IMPORT') {
    const modeLabel = importModeLabels[form.importMode]
    items.push({
      label: '导入方式', value: recordIdImport.value ? `${modeLabel}（按主数据ID匹配）` : directCreateImport.value
          ? `${modeLabel}（编码自动生成）` : `${modeLabel}（按${columnLabel(form.matchField)}匹配）`, span: 2
    })
    items.push({
      label: '本次处理',
      value: `${validation.value?.rows?.filter(row => row.operation === 'CREATE').length || 0} 条新增、${validation.value?.rows?.filter(row => row.operation === 'UPDATE').length || 0} 条更新、${validation.value?.rows?.filter(row => row.operation === 'SKIP').length || 0} 条不处理`,
      span: 2
    })
  }
  items.push({label: '申请原因', value: form.applyReason, span: 2})
  return items
})

function reset() {
  step.value = 0
  validation.value = null
  fileName.value = ''
  parseError.value = ''
  form.recordIds = (props.recordIds.length
      ? props.recordIds
      : props.selectedRows.map(row => row?.ID))
      .filter(id => id !== null && id !== undefined && id !== '')
      .map(String)
  const businessKeyProp = businessKeyColumn.value?.prop
  form.businessKeys = Object.fromEntries(props.selectedRows
      .filter(row => row?.ID !== null && row?.ID !== undefined)
      .map(row => [String(row.ID), businessKeyProp ? row[businessKeyProp] : row.ID]))
  form.values = {}
  form.action = ''
  form.rows = []
  form.importMode = 'CREATE_ONLY'
  form.matchField = ''
  syncMatchField()
  form.applyReason = ''
  checkedFields.value = Object.keys(form.values)
  importHeaders.value = [...new Set(form.rows.flatMap(row => Object.keys(row.values || {})))]
}

// 加载前清除旧字段和值，只接收与当前实例、模型及发布版本都一致的最新配置。
async function loadMaintenanceDefinition() {
  const serial = ++definitionSerial
  maintenanceDefinition.value = null
  definitionError.value = ''
  definitionLoading.value = true
  checkedFields.value = []
  fieldLoadErrors.value = {}
  form.values = {}
  validation.value = null
  try {
    if (!props.modelId || !props.modelVersionId) throw new Error('模型发布配置不可用，请刷新页面后重试')
    const response = await getMaintenanceFormConfig(props.instanceId, {
      modelId: props.modelId, modelVersionId: props.modelVersionId
    })
    if (serial !== definitionSerial) return
    const definition = response?.data
    if (!definition || String(definition.instanceId) !== String(props.instanceId)
        || String(definition.modelId) !== String(props.modelId)
        || String(definition.modelVersionId) !== String(props.modelVersionId)
        || !Array.isArray(definition.columns)) {
      throw new Error('模型发布版本已变化，请刷新页面后重新打开弹窗')
    }
    maintenanceDefinition.value = definition
  } catch (error) {
    if (serial === definitionSerial) {
      definitionError.value = error?.msg || error?.message || '字段配置加载失败，请重试'
    }
  } finally {
    if (serial === definitionSerial) definitionLoading.value = false
  }
}

function modeLabel(mode) {
  return proxy.selectDictLabel(master_change_type.value || [], mode) || mode || '-'
}

function columnLabel(prop) {
  return businessColumns.value.find(column => column.prop === prop)?.label || prop
}

function fieldPlaceholder(label) {
  if (['客户名称', '产品名称'].includes(label)) return `请输入${label}，支持中文、英文字母、数字、下划线和短横线`
  if (['供应商编码', '产品编码'].includes(label)) return `请输入${label}，仅支持英文字母、数字和下划线`
  return `请输入${label}`
}

function importSourceRow(row) {
  return form.rows.find((item, index) => Number(item.rowNo ?? index + 2) === Number(row.rowNo))
}

function validationBusinessKey(row) {
  const prop = businessKeyColumn.value?.prop
  if (props.mode === 'BATCH_IMPORT') {
    const source = importSourceRow(row)
    if (recordIdImport.value) return source?.recordId || '-'
    return (prop && source?.values?.[prop]) || '-'
  }
  return form.businessKeys[String(row.recordId)] ?? row.recordId ?? '-'
}

function hasValidationErrors(row) {
  return Object.keys(row.errors || {}).length > 0
}

const validationBatchErrors = computed(() => Object.entries(validation.value?.errors || {})
    .filter(([field, message]) => !(props.mode === 'BATCH_IMPORT' && field === 'rows'
        && message === '当前导入方式下没有可处理的数据行'))
    .map(([field, message]) => `${{
      applyReason: '申请原因',
      rows: '导入数据',
      matchField: '匹配业务键',
      importMode: '导入方式'
    }[field] || field}：${message}`))

watch([() => form.action, () => form.applyReason], () => {
  if (isBatchStatus.value && !validating.value && !submitting.value) validation.value = null
})

// 优先列出字段、整行和权限错误；没有具体错误时再说明是否按导入模式跳过。
function validationFailureReason(row) {
  const messages = Object.entries(row.errors || {}).filter(([, message]) => message)
      .map(([field, message]) => `${field === 'row' ? '行' : field === 'permission' ? '权限' : columnLabel(field)}：${message}`)
  if (messages.length) return messages.join('；')
  return row.message || (row.operation === 'SKIP' ? '根据导入方式跳过' : '-')
}

// 确认页显示引用名称和清空提示，提交时仍使用原始编码和字段值。
function displayValue(value, column) {
  if (value === null || value === undefined || value === '') return '（清空）'
  const label = referenceDisplayValue(value, column)
  if (label !== value) return label
  return /TIME/i.test(column.dataType || '') ? parseTime(value) || value : value
}

function displayImportValue(row, field) {
  const value = importSourceRow(row)?.values?.[field]
  const column = businessColumns.value.find(item => item.prop === field) || {prop: field}
  return displayValue(value, column)
}

// 校验与提交共用同一份参数规则，批量修改、状态变更和文件导入分别组装。
function payload() {
  const data = {mode: props.mode, applyReason: form.applyReason}
  if (props.mode === 'BATCH_UPDATE') {
    data.recordIds = [...form.recordIds]
    // 只提交勾选字段，空串表示主动清空；未勾选字段必须省略，以保留各记录原值。
    data.values = Object.fromEntries(checkedColumns.value.map(({prop}) => [prop, form.values[prop] ?? '']))
  } else if (props.mode === 'BATCH_STATUS') {
    data.recordIds = [...form.recordIds]
    data.action = form.action || null
  } else {
    data.rows = form.rows.map((row, index) => ({
      // 优先保留文件原行号。缺失时按首行为表头计算，便于用户定位校验错误。
      rowNo: row.rowNo ?? index + 2,
      recordId: row.recordId || null,
      parentId: row.parentId ?? null,
      values: {...(row.values || {})}
    }))
    data.importMode = form.importMode
    data.matchField = recordIdImport.value || directCreateImport.value ? null : form.matchField || null
    data.fileName = fileName.value
  }
  return data
}

function checkBeforeValidate() {
  if (props.mode === 'BATCH_IMPORT' && definitionUnavailable.value) {
    throw new Error(definitionError.value || '请等待维护字段配置加载完成')
  }
  if (props.mode === 'BATCH_IMPORT' && parseError.value) throw new Error(parseError.value)
  if (!itemCount.value) throw new Error(props.mode === 'BATCH_IMPORT' ? '请先上传并解析导入文件' : '请先勾选主数据')
  if (!form.applyReason.trim()) throw new Error('请输入申请原因')
  if (props.mode === 'BATCH_UPDATE') {
    if (updateUnavailable.value) throw new Error(definitionError.value || '当前没有可用的批量修改字段')
    if (!checkedFields.value.length) throw new Error('请选择至少一个修改字段')
    // 配置变化后原先勾选的字段可能已不可编辑，不能悄悄丢弃这些字段后继续提交。
    if (checkedColumns.value.length !== checkedFields.value.length) {
      throw new Error('修改字段已不可编辑，请重新选择')
    }
  }
  if (props.mode === 'BATCH_STATUS' && !form.action) throw new Error('请选择目标状态操作')
  if (props.mode === 'BATCH_IMPORT' && importUnavailable.value) {
    throw new Error('请选择模型配置的唯一业务字段作为匹配业务键')
  }
}

async function validateAndNext() {
  if (validating.value || submitting.value || parsing.value || definitionLoading.value) return
  validating.value = true
  try {
    try {
      await batchFormRef.value?.validate()
    } catch {
      return
    }
    try {
      checkBeforeValidate()
    } catch (error) {
      proxy.$modal.msgWarning(error.message);
      return
    }
    validation.value = null
    const response = await validateMasterChangeBatch(props.instanceId, payload())
    validation.value = response?.data || {valid: false, rows: [], errors: {request: '未返回校验结果'}}
    if (!isBatchStatus.value) step.value = 1
  } catch (error) {
    if (!isBatchStatus.value) throw error
  } finally {
    validating.value = false
  }
  if (isBatchStatus.value && validation.value?.valid === true) {
    try {
      await confirmSubmit()
    } catch { /* 请求拦截器展示错误，保留表单供重试。 */
    }
  }
}

async function confirmSubmit() {
  if (!validation.value?.valid || validating.value || submitting.value) return
  submitting.value = true
  try {
    const response = await submitMasterChangeBatch(props.instanceId, payload())
    const result = response?.data || {}
    proxy.$modal.msgSuccess('提交成功')
    emit('submitted', result)
    emit('update:modelValue', false)
  } catch (error) {
    if (props.mode === 'BATCH_IMPORT') {
      proxy.$modal.msgError(error?.msg || error?.message || '提交导入审批失败')
    }
  } finally {
    submitting.value = false
  }
}

function beforeImport(file) {
  if (!/\.(csv|xlsx)$/i.test(file.name || '')) {
    parseError.value = '仅允许导入 CSV、XLSX 格式文件。';
    return false
  }
  if (file.size > 5 * 1024 * 1024) {
    parseError.value = '导入文件不能超过 5 MiB';
    return false
  }
  return true
}

async function parseFile(uploadFile) {
  const raw = uploadFile?.raw
  if (!raw) return
  removeImportFile()
  if (!beforeImport(raw)) return
  parsing.value = true
  try {
    const response = await parseMasterChangeImport(props.instanceId, raw)
    const data = response?.data || {}
    if (!Array.isArray(data.rows) || !data.rows.length) {
      throw new Error('文件中没有可导入的数据')
    }
    form.rows = data.rows || []
    if (recordIdImport.value) form.importMode = 'UPDATE_ONLY'
    importHeaders.value = data.headers?.filter(header => header !== 'CATEGORY_ID') || []
    fileName.value = raw.name
    validation.value = null
    proxy.$modal.msgSuccess(`文件解析完成，共 ${form.rows.length} 行`)
  } catch (error) {
    form.rows = []
    importHeaders.value = []
    fileName.value = ''
    parseError.value = error?.msg || error?.message || '导入文件解析失败，请检查文件格式和表头是否与当前模型一致'
  } finally {
    parsing.value = false
  }
}

function removeImportFile() {
  parseError.value = ''
  form.rows = []
  importHeaders.value = []
  fileName.value = ''
  validation.value = null
}

function handleImportExceed(files) {
  uploadRef.value?.clearFiles()
  if (files?.[0]) uploadRef.value?.handleStart(files[0])
}

async function downloadTemplate() {
  templateLoading.value = true
  try {
    const blob = await downloadMasterChangeImportTemplate(props.instanceId)
    saveAs(blob, `authority_import_template_${props.instanceId}.xlsx`)
  } finally {
    templateLoading.value = false
  }
}

function close() {
  if (validating.value || parsing.value || submitting.value) return
  definitionSerial++
  emit('update:modelValue', false)
}

// 关闭弹窗或切换实例、版本、维护方式时令未完成的配置请求失效，避免串用上次的表单。
watch([() => props.modelValue, () => props.instanceId, () => props.modelId,
  () => props.modelVersionId, () => props.mode], ([visible]) => {
  definitionSerial++
  if (!visible) return
  maintenanceDefinition.value = null
  definitionError.value = ''
  definitionLoading.value = false
  reset()
  if (['BATCH_UPDATE', 'BATCH_IMPORT'].includes(props.mode)) loadMaintenanceDefinition()
}, {immediate: true})
watch(checkedFields, async () => {
  await nextTick()
  batchFormRef.value?.clearValidate()
}, {deep: true})
</script>

<style scoped lang="scss">
.batch-steps :deep(.zl-step.is-dialog) {
  // 步骤条与步骤项等高，避免步骤项向上溢出，侵占弹窗顶部的 15px 留白。
  height: 40px;
  margin: 0;
}

:deep(.tip-import-error) {
  color: var(--qt-status-danger);
}

.import-file-section {
  .import-file-upload {
    width: 100%;

    :deep(.el-upload) {
      width: 100%;
    }

    :deep(.el-upload-dragger) {
      width: 100%;
      min-height: 184px;
      padding: 48px 20px 36px;
      border-color: var(--el-border-color);
      border-radius: 4px;
    }

    :deep(.el-upload-list) {
      margin-top: 10px;
    }
  }

  .import-file-icon {
    margin-bottom: 14px;
    color: var(--el-text-color-placeholder);
    font-size: 58px;
  }

  .import-file-tip {
    display: flex;
    justify-content: center;
    align-items: center;
    gap: 4px;
    margin-top: 8px;
    color: var(--el-text-color-secondary);
    font-size: 12px;
    line-height: 20px;
  }
}
</style>
