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
  <div class="log-toolbar">
    <div class="log-actions">
      <el-button type="warning" size="small" :icon="Download" @click="$emit('download')">下载日志</el-button>
      <el-button size="small" :icon="Refresh" :loading="loading" @click="$emit('refresh')">刷新</el-button>
    </div>
    <el-input v-model="keyword" class="search-input" placeholder="搜索日志内容" clearable
              :prefix-icon="Search" @keyup.enter="$emit('search')" />
  </div>
</template>

<script setup>
import { Download, Refresh, Search } from '@element-plus/icons-vue';

const keyword = defineModel({ type: String, required: true });
defineProps({ loading: Boolean });
defineEmits(['download', 'refresh', 'search']);
</script>

<style scoped>
.log-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--qt-space-3);
}

.search-input {
  width: 300px;
}

.log-actions {
  display: flex;
  align-items: center;
}

.log-actions :deep(.el-button) {
  height: 28px;
}
</style>
