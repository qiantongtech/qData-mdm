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

<script name="ModelApprovalDetail" setup>
import {computed, ref, shallowRef, watch} from 'vue'
import {useWindowSize} from '@vueuse/core'
import {useDictWithLoading} from '@/utils/dict'
import {checkPermi} from '@/utils/permission'
import {listType} from '@/api/model/dict/type/type'
import {listMasterInstances} from '@/api/master/instance/instance'
import ModelFieldTable from '../detail/components/modelFieldTable.vue'
import {getModelApproval} from '@/api/model/base/base'
import {MODEL_STATUS} from '@/utils/model/modelStatus'

const props = defineProps({
  bizId: {type: String, required: true},
  processInstanceId: {type: String, required: true},
  taskId: {type: String, default: ''},
  mode: {type: String, default: 'todo'},
  standalone: Boolean,
  // 当前模型仅用于补充展示信息，送审内容以该次流程的快照为准。
  currentModel: {type: Object, default: null},
  // 历史入口已按流程实例查询的只读快照，仅供首次加载使用。
  initialDetail: {type: Object, default: null},
})
const loading = ref(false)
const detail = ref(null)
const failed = computed(() => !loading.value && !detail.value)
const dialogLabels = computed(() => ({title: detail.value?.operation}))
const publishPage = computed(() => props.standalone && detail.value?.bizType === 'MODEL_PUBLISH')
const disablePage = computed(() => props.standalone && detail.value?.bizType === 'MODEL_DISABLE')
const {width} = useWindowSize()
const columns = computed(() => width.value < 800 ? 1 : width.value < 1200 ? 2 : 3)
const reload = ref(0)
const fieldOptions = shallowRef()
const dictLoading = computed(() => fieldOptions.value?.loading.value)
const references = ref([])

// 修改审批：对比主模型、子模型和字段的变更。
const labels = {
  name: '名称', code: '编码', type: '模型类型', icon: '图标', description: '说明',
  responsibleUserId: '负责人 ID', projectId: '主数据域 ID', layerId: '目录 ID',
  columnCategory: '字段类别', dataType: '数据类型', dataLength: '长度', dataScale: '小数位',
  primaryKeyFlag: '主键', requiredFlag: '必填', uniqueFlag: '唯一', nameFlag: '主数据名称',
  defaultValue: '默认值', dictTypeId: '参考数据 ID', encodingVersionId: '编码版本 ID',
  encodingMode: '编码方式', encodingRuleConfig: '编码规则', relatedModelId: '关联模型 ID',
  relatedCode: '关联字段', displayCode: '展示字段', nodeRule: '节点选择规则', displayMode: '展示方式',
}

// 空值统一显示为占位符，保留 false 和 0，便于分辨关闭选项与未配置。
function display(value) {
  if (value == null || value === '') return '—'
  if (typeof value === 'boolean') return value ? '是' : '否'
  return typeof value === 'object' ? JSON.stringify(value) : String(value)
}

// 变更记录中新增项只有 after，删除项带 _deleted，不能按数组下标对齐。
function modelApprovalChanges(before, after) {
  const rows = []

  function compare(left, right, path) {
    for (const [key, label] of Object.entries(labels)) {
      const from = display(left?.[key])
      const to = display(right?.[key])
      if (from !== to) rows.push({path, label, from, to})
    }
    for (const [key, name] of [['subModels', '子模型'], ['fields', '字段']]) {
      const index = items => new Map((items || []).map(item => [String(item.id ?? item.code), item]))
      const oldItems = index(left?.[key])
      const newItems = index(right?.[key])
      for (const id of new Set([...oldItems.keys(), ...newItems.keys()])) {
        const oldItem = oldItems.get(id)
        const newItem = newItems.get(id)
        const target = [path === '主模型' ? '' : path, name + ' ' + (newItem?.code || oldItem?.code || id)]
          .filter(Boolean).join(' / ')
        const original = oldItem?._deleted ? null : oldItem
        const current = newItem?._deleted ? null : newItem
        if (!original || !current) {
          rows.push({
            path: target, label: !current ? '删除' : oldItem?._deleted ? '恢复' : '新增',
            from: display(original?.name || original?.code), to: display(current?.name || current?.code)
          })
        }
        compare(original, current, target)
      }
    }
  }

  compare(before, after, '主模型')
  return rows
}

const changes = computed(() => modelApprovalChanges(detail.value?.before, detail.value?.after))
const plainTableConfig = {
  notPagination: true,
  table: {stripe: true, scrollbarAlwaysOn: true},
}
const changeTableRef = ref()
const changeColumns = [
  {label: '变更对象', prop: 'path', minWidth: 150, align: 'left'},
  {label: '变更项', prop: 'label', minWidth: 110, align: 'left'},
  {label: '修改前', prop: 'from', minWidth: 140, align: 'left'},
  {label: '修改后', prop: 'to', minWidth: 140, align: 'left'},
]
const loadChanges = async () => ({data: changes.value})
watch(changes, () => changeTableRef.value?.getList())

