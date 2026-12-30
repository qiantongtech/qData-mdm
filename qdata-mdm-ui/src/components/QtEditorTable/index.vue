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
  <div>
    <div v-if="title" class="h2-titles">{{ title }}</div>
    <div v-if="$slots.actions" class="justify-between mb15">
      <div><slot name="actions" /></div>
    </div>
    <slot name="tabs" />
    <slot name="message" />
    <qt-wrap v-if="showTable" :columns="columns" :table-ref="tableRef" :config="tableConfig" class="mt10">
      <qt-table ref="tableRef" :columns="columns" :config="tableConfig" :func="func" :params="params">
        <template v-for="name in columnSlots" :key="name" #[name]="scope">
          <slot :name="name" v-bind="scope" />
        </template>
      </qt-table>
    </qt-wrap>
  </div>
</template>

<script setup name="QtEditorTable">
import { computed, ref, useSlots } from 'vue'
import { merge } from 'lodash-es'
import QtWrap from '@/components/QtWrap/index.vue'
import QtTable from '@/components/QtTable/index.vue'

const props = defineProps({
  title: { type: String, default: '' },
  columns: { type: Array, default: () => [] },
  config: { type: Object, default: () => ({}) },
  func: { type: Function, required: true },
  params: { type: Object, default: () => ({}) },
  showTable: { type: Boolean, default: true }
})
const slots = useSlots()
const tableRef = ref(null)
const columnSlots = computed(() => Object.keys(slots).filter(name =>
  !['actions', 'tabs', 'message'].includes(name)))
const tableConfig = computed(() => merge({}, {
  fullContent: false,
  notPagination: true,
  actions: { show: false, table: { show: false, search: false, refresh: false, columns: false } },
  table: {
    class: 'field-design-table',
    stripe: true,
    height: 400,
    rowStyle: { height: '48px' },
    scrollbarAlwaysOn: false
  }
}, props.config))

defineExpose({ getList: (...args) => tableRef.value?.getList(...args) })
</script>
