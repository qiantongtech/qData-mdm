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
import {useRouter} from 'vue-router';
import ApprovalRecordsTable from '@/components/ApprovalRecordsTable/index.vue';
import {listQualityIssueTaskApprovalRecords} from '@/api/quality/issueTask/issueTask';

const props = defineProps({bizId: {type: [String, Number], required: true}});
const router = useRouter();
const changeTypes = [{value: 'QUALITY_ISSUE_TASK_APPROVAL', label: '数据整改', elTagType: 'primary'}];
const statuses = [
  {value: '1', label: '审批中', elTagType: 'warning'},
  {value: '2', label: '已通过', elTagType: 'success'},
  {value: '3', label: '已驳回', elTagType: 'danger'},
  {value: '4', label: '已撤回', elTagType: 'info', elTagClass: 'el-tag--off'},
];

// 把整改申请的时间和状态字段映射为公共审批表格的字段，保留流程实例和本人可查看的任务。
async function queryPage(params) {
  const {data} = await listQualityIssueTaskApprovalRecords(props.bizId, params);
  return {
    total: data.total,
    rows: (data.rows || []).map(row => ({
      ...row,
      requestId: row.approvalNo,
      changeType: changeTypes[0].value,
      submitTime: row.applyTime,
      finishTime: row.endTime,
      approvalStatus: row.status,
      viewable: !!(row.viewable && row.processInstanceId),
    })),
  };
}

// 只有服务端确认可查看且能定位到该次流程的记录，才允许打开只读详情。
function openDetail(row) {
  if (!row.viewable) return;
  router.push({
    name: 'FlowTaskApproval',
    query: {
      tab: 'qualityRecord', issueTaskId: props.bizId,
      processInstanceId: row.processInstanceId, taskId: row.taskId || undefined,
    },
  });
}
</script>

<template>
  <ApprovalRecordsTable :query-page="queryPage" :change-type-options="changeTypes"
                        :approval-status-options="statuses" show-opinion @detail="openDetail"
  />
</template>