const publishTableColumns = [
  {label: '字段名称', prop: 'name', minWidth: 125, align: 'left'},
  {label: '字段编码', prop: 'code', minWidth: 140, align: 'left'},
  {label: '类型', prop: 'dataType', minWidth: 100, align: 'left'},
  {label: '长度', prop: 'dataLength', width: 70, align: 'left'},
  {label: '必填', prop: 'requiredFlag', slot: 'requiredFlag', width: 70},
]
const publishDialogTables = computed(() => (detail.value?.tables || []).map(table => ({
  ...table,
  loadFields: async () => ({data: table.fields || []}),
})))

// 发布审批：按主子模型和字段类别整理审批快照。
// 旧快照没有子模型说明。仅运行中的同一锁定版本可补全，历史审批不回读后来修改的内容。
function subModelDescription(table, snapshot, model) {
  if (table.description != null) return table.description
  if (!table.code || snapshot.status !== 'RUNNING' || !snapshot.versionNo ||
    String(model?.id) !== String(snapshot.modelId) || model?.version?.versionNo !== snapshot.versionNo ||
    Number(model.version.status) !== MODEL_STATUS.APPROVING) return ''
  return model.subModels?.find(child => child.code === table.code)?.description || ''
}

const categories = [
  ['BUSINESS', '普通字段'], ['RELATION', '关联字段'], ['CLASS', '分类字段'], ['SYSTEM', '系统字段'],
]

// 提交时 tables[0] 固定为主模型。先识别主子关系再过滤空分组，不能让第一个子模型变成主模型。
function modelPublishTables(tables = []) {
  return tables.flatMap((table, index) => {
    if (!table) return []
    const child = index > 0
    const fields = table.fields || []
    const groups = categories.flatMap(([category, label]) => {
      const rows = fields.filter(field => (field.columnCategory || 'BUSINESS') === category)
      if (!rows.length) return []
      return [{
        category, title: child ? `子模型（${label}）` : label,
        fields: rows.map((field, i) => ({...field, number: i + 1}))
      }]
    })
    if (!groups.length && !(child && (table.name || table.code))) return []
    return [{...table, child, groups}]
  })
}

const tables = computed(() => modelPublishTables(detail.value?.tables || []))

// 正式数据只统计当前在审版本的权威主表。统计不可用时隐藏影响区，0 条则正常展示。
const formalCount = ref(null)
const hasContent = computed(() => {
  if (loading.value || !detail.value) return true
  if (disablePage.value) return detail.value.status === 'FAILED' || formalCount.value != null
  if (publishPage.value) return detail.value.status === 'FAILED' || tables.value.length > 0
  return true
})
defineExpose({loading, failed, dialogLabels, detail, dictLoading, hasContent})
watch(detail, async (snapshot, _, onCleanup) => {
  formalCount.value = null
  if (!disablePage.value || snapshot.status !== 'RUNNING' || !snapshot.modelId || !snapshot.versionNo ||
      !checkPermi(['master:instance:list'])) return
  let current = true
  onCleanup(() => {
    current = false
  })
  try {
    const {data} = await listMasterInstances({modelId: snapshot.modelId, pageNum: 1, pageSize: 1})
    if (!current) return
    const card = data?.rows?.find(row => String(row.modelId) === String(snapshot.modelId) && row.versionNo === snapshot.versionNo)
    if (card?.dataCountAvailable !== false && card?.dataCount != null) formalCount.value = card.dataCount
  } catch {
    // 统计失败不影响审批详情。
  }
})

// 多张表共用字典和参考数据，不按字段分组重复请求。字段结构只来自审批快照。
async function loadReferences(tables) {
  if (!tables?.some(table => table?.fields?.some(field => field.dictTypeId != null)) ||
      !checkPermi(['model:dict:type:list'])) return []
  try {
    const {data} = await listType({pageNum: 1, pageSize: -1})
    return data?.rows || data || []
  } catch {
    return []
  }
}

// 模型、流程、任务或查看模式变化时重新鉴权并清空旧快照，忽略上一轮尚未返回的请求。
const context = computed(() => [props.bizId, props.processInstanceId, props.taskId, props.mode])
watch([context, reload], async ([params], [previous], onCleanup) => {
  const [id, processInstanceId, taskId, mode] = params
  let current = true
  onCleanup(() => {
    current = false
  })
  loading.value = true
  if (params !== previous) detail.value = null
  try {
    const data = (!previous && props.initialDetail) ||
        (await getModelApproval(id, {processInstanceId, taskId, readOnly: mode !== 'todo'})).data
    if (!current) return
    if (props.standalone && data?.bizType === 'MODEL_PUBLISH') {
      fieldOptions.value ||= useDictWithLoading('model_field_node_rule', 'model_field_display_mode', 'model_field_data_type', 'sys_yes_no')
      const options = await loadReferences(data.tables)
      if (!current) return
      references.value = options
    }
    detail.value = data
  } catch {
    if (current) detail.value = null
    // 请求层已提示错误，工作台根据 failed 禁止审批空白内容。
  } finally {
    if (current) loading.value = false
  }
}, {immediate: true})
</script>

