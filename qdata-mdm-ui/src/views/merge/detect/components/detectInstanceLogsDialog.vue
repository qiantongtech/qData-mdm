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

<!--
  按游标读取重复检测过程日志，提供搜索、手动刷新和下载。
  @prop taskId 检测任务编号。
  @prop taskNo 检测任务编号文本。
  @author chentangwen
-->
<template>
  <el-dialog
    v-if="dialogTarget"
    v-model="visible"
    title="查看日志"
    append-to-body
    :append-to="dialogTarget"
    draggable
    destroy-on-close
    @closed="handleClosed"
    class="medium-dialog run-log-dialog detect-instance-logs-dialog"
  >
    <div v-if="selectedRun" class="log-dialog-container">
      <detail-info :data="runInfo" :items="detailItems" mode="free">
        <template #statusSlot="{ data }">
          <status-tag :status="data.status" />
        </template>
      </detail-info>
      <RunLogToolbar v-model="searchKeyword" :loading="loading"
                     @download="download()" @refresh="loadLogs()" @search="handleSearch" />
      <el-alert
        v-if="loadError"
        title="日志加载失败，请点击刷新重试"
        type="error"
        :closable="false"
      />
      <div ref="logContentRef" v-loading="loading && logs.length === 0" class="log-content" @scroll="handleLogScroll">
        <div
          v-for="(log, index) in filteredLogs"
          :key="log.eventSeq"
          class="log-row"
          :class="getLogLevelClass(log.logLevel)"
        >
          <span class="log-line-number">{{ index + 1 }}</span>
          <span class="log-time-text">【{{ formatTime(log.logTime) }}】</span>
          <span v-if="log.stage" class="log-stage-text">{{ log.stage }}</span>
          <span class="log-level-text">{{ log.logLevel }}</span>
          <span class="log-content-text"><span v-for="(part, partIndex) in highlightParts(log.message)" :key="partIndex" :class="{ highlight: part.match }">{{ part.text }}</span></span>
        </div>
        <div v-if="!loading && filteredLogs.length === 0" class="log-empty">暂无过程日志记录</div>
      </div>
    </div>
    <template #footer><div class="log-footer"><el-button @click="visible = false">关闭</el-button></div></template>
  </el-dialog>
</template>

<script setup>
import { computed, getCurrentInstance, nextTick, onActivated, onBeforeUnmount, onDeactivated, onMounted, ref } from 'vue'

import { useDict } from '@/utils/dict'
import RunLogToolbar from '@/components/RunLog/Toolbar.vue'
import DetailInfo from '@/components/DetailInfo/index.vue'
import StatusTag from '@/components/StatusTag/index.vue'
import { getMergeDetectRunLogs } from '@/api/merge/detect'

const { merge_task_status: TASK_STATUS_OPTIONS } = useDict('merge_task_status')
const props = defineProps({
  taskId: { type: [String, Number], default: undefined },
  taskNo: { type: String, default: '' },
})
const { proxy } = getCurrentInstance()
const dialogTarget = ref()
const visible = ref(false)
const selectedRun = ref(null)
const loading = ref(false)
const loadError = ref(false)
const searchKeyword = ref('')
const logContentRef = ref()
const logs = ref([])
let requestVersion = 0
let afterSeq = 0
let shouldAutoScroll = true
let active = true

const isRunning = computed(() => String(selectedRun.value?.status) === '1')
const runInfo = computed(() => ({
  ...selectedRun.value,
  taskNo: props.taskNo || '-',
  runDuration: formatDuration(selectedRun.value),
}))
const detailItems = computed(() => [
  { label: '检测任务编号', key: 'taskNo' },
  { label: '执行编号', key: 'instanceNo' },
  { label: '执行状态', key: 'status', slot: 'statusSlot' },
  { label: '开始时间', key: 'startTime', type: 'time', className: 'mt2 mb2' },
  { label: '已运行', key: 'runDuration', className: 'mt2 mb2' },
  { label: isRunning.value ? '待检测数据' : '实际检测数据', key: 'sourceCount' },
  { label: '历史比对数据', key: 'historySourceCount' },
  { label: isRunning.value ? '已保存候选组' : '候选对象组', key: 'groupCount' },
  { label: isRunning.value ? '已保存单条组' : '单条对象组', key: 'singleCount' },
  ...(selectedRun.value?.errorMessage ? [{ label: '错误原因', key: 'errorMessage' }] : []),
])
const filteredLogs = computed(() => {
  const keyword = searchKeyword.value.trim().toLowerCase()
  return logs.value.filter(log => !keyword || formatLog(log).toLowerCase().includes(keyword))
})

