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
  <qt-wrap :columns="columns" :table-ref="tableActions" :config="wrapConfig" class="request-detail-table mb15">
    <template v-if="$slots['toolbar-left'] || (title && showTitle)" #actions-data>
      <slot name="toolbar-left">
        <div class="h2-titles">{{ title }}</div>
      </slot>
    </template>
    <div class="qt-table">
      <qt-table :columns="columns" :config="tableConfig" :func="loadRows" :events="tableEvents">
        <template v-for="name in Object.keys($slots).filter(name => name !== 'toolbar-left')" #[name]="scope">
          <slot :name="name" v-bind="scope" />
        </template>
      </qt-table>
      <div v-if="pagination && rows.length" class="qt-table--pagination">
        <Pagination
          class="request-detail-pagination"
          v-model:page="pageNum"
          v-model:limit="pageSize"
          :total="rows.length"
          :auto-scroll="false"
        />
      </div>
    </div>
  </qt-wrap>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import Pagination from '@/components/Pagination/index.vue'

const props = defineProps({
  title: { type: String, default: '' },
  rows: { type: Array, default: () => [] },
  columns: { type: Array, required: true },
  rowKey: { type: String, default: 'number' },
  plain: { type: Boolean, default: false },
  stripe: { type: Boolean, default: undefined },
  currentRowKey: { type: [String, Number], default: undefined },
  selectable: { type: Boolean, default: false },
  pagination: { type: Boolean, default: true },
  showTitle: { type: Boolean, default: true },
  showToolbar: { type: Boolean, default: true }
})
const emit = defineEmits(['select'])
const pageNum = ref(1)
const pageSize = ref(10)
const currentSort = ref({})
const numberCollator = new Intl.Collator('zh-CN', { numeric: true })
const sortedRows = computed(() => {
  const { prop, order } = currentSort.value
  if (!order || !props.columns.some(column => column.prop === prop && column.sortable)) return props.rows
  const direction = order === 'descending' ? -1 : 1
  // 编号可能是超过 JS 安全整数范围的 ID，按数字字符串比较，避免精度丢失。
  return [...props.rows].sort((left, right) => direction * numberCollator.compare(
    String(left[prop] ?? ''), String(right[prop] ?? '')
  ))
})
const tableEvents = { onSortChange: handleSortChange }
const tableActions = { getList: resetPage }
const wrapConfig = computed(() => ({ fullContent: false, actions: { show: props.showToolbar, table: { search: false } } }))
const tableConfig = computed(() => ({
  initResquest: false,
  notPagination: true,
  table: {
    // 申请快照已在本地，通过公共表格的 el-table 配置同步提供数据，避免加载遮罩闪烁。
    data: props.pagination
      ? sortedRows.value.slice((pageNum.value - 1) * pageSize.value, pageNum.value * pageSize.value)
      : sortedRows.value,
    border: !props.plain,
    stripe: props.stripe ?? !props.plain,
    rowKey: props.rowKey,
    highlightCurrentRow: props.selectable,
    currentRowKey: props.currentRowKey,
    onRowClick: row => { if (props.selectable) emit('select', row) }
  }
}))

async function loadRows() {
  return { data: sortedRows.value }
}

function handleSortChange(params) {
  currentSort.value = { prop: params.orderByColumn, order: params.isAsc }
  resetPage()
}

function resetPage() {
  pageNum.value = 1
}

watch([() => props.rows, pageSize], resetPage, { flush: 'sync' })
</script>

<style scoped lang="scss">
.request-detail-table:last-child {
  margin-bottom: 0;
}

.request-detail-pagination {
  height: auto;
  margin: 0;
  padding: 0 !important;

  :deep(.el-pagination) {
    position: static;
  }
}
</style>
