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
  <ImageUpload
      :model-value="modelValue"
      class="model-icon-upload"
      :class="{ 'model-icon-upload--default': !modelValue }"
      :style="{ '--model-default-icon': defaultIconBackground }"
      :title="!modelValue ? '点击上传图标' : undefined"
      :limit="1"
      :file-size="5"
      :file-type="['png', 'jpg', 'jpeg']"
      :is-show-tip="false"
      @update:model-value="$emit('update:modelValue', $event)"
  />
</template>

<script setup name="ModelIconUpload">
import {computed} from 'vue';
import ImageUpload from '@/components/ImageUpload/index.vue';
import {getDefaultModelIcon} from '@/utils/imageUrl';

const props = defineProps({
  modelValue: {type: String, default: ''},
  type: {type: String, default: ''},
  isSubModel: {type: Boolean, default: false},
});
defineEmits(['update:modelValue']);
// 没上传图片时跟随类型切换默认图标；默认图标不写入 modelValue，避免当成自定义图片保存。
const defaultIconBackground = computed(() => `url("${getDefaultModelIcon(props.type, props.isSubModel)}")`);
</script>

<style scoped lang="scss">
.model-icon-upload {
  line-height: 1;

  :deep(.el-upload--picture-card),
  :deep(.el-upload-list--picture-card .el-upload-list__item) {
    width: var(--model-icon-card-size, 48px) !important;
    height: var(--model-icon-card-size, 48px) !important;
    line-height: var(--model-icon-card-size, 48px) !important;
  }

  :deep(.avatar-uploader-icon) {
    font-size: 18px;
  }

  &.model-icon-upload--default {
    // 空上传框直接展示默认图标，鼠标移上去才出现加号，仍可点击上传。
    :deep(.el-upload--picture-card) {
      position: relative;
      border: 0;
      background: transparent var(--model-default-icon) center / 32px 32px no-repeat !important;

      &::after {
        content: '+';
        position: absolute;
        inset: var(--model-icon-overlay-inset, 8px);
        display: grid;
        place-items: center;
        border-radius: 4px;
        color: #fff;
        background: rgba(0, 0, 0, 0.5);
        font-size: 22px;
        line-height: 1;
        opacity: 0;
        pointer-events: none;
      }

      &:hover::after,
      &:focus-within::after {
        opacity: 1;
      }
    }

    :deep(.avatar-uploader-icon) {
      visibility: hidden;
    }
  }
}
</style>
