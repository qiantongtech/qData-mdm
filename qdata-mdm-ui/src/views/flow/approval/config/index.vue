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
  <div class="app-container" ref="app-container">
    <guide-tip tip-id="flow/approval/config.list" />
    <qt-wrap :columns="tableStore.columns" :table-ref="tableRef">
      <template #search>
        <qt-search-bar :items="searchItems" :params="tableStore.params" :table-ref="tableRef" />
      </template>
      <template #actions-data>
        <el-button v-hasPermi="['flow:approval:config:add']" type="primary" plain icon="Plus" @click="handleAdd">新增</el-button>
        <el-button v-hasPermi="['flow:approval:config:remove']" type="danger" plain icon="Delete"
          :disabled="!checkedRows.length || deleting" @click="handleDelete(checkedRows)">批量删除</el-button>
      </template>
      <qt-table ref="tableRef" v-bind="tableStore">
        <template #source="{ row }">
          <el-tag :type="row.builtIn ? 'primary' : 'warning'">{{ row.builtIn ? '内置' : '自定义' }}</el-tag>
        </template>
        <template #status="{ row }">
          <el-tag v-if="!row.flowUniqueId" type="info">未绑定</el-tag>
          <el-tag v-else-if="row.flowAvailable" type="success">已绑定</el-tag>
          <el-tooltip v-else :content="'已绑定的“' + (row.flowName || '') + '”已停用或删除'" placement="top">
            <el-tag type="danger">流程不可用</el-tag>
          </el-tooltip>
        </template>
        <template #handle="{ row }">
          <el-button link type="primary" icon="View" @click="handleDetail(row)">详情</el-button>
          <el-button v-hasPermi="['flow:approval:config:edit']" link type="primary" icon="Edit"
            @click="handleUpdate(row)">修改</el-button>
          <el-button v-hasPermi="['flow:approval:config:remove']" link type="danger" icon="Delete"
            :disabled="!row.id || deleting" @click="handleDelete([row])">删除</el-button>
        </template>
      </qt-table>
    </qt-wrap>

    <!-- 新增或修改审批配置对话框 -->
    <el-dialog :title="title" v-model="open" width="800px" :append-to="$refs['app-container']" draggable destroy-on-close>
      <el-form ref="configRef" :model="form" :rules="rules" label-width="80px">
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="业务名称" prop="bizName">
              <el-input v-model.trim="form.bizName" placeholder="请输入业务名称" maxlength="64" :disabled="form.builtIn" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="业务类型" prop="bizType">
              <el-input v-model.trim="form.bizType" placeholder="请输入业务类型，如 ASSET_APPLY" maxlength="64" :disabled="editing" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="审批流程" prop="flowUniqueId">
              <el-tree-select v-model="form.flowUniqueId" :data="flowTree" :cache-data="form.cachedFlow"
                placeholder="请选择审批流程" filterable clearable style="width: 100%">
                <template #default="{ node, data }">
                  <img class="flow-node-icon" alt="" :src="node.isLeaf ? fileIcon : (node.expanded ? folderOpenIcon : folderCloseIcon)" />{{ data.name }}
                </template>
              </el-tree-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注" prop="remark">
              <el-input v-model="form.remark" type="textarea" maxlength="256" show-word-limit placeholder="请输入内容" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="open = false">取 消</el-button>
          <el-button type="primary" :loading="submitLoading" @click="submitForm">确 定</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 审批配置详情对话框 -->
    <el-dialog title="审批配置详情" v-model="openDetail" width="800px" :append-to="$refs['app-container']" draggable destroy-on-close>
      <el-form :model="detail" label-width="90px">
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="业务名称"><div class="form-readonly">{{ detail.bizName || '-' }}</div></el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="业务类型"><div class="form-readonly">{{ detail.bizType || '-' }}</div></el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="类型来源"><div class="form-readonly">{{ detail.builtIn ? '内置' : '自定义' }}</div></el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="审批流程"><div class="form-readonly">{{ detail.flowLabel || '-' }}</div></el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="绑定状态">
              <div class="form-readonly">{{ !detail.flowUniqueId ? '未绑定' : detail.flowAvailable ? '已绑定' : '流程不可用' }}</div>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注"><div class="form-readonly textarea">{{ detail.remark || '-' }}</div></el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="创建人"><div class="form-readonly">{{ detail.createBy || '-' }}</div></el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="创建时间">
              <div class="form-readonly">{{ parseTime(detail.createTime, '{y}-{m}-{d} {h}:{i}') || '-' }}</div>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="更新人"><div class="form-readonly">{{ detail.updateBy || '-' }}</div></el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="更新时间">
              <div class="form-readonly">{{ parseTime(detail.updateTime, '{y}-{m}-{d} {h}:{i}') || '-' }}</div>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="openDetail = false">关 闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="ApprovalConfig">
