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
    <el-dialog v-if="dialogContainer" :model-value="modelValue" :title="`${actionLabel}主数据申请`" width="800px"
               append-to-body :append-to="dialogContainer" draggable destroy-on-close @close="close"
               class="dialog"
    >
      <div v-loading="loading">
        <el-form ref="formRef" :model="form" :rules="rules" label-width="80px"
                 class="column-form" scroll-to-error @submit.prevent
        >
          <qt-form-item label="主数据ID" class="row-full">
            <el-input :model-value="recordNo" disabled />
          </qt-form-item>
          <qt-form-item v-if="targetStatus" label="状态变化" class="row-full">
            <dict-tag :options="master_data_status || []" :value="currentStatus" />
            <span class="mx-2" aria-hidden="true">→</span>
            <dict-tag :options="master_data_status || []" :value="targetStatus" />
          </qt-form-item>
          <qt-form-item label="申请原因" prop="applyReason" class="row-full">
            <div class="el-textarea">
              <el-input v-model="form.applyReason"
                        type="textarea"
                        :rows="4"
                        :maxlength="applyReasonLimit"
                        placeholder="请输入本次状态变更的原因"
              />
              <span class="el-input__count">{{ form.applyReason.length }} / {{ applyReasonLimit }}个字符</span>
            </div>
          </qt-form-item>
        </el-form>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="close">取 消</el-button>
          <el-button type="primary" :loading="saving"
                     :disabled="loading || !targetStatus" @click="save"
          >提交审批</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, getCurrentInstance, reactive, ref, watch } from 'vue'
import { getMasterRecordDetail } from '@/api/master/data/data'
import { submitMasterChangeMaintenance, validateMasterChangeMaintenance } from '@/api/master/change/request'
import { hasPendingMaintenance, lifecycleTarget } from '@/views/master/data/utils/maintenanceLifecycle'

const props = defineProps({
  modelValue: Boolean,
  instanceId: { type: [String, Number], required: true },
  modelId: { type: [String, Number], required: true },
  recordId: { type: [String, Number], default: '' },
  action: { type: String, default: '' },
})
const emit = defineEmits(['update:modelValue', 'saved'])
const { proxy } = getCurrentInstance()
const { master_change_type, master_data_status } = proxy.useDict('master_change_type', 'master_data_status')
const row = ref({})
const applyReasonLimit = 256
const form = reactive({ applyReason: '' })
const formRef = ref(null)
const dialogContainer = ref(null)
const loading = ref(false)
const saving = ref(false)
let requestSerial = 0
const currentStatus = computed(() => String(row.value.STATUS || ''))
const recordNo = computed(() => String(row.value.ID || props.recordId || ''))
const targetStatus = computed(() => hasPendingMaintenance(row.value) ? '' : lifecycleTarget(currentStatus.value, props.action))
const actionLabel = computed(() => proxy.selectDictLabel(master_change_type.value || [], props.action) || '状态变更')
const rules = {
  applyReason: [
    { required: true, whitespace: true, message: '请输入申请原因', trigger: 'blur' },
    { max: applyReasonLimit, message: `申请原因不能超过${applyReasonLimit}字`, trigger: 'blur' }
  ]
}

function payload() {
  return { mode: props.action, recordId: String(props.recordId), parentId: null,
    applyReason: form.applyReason, values: {} }
}

async function save() {
  if (saving.value || loading.value || !targetStatus.value) return
  const serial = requestSerial
  saving.value = true
  try {
    const valid = await formRef.value.validate().catch(() => false)
    if (!valid || serial !== requestSerial) return
    const request = payload()
    const { data: validation } = await validateMasterChangeMaintenance(props.instanceId, request)
    if (serial !== requestSerial) return
    if (!validation?.valid) {
      proxy.$modal.msgWarning(Object.values(validation?.errors || {})[0] || '状态申请校验未通过')
      return
    }
    await submitMasterChangeMaintenance(props.instanceId, request)
    proxy.$modal.msgSuccess('提交成功')
    emit('saved')
    if (serial === requestSerial) close()
  } catch {
    // 保留当前输入，供用户修正后重试。
  } finally {
    saving.value = false
  }
}

function close() {
  requestSerial++
  emit('update:modelValue', false)
}

watch(() => props.modelValue, async visible => {
  if (!visible) return
  const serial = ++requestSerial
  row.value = {}
  form.applyReason = ''
  loading.value = true
  try {
    const response = await getMasterRecordDetail(props.instanceId, props.recordId, props.modelId)
    if (serial !== requestSerial) return
    row.value = response?.data?.row || {}
  } catch {
    if (serial === requestSerial) close()
  } finally {
    if (serial === requestSerial) loading.value = false
  }
}, { immediate: true })
</script>
