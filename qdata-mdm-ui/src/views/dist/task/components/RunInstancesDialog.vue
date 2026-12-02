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
  <el-dialog v-if="appendTo" v-model="visibleDialog" class="medium-dialog run-instances-dialog" :title="title"
             draggable destroy-on-close append-to-body :append-to="appendTo">
    <RunInstances v-if="visibleDialog && data.id != null" :task-id="data.id" :task-name="data.name || ''" :append-to="appendTo" />
    <template #footer>
      <div class="dialog-footer-right">
        <el-button @click="visibleDialog = false">关闭</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed } from 'vue';
import RunInstances from './RunInstances.vue';

// 列表页只负责传入任务和控制弹窗开关。
const props = defineProps({
  visible: { type: Boolean, default: false },
  title: { type: String, default: '任务实例' },
  data: { type: Object, default: () => ({}) },
  appendTo: { type: [Object, String], default: 'body' }
});
const emit = defineEmits(['update:visible']);
const visibleDialog = computed({
  get: () => props.visible,
  set: value => emit('update:visible', value)
});
</script>

<style scoped>
.run-instances-dialog :deep(.el-dialog__body) {
  padding: 20px 40px;
}

.run-instances-dialog :deep(.el-dialog__footer) {
  padding: 15px 20px;
}

.dialog-footer-right {
  text-align: right;
}
</style>
