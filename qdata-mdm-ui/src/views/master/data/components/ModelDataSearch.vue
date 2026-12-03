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
  <qt-search-bar :items="items" :config="{ form: { disabled } }" :params="params" :table-ref="tableRef"
                 @query="prepareQuery" @reset="resetQuery" />
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  params: { type: Object, required: true },
  tableRef: Object,
  sourceSystemSelect: { type: Object, required: true },
  approvalStatusOptions: { type: Array, required: true },
  disabled: Boolean
})

const items = computed(() => [
  { label: '数据名称', prop: 'name', component: { is: 'input', placeholder: '请输入数据名称' } },
  { label: '来源系统', prop: 'sourceSystem', component: props.sourceSystemSelect },
  { label: '状态', prop: 'approvalStatus', component: { is: 'select', options: props.approvalStatusOptions } }
])

function prepareQuery() {
  for (const { prop } of items.value) {
    props.params[prop] = String(props.params[prop] ?? '').trim() || undefined
  }
  if ('pageNum' in props.params) props.params.pageNum = 1
}

function resetQuery() {
  for (const { prop } of items.value) props.params[prop] = undefined
  if ('pageNum' in props.params) props.params.pageNum = 1
}
</script>
