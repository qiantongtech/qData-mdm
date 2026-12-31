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
    <el-dialog v-if="dialogContainer" :model-value="modelValue" title="审批信息" width="800px"
               append-to-body :append-to="dialogContainer" draggable destroy-on-close
               class="dialog" @close="close"
    >
      <DescriptionsInfo
        :data="row || {}"
        :items="infoItems"
        :column="1"
        :border="true"
        placeholder="-"
      >
        <template #approvalStatus>
          <dict-tag v-if="hasValue(row?.MASTER_APPROVAL_STATUS)"
                    :options="statusOptions" :value="row.MASTER_APPROVAL_STATUS"
          />
          <span v-else>{{ approvalStatus }}</span>
        </template>
      </DescriptionsInfo>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="close">关 闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="MasterChangeApprovalInfoDialog">
import { computed, ref } from 'vue'
import { requestApprovalStatusOptions } from '../utils/requestDetail'

const props = defineProps({
  modelValue: Boolean,
  row: { type: Object, default: null },
  approvalStatus: { type: String, default: '-' },
  changeType: { type: String, default: '-' },
  approvalStatusOptions: { type: Array, default: () => [] }
})

const statusOptions = computed(() => requestApprovalStatusOptions(props.approvalStatusOptions))

const infoItems = computed(() => [
  { label: '申请编号', key: 'MASTER_APPROVAL_REQUEST_NO' },
  { label: '审批状态', slot: 'approvalStatus' },
  { label: '变更类型', value: props.changeType },
  { label: '主数据ID', key: 'ID' }
])

const emit = defineEmits(['update:modelValue'])
const dialogContainer = ref(null)

function close() {
  emit('update:modelValue', false)
}

function hasValue(value) {
  return value !== undefined && value !== null && value !== ''
}
</script>
