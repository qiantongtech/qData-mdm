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
  <ApprovalRecordsTable ref="tableRef" :query-page="queryPage" :change-type-options="changeTypes"
                        :approval-status-options="statuses" :get-phone="directory?.getResponsiblePhone"
                        :refresh="requestDetail ? refresh : null" @detail="openDetail"
  />
</template>

<script setup>
import {computed, getCurrentInstance, ref, watch} from 'vue'
import ApprovalRecordsTable from '@/components/ApprovalRecordsTable/index.vue'
import {useRoute, useRouter} from 'vue-router'
import {getMasterChangeRecordApprovals} from '@/api/master/change/request'
import {useUserDirectory} from '@/store/system/userDirectory'
import {checkPermi} from '@/utils/permission'
import {requestApprovalRows, requestApprovalStatusOptions, requestChangeTypeOptions} from '../../request/utils/requestDetail'

const props = defineProps({
  instanceId: {type: [String, Number], default: null},
  recordId: {type: [String, Number], default: null},
  requestDetail: {type: Object, default: null},
  approvalStatusOptions: {type: Array, default: () => []}
})
const emit = defineEmits(['refresh'])
const route = useRoute()
const router = useRouter()
const {proxy} = getCurrentInstance()
const {master_change_type} = proxy.useDict('master_change_type')
const directory = !props.requestDetail && checkPermi(['system:user:list']) ? useUserDirectory() : null
const changeTypes = computed(() => requestChangeTypeOptions(master_change_type.value))
const statuses = computed(() =>
  requestApprovalStatusOptions(props.approvalStatusOptions).filter(option => /^[0-4]$/.test(option.value))
)
const tableRef = ref()
const refresh = () => emit('refresh')
watch(() => props.requestDetail, () => tableRef.value.search())

// “我的申请”只筛选当前申请；主数据详情需由服务端分页查询这条数据关联的历次申请。
async function queryPage(params) {
  if (props.requestDetail) {
    const rows = requestApprovalRows(props.requestDetail, params)
    return {rows, total: rows.length}
  }
  return (await getMasterChangeRecordApprovals(props.instanceId, props.recordId, params)).data
}

// 申请入口按整单查看，主数据入口同时传递实例和记录 ID，限制批量申请的可见明细。
function openDetail(row) {
  if (props.requestDetail) {
    return router.push({name: 'FlowTaskApproval', query: {tab: 'myRequest', requestId: row.requestId}})
  }
  const {modelId, modelVersionId, from} = route.query
  router.push({
    name: 'FlowTaskApproval',
    query: {
      tab: 'masterRecord', instanceId: props.instanceId, masterDataId: props.recordId,
      requestId: row.requestId, modelId, modelVersionId, from
    }
  })
}
</script>