import folderOpenIcon from '@/assets/common/icons/tree/folder-open.svg';
import folderCloseIcon from '@/assets/common/icons/tree/folder-close.svg';
import fileIcon from '@/assets/common/icons/tree/file.svg';
import { listApprovalBizTypes, listApprovalFlows, addApprovalConfig, updateApprovalConfig, delApprovalConfig } from "@/api/flow/approval";

const { proxy } = getCurrentInstance();
const tableRef = ref(null);
const route = useRoute();
const queryBizType = () => typeof route.query.bizType === 'string' ? route.query.bizType : '';

const flowTree = ref([]);
const flowOptions = ref([]);
const checkedRows = ref([]);
const deleting = ref(false);

// 新增 / 修改
const open = ref(false);
const title = ref('');
const editing = ref(false);
const submitLoading = ref(false);
const form = ref({});
const rules = {
  bizName: [{ required: true, message: '业务名称不能为空', trigger: 'blur' }],
  bizType: [
    { required: true, message: '业务类型不能为空', trigger: 'blur' },
    { pattern: /^[A-Z][A-Z0-9_]*$/, message: '只能包含大写字母、数字和下划线，且以大写字母开头', trigger: 'blur' },
  ],
};
// 详情
const openDetail = ref(false);
const detail = ref({});

const searchItems = computed(() => [
  { label: '业务名称', prop: 'bizName', component: { is: 'input' } },
  { label: '业务类型', prop: 'bizType', component: { is: 'input' } },
  { label: '审批流程', prop: 'flowId', component: { is: 'select', filterable: true, options: flowOptions.value } },
  { label: '绑定状态', prop: 'status', component: { is: 'select', options: [
    { label: '已绑定', value: 'bound' }, { label: '未绑定', value: 'unbound' },
  ] } },
]);

