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
  <el-tabs class="model-data-tabs" :model-value="activeTab" @tab-change="$emit('change', $event)">
    <qt-tab-pane label="全部数据" name="all" />
    <qt-tab-pane v-for="status in ['1', '2', '3', '4']" :key="status" :name="status"
                 :label="selectDictLabel(statusOptions, status)" />
    <qt-tab-pane v-if="canViewApprovals" label="维护审批" name="approvals" />
  </el-tabs>
</template>

<script setup>
import { selectDictLabel } from '@/utils/anivia.js'

defineProps({
  activeTab: { type: String, required: true },
  statusOptions: { type: Array, required: true },
  canViewApprovals: Boolean
})
defineEmits(['change'])
</script>

<style scoped>
.model-data-tabs {
  width: 100%;
}
.model-data-tabs :deep(.el-tabs__header),
.model-data-tabs :deep(.el-tabs__nav-wrap) {
  margin-bottom: 0;
}
.model-data-tabs :deep(.el-tabs__nav-wrap::after) {
  display: none;
}
</style>
