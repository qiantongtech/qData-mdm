<script setup>
import { computed } from 'vue';
import { useUserDirectory } from '@/store/system/userDirectory';
import { checkPermi } from '@/utils/permission';

const props = defineProps({
  modelName: String,
  modelCode: String,
  applicantName: String,
  applicantPhone: String,
  applicantId: [String, Number],
  additionalFields: { type: Array, default: () => [] },
  description: String,
});

const directory = props.applicantId != null && checkPermi(['system:user:list']) ? useUserDirectory() : null;
const model = computed(() => props.modelName && props.modelCode
  ? `${props.modelName}（${props.modelCode}）`
  : props.modelName || props.modelCode || '—');
const applicant = computed(() => [
  props.applicantName || directory?.getResponsibleName(props.applicantId),
  props.applicantPhone || directory?.getResponsiblePhone(props.applicantId),
].filter(Boolean).join(' / ') || '—');

const fields = computed(() => [
  { label: '主数据模型', value: model.value },
  { label: '申请人', value: applicant.value },
  ...props.additionalFields,
]);

function singleLine(value) {
  return String(value ?? '—').replace(/\s*[\r\n]+\s*/g, ' ');
}
</script>

<template>
  <el-form class="application-info column-form row-full" label-position="left" label-width="90px" @submit.prevent>
    <div class="h2-title row-full">申请信息</div>
    <div class="application-fields row-full">
      <qt-form-item v-for="field in fields" :key="field.label" :label="field.label" :title="field.value">
        <el-input :model-value="singleLine(field.value)" disabled />
      </qt-form-item>
    </div>
    <qt-form-item v-if="description !== undefined" label="申请说明" class="row-full" :title="description">
      <el-input :model-value="description || '-'" type="textarea" :rows="3" resize="none" disabled />
    </qt-form-item>
  </el-form>
</template>

<style scoped>
.application-info {
  row-gap: 12px;
  margin-bottom: 16px;
}

.application-fields {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(min(100%, 230px), 1fr));
  gap: 12px 24px;
}

.application-fields :deep(.el-input.is-disabled) {
  --el-disabled-text-color: var(--el-text-color-regular);
}
</style>