const tableStore = reactive({
  config: { autoPagination: true, table: { stripe: true, rowKey: 'bizType', onSelectionChange: rows => { checkedRows.value = rows; } } },
  columns: [
    // 内置业务类型未配置时没有记录，无可删除内容
    { type: 'selection', width: 55, selectable: row => !!row.id },
    { label: '编号', prop: 'index', sortable: true, width: 80, align: 'center' },
    { label: '业务名称', prop: 'bizName', minWidth: 160, align: 'left' },
    { label: '业务类型', prop: 'bizType', minWidth: 200, align: 'left' },
    { label: '类型来源', prop: 'builtIn', slot: 'source', width: 110 },
    { label: '审批流程', prop: 'flowLabel', minWidth: 240, align: 'left' },
    { label: '绑定状态', prop: 'flowAvailable', slot: 'status', width: 110 },
    { label: '更新时间', prop: 'updateTime', width: 160, date: true },
    { label: '操作', slot: 'handle', width: 240, fixed: 'right' },
  ],
  params: { bizName: '', bizType: queryBizType(), flowId: '', status: '' },
  async func({ bizName, bizType, flowId, status }) {
    const [bizTypes, flows] = await Promise.all([listApprovalBizTypes(), listApprovalFlows()]);
    const businesses = bizTypes.data || [];
    const groups = new Map();
    const options = new Map();
    for (const flow of flows.data || []) {
      const group = flow.groupName || '未分组';
      if (!groups.has(group)) {
        groups.set(group, { value: `group:${group}`, name: group, label: group, children: [] });
      }
      const item = { value: flow.flowUniqueId, name: flow.flowName, label: `${group} / ${flow.flowName}` };
      groups.get(group).children.push(item);
      options.set(item.value, { value: item.value, label: item.label });
    }
    // 不可用的历史绑定仍可回显和查询，但不能作为新绑定选择。
    for (const row of businesses) {
      if (row.flowUniqueId && !options.has(row.flowUniqueId)) {
        options.set(row.flowUniqueId, { value: row.flowUniqueId, label: row.flowName || row.flowUniqueId });
      }
    }
    flowTree.value = [...groups.values()];
    flowOptions.value = [...options.values()];
    const name = bizName?.trim().toLowerCase();
    const type = bizType?.trim().toLowerCase();
    const rows = businesses
      .filter(row => (!name || row.bizName?.toLowerCase().includes(name))
                  && (!type || row.bizType?.toLowerCase().includes(type))
                  && (!flowId || row.flowUniqueId === flowId)
                  && (!status || status === (row.flowUniqueId ? 'bound' : 'unbound')))
      .map((row, i) => ({ ...row, index: i + 1,
        flowLabel: row.flowUniqueId ? options.get(row.flowUniqueId)?.label : '',
        cachedFlow: row.flowUniqueId && !row.flowAvailable ? [options.get(row.flowUniqueId)] : [],
      }));
    return { data: rows };
  },
});

watch(() => [route.name, route.query.bizType], () => {
  if (route.name !== 'ApprovalConfig') return;
  tableStore.params.bizType = queryBizType();
  tableRef.value?.resetQuery();
});

function handleAdd() {
  form.value = { bizName: '', bizType: '', flowUniqueId: undefined, remark: '', builtIn: false, cachedFlow: [] };
  editing.value = false;
  title.value = '新增审批配置';
  open.value = true;
}

function handleUpdate(row) {
  form.value = { bizName: row.bizName, bizType: row.bizType, flowUniqueId: row.flowUniqueId || undefined,
    remark: row.remark || '', builtIn: !!row.builtIn, cachedFlow: row.cachedFlow };
  editing.value = true;
  title.value = '修改审批配置';
  open.value = true;
}

function handleDetail(row) {
  detail.value = row;
  openDetail.value = true;
}

function submitForm() {
  proxy.$refs.configRef.validate(async valid => {
    if (!valid) return;
    const { bizName, bizType, flowUniqueId, remark } = form.value;
    submitLoading.value = true;
    try {
      await (editing.value ? updateApprovalConfig : addApprovalConfig)({ bizName, bizType, flowUniqueId: flowUniqueId || '', remark });
      proxy.$modal.msgSuccess(editing.value ? '修改成功' : '新增成功');
      open.value = false;
      tableRef.value?.getList();
    } finally {
      submitLoading.value = false;
    }
  });
}

async function handleDelete(rows) {
  const targets = rows.filter(row => row.id);
  if (deleting.value || !targets.length) return;
  const names = targets.map(row => row.bizName).join('、');
  // 内置业务类型由代码注册，删除只清除其审批流程与备注
  const builtInTip = targets.some(row => row.builtIn) ? '内置业务类型删除后仅清除其审批流程与备注。' : '';
  try {
    await proxy.$modal.confirm(`是否确认删除业务“${names}”的审批配置？${builtInTip}`);
  } catch {
    return;
  }
  deleting.value = true;
  try {
    await delApprovalConfig(targets.map(row => row.id).join(','));
    proxy.$modal.msgSuccess('删除成功');
    tableRef.value?.getList();
  } finally {
    deleting.value = false;
  }
}
</script>

<style scoped>
.flow-node-icon {
  width: 18px;
  height: 18px;
  margin-right: 6px;
  vertical-align: middle;
  object-fit: contain;
}
</style>
