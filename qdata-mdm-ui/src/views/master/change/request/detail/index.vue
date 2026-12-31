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
  <div ref="dialogContainer" class="app-container">
    <template v-if="canViewDetail && (detail || loading)">
      <DetailInfo
          :data="headerData"
          :header="headerConfig"
          :items="headerItems"
          :default-span="8"
          :gutter="2"
          mode="free"
          placeholder="-"
          time-format="{y}-{m}-{d} {h}:{i}:{s}"
          class="request-header"
          @back="returnToList"
      >
        <template #modelInfo>
          <div class="request-model-info">
            <div class="request-model-main">
              <img :src="getModelIcon(modelInfo)" alt="" class="request-info-icon"/>
              <span class="request-model-title" :title="modelTitle">{{ modelTitle }}</span>
              <dict-tag v-if="modelInfo.type" :options="model_type" :value="modelInfo.type" size="small"
                        type="primary"
/>
              <dict-tag v-if="modelInfo.releaseVersion?.versionNo" :options="model_status"
                        :value="modelInfo.version?.status" :label="modelInfo.releaseVersion.versionNo" size="small"
              />
            </div>
          </div>
        </template>
        <template #location>
          <div v-if="modelLocation" class="request-model-location">
            <img :src="getProjectIcon(modelInfo.projectIcon)" alt="" class="request-info-icon"/>
            <span class="request-model-title" :title="modelLocation">{{ modelLocation }}</span>
          </div>
          <span v-else>-</span>
        </template>
      </DetailInfo>
      <div class="pagecont-bottom" v-loading="loading" element-loading-text="正在加载申请详情">
        <el-tabs v-model="activeTab">
          <qt-tab-pane label="数据明细" name="content"/>
          <qt-tab-pane label="审批记录" name="approvals"/>
        </el-tabs>

        <template v-if="detail && activeTab === 'content'">
          <template v-if="showSupplementarySections">
            <div v-if="importItems.length" class="basicInfo mb15">
              <qt-wrap :config="{ fullContent: false, actions: { table: { show: false } } }">
                <template #actions-data>
                  <div class="h2-titles">导入文件信息</div>
                </template>
                <DescriptionsInfo :items="importItems" :column="2" :border="true" placeholder="-"/>
              </qt-wrap>
            </div>

            <RequestDetailTable v-if="detail.changeType === 'BATCH_UPDATE'"
                                title="批量修改规则" :rows="ruleRows" :columns="ruleColumns" plain
            />

            <div v-if="processingItems.length" class="basicInfo mb15">
              <qt-wrap :config="{ fullContent: false, actions: { table: { show: false } } }">
                <template #actions-data>
                  <div class="h2-titles">处理说明</div>
                </template>
                <DescriptionsInfo :items="processingItems" :column="2" :border="true" placeholder="-"/>
              </qt-wrap>
            </div>
          </template>

          <RequestDetailTable :rows="itemRows" :columns="itemColumns"
                              row-key="itemId" plain stripe
          >
            <template #toolbar-left>
              <GuideTipPanel type="plain"
                             title="本区域展示本次申请提交的主数据明细，包括业务字段、操作类型及审核状态，支持查看单条数据详情。"
/>
            </template>
            <template #changeType="{ row }">
              <dict-tag :value="row.changeType" :options="changeTypeOptions"/>
            </template>
            <template #approvalStatus="{ row }">
              <dict-tag :value="row.approvalStatus" :options="approvalStatusOptions"/>
            </template>
            <template #businessValue="{ row, column_data }">
              <div class="text-ellipsis"
                   :title="displayRequestFieldValue(detail, column_data.fieldCode, row.businessValues[column_data.fieldCode])"
              >
                {{ displayRequestFieldValue(detail, column_data.fieldCode, row.businessValues[column_data.fieldCode]) }}
              </div>
            </template>
            <template #action="{ row }">
              <el-button link type="primary" icon="View" @click.stop="selectItem(row)">查看</el-button>
            </template>
          </RequestDetailTable>

          <RequestSnapshotContent v-if="selectedItem && !usesSnapshotDialog" :detail="detail" :item="selectedItem"
                                  :status-options="master_data_status || []"
          />
        </template>
        <ApprovalsTab v-else-if="detail" :request-detail="detail" :approval-status-options="approvalStatusOptions"
                      @refresh="loadDetail(true)"
        />
      </div>
      <el-dialog v-if="dialogContainer && usesSnapshotDialog" v-model="snapshotDialogVisible"
                 :title="snapshotDialogTitle"
                 width="800px" append-to-body :append-to="dialogContainer"
                 draggable destroy-on-close class="dialog"
      >
        <RequestSnapshotContent v-if="selectedItem" :key="snapshotDialogKey"
                                :detail="detail" :item="selectedItem" :status-options="master_data_status || []"
                                submodel-stripe
        />
        <template #footer>
          <div class="dialog-footer">
            <el-button @click="snapshotDialogVisible = false">关 闭</el-button>
          </div>
        </template>
      </el-dialog>
    </template>
    <div v-else-if="error" class="pagecont-bottom">
      <el-empty :description="error">
        <el-button type="primary" plain @click="loadDetail()">重新加载</el-button>
        <el-button plain @click="returnToList">返回列表</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup name="MasterMyRequestDetail">
