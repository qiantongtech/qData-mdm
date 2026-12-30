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
  <div class="app-container">
    <guide-tip tip-id="master/change/request.list" />
    <el-container>
      <qt-tree
        ref="categoryTreeRef"
        :data="categoryTreeData"
        :action-loading="categoryTreeLoading"
        :use-builtin-cat-edit-dialog="false"
        node-key="treeKey"
        title="类目"
        placeholder="请输入主数据域或目录名称"
        @node-click="handleCategoryClick"
      />
      <el-main class="main-content">
        <qt-wrap
          :columns="tableStore.columns"
          :config="tableStore.config"
          :table-ref="tableRef"
        >
          <template #search>
            <qt-search-bar
              v-bind="searchStore"
              :params="queryParams"
              @query="handleQuery"
              @reset="resetQuery"
            />
          </template>

          <template #actions-data>
            <guide-tip-panel
              type="plain"
              title="以下展示本人的主数据申请草稿和处理进度。"
            />
          </template>

          <qt-table ref="tableRef" v-bind="tableStore">
            <template #requestName="{ row }">
              <div class="text-ellipsis" :title="row.requestName">
                {{ row.requestName || '-' }}
              </div>
            </template>
            <template #modelInfo="{ row }">
              <div class="qt-table-info qt-table-info--with-tags">
                <div class="qt-table-info__main">
                  <img :src="getModelIcon(row.model)" alt="" class="info-icon" />
                  <span class="info-title text-ellipsis" :title="getModelTitle(row)">
                    {{ row.model?.name || row.modelName || row.model?.code || row.modelCode || '-' }}
                  </span>
                  <dict-tag v-if="row.model?.type" :options="model_type" :value="row.model.type" size="small" type="primary" />
                  <dict-tag
                    v-if="row.model?.version"
                    :options="model_status"
                    :value="row.model.version.status"
                    :label="row.model.releaseVersion?.versionNo || row.model.version.versionNo || '未发布'"
                    size="small"
                  />
                </div>
                <div v-if="row.model?.projectName || row.model?.layers?.length" class="qt-table-info__main desc-text">
                  <img :src="getProjectIcon(row.model.projectIcon)" alt="" class="info-icon" />
                  <span class="text-ellipsis">{{ getModelLocation(row.model) }}</span>
                </div>
              </div>
            </template>
            <template #masterDataIds="{ row }">
              {{ row.masterDataIds?.join('、') || '-' }}
            </template>
            <template #applyReason="{ row }">
              <div class="text-ellipsis" :title="row.applyReason">
                {{ row.applyReason || '-' }}
              </div>
            </template>
            <template #changeType="{ row }">
              <dict-tag :value="row.changeType" :options="changeTypeOptions" />
            </template>
            <template #approvalStatus="{ row }">
              <dict-tag :value="row.approvalStatus" :options="approvalStatusOptions" />
            </template>
            <template #applicant="{ row }">
              <div class="flex-column overflow-hidden">
                <span class="text-ellipsis" :title="row.applicantName">
                  {{ row.applicantName || '-' }}
                </span>
                <span v-if="row.applicantPhone" class="desc-text">
                  {{ row.applicantPhone }}
                </span>
              </div>
            </template>
            <template #action="{ row }">
              <el-button v-if="checkPermi(['master:change:query'])" link type="primary" icon="View" @click="openDetail(row)">详情</el-button>
              <el-button v-if="canSubmitDraft(row)"
                         link type="primary" :loading="submittingDraftId === row.requestId" @click="handleSubmitDraft(row)"
              >提交审批</el-button>
              <el-button
                v-if="checkPermi(['master:change:withdraw'])"
                link
                type="primary"
                :disabled="!row.canWithdraw"
                @click="handleWithdraw(row)"
              >
                <template #icon>
                  <svg-icon icon-class="withdraw-approval" />
                </template>
                撤回
              </el-button>
              <el-button v-if="row.canReapply && canReapply(row)" link type="primary" @click="handleReapply(row)">重新申请</el-button>
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>
  </div>
</template>

<script setup name="MasterChangeRequests">
import { computed, getCurrentInstance, onBeforeUnmount, onMounted, reactive, ref } from 'vue'

import { useRouter } from 'vue-router'
import { checkPermi } from '@/utils/permission'

import GuideTipPanel from '@/components/GuideTip/GuideTipPanel.vue'
import QtTree from '@/components/QtTree/index.vue'
import { useUserDirectory } from '@/store/system/userDirectory';
import {getModelIcon, getProjectIcon} from "@/utils/imageUrl";

import { treeProject } from '@/api/model/project/project'
import { treeLayer } from '@/api/model/layer/layer'
import {
  listMasterChangeRequestModels, listMasterChangeRequests, MASTER_MAINTENANCE_DRAFT_STATUS,
  reapplyMasterChangeRequest, submitMasterMaintenanceDraft, withdrawMasterChangeRequest
} from '@/api/master/change/request'
import { requestApprovalStatusOptions, requestChangeTypeOptions } from './utils/requestDetail.js'

