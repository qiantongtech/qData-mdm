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
    <el-dialog v-if="dialogContainer" :model-value="modelValue" :title="dialogTitle"
               :width="useSingleColumn ? '800px' : '1100px'"
               :class="{ 'master-data-maintenance-dialog': isMasterData }"
               append-to-body :append-to="dialogContainer" destroy-on-close draggable @close="close"
    >
      <div v-loading="loading" class="column-form">
        <el-alert v-if="savedDraft" :title="`已保存申请 ${savedDraft.requestNo}，可在此处或「我的申请」提交审批`"
                  type="success" :closable="false" show-icon class="row-full"
        />
        <el-empty v-if="definitionError" :description="definitionError" class="row-full" />
        <el-form v-else ref="formRef" :model="form" :rules="rules" :validate-on-rule-change="false"
                 :disabled="saving || validating || !!savedDraft" label-width="150px" scroll-to-error @submit.prevent
                 class="column-form row-full"
                 :class="{ 'master-data-maintenance-form': isMasterData, 'single-column-form': useSingleColumn }"
        >
          <div class="h2-title row-full">基础信息</div>
          <qt-form-item v-if="modelType === 'CATEGORY'" label="上级分类" prop="parentId" :error="serverErrors.parentId">
            <el-tree-select v-model="form.parentId" :data="categoryTreeOptions" :props="categoryTreeProps"
                            value-key="id" placeholder="请选择上级分类" filterable clearable check-strictly
            />
          </qt-form-item>
          <qt-form-item v-for="column in businessColumns" :key="column.prop"
                        :label="column.label" :prop="column.prop"
                        :class="{ 'row-full': isLongText(column) }"
                        :error="serverErrors[column.prop] || fieldLoadErrors[column.prop]"
          >
            <MasterFieldInput v-model="form[column.prop]" :column="column" :disabled="saving || validating || !!savedDraft"
                              @load-error="fieldLoadErrors[column.prop] = $event"
            />
          </qt-form-item>
          <qt-form-item v-if="businessColumns.length" label="申请说明" class="row-full">
            <div class="el-textarea">
              <el-input v-model="applyReason" type="textarea" :rows="2"
                        :maxlength="applyReasonLimit"
              />
              <span v-if="!saving && !validating && !savedDraft"
                    class="el-input__count"
              >{{ applyReason.length }} / {{ applyReasonLimit }}个字符</span>
            </div>
          </qt-form-item>
          <div v-if="!businessColumns.length && !loading" class="emptyBg row-full">
            <img src="@/assets/common/images/empty-state/noData.png" alt="" />
            <p>当前模型没有可维护的业务字段</p>
          </div>
        </el-form>

        <div v-if="submodelsReady && hasSubmodels" class="h2-title row-full">子模型数据</div>
        <div v-if="definition && modelValue" v-show="hasSubmodels" class="row-full">
          <SubmodelMaintenanceSection ref="submodelSectionRef" :model-value="modelValue"
                                      :instance-id="instanceId" :mode="mode" :record-id="effectiveRecordId"
                                      :form-config="definition" :disabled="saving || validating || !!savedDraft"
                                      :initial-changes="[]"
                                      @ready="handleSubmodelReady"
                                      @update:changes="updateSubmodelChanges"
          />
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="close">{{ savedDraft ? '关闭' : '取 消' }}</el-button>
          <el-button v-if="!isCreateRequest && !savedDraft" :loading="savingAction === 'draft'"
                     :disabled="loading || saving || !businessColumns.length" @click="save('draft')"
          >保存草稿</el-button>
          <el-button type="primary" :loading="savingAction === 'approval'"
                     :disabled="loading || saving || !businessColumns.length" @click="save('approval')"
          >提交审批</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, getCurrentInstance, nextTick, reactive, ref, watch } from 'vue'
import { getMasterRecordDetail } from '@/api/master/data/data'
import {
  getMaintenanceFormConfig, saveMasterMaintenanceDraft,
  submitMasterChangeMaintenance, submitMasterMaintenanceDraft, validateMasterChangeMaintenance
} from '@/api/master/change/request'
import SubmodelMaintenanceSection from '../../../data/components/SubmodelMaintenanceSection.vue'
import MasterFieldInput from '../../../data/components/MasterFieldInput.vue'
import {
  fieldFormValue, fieldRules, isAutomaticColumn, isLongText, serializeFieldValues, serializeFieldChanges
} from '../../../data/utils/maintenanceField'