import {computed, getCurrentInstance, onUnmounted, reactive, ref, watch} from 'vue'
import {useRoute, useRouter} from 'vue-router'
import GuideTipPanel from '@/components/GuideTip/GuideTipPanel.vue'
import DetailInfo from '@/components/DetailInfo/index.vue'
import DescriptionsInfo from '@/components/DescriptionsInfo/index.vue'
import {getMasterChangeRequestDetail} from '@/api/master/change/request'
import {getBase} from '@/api/model/base/base'
import {checkPermi} from '@/utils/permission'
import {getModelIcon, getProjectIcon} from "@/utils/imageUrl";

import ApprovalsTab from '../../detail/components/ApprovalsTab.vue'
import RequestDetailTable from './components/RequestDetailTable.vue'
import RequestSnapshotContent from './components/RequestSnapshotContent.vue'
import {
  batchRuleRows,
  displayRequestFieldValue,
  requestApprovalStatusOptions,
  requestBusinessFields,
  requestImportItems,
  requestItemRows,
  statusProcessingItems
} from '../utils/requestDetail.js'

const route = useRoute()
const router = useRouter()
const {proxy} = getCurrentInstance()
const {model_type, model_status} = proxy.useDict("model_type", "model_status");
const {master_change_type, master_change_request_status, master_data_status} = proxy.useDict(
    'master_change_type', 'master_change_request_status', 'master_data_status'
)
const detail = ref(null)
const modelInfo = ref({})
const loading = ref(false)
const error = ref('')
const activeTab = ref('content')
const selectedItemId = ref()
const dialogContainer = ref(null)
const snapshotDialogVisible = ref(false)
const snapshotDialogKey = ref(0)
// 暂时隐藏数据明细上方的导入、批量修改和状态处理补充信息。
const showSupplementarySections = false
const snapshotDialogTitle = computed(() => ({
  CREATE: '新增数据详情',
  UPDATE: '修改数据详情',
  BATCH_UPDATE: '批量修改明细',
  BATCH_IMPORT: '导入数据详情',
  STATUS_CHANGE: '状态变更详情'
}[detail.value?.changeType] || ''))
const usesSnapshotDialog = computed(() => Boolean(snapshotDialogTitle.value))
let latestRequest = 0

const changeTypeOptions = computed(() => master_change_type.value || [])
const approvalStatusOptions = computed(() => requestApprovalStatusOptions(master_change_request_status.value))
const itemRows = computed(() => requestItemRows(detail.value || {}))
const headerData = computed(() => ({
  ...detail.value,
  title: detail.value?.requestName || '我的申请详情',
  // 从申请明细汇总稳定主数据 ID，保留数字字符串以免 BIGINT 精度丢失。
  masterDataIds: [...new Set(itemRows.value.map(item => item.recordId).filter(Boolean))].join('、')
}))
const modelTitle = computed(() => modelInfo.value.name || detail.value?.modelName || '-')
const modelLocation = computed(() => [
  modelInfo.value.projectName,
  modelInfo.value.layers?.at(-1)?.name
].filter(Boolean).join(' / '))
const headerConfig = computed(() => ({
  className: 'clearfixs', idKey: 'requestId', nameKey: 'title', statusKey: 'approvalStatus',
  statusOptions: approvalStatusOptions.value, routerBack: false
}))
// 顶部信息分三行展示，申请原因独占中间一行。
const headerItems = computed(() => [
  {label: '主数据ID', key: 'masterDataIds'},
  {label: '模型信息', slot: 'modelInfo'},
  {label: '归属位置', slot: 'location'},
  {label: '申请原因', key: 'applyReason', span: 24},
  {label: '申请类型', key: 'changeType', dictOptions: changeTypeOptions.value},
  {label: '申请人', formatter: (_, data) => `${data.applicantName || '-'} / ${data.applicantPhone || '-'}`},
  {label: '申请时间', key: 'submitTime', type: 'time'}
])
const businessFields = computed(() => requestBusinessFields(detail.value || {}))
const selectedItem = computed(() => itemRows.value.find(item => item.itemId === selectedItemId.value))
const ruleRows = computed(() => batchRuleRows(detail.value || {}))
const processingItems = computed(() => statusProcessingItems(detail.value || {}))
const importItems = computed(() => requestImportItems(detail.value || {}))

