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
    <RecordDetailContent
      v-if="recordDetail && canViewDetail"
      :key="`${instanceId}-${masterDataId}`"
      :model-value="true"
      :instance-id="instanceId"
      :loading="loading"
      :detail="recordDetail"
      :status-options="master_data_status"
      :approval-status-options="master_change_request_status"
      @back="returnToList"
    />
    <div v-else class="record-placeholder" v-loading="loading">
      <el-empty v-if="error" :description="error">
        <el-button type="primary" plain @click="returnToList">← 返回列表</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup name="MasterRecordDetail">
import { computed, getCurrentInstance, onUnmounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getMasterRecordDetail } from '@/api/master/data/data'
import RecordDetailContent from './components/RecordDetailContent.vue'
import { checkPermi } from '@/utils/permission'

const route = useRoute()
const router = useRouter()
const routeBase = computed(() => '/master/instance')
const { proxy } = getCurrentInstance()
const { master_data_status, master_change_request_status } = proxy.useDict(
  'master_data_status', 'master_change_request_status'
)
const instanceId = computed(() => route.query.instanceId)
const modelId = computed(() => route.query.modelId)
const masterDataId = computed(() => route.params.masterDataId)
const recordDetail = ref(null)
const loading = ref(false)
const error = ref('')
const canViewDetail = computed(() => checkPermi(['master:instance:query']))
let latestRequest = 0

watch([instanceId, masterDataId, modelId, canViewDetail], async ([requestedId, requestedRecordId, requestedModelId, allowed]) => {
  const requestId = ++latestRequest
  recordDetail.value = null
  error.value = ''
  loading.value = false
  if (!allowed) {
    error.value = '当前账号无主数据详情查看权限。'
    return
  }
  if (!requestedId || !requestedRecordId || !requestedModelId) {
    error.value = '缺少模型、实例或主数据ID，无法加载详情。'
    proxy.$modal.msgWarning(error.value)
    return
  }
  loading.value = true
  try {
    const response = await getMasterRecordDetail(requestedId, requestedRecordId, requestedModelId)
    if (requestId !== latestRequest) return
    recordDetail.value = response?.data?.row ? response.data : null
    if (!recordDetail.value) {
      error.value = '未找到这条主数据。'
      proxy.$modal.msgWarning(error.value)
    }
  } catch (err) {
    if (requestId === latestRequest) error.value = err?.msg || err?.message || '主数据详情加载失败，请稍后重试。'
  } finally {
    if (requestId === latestRequest) loading.value = false
  }
}, { immediate: true })

onUnmounted(() => { latestRequest++ })

function returnToList() {
  router.push({
    path: route.query.from === 'category' ? `${routeBase.value}/category` : `${routeBase.value}/data`,
    query: {
      instanceId: instanceId.value,
      modelId: route.query.modelId,
      modelVersionId: route.query.modelVersionId
    }
  })
}

</script>

<style scoped lang="scss">
.authority-record-page { min-height: 100%; background: #f3f6fa; color: #333; }
.record-breadcrumb { margin-bottom: 14px; color: #8793a5; font-size: 14px; }
.record-breadcrumb strong { color: #344054; font-weight: 500; }
.record-placeholder { min-height: 340px; padding: 13px 15px; background: #fff; border: 1px solid #e4eaf3; }
.record-placeholder .el-button { margin-top: 15px; }
</style>
