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
  <div class="column-form row-full task-schedule">
    <div class="h2-titles schedule-title">
      调度配置
      <span>选择自动调度后，可按每天、每小时等周期运行任务。</span>
    </div>
    <el-form-item label="执行方式" :prop="modeProp" required>
      <el-radio-group v-model="mode">
        <el-radio :value="manualValue">手动执行</el-radio>
        <el-radio :value="scheduledValue">自动调度</el-radio>
      </el-radio-group>
    </el-form-item>
    <template v-if="mode === scheduledValue">
      <el-form-item label="调度配置方式">
        <el-radio-group model-value="CUSTOM">
          <el-radio value="EXISTING" disabled>选择已有调度</el-radio>
          <el-radio value="CUSTOM">自定义配置</el-radio>
        </el-radio-group>
      </el-form-item>
      <qt-form-item label="调度周期" :prop="expressionProp" required tip="定义任务自动触发的时间和频率">
        <el-input
          :model-value="editingCron ? expression : scheduleDescription"
          :maxlength="maxlength"
          placeholder="请配置调度周期"
          @focus="editingCron = true"
          @blur="editingCron = false"
          @input="expression = $event"
        >
          <template #append>
            <el-button type="primary" @click="dialogVisible = true">配置</el-button>
          </template>
        </el-input>
      </qt-form-item>
      <el-dialog
        v-model="dialogVisible"
        title="Cron 表达式生成器"
        width="860px"
        append-to-body
        destroy-on-close
      >
        <crontab
          :expression="cronValue"
          @hide="dialogVisible = false"
          @fill="expression = $event.trim()"
        />
      </el-dialog>
    </template>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue';
import Crontab from '@/components/Crontab/index.vue';
import { cronToZh } from '@/utils/cronUtils';

defineProps({
  modeProp: { type: String, default: undefined },
  expressionProp: { type: String, default: undefined },
  manualValue: { type: String, default: 'MANUAL' },
  scheduledValue: { type: String, default: 'SCHEDULED' },
  maxlength: { type: Number, default: 120 }
});

const mode = defineModel('mode', { type: String, required: true });
const expression = defineModel('expression', { type: String });
const editingCron = ref(false);
const dialogVisible = ref(false);

// 旧版质量任务可能保存的是周期文本，保留原文，不传给 Cron 生成器。
const cronValue = computed(() => {
  const value = expression.value?.trim() || '';
  return [6, 7].includes(value.split(/\s+/).length) ? value : '';
});
const scheduleDescription = computed(() =>
  cronValue.value
    ? cronToZh(cronValue.value).replace(/^在(\d{2}:\d{2}(?::\d{2})?) 执行$/, '每天 $1 执行')
    : expression.value,
);
</script>

<style scoped lang="scss">
@use "element-plus/theme-chalk/src/common/var" as element;

.task-schedule {
  min-width: 0;
  grid-template-columns: repeat(2, minmax(0, 1fr));

  @media (max-width: element.$md) {
    grid-template-columns: minmax(0, 1fr);
  }
}

.schedule-title {
  grid-column: 1 / -1;
  margin-bottom: 0;
  align-items: baseline;
  white-space: nowrap;

  &::before {
    align-self: center;
    flex-shrink: 0;
  }

  span {
    margin-left: var(--qt-space-3);
    font-size: var(--qt-font-size-small);
    color: var(--qt-text-secondary);
    font-weight: normal;
    line-height: 1.5;
    white-space: normal;
  }
}

.task-schedule :deep(.el-input-group__append) {
  padding: 0;
}

.task-schedule :deep(.el-input-group__append .el-button) {
  margin: 0;
  border: 0;
  border-radius: 0;
  color: var(--qt-text-inverse);
  background-color: var(--qt-primary);
}
</style>