/** 打开指定实例并从头增量读取，切换实例时丢弃旧响应。 */
function open(row) {
  requestVersion++
  afterSeq = 0
  shouldAutoScroll = true
  loading.value = false
  selectedRun.value = row
  logs.value = []
  visible.value = true
  loadError.value = false
  searchKeyword.value = ''
  loadLogs()
}

/** 使用字典显示实例状态，兼容现有状态编码。 */
function statusLabel(value) {
  return { '1': '运行中', '4': '成功', '2': '失败' }[String(value)]
    || TASK_STATUS_OPTIONS.value?.find(item => String(item.value) === String(value))?.label || '-'
}

/** 按平台时间格式化日志时间。 */
function formatTime(value) {
  return value ? proxy.parseTime(value, '{y}-{m}-{d} {h}:{i}:{s}') : '-'
}

/** 计算运行时长，运行中使用当前时间。 */
function formatDuration(row) {
  if (!row?.startTime) return '-'
  const start = new Date(String(row.startTime).replace(' ', 'T')).getTime()
  const end = row.endTime ? new Date(String(row.endTime).replace(' ', 'T')).getTime() : Date.now()
  if (!Number.isFinite(start) || !Number.isFinite(end) || end < start) return '-'
  const seconds = Math.floor((end - start) / 1000)
  if (seconds < 60) return `${seconds}秒`
  if (seconds < 3600) return `${Math.floor(seconds / 60)}分${seconds % 60}秒`
  return `${Math.floor(seconds / 3600)}时${Math.floor(seconds % 3600 / 60)}分`
}

/** 搜索、下载使用相同的时间、阶段、级别和正文。 */
function formatLog(row) {
  return `${formatTime(row.logTime)} [${row.stage || '-'}] [${row.logLevel}] ${row.message || ''}`
}

/** 旧实例没有过程日志时仅展示明确标记的最终摘要，不伪造历史过程。 */
function legacySummary(row) {
  return [
    '该实例未记录过程日志，以下为最终结果摘要',
    `执行状态：${statusLabel(row.status)}；检测数据：${row.sourceCount ?? '-'} 条；历史比对数据：${row.historySourceCount ?? '-'} 条`,
    `候选对象组：${row.groupCount ?? '-'} 组；单条对象组：${row.singleCount ?? '-'} 组；失败原因：${row.errorMessage || '-'}`,
  ].map((message, index) => ({ eventSeq: -(index + 1), logTime: row.endTime || row.startTime, stage: 'SUMMARY', logLevel: 'INFO', message }))
}

/** 固定本轮上界，追加日志而不覆盖已有内容，避免持续产生日志导致读取不结束。 */
async function loadLogs(version = requestVersion) {
  if (!visible.value || !selectedRun.value || props.taskId == null || loading.value || !active) return
  loading.value = true
  let upperSeq
  try {
    let hasMore = true
    while (hasMore) {
      const { data } = await getMergeDetectRunLogs(props.taskId, selectedRun.value.id, afterSeq)
      if (version !== requestVersion) return
      upperSeq ??= data.lastSeq
      // 分页期间任务结束时，补齐已归档的最后一批日志。
      if (String(data.run.status) !== '1') upperSeq = data.lastSeq
      selectedRun.value = data.run
      const page = data.logs.filter(row => row.eventSeq > afterSeq && row.eventSeq <= upperSeq)
      logs.value.push(...page)
      if (logs.value.length > 2000) logs.value.splice(0, logs.value.length - 2000)
      const previousSeq = afterSeq
      afterSeq = Math.min(data.nextSeq, upperSeq)
      hasMore = data.hasMore && afterSeq < upperSeq && afterSeq > previousSeq
    }
    loadError.value = false
    if (!isRunning.value && logs.value.length === 0) logs.value = legacySummary(selectedRun.value)
    await nextTick()
    if (version !== requestVersion) return
    if (shouldAutoScroll && !searchKeyword.value && logContentRef.value) {
      logContentRef.value.scrollTop = logContentRef.value.scrollHeight
    }
  } catch {
    if (version === requestVersion) loadError.value = true
  } finally {
    if (version === requestVersion) loading.value = false
  }
}