<template>
  <div v-loading="loading" class="model-approval-detail">
    <template v-if="detail">
      <slot name="application-info" :model-name="detail.modelName" :model-code="detail.modelCode"/>
      <template v-if="!publishPage && !disablePage">
        <div class="h2-titles">{{ standalone ? '申请信息' : detail.operation }}</div>
        <el-descriptions :column="2" border>
          <el-descriptions-item v-if="!standalone" label="模型">{{ detail.modelName }}（{{
              detail.modelCode
            }}）
          </el-descriptions-item>
          <el-descriptions-item label="申请版本">{{ detail.versionNo }}</el-descriptions-item>
          <el-descriptions-item v-if="detail.datasourceName" label="数据连接" :span="standalone ? 1 : 2">{{
              detail.datasourceName
            }}
          </el-descriptions-item>
          <el-descriptions-item v-if="!standalone" label="模型说明" :span="2">{{
              detail.description || '—'
            }}
          </el-descriptions-item>
        </el-descriptions>
      </template>
      <el-alert v-if="detail.status === 'FAILED'" type="error" :closable="false" show-icon
                :title="detail.bizType === 'MODEL_PUBLISH' ? '审批已通过，发布未成功，请查看发布历史。' : '审批已通过，本次操作未生效。'"
      />
      <template v-if="detail.bizType === 'MODEL_UPDATE'">
        <div class="h2-titles">变更明细</div>
        <qt-table ref="changeTableRef" :columns="changeColumns" :config="plainTableConfig" :func="loadChanges">
          <template #empty-description><p>暂无变更</p></template>
        </qt-table>
      </template>
      <template v-else-if="publishPage">
        <template v-for="table in tables" :key="table.code">
          <section v-if="table.child">
            <h3 class="h2-titles mb15">子模型（基本信息）</h3>
            <el-descriptions border :column="columns">
              <el-descriptions-item label="子模型名称">{{ table.name || '—' }}</el-descriptions-item>
              <el-descriptions-item label="子模型编码">{{ table.code || '—' }}</el-descriptions-item>
              <el-descriptions-item label="所属主模型">{{ detail.modelName }}（{{
                  detail.modelCode
                }}）
              </el-descriptions-item>
              <el-descriptions-item label="主子关系">1:N</el-descriptions-item>
              <el-descriptions-item label="子模型说明" :span="Math.max(1, columns - 1)">
                {{ subModelDescription(table, detail, currentModel) || '—' }}
              </el-descriptions-item>
            </el-descriptions>
          </section>
          <ModelFieldTable v-for="group in table.groups" :key="group.category" :approval-title="group.title"
                           :fields="group.fields" :category="group.category" :field-dicts="fieldOptions.dicts"
                           :references="references" @refresh="reload++"
          />
        </template>
      </template>
      <template v-else-if="detail.bizType === 'MODEL_PUBLISH'">
        <template v-for="table in publishDialogTables" :key="`${table.code}-${props.processInstanceId}-${reload}`">
          <div class="h2-titles">{{ table.name }}（{{ table.code }}）</div>
          <qt-table :columns="publishTableColumns" :config="plainTableConfig" :func="table.loadFields">
            <template #requiredFlag="{ row }">{{ row.requiredFlag ? '是' : '否' }}</template>
            <template #empty-description><p>暂无字段</p></template>
          </qt-table>
        </template>
      </template>
      <section v-else-if="disablePage && formalCount != null">
        <h3 class="h2-titles mb15">关联业务与影响</h3>
        <el-descriptions border :column="columns">
          <el-descriptions-item label="正式数据">{{ formalCount }} 条</el-descriptions-item>
          <el-descriptions-item label="关联任务及服务">待实际查询</el-descriptions-item>
          <el-descriptions-item label="停用限制" :span="columns === 2 ? 2 : 1">待业务规则确认</el-descriptions-item>
        </el-descriptions>
      </section>
      <el-alert v-else-if="!standalone && detail.bizType === 'MODEL_DISABLE'"
                title="停用审批通过后，模型将被封存，历史版本和数据保留。"
                type="warning" show-icon :closable="false"
      />
    </template>
    <el-empty v-else-if="!loading" description="无法读取模型审批详情"/>
  </div>
</template>

<style scoped>
.model-approval-detail {
  display: grid;
  grid-template-columns: minmax(0, 1fr);
  gap: 12px;
  align-content: start;
}

.model-approval-detail :deep(.cell) {
  overflow-wrap: anywhere;
  white-space: pre-wrap;
}
</style>
