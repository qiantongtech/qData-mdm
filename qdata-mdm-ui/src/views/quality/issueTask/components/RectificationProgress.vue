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
  <div v-if="progress.label !== '-'" class="rectification-progress flex-center">
    <div
      class="rectification-progress__bar"
      :class="{ 'rectification-progress__bar--zero': progress.percentage === 0 }"
    >
      <el-progress
        :percentage="progress.percentage"
        :stroke-width="14"
        :color="progress.percentage === 100 ? 'var(--qt-status-success)' : 'var(--qt-element-fixed-primary-light-3)'"
        text-inside
      />
    </div>
    <span>{{ progress.label }}</span>
  </div>
  <span v-else>-</span>
</template>

<script setup>
defineProps({
  progress: {
    type: Object,
    required: true
  }
});
</script>

<style scoped>
.rectification-progress {
  gap: var(--qt-space-2);
  white-space: nowrap;
}

.rectification-progress__bar {
  --rectification-bar-width: 96px;
  position: relative;
  flex: 0 0 var(--rectification-bar-width);
  width: var(--rectification-bar-width);
}

.rectification-progress__bar .el-progress {
  width: 100%;
}

.rectification-progress :deep(.el-progress-bar__inner) {
  background-image: none;
  text-align: center;
}

.rectification-progress :deep(.el-progress-bar__innerText) {
  position: absolute;
  top: 50%;
  left: calc(var(--rectification-bar-width) / 2);
  margin: 0;
  transform: translate(-50%, -50%);
  font-size: 11px;
}

.rectification-progress__bar--zero :deep(.el-progress-bar__innerText) {
  color: var(--el-text-color-secondary);
}
</style>
