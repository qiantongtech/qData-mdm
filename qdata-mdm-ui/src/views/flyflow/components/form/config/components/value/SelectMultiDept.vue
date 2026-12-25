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
import { computed } from 'vue';
import DepartmentTreeSelect from '../../../../orgselect/departmentTreeSelect.vue';

const props = defineProps({
	valueConfig: { type: Object, required: true },
	placeholder: String
});

const defaultValue = computed({
	get: () => props.valueConfig.value ?? [],
	set: value => { props.valueConfig.value = value; }
});
</script>

<template>
	<department-tree-select v-model="defaultValue" multiple :placeholder="placeholder" />
</template>