const { responsibleUserList } = useUserDirectory();

const { proxy } = getCurrentInstance()
const { model_type, model_status } = proxy.useDict("model_type", "model_status");
const router = useRouter()
const { master_change_type, master_change_request_status } = proxy.useDict(
  'master_change_type', 'master_change_request_status'
)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  projectId: undefined,
  layerIds: undefined,
  requestNo: undefined,
  targetName: undefined,
  changeType: undefined,
  applicantId: undefined,
  approvalStatus: undefined
})
const modelOptions = ref([])
const tableRef = ref(null)
const categoryTreeRef = ref(null)
// 保留原来的域、目录业务数据，QtTree 只负责展示和点击交互。
const categoryTreeData = ref([])
const categoryTreeLoading = ref(false)
const submittingDraftId = ref(null)
let categoryTreeRequestSequence = 0

const changeTypeOptions = computed(() => requestChangeTypeOptions(master_change_type.value))
const approvalStatusOptions = computed(() => requestApprovalStatusOptions(master_change_request_status.value, 'primary'))

const columns = reactive([
  { prop: 'requestId', label: '编号', width: 100, align: 'center', sortable: true, sortableKey: 'id' },
  { prop: 'requestName', label: '我的申请名称', minWidth: 240, align: 'left', slot: 'requestName' },
  { prop: 'modelName', label: '主数据模型', minWidth: 280, align: 'left', slot: 'modelInfo', showOverflowTooltip: { effect: 'light' } },
  { prop: 'masterDataIds', label: '主数据ID', width: 120, align: 'left', slot: 'masterDataIds', showOverflowTooltip: { effect: 'light' } },
  { prop: 'applyReason', label: '申请原因', minWidth: 220, align: 'left', slot: 'applyReason' },
  { prop: 'changeType', label: '申请类型', minWidth: 120, align: 'left', slot: 'changeType' },
  { prop: 'approvalStatus', label: '处理进度', minWidth: 120, align: 'center', slot: 'approvalStatus' },
  { prop: 'applicantName', label: '申请人', minWidth: 140, align: 'left', slot: 'applicant' },
  { prop: 'submitTime', label: '申请时间', width: 150, align: 'center', date: true, sortable: true, sortableKey: 'submit_time' },
  { label: '操作', width: 220, fixed: 'right', align: 'center', slot: 'action' }
])

const searchStore = computed(() => ({ items: [
  { label: '申请编号', prop: 'requestNo', component: { is: 'input', placeholder: '请输入申请编号', maxlength: 100 } },
  { label: '目标主数据名称', prop: 'targetName', component: { is: 'input', placeholder: '请输入目标主数据名称', maxlength: 100 } },
  { label: '申请类型', prop: 'changeType', component: { is: 'select', options: changeTypeOptions.value } },
  { label: '申请人', prop: 'applicantId', component: { is: 'select', filterable: true, clearable: true, options: responsibleUserList.value } },
  { label: '处理进度', prop: 'approvalStatus', component: { is: 'select', options: approvalStatusOptions.value } }
] }))
const tableStore = reactive({
  config: {
    notPagination: false,
    notPaginationParams: true,
    table: { rowKey: 'requestId', stripe: true, tableLayout: 'fixed' },
    pagination: { pageSizes: [10, 20, 50] }
  },
  columns,
  func: params => checkPermi(['master:change:list'])
    ? listMasterChangeRequests(params) : Promise.resolve({ data: { rows: [], total: 0 } }),
  params: queryParams,
  events: {
    onPageSizeChange: params => Object.assign(queryParams, params),
    onPageCurrentChange: params => Object.assign(queryParams, params)
  }
})

/** 加载主数据域和目录，直接交给 QtTree，保留原有搜索和布局。
 * @returns {Promise<void>} 更新仅包含域和目录的树数据。
 */
async function loadCategoryTree() {
  // 页面销毁或发起新请求后，旧请求返回也不能继续更新页面。
  const sequence = ++categoryTreeRequestSequence
  categoryTreeLoading.value = true
  try {
    const [projects, layers] = await Promise.all([
      checkPermi(['model:project:list']) ? treeProject() : Promise.resolve({ data: [] }),
      checkPermi(['model:layer:list']) ? treeLayer() : Promise.resolve({ data: [] })
    ])
    // 先按所属域分开目录再组树，不能把不同域下的目录混在同一棵子树里。
    const children = (projects.data || []).map(project => ({
      ...project, treeKey: `project_${project.id}`, nodeType: 'project', projectId: project.id,
      children: proxy.handleTree((layers.data || [])
        .filter(layer => String(layer.projectId) === String(project.id))
        .map(layer => ({ ...layer, treeKey: `layer_${layer.id}`, nodeType: 'layer' })), 'id', 'parentId')
    }))
    if (sequence === categoryTreeRequestSequence) categoryTreeData.value = children
  } finally {
    if (sequence === categoryTreeRequestSequence) categoryTreeLoading.value = false
  }
}

