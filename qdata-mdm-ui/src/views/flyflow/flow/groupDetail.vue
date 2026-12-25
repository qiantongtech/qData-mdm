<template>
  <div v-loading="loading" class="app-container">
    <el-empty v-if="failed" description="流程详情加载失败">
      <el-button plain @click="back">返回流程组</el-button>
      <el-button type="primary" plain @click="loadDetail">重新加载</el-button>
    </el-empty>
    <template v-if="detail">
      <detail-info :data="detail" mode="free" :gutter="2" :header="header" :items="infoItems" @back="back" />
      <div class="pagecont-bottom">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="表单设计" name="form">
            <qt-wrap :columns="columns" :config="tableConfig" :table-ref="{ getList: loadDetail }">
              <template #actions-data>
                <guide-tip-panel type="plain" title="按表单设计顺序展示字段，可在此核对必填要求、默认值和填写提示。" />
              </template>
              <el-table :data="fields" stripe empty-text="暂无表单字段">
                <el-table-column v-for="col in visibleColumns" :key="col.prop" v-bind="col" :min-width="120" show-overflow-tooltip>
                  <template v-if="col.prop === 'required'" #default="{ row }">
                    <dict-tag :options="sys_yes_no" :value="row.required ? 'Y' : 'N'" />
                  </template>
                </el-table-column>
              </el-table>
            </qt-wrap>
          </el-tab-pane>
          <el-tab-pane label="流程设计" name="flow" lazy>
            <flow-canvas v-if="diagram.node" class="detail-canvas" :node-config="diagram.node" :name="detail.name"
                         :loading="loading" read-only @refresh="loadDetail" />
            <el-empty v-else :description="diagram.error || '暂无流程设计'" />
          </el-tab-pane>
          <el-tab-pane label="关联业务" name="business" lazy>
            <flow-business-bindings :key="detail.uniqueId" :flow-unique-id="detail.uniqueId" />
          </el-tab-pane>
          <el-tab-pane label="运行记录" name="runs" lazy>
            <flow-run-records :key="detail.flowId" :flow-id="detail.flowId" />
          </el-tab-pane>
        </el-tabs>
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue';
import { useRoute } from 'vue-router';
import tab from '@/plugins/tab';
import DetailInfo from '@/components/DetailInfo/index.vue';
import GuideTipPanel from '@/components/GuideTip/GuideTipPanel.vue';
import { useUserDirectory } from '@/store/system/userDirectory';
import { useDict } from '@/utils/dict';
import { checkPermi } from '@/utils/permission';
import FlowBusinessBindings from './flowBusinessBindings.vue';
import FlowRunRecords from './flowRunRecords.vue';
import FlowCanvas from '../components/flow/flowCanvas.vue';
import { getFlowDetail } from '../api/flow';
import { queryGroupList } from '../api/group';
import { formGroupConfig } from '../api/form/data';

const route = useRoute();
const { sys_yes_no } = useDict('sys_yes_no');
// 有用户列表权限时补充管理员联系电话。
const userDirectory = checkPermi(['system:user:list']) ? useUserDirectory() : null;
// 从流程列表进入时返回流程列表，其余情况返回流程组。
const back = () => tab.closeOpenPage({ path: route.query.from === 'list' ? '/processes/flowList' : '/processes/flowGroup' });
const detail = ref(null), fields = ref([]), loading = ref(false), failed = ref(false);
const activeTab = ref('form');
const diagram = computed(() => {
  try {
    const raw = detail.value?.process;
    const node = typeof raw === 'string' && raw.trim() ? JSON.parse(raw) : raw;
    return { node: node?.type != null ? node : null };
  } catch { return { error: '流程设计数据格式异常' }; }
});
const header = {
  nameKey: 'name', statusKey: 'status', routerBack: false,
  statusOptions: [{ value: 'published', label: '发布', elTagType: 'success' }, { value: 'draft', label: '草稿', elTagType: 'info' }],
};
const infoItems = [
  { label: '流程编码', key: 'uniqueId' }, { label: '所属分组', key: 'groupName' }, { label: '发起范围', key: 'rangeShow' },
  { label: '描述', key: 'remark', span: 24, className: 'mt2 mb2' },
  { label: '管理员', key: 'adminName', formatter: (name, { adminId }) =>
    [name, userDirectory?.getResponsiblePhone(adminId)].filter(Boolean).join(' / ') },
  { label: '更新时间', key: 'updateTime' }, { label: '创建时间', key: 'createTime' },
];
const tableConfig = { fullContent: false, actions: { table: { search: false } } };
const columns = ref([
  { label: '编号', prop: 'index', sortable: true }, { label: '字段名称', prop: 'name' },
  { label: '字段编码', prop: 'id' }, { label: '字段类型', prop: 'typeName' },
  { label: '是否必填', prop: 'required' }, { label: '默认值', prop: 'defaultValue' },
  { label: '排序', prop: 'order', sortable: true }, { label: '提示词', prop: 'placeholder' },
]);
const visibleColumns = computed(() => columns.value.filter(col => !col.hide));
const typeNames = new Map(formGroupConfig.flatMap(group => group.formList.map(field => [field.type, field.typeName])));

function readList(value) {
  return typeof value === 'string' && value ? JSON.parse(value) : value || [];
}
function displayValue(value) {
  const values = Array.isArray(value) ? value : [value];
  return values.map(item => item && typeof item === 'object' ? item.name ?? item.value : item)
    .filter(item => item != null && item !== '').join('、') || '-';
}
let latest = 0;
async function loadDetail() {
  const request = ++latest;
  const flowId = route.query.flowId;
  failed.value = false;
  loading.value = true;
  try {
    if (!flowId) throw new Error('缺少流程 ID');
    const [{ data }, { data: groups }] = await Promise.all([getFlowDetail(flowId), queryGroupList()]);
    if (request !== latest) return;
    fields.value = readList(data.formItemsPc || data.formItems).map((field, i) => ({
      index: i + 1, order: i + 1, id: field.id, name: field.name, typeName: field.typeName || typeNames.get(field.type) || field.type,
      required: Boolean(field.required), defaultValue: displayValue(field.props?.value), placeholder: field.placeholder || '-',
    }));
    detail.value = { ...data, groupName: groups.find(group => String(group.id) === String(data.groupId))?.groupName,
      status: (data.published ?? (data.stop === false)) ? 'published' : 'draft',
      adminName: displayValue(readList(data.admin)), rangeShow: data.rangeList?.length ? displayValue(data.rangeList) : data.rangeShow || '全员' };
  } catch {
    if (request === latest) { failed.value = true; detail.value = null; }
  } finally {
    if (request === latest) loading.value = false;
  }
}
watch(() => route.query.flowId, () => {
  if (route.name !== 'FlowGroupDetail') return;
  activeTab.value = 'form';
  detail.value = null;
  loadDetail();
}, { immediate: true });
</script>

<style scoped>
.detail-canvas { height: clamp(370px, 55vh, 720px); }
</style>
