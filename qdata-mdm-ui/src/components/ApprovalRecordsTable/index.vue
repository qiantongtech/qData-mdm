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
    <div class="flex-center">
      <qt-search-bar class="flex-1 overflow-hidden" :items="searchItems" :params="tableStore.params"
                     @query="search" @reset="search"
      />
      <div>
        <qt-wrap :columns="tableStore.columns" :config="tableStore.config" :table-ref="toolbarRef"/>
      </div>
    </div>
    <qt-table ref="tableRef" v-bind="tableStore">
      <template #requestNo="{ row }">{{ row.processInstanceId || row.requestNo || '—' }}</template>
      <template #changeType="{ row }">
        <dict-tag :value="row.changeType" :options="changeTypeOptions"/>
      </template>
      <template #applicant="{ row }">
        <div class="flex-column overflow-hidden">
          <span class="text-ellipsis" :title="row.applicantName">{{ row.applicantName || '—' }}</span>
          <span class="desc-text">{{ row.applicantPhone || getPhone?.(row.applicantId) }}</span>
        </div>
      </template>
      <template #time="{ row, column_data }">{{ parseTime(row[column_data.prop]) || '—' }}</template>
      <template #currentNode="{ row }">
        <div class="text-ellipsis" :title="row.currentNode">{{ row.currentNode || '—' }}</div>
      </template>
      <template #approvalStatus="{ row }">
        <dict-tag :value="row.approvalStatus" :options="approvalStatusOptions"/>
      </template>
      <template #opinion="{ row }">{{ row.opinion || '—' }}</template>
      <template #action="{ row }">
        <el-button v-if="row.viewable !== false" link type="primary" icon="View" @click="emit('detail', row)">详情
        </el-button>
        <span v-else>—</span>
      </template>
      <template #empty-description>
        <p>{{ failed ? '审批记录加载失败，请稍后重试。' : '暂无记录' }}</p>
      </template>
    </qt-table>
  </div>
</template>

<script setup>
import {computed, reactive, ref} from 'vue'
import {parseTime} from '@/utils/anivia'

const props = defineProps({
  // 各业务按筛选和排序条件返回当前页 rows 和总数 total，表格统一计算跨页序号。
  queryPage: {type: Function, required: true},
  changeTypeOptions: {type: Array, required: true},
  approvalStatusOptions: {type: Array, required: true},
  showOpinion: Boolean,
  getPhone: {type: Function, default: null},
  refresh: {type: Function, default: null}
})
const emit = defineEmits(['detail'])
const tableRef = ref()
// 有本地缓存时由业务页先清缓存再查询，否则直接刷新当前表格。
const toolbarRef = computed(() => props.refresh ? {getList: props.refresh} : tableRef.value)
const failed = ref(false)
const searchItems = computed(() => [
  {label: '申请编号', prop: 'requestNo', component: {is: 'input', maxlength: 100}},
  {label: '操作类型', prop: 'changeType', component: {is: 'select', options: props.changeTypeOptions}},
  {label: '审批状态', prop: 'approvalStatus', component: {is: 'select', options: props.approvalStatusOptions}}
])
const tableStore = reactive({
  config: {
    fullContent: false,
    actions: {table: {search: false}},
    table: {rowKey: row => row.processInstanceId ?? row.requestId, stripe: true},
    pagination: {notAutoScroll: true}
  },
  columns: [
    {label: '编号', prop: 'index', width: 76, sortable: 'custom'},
    {label: '申请编号', prop: 'requestNo', minWidth: 214, align: 'left', slot: 'requestNo', showOverflowTooltip: true},
    {label: '操作类型', prop: 'changeType', minWidth: 98, align: 'left', slot: 'changeType'},
    {
      label: '提交人',
      prop: 'applicantName',
      minWidth: 152,
      align: 'left',
      slot: 'applicant',
      showOverflowTooltip: false
    },
    {label: '提交时间', prop: 'submitTime', minWidth: 156, align: 'left', slot: 'time', sortable: 'custom'},
    {label: '完成时间', prop: 'finishTime', minWidth: 156, align: 'left', slot: 'time', sortable: 'custom'},
    {
      label: '当前节点',
      prop: 'currentNode',
      minWidth: props.showOpinion ? 100 : 80,
      align: 'left',
      slot: 'currentNode'
    },
    {label: '审批状态', prop: 'approvalStatus', minWidth: 84, slot: 'approvalStatus'},
    ...(props.showOpinion ? [
      {label: '审批意见', prop: 'opinion', slot: 'opinion', minWidth: 130, align: 'left', showOverflowTooltip: true}
    ] : []),
    {label: '操作', prop: 'action', width: 80, slot: 'action', fixed: 'right'}
  ],
  params: {requestNo: '', changeType: undefined, approvalStatus: undefined},
  func: loadRecords
})

function search() {
  tableRef.value.resetQuery()
}

defineExpose({search})

// 快速切换筛选条件时，过期请求的失败不能覆盖最新查询的状态。
let latestRequest = 0

async function loadRecords(params) {
  const version = ++latestRequest
  failed.value = false
  try {
    const data = await props.queryPage(params)
    // 序号按筛选后的全部记录计算，倒序时从总条数向前编号。
    const offset = (params.pageNum - 1) * params.pageSize
    const reverse = params.orderByColumn === 'index' && params.isAsc === 'descending'
    const rows = data.rows.map((row, index) => ({
      ...row, index: reverse ? data.total - offset - index : offset + index + 1
    }))
    return {data: {rows, total: data.total}}
  } catch (error) {
    if (version === latestRequest) failed.value = true
    throw error
  }
}

</script>
