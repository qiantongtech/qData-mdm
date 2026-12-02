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
  <dict-tag :type="tagType">{{ value || '-' }}</dict-tag>
</template>

<script setup>
import {computed} from 'vue';

const props = defineProps({value: {type: String, default: ''}});

// 保留整改情况原文及处理人信息，列表和详情使用相同的状态配色。
const tagType = computed(() => ({
  '未下发': 'info',
  '未下发整改': 'info',
  '待处理': 'warning',
  '已下发': 'primary',
  '处理中': 'primary',
  '整改中': 'primary',
  '待验收': 'warning',
  '已完成': 'success',
  '已解决': 'success',
  '已关闭': 'info',
  '已取消': 'info'
})[String(props.value || '').split('·')[0].trim()] || 'info');
</script>