const props = defineProps({
  modelValue: Boolean,
  instanceId: { type: [String, Number], required: true },
  modelId: { type: [String, Number], required: true },
  modelVersionId: { type: [String, Number], required: true },
  mode: { type: String, default: 'create' },
  recordId: { type: [String, Number], default: '' },
  modelType: { type: String, default: 'NORMAL' },
  parentId: { type: [String, Number], default: '' },
  categoryTree: { type: Array, default: () => [] },
  initialValues: { type: Object, default: () => ({}) }
})
const emit = defineEmits(['update:modelValue', 'saved'])
const { proxy } = getCurrentInstance()
const dialogContainer = ref(null)
const formRef = ref(null)
const submodelSectionRef = ref(null)
const form = reactive({})
const applyReasonLimit = 256
const applyReason = ref('')
const sourceRow = ref({})
const loading = ref(false)
const checked = ref(false)
const validating = ref(false)
const savingAction = ref('')
const saving = computed(() => Boolean(savingAction.value))
const serverErrors = ref({})
const fieldLoadErrors = ref({})
const effectiveRecordId = ref('')
const submodelChanges = ref([])
const hasSubmodels = ref(true)
const submodelsReady = ref(false)
const definition = ref(null)
const definitionError = ref('')
const savedDraft = ref(null)
let submissionSnapshot = null
let requestSerial = 0
let validationSerial = 0

const isCreateRequest = computed(() => props.mode !== 'update')
const dialogTitle = computed(() => {
  const subject = props.modelType === 'CATEGORY' ? '分类' : '主数据'
  const action = { update: '修改', copy: '新增', create: '新增' }[props.mode] || ''
  return `${action}${subject}申请`
})
const businessColumns = computed(() => {
  const columns = (definition.value?.columns || []).filter(column =>
    column.businessField === true && column.prop && column.prop !== 'ID')
  const orderedColumns = [
    ...columns.filter(column => column.label === '所属产品分类'),
    ...columns.filter(column => column.label !== '所属产品分类')
  ]
  for (const [name, code] of [['客户名称', '客户编码'], ['产品名称', '产品编码']]) {
    const nameIndex = orderedColumns.findIndex(column => column.label === name)
    const codeIndex = orderedColumns.findIndex(column => column.label === code)
    if (nameIndex !== -1 && codeIndex !== -1 && nameIndex > codeIndex) {
      ;[orderedColumns[nameIndex], orderedColumns[codeIndex]] = [orderedColumns[codeIndex], orderedColumns[nameIndex]]
    }
  }
  return orderedColumns
})
const isMasterData = computed(() => props.modelType !== 'CATEGORY')
const useSingleColumn = computed(() => isMasterData.value && businessColumns.value.length < 10)
const categoryTreeProps = { value: 'id', label: 'label', children: 'children', disabled: 'disabled' }
const forbiddenParentIds = computed(() => {
  if (props.mode !== 'update' || !effectiveRecordId.value) return new Set()
  const find = nodes => {
    for (const node of nodes || []) {
      if (String(node.id) === effectiveRecordId.value) return node
      const found = find(node.children)
      if (found) return found
    }
    return null
  }
  const ids = new Set()
  const collect = node => {
    if (!node) return
    ids.add(String(node.id))
    for (const child of node.children || []) collect(child)
  }
  collect(find(props.categoryTree))
  return ids
})
const categoryTreeOptions = computed(() => {
  const mapNodes = nodes => (nodes || []).map(node => ({
    ...node,
    id: String(node.id),
    label: node.label || node.name || '未命名类目',
    disabled: forbiddenParentIds.value.has(String(node.id)),
    children: mapNodes(node.children)
  }))
  return mapNodes(props.categoryTree)
})
const categoryIds = computed(() => {
  const ids = new Set()
  const collect = nodes => (nodes || []).forEach(node => {
    ids.add(String(node.id))
    collect(node.children)
  })
  collect(props.categoryTree)
  return ids
})
const rules = computed(() => ({
  ...Object.fromEntries(businessColumns.value.map(column => [column.prop, fieldRules(column)])),
  parentId: [{ validator: (_rule, value, callback) => {
    if (!value) return callback()
    const id = String(value)
    if (forbiddenParentIds.value.has(id)) return callback(new Error('不能选择当前分类或其后代作为父级'))
    if (!categoryIds.value.has(id)) return callback(new Error('上级分类不存在'))
    callback()
  }, trigger: 'change' }]
}))

async function checkForm() {
  let serial = null
  checked.value = false
  serverErrors.value = {}
  if (!businessColumns.value.length) return
  validating.value = true
  try {
    await formRef.value.validate()
    if (hasSubmodels.value && !await submodelSectionRef.value?.validate()) {
      return
    }
    // 子模型校验会整理并同步变更；完成后再标记本次服务端校验，避免把响应误判为过期请求。
    serial = ++validationSerial
    validating.value = true
    const values = props.mode === 'update'
      ? serializeFieldChanges(businessColumns.value, form, sourceRow.value)
      : serializeFieldValues(businessColumns.value, form)
    const changes = submodelSectionRef.value?.serializeChanges() || submodelChanges.value
    const snapshot = payload(changes, values)
    const response = await validateMasterChangeMaintenance(props.instanceId, snapshot)
    if (serial !== validationSerial) return
    serverErrors.value = response?.data?.errors || {}
    checked.value = response?.data?.valid === true
    submissionSnapshot = checked.value ? snapshot : null
    if (!checked.value) {
      proxy.$modal.msgError(Object.values(serverErrors.value)[0] || '数据校验未通过，请检查填写内容。')
    }
  } catch {
    // el-form 与请求拦截器分别显示本地校验和接口错误。
  } finally {
    if (serial === null || serial === validationSerial) validating.value = false
  }
}