/** 收集当前目录及全部下级目录 ID。
 * @param {Object} node 当前目录节点。
 * @returns {Array<string|number>} 用于筛选的目录 ID
 */
function getCategoryLayerIds(node) {
  return [node.id, ...(node.children || []).flatMap(getCategoryLayerIds)]
}

/** 切换类目后按当前顶部条件查询第一页。
 * @param {Object} node 点击的域或目录节点。
 */
function handleCategoryClick(node) {
  queryParams.projectId = node.projectId
  queryParams.layerIds = node.nodeType === 'layer' ? getCategoryLayerIds(node) : undefined
  handleQuery()
}

function refreshList() {
  tableRef.value?.getList()
}

function handleQuery() {
  queryParams.pageNum = 1
  tableRef.value?.resetQuery()
}

function resetQuery() {
  queryParams.pageNum = 1
  queryParams.projectId = undefined
  queryParams.layerIds = undefined
  categoryTreeRef.value?.setCurrentKey(null, false)
  queryParams.requestNo = undefined
  queryParams.targetName = undefined
  queryParams.changeType = undefined
  queryParams.applicantId = undefined
  queryParams.approvalStatus = undefined
  tableRef.value?.resetQuery()
}

function getModelTitle(row) {
  const name = row.model?.name || row.modelName
  const code = row.model?.code || row.modelCode
  return name ? (code ? `${name} (${code})` : name) : code || '-'
}

function getModelLocation(model) {
  return [model.projectName, model.layers?.at(-1)?.name].filter(Boolean).join(' / ')
}

function openDetail(row) {
  if (!checkPermi(['master:change:query'])) return
  router.push({ name: 'masterChangeRequestDetail', params: { requestId: row.requestId } })
}

function canSubmitDraft(row) {
  const permission = { CREATE: 'master:instance:add', UPDATE: 'master:instance:edit' }[row.changeType]
  return row.approvalStatus === MASTER_MAINTENANCE_DRAFT_STATUS && !!permission && checkPermi([permission])
}

async function handleSubmitDraft(row) {
  if (submittingDraftId.value || !canSubmitDraft(row)) return
  submittingDraftId.value = row.requestId
  try {
    await proxy.$modal.confirm(`确认提交申请“${row.requestNo}”进行审批吗？`)
    await submitMasterMaintenanceDraft(row.requestId)
    proxy.$modal.msgSuccess('已提交审批')
    refreshList()
  } catch {
    // 取消确认或由请求拦截器显示提交错误。
  } finally {
    submittingDraftId.value = null
  }
}

// 撤回时用申请编号供用户核对，接口按申请主键操作，二者不能混用。
function handleWithdraw(row) {
  if (!row.canWithdraw || !checkPermi(['master:change:withdraw'])) return
  proxy.$modal.confirm(`是否确认撤回申请“${row.requestNo || row.requestName || '—'}”？`).then(() => {
    return withdrawMasterChangeRequest(row.requestId)
  }).then(() => {
    proxy.$modal.msgSuccess('撤回成功')
    refreshList()
  }).catch(() => {})
}

function canReapply(row) {
  const permission = {
    CREATE: 'master:instance:add', COPY: 'master:instance:add',
    UPDATE: 'master:instance:edit', BATCH_UPDATE: 'master:instance:edit',
    BATCH_IMPORT: 'master:instance:import', BATCH_STATUS: 'master:instance:status', STATUS_CHANGE: 'master:instance:status',
    FREEZE: 'master:instance:status', UNFREEZE: 'master:instance:status',
    INVALIDATE: 'master:instance:status', RECOVER: 'master:instance:status',
    ARCHIVE: 'master:instance:status'
  }[row.changeType]
  return typeof permission === 'string' && checkPermi(['master:change:reapply']) && checkPermi([permission])
}

// 重新申请还需具备原维护操作的权限，以原申请 ID 而非流程实例 ID 发起。
async function handleReapply(row) {
  if (!row.canReapply || !canReapply(row)) return
  await proxy.$modal.confirm(`确认基于申请“${row.requestNo || row.requestName || '—'}”重新发起吗？`)
  await reapplyMasterChangeRequest(row.requestId)
  proxy.$modal.msgSuccess('重新申请成功')
  refreshList()
}

onMounted(() => {
  // QtTree 使用外部数据后，由页面首次进入时主动加载，接口失败由公共请求工具提示。
  loadCategoryTree().catch(() => {})
  listMasterChangeRequestModels().then(response => {
    modelOptions.value = (response?.data || []).map(item => ({ label: item.name, value: item.id }))
  })
    .catch(() => { modelOptions.value = [] })
})
// 离开页面后让未完成的目录请求失效，避免返回结果继续更新已销毁的页面。
onBeforeUnmount(() => {
  categoryTreeRequestSequence++
})
</script>
