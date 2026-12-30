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
  <ApprovalRecordsTable ref="table" :query-page="queryPage" :refresh="refresh"
                        :change-type-options="changeTypes" :approval-status-options="workflowApprovalStatuses"
                        :get-phone="getResponsiblePhone" show-opinion @detail="openDetail"
  />
</template>

<script setup>
import {ref} from 'vue'
import {useRouter} from 'vue-router'
import {getMergeApprovalHistory} from '@/api/merge/manage'
import ApprovalRecordsTable from '@/components/ApprovalRecordsTable/index.vue'
import {approvalPage, workflowApprovalStatuses} from '@/components/ApprovalRecordsTable/approvalPage'
import {checkPermi} from '@/utils/permission'
import {useUserDirectory} from '@/store/system/userDirectory'

const props = defineProps({pendingId: {type: [String, Number], required: true}})
const changeTypes = [{value: 'MERGE_RESULT_APPROVAL', label: '合并结果', elTagType: 'primary'}]
const getResponsiblePhone = checkPermi(['system:user:list']) ? useUserDirectory().getResponsiblePhone : null
const router = useRouter()
const table = ref()
let historyRequest

// 组件只在当前合并结果的审批页签内挂载。搜索、排序和翻页复用同一次查询。
async function queryPage(params) {
  historyRequest ||= getMergeApprovalHistory(props.pendingId)
  const request = historyRequest
  try {
    const {data} = await request
    return approvalPage(data || [], params)
  } catch (error) {
    if (historyRequest === request) historyRequest = null
    throw error
  }
}

// 手动刷新需先清空历史摘要缓存，才能获取最新节点和状态。
function refresh() {
  historyRequest = null
  table.value.search()
}

// 同一合并结果可能多次送审，按所选流程实例查看，不跳到最近一次提交。
function openDetail(row) {
  if (!row.viewable || !row.processInstanceId) return
  router.push({
    name: 'FlowTaskApproval',
    query: {
      tab: 'mergeRecord', pendingId: props.pendingId,
      processInstanceId: row.processInstanceId, taskId: row.taskId || undefined,
    },
  })
}
</script>