const ruleColumns = reactive([
  {prop: 'number', label: '编号', width: 80, sortable: 'custom'},
  {prop: 'fieldName', label: '字段名称', minWidth: 180, align: 'left'},
  {prop: 'method', label: '修改方式', minWidth: 150, align: 'left'},
  {prop: 'value', label: '修改值', minWidth: 240, align: 'left', showOverflowTooltip: {effect: 'light'}}
])
const itemColumns = ref([])
watch(businessFields, fields => {
  const orderedFields = [
    ...fields.filter(field => field.name === '所属产品分类'),
    ...fields.filter(field => field.name !== '所属产品分类')
  ]
  itemColumns.value = [
    {prop: 'itemNo', label: '编号', width: 80, sortable: 'custom'},
    {
      prop: 'recordId',
      label: '主数据ID',
      width: 150,
      align: 'left',
      sortable: 'custom',
      showOverflowTooltip: {effect: 'light'}
    },
    ...orderedFields.map(field => ({
      prop: `businessValues.${field.code}`, fieldCode: field.code, label: field.name || field.code,
      minWidth: 150, align: 'left', slot: 'businessValue'
    })),
    {prop: 'changeType', label: '操作类型', width: 120, slot: 'changeType'},
    {prop: 'approvalStatus', label: '审核状态', width: 110, slot: 'approvalStatus'},
    {prop: 'action', label: '操作', width: 90, fixed: 'right', slot: 'action'}
  ]
}, {immediate: true})

function selectItem(item) {
  selectedItemId.value = item.itemId
  if (usesSnapshotDialog.value) {
    // 每次查看重置弹窗内的子记录选择；关闭时由公共弹窗在动画结束后销毁内容。
    snapshotDialogKey.value++
    snapshotDialogVisible.value = true
  }
}

const canViewDetail = computed(() => checkPermi(['master:change:query']))
watch(canViewDetail, () => loadDetail())

// 原地刷新保留当前页签；切换申请时清空旧详情，并按返回参数恢复审批记录页签。
async function loadDetail(refresh = false) {
  const request = ++latestRequest
  if (!refresh) {
    detail.value = null
    modelInfo.value = {}
    activeTab.value = route.query.tab === 'approvals' ? 'approvals' : 'content'
  }
  snapshotDialogVisible.value = false
  selectedItemId.value = undefined
  error.value = ''
  loading.value = false
  if (!canViewDetail.value) {
    error.value = '当前账号无申请详情查看权限'
    return
  }
  const requestId = String(route.params.requestId || '')
  if (!/^[1-9]\d*$/.test(requestId)) {
    error.value = '申请ID无效，无法加载详情'
    return
  }
  loading.value = true
  try {
    const response = await getMasterChangeRequestDetail(requestId)
    if (request !== latestRequest) return
    if (!response?.data?.requestId) {
      detail.value = null
      error.value = '申请不存在或无权查看'
      return
    }
    detail.value = response.data
    if (!refresh && response.data.modelId && checkPermi(['model:base:query'])) {
      try {
        const modelResponse = await getBase(response.data.modelId)
        if (request !== latestRequest) return
        modelInfo.value = modelResponse.data || {}
      } catch {
        // 模型查询失败时保留申请内容，错误提示由公共请求工具处理。
      }
    }
  } catch (err) {
    if (request === latestRequest) {
      detail.value = null
      error.value = err?.msg || err?.message || '申请详情加载失败，请稍后重试'
    }
  } finally {
    if (request === latestRequest) loading.value = false
  }
}

function returnToList() {
  router.push('/master/changeRequests')
}

watch(() => route.params.requestId, () => loadDetail(), {immediate: true})
onUnmounted(() => {
  latestRequest++
})
</script>

<style scoped lang="scss">
.request-header {
  :deep(.el-row) {
    row-gap: 2px;
  }

  :deep(.infotop-row) {
    height: 100%;
    align-items: stretch;
  }

  :deep(.infotop-row-lable),
  :deep(.infotop-row-value) {
    height: auto;
    min-height: 40px;
  }

  :deep(.infotop-row-value) {
    min-width: 0;
  }
}

.request-model-info {
  width: 100%;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.request-model-main {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
  min-width: 0;
}

.request-info-icon {
  width: 16px;
  height: 16px;
  flex-shrink: 0;
  object-fit: contain;
}

.request-model-title,
.request-model-description {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.request-model-title {
  max-width: 100%;
}

.request-model-description {
  color: var(--el-text-color-secondary);
  font-size: 12px;
}

.request-model-location {
  display: flex;
  align-items: center;
  gap: 6px;
  width: 100%;
  min-width: 0;
}

@media (max-width: 767px) {
  .request-header {
    :deep(.el-col) {
      max-width: 100%;
      flex-basis: 100%;
    }

    :deep(.infotop-row-lable) {
      width: 90px;
    }
  }
}
</style>
