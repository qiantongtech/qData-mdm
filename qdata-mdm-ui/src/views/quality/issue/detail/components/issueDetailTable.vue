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
  <qt-wrap :columns="tableStore.columns" :table-ref="tableRef" :config="tableStore.config">
    <template #actions-data>
      <guide-tip-panel type="plain" title="查看当前问题数据的检测明细。" />
    </template>

    <qt-table v-bind="tableStore" ref="tableRef">
      <template #status="{ row }">
        <dict-tag :options="statusOptions" :value="row.status" />
      </template>
      <template #rectification="{ row }">
        <rectification-status-tag :value="row.rectificationDesc || '未下发'" />
      </template>
      <template #action="{ row }">
        <el-button
          link
          type="primary"
          icon="Promotion"
          :disabled="String(issueStatus) === '3' || String(row.status) === '2'"
          @click="emit('assign', row)"
        >
          下发整改
        </el-button>
      </template>
    </qt-table>
  </qt-wrap>
</template>

<script setup name="IssueDetailTable">
import {reactive, ref} from 'vue';
import GuideTipPanel from '@/components/GuideTip/GuideTipPanel.vue';
import RectificationStatusTag from '../../components/RectificationStatusTag.vue';

const props = defineProps({
  queryRows: {type: Function, required: true},
  issueStatus: {type: [String, Number], default: ''}
});
const emit = defineEmits(['assign']);
const tableRef = ref();
const statusOptions = [
  {value: '1', label: '未解决', elTagType: 'warning'},
  {value: '2', label: '已解决', elTagType: 'success'}
];

const tableStore = reactive({
  config: {
    fullContent: false,
    autoPagination: true,
    actions: {table: {search: false, refresh: true, columns: true}},
    table: {stripe: true, rowKey: 'id'}
  },
  columns: [
    {label: '编号', prop: 'id', width: 60, align: 'center', sortable: true},
    {label: '问题字段', prop: 'fieldName', minWidth: 180, align: 'left', showOverflowTooltip: {effect: 'light'}},
    {label: '质量规则', prop: 'ruleName', minWidth: 220, align: 'left', showOverflowTooltip: {effect: 'light'}},
    {label: '失败原因', prop: 'failReason', minWidth: 260, align: 'left', showOverflowTooltip: {effect: 'light'}},
    {label: '当前状态', prop: 'status', slot: 'status', minWidth: 110, align: 'left'},
    {label: '整改情况', prop: 'rectificationDesc', slot: 'rectification', minWidth: 180, align: 'left', showOverflowTooltip: {effect: 'light'}},
    {label: '操作', slot: 'action', minWidth: 110, fixed: 'right'}
  ],
  func: params => props.queryRows(params),
  params: {}
});

defineExpose({
  getList: () => tableRef.value?.getList(),
  resetQuery: () => tableRef.value?.resetQuery()
});
</script>
