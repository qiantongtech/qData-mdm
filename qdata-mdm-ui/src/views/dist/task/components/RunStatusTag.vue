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
  <el-tag class="run-status-tag" :type="display.type" size="small" effect="light">
    <span class="run-status-tag__content">
      <el-icon :class="{ 'is-loading': status === 'RUNNING' }"><component :is="display.icon" /></el-icon>
      <span>{{ display.label }}</span>
    </span>
  </el-tag>
</template>

<script setup>
import { computed } from 'vue';
import { Clock, Loading, CircleCheckFilled, CircleCloseFilled } from '@element-plus/icons-vue';

// 沿用 Pro2 StatusTag 的图标加状态标签形式，适配分发实例状态。
const props = defineProps({
  status: { type: String, default: '' },
  successCount: { type: Number, default: 0 },
  failureCount: { type: Number, default: 0 }
});

const display = computed(() => {
  if (props.status === 'RUNNING') return { label: '运行中', type: 'primary', icon: Loading };
  if (props.status === 'SUCCESS') return { label: '成功', type: 'success', icon: CircleCheckFilled };
  if (['FAILED', 'FAILURE'].includes(props.status)) {
    return { label: props.successCount > 0 && props.failureCount > 0 ? '部分失败' : '失败', type: 'danger', icon: CircleCloseFilled };
  }
  return { label: '未运行', type: 'info', icon: Clock };
});
</script>

<style scoped>
.run-status-tag.el-tag {
  height: 24px;
  font-size: var(--qt-font-size-base) !important;
  font-weight: var(--qt-font-weight-regular);
}

.run-status-tag__content {
  display: inline-flex;
  align-items: center;
  gap: var(--qt-space-1);
  line-height: 20px;
}

.run-status-tag__content .el-icon {
  font-size: var(--qt-font-size-base);
}
</style>
