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

<script setup lang="ts">
import { useFlowStore } from '../../../stores/flow';

defineProps<{
  formPerm: Record<string, string>;
}>();
const flowStore = useFlowStore();
const permissions = [
  { value: 'R', label: '只读' },
  { value: 'E', label: '编辑' },
  { value: 'H', label: '隐藏' },
];
</script>

<template>
  <table class="field-permissions" aria-label="表单权限">
    <colgroup><col /><col class="setting-column" /></colgroup>
    <thead>
      <tr><th scope="col">表单字段</th><th scope="col">权限设置</th></tr>
    </thead>
    <tbody>
      <tr v-for="field in flowStore.step2" :key="field.id">
        <td>{{ field.name }}<span v-if="field.required" class="required-mark"> *</span></td>
        <td>
          <el-select v-model="formPerm[field.id]" :aria-label="`${field.name}权限设置`" placeholder="请选择权限">
            <el-option v-for="option in permissions" :key="option.value" :label="option.label" :value="option.value" />
          </el-select>
        </td>
      </tr>
      <tr v-if="!flowStore.step2.length"><td colspan="2"><el-empty description="暂无表单" /></td></tr>
    </tbody>
  </table>
</template>

<style scoped>
.field-permissions {
  width: 100%;
  table-layout: fixed;
  border-collapse: collapse;
  text-align: left;
}
.setting-column { width: var(--form-permission-setting-width, 43%); }
.field-permissions th { padding: 6px 8px; background: var(--el-fill-color-light); font-weight: 600; }
.field-permissions td { padding: 9px 8px; border-bottom: 1px solid var(--el-border-color-lighter); overflow-wrap: anywhere; }
.field-permissions tbody tr:nth-child(even) { background: var(--el-fill-color-lighter); }
.field-permissions .el-select { width: 100%; }
.required-mark { color: var(--el-color-danger); }
</style>