function payload(changes, values) {
  return {
    mode: isCreateRequest.value ? 'CREATE' : 'UPDATE',
    recordId: props.mode === 'update' ? effectiveRecordId.value : null,
    parentId: props.modelType === 'CATEGORY' ? form.parentId : null,
    applyReason: applyReason.value,
    values,
    submodelChanges: changes
  }
}

function updateSubmodelChanges(changes) {
  submodelChanges.value = changes
  validationSerial++
  validating.value = false
  checked.value = false
}

function handleSubmodelReady(value) {
  hasSubmodels.value = value
  submodelsReady.value = true
}

async function save(action) {
  if (!businessColumns.value.length || loading.value || saving.value || validating.value) return
  const serial = requestSerial
  savingAction.value = action
  try {
    if (!savedDraft.value) {
      await checkForm()
      if (serial !== requestSerial || !checked.value || !submissionSnapshot) return
      if (action === 'draft') {
        const { data } = await saveMasterMaintenanceDraft(props.instanceId, submissionSnapshot)
        if (serial === requestSerial) savedDraft.value = data
        return
      }
    }
    if (savedDraft.value) {
      await submitMasterMaintenanceDraft(savedDraft.value.requestId)
    } else {
      await submitMasterChangeMaintenance(props.instanceId, submissionSnapshot)
    }
    if (serial !== requestSerial) return
    proxy.$modal.msgSuccess('提交成功')
    emit('saved')
    close()
  } catch {
    // 请求拦截器展示服务端错误，保留当前输入供重试。
  } finally {
    savingAction.value = ''
  }
}

function close() {
  requestSerial++
  validationSerial++
  validating.value = false
  emit('update:modelValue', false)
}

async function initializeForm() {
  const serial = ++requestSerial
  loading.value = true
  definition.value = null
  definitionError.value = ''
  submissionSnapshot = null
  savedDraft.value = null
  applyReason.value = ''
  hasSubmodels.value = true
  submodelsReady.value = false
  checked.value = false
  serverErrors.value = {}
  sourceRow.value = {}
  fieldLoadErrors.value = {}
  submodelChanges.value = []
  effectiveRecordId.value = props.recordId ? String(props.recordId) : ''
  Object.keys(form).forEach(key => delete form[key])
  form.parentId = props.parentId ? String(props.parentId) : ''
  try {
    const response = await getMaintenanceFormConfig(props.instanceId, {
      modelId: props.modelId, modelVersionId: props.modelVersionId
    })
    if (serial !== requestSerial) return
    const loaded = response?.data
    if (!loaded || String(loaded.instanceId) !== String(props.instanceId) ||
        String(loaded.modelId) !== String(props.modelId) ||
        String(loaded.modelVersionId) !== String(props.modelVersionId)) {
      const message = '模型发布版本已变化，请刷新页面后重新打开表单'
      proxy.$modal.msgError(message)
      throw new Error(message)
    }
    definition.value = loaded
    if (props.mode !== 'create' && props.recordId) {
      const response = await getMasterRecordDetail(props.instanceId, effectiveRecordId.value, props.modelId)
      if (serial !== requestSerial) return
      sourceRow.value = response?.data?.row || {}
      if (props.modelType === 'CATEGORY') {
        const categoryId = String(sourceRow.value.CATEGORY_ID ?? '')
        form.parentId = categoryId === '0' ? '' : categoryId
      }
    }
    if (serial !== requestSerial) return
    businessColumns.value.forEach(column => {
      const copiedValue = props.mode === 'copy' && (column.unique || isAutomaticColumn(column))
        ? '' : sourceRow.value[column.prop]
      form[column.prop] = fieldFormValue(column, copiedValue ??
        (props.mode === 'create' && !isAutomaticColumn(column) ? props.initialValues[column.prop] ?? column.defaultValue ?? '' : ''))
    })
    await nextTick()
    formRef.value?.clearValidate()
  } catch (error) {
    if (serial === requestSerial) {
      definition.value = null
      definitionError.value = error?.msg || error?.message || '新增表单配置加载失败，请重新打开'
    }
  } finally {
    if (serial === requestSerial) loading.value = false
  }
}
watch(() => props.modelValue, visible => {
  if (visible) initializeForm()
}, { immediate: true })
watch(form, () => {
  validationSerial++
  validating.value = false
  checked.value = false
  serverErrors.value = {}
}, { deep: true })
</script>

<style scoped>
:deep(.master-data-maintenance-dialog) {
  max-width: calc(100vw - 24px);
}

.master-data-maintenance-form.single-column-form {
  grid-template-columns: minmax(0, 1fr);
}

.master-data-maintenance-form > :deep(.row-full) {
  grid-column: 1 / -1;
}

@media (max-width: 900px) {
  .master-data-maintenance-form {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
