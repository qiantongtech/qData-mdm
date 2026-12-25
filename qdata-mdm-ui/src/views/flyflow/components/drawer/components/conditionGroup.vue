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
  <div class="condition-groups" :class="{ compact }">
    <el-radio-group v-if="data.conditionList.length > 1" v-model="data.mode" aria-label="条件组之间的关系">
      <el-radio :value="true">满足全部条件组</el-radio>
      <el-radio :value="false">满足任一条件组</el-radio>
    </el-radio-group>
    <el-card v-for="(group, i) in data.conditionList" :key="i" class="condition-card" :shadow="compact ? 'never' : 'always'">
      <template #header>
        <div class="card-header">
          <span>条件组{{ i + 1 }}</span>
          <el-button v-if="compact || allowEmpty || data.conditionList.length > 1" text :icon="Delete" class="remove"
                     :disabled="!allowEmpty && data.conditionList.length === 1" aria-label="删除条件组"
                     @click="data.conditionList.splice(i, 1)" />
        </div>
      </template>
      <el-radio-group v-if="compact || group.conditionList.length > 1" v-model="group.mode" :aria-label="`条件组${i + 1}内的关系`">
        <el-radio :value="true">满足全部条件</el-radio>
        <el-radio :value="false">满足任一条件</el-radio>
      </el-radio-group>
      <div v-for="(rule, j) in group.conditionList" :key="j" class="condition-row">
        <span class="join-word">{{ j === 0 ? '当' : group.mode ? '且' : '或' }}</span>
        <condition :above-form-id="aboveFormId" :condition="rule" :compact="compact" />
        <el-button v-if="compact || group.conditionList.length > 1" text :icon="Delete" class="remove"
                   :disabled="group.conditionList.length === 1" aria-label="删除条件" @click="group.conditionList.splice(j, 1)" />
      </div>
      <el-button :type="compact ? 'primary' : 'success'" link :icon="Plus" @click="group.conditionList.push({})">添加条件</el-button>
    </el-card>
    <el-button type="primary" link :icon="Plus" @click="data.conditionList.push({ mode: true, conditionList: [{}] })">添加条件组</el-button>
  </div>
</template>

<script setup>
import Condition from './condition.vue';
import { Delete, Plus } from '@element-plus/icons-vue';

defineProps({
  data: { type: Object, required: true },
  aboveFormId: { type: String, default: '' },
  allowEmpty: Boolean,
  compact: Boolean,
});
</script>

<style scoped>
.condition-groups { display: grid; gap: 12px; }
.condition-groups > .el-button { justify-self: start; }
.card-header { display: flex; align-items: center; justify-content: space-between; }
.condition-row { margin-bottom: 10px; }
.compact .condition-card { border-radius: 0; }
.compact .condition-card :deep(.el-card__header) { padding: 6px 10px; background: var(--el-fill-color-light); }
.compact .condition-card :deep(.el-card__body) { padding: 8px 10px 10px; }
.compact .el-radio-group { gap: 2px 12px; }
.compact .el-radio { margin: 0; min-height: 26px; height: auto; }
.compact .el-radio :deep(.el-radio__label) { padding-left: 5px; }
.compact .condition-row { display: grid; grid-template-columns: auto minmax(0, 1fr) auto; align-items: start; gap: 5px; margin: 8px 0; }
.compact .join-word { line-height: 32px; }
.compact .remove { width: 20px; padding: 0; margin: 0; color: var(--el-color-danger); }
.compact .remove:disabled { color: var(--el-color-danger-light-5); }
.compact .card-header .remove { height: 22px; }
</style>