/** 用户向上翻阅时暂停自动滚动。 */
function handleLogScroll() {
  const el = logContentRef.value
  shouldAutoScroll = !el || el.scrollHeight - el.scrollTop - el.clientHeight <= 20
}

/** 搜索后把视口移动到顶部。 */
function handleSearch() {
  if (logContentRef.value) logContentRef.value.scrollTop = 0
}

/** 按下载开始时的日志上界导出全部过程，不受页面保留条数限制。 */
async function download(row = selectedRun.value) {
  if (!row || props.taskId == null) return
  const taskId = props.taskId
  const records = []
  let cursor = 0
  let upperSeq
  let run = row
  try {
    let hasMore = true
    while (hasMore) {
      const { data } = await getMergeDetectRunLogs(taskId, row.id, cursor)
      upperSeq ??= data.lastSeq
      run = data.run
      records.push(...data.logs.filter(log => log.eventSeq > cursor && log.eventSeq <= upperSeq).map(formatLog))
      const previousSeq = cursor
      cursor = Math.min(data.nextSeq, upperSeq)
      hasMore = data.hasMore && cursor < upperSeq && cursor > previousSeq
    }
    if (!records.length && String(run.status) !== '1') records.push(...legacySummary(run).map(formatLog))
    const content = [
      `执行编号：${run.instanceNo || run.id || '-'}`,
      `执行状态：${statusLabel(run.status)}`,
      `开始时间：${formatTime(run.startTime)}`,
      `结束时间：${formatTime(run.endTime)}`,
      '',
      ...records,
    ].join('\n')
    proxy.downloadContent(content, `${run.instanceNo || run.id || '重复检测'}_日志.log`)
  } catch {
    proxy.$modal.msgWarning('执行日志下载失败，请稍后重试')
  }
}

/** 按字面关键词拆分正文，保持纯文本渲染并高亮搜索结果。 */
function highlightParts(message) {
  const text = String(message || '')
  const keyword = searchKeyword.value.trim().toLowerCase()
  if (!keyword) return [{ text, match: false }]
  const parts = []
  const lowerText = text.toLowerCase()
  let start = 0
  let index = lowerText.indexOf(keyword)
  while (index >= 0) {
    parts.push({ text: text.slice(start, index), match: false })
    parts.push({ text: text.slice(index, index + keyword.length), match: true })
    start = index + keyword.length
    index = lowerText.indexOf(keyword, start)
  }
  parts.push({ text: text.slice(start), match: false })
  return parts
}

/** 根据级别显示日志颜色。 */
function getLogLevelClass(level) {
  return { ERROR: 'error', WARN: 'warn', INFO: 'info', DEBUG: 'debug' }[level] || 'info'
}

/** 关闭后丢弃尚未返回的请求。 */
function handleClosed() {
  requestVersion++
  selectedRun.value = null
  logs.value = []
  loading.value = false
}

onMounted(() => {
  dialogTarget.value = document.querySelector('.app-container')
})
onActivated(() => { active = true })
onDeactivated(() => {
  active = false
  requestVersion++
  loading.value = false
})
onBeforeUnmount(handleClosed)

defineExpose({ open, download })
</script>

<style scoped lang="scss" src="@/components/RunLog/dialog.scss"></style>
<style scoped>
.detect-instance-logs-dialog {
  max-width: calc(100vw - 40px);
}

</style>
