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
  <el-form ref="configForm" label-position="top" class="node-config">
    <el-form-item label="节点名称" required>
      <el-input v-model="nameDraft" @change="rename"/>
    </el-form-item>
    <el-form-item v-if="node.type === 0" label="发起人">
      <span>{{ store.step1.rangeList?.map(person => person.name).join('、') || '由基础信息指定' }}</span>
    </el-form-item>

    <div v-if="node.type === 1 || node.type === 2" class="member-settings">
      <el-form-item label="选择成员">
        <el-input :model-value="memberNames" placeholder="请选择成员" readonly
                  :suffix-icon="ArrowDown" aria-haspopup="dialog" class="approval-setting-select"
                  @click="membersOpen = true" @keydown.enter.prevent="membersOpen = true"
                  @keydown.space.prevent="membersOpen = true"/>
      </el-form-item>
      <employees-dialog v-model:visible="membersOpen" :data="node.nodeUserList" org-tree-view
                        :append-to="configForm?.$el.closest('.app-container') || 'body'"
                        @change="applyMembers"/>
      <el-form-item v-if="node.type === 1" label="多人审批方式">
        <el-select v-model="node.multipleMode" class="approval-setting-select">
          <el-option label="会签" :value="1"/>
          <el-option label="或签" :value="2"/>
          <el-option label="依次审批" :value="3"/>
        </el-select>
      </el-form-item>
      <el-form-item v-if="node.type === 1" label="审批人为空时">
        <el-select v-model="node.nobody.handler" class="approval-setting-select">
          <el-option label="自动通过" value="TO_PASS"/>
          <el-option label="自动拒绝" value="TO_REFUSE"/>
          <el-option label="指定人员" value="TO_USER"/>
          <el-option label="转交给流程管理员" value="TO_ADMIN"/>
        </el-select>
        <select-show v-if="node.nobody.handler === 'TO_USER'" v-model:orgList="node.nobody.assignedUser" type="user" org-tree-view
                     :multiple="false"/>
      </el-form-item>
    </div>

    <el-collapse v-if="[0, 1, 2, 7].includes(node.type) || isCondition" v-model="openSections" class="config-sections">
      <el-collapse-item v-if="node.type === 1" name="operations" title="操作权限">
        <div v-for="item in node.operList" :key="item.key" class="operation">
          <el-checkbox v-model="item.checked">{{ item.defaultName }}</el-checkbox>
          <el-input v-model="item.name" :aria-label="`${item.defaultName}按钮名称`"
                    @blur="item.name = item.name.trim() || item.defaultName"/>
        </div>
      </el-collapse-item>
      <el-collapse-item v-if="[0, 1, 2].includes(node.type)" name="permissions" title="表单权限" class="marked-section">
        <form-perm class="canvas-form-permissions" :form-perm="node.formPerms"/>
      </el-collapse-item>

      <el-collapse-item v-if="node.type === 7" name="delay" title="延时设置" class="delay-settings">
        <el-switch v-model="node.mode" active-text="固定时长" inactive-text="固定时间点" @change="node.value = ''"/>
        <el-input v-if="node.mode" v-model="node.value" type="number" placeholder="请输入时长">
          <template #append>
            <el-select v-model="node.delayUnit" style="width: 86px">
              <el-option v-for="unit in delayUnitOpts" :key="unit.value" :label="unit.label" :value="unit.value"/>
            </el-select>
          </template>
        </el-input>
        <el-date-picker v-else v-model="node.value" type="datetime" value-format="YYYY-MM-DD HH:mm:ss"
                        placeholder="请选择时间点"/>
      </el-collapse-item>

      <el-collapse-item v-if="isCondition" name="condition" class="marked-section">
        <template #title>
          <span class="h2-titles"
                :title="branchParent.type === 4 ? '按优先级执行首个命中的分支。全部未命中时，结束当前路径。' : isParallel ? '命中的分支并行执行，留空的分支始终执行。全部未命中时，结束当前路径。' : undefined">分支条件</span>
        </template>
        <condition-group :data="node" :allow-empty="isParallel" compact/>
      </el-collapse-item>
    </el-collapse>

    <el-form-item label="节点说明">
      <el-input type="textarea" :rows="3" v-model="remarkDraft" placeholder="请输入节点说明"
                @change="node.nodeRemark = $event"/>
    </el-form-item>
  </el-form>
</template>
<script setup>
import {computed, ref, watch, watchEffect} from 'vue';
import {ArrowDown} from '@element-plus/icons-vue';
import EmployeesDialog from '../../../orgselect/employeesDialog.vue';
import FormPerm from '../../../drawer/components/formPerm.vue';
import ConditionGroup from '../../../drawer/components/conditionGroup.vue';
import {delayUnitOpts, nodeData} from '../../../../utils/const';
import {deepCopy} from '../../../../utils/objutil';
import SelectShow from '../../../orgselect/selectAndShow.vue';
import {useFlowStore} from '../../../../stores/flow';
import checks from '../../../../utils';

const props = defineProps({node: {type: Object, required: true}, branchParent: Object});

const store = useFlowStore();
const configForm = ref();
const membersOpen = ref(false);
const memberNames = computed(() => props.node.nodeUserList.map(member => member.name).join('、'));

function applyMembers(members) {
  props.node.nodeUserList = members;
  membersOpen.value = false;
}

const openSections = ref(['operations', 'permissions', 'delay', 'condition']);
const nameDraft = ref('');
const remarkDraft = ref('');
watch(() => props.node.nodeName, value => {
  nameDraft.value = value;
}, {immediate: true});
watch(() => props.node.nodeRemark, value => {
  remarkDraft.value = value || '';
}, {immediate: true});

function rename(value) {
  nameDraft.value = value.trim() || props.node.nodeName;
  props.node.nodeName = nameDraft.value;
}

const isParallel = computed(() => Number(props.branchParent?.type) === 5);
const isCondition = computed(() => isParallel.value || [4, 8].includes(props.branchParent?.type));
watch(() => [props.node, isParallel.value], ([node, parallel]) => {
  if (!parallel) return;
  node.mode ??= true;
  node.groupRelationMode ??= true;
  node.groupRelation ??= [];
}, {immediate: true});
// Older saved nodes may predate some editor fields. Keep their values and links intact.
watch(() => props.node, node => {
  const defaults = nodeData[node.type];
  if (!defaults) return;
  for (const key of Object.keys(defaults)) {
    if (!['childNode', 'id'].includes(key) && node[key] === undefined) node[key] = deepCopy(defaults[key]);
  }
}, {immediate: true});
watchEffect(() => {
  const node = props.node;
  if (![0, 1, 2].includes(node.type)) return;
  const permissions = node.formPerms ?? (node.formPerms = {});
  const fieldIds = new Set(store.step2.map(field => String(field.id)));
  for (const id of fieldIds) permissions[id] ??= node.type === 0 ? 'E' : 'R';
  for (const id of Object.keys(permissions)) if (!fieldIds.has(id)) delete permissions[id];
});
watchEffect(() => {
  const node = props.node;
  const method = {0: 'checkStarter', 1: 'checkApproval', 2: 'checkCopy', 7: 'checkDelay'}[node.type];
  if (method) {
    const result = checks[method](node);
    node.error = !result.ok;
    node.errorMsg = result.msg;
  } else if (isCondition.value) {
    const parent = props.branchParent;
    const index = parent.conditionNodes.findIndex(branch => branch.id === node.id);
    if (index < 0) return;
    const result = checks.checkCondition(parent, index);
    node.error = !result.ok;
    node.errorMsg = result.msg;
    node.placeHolder = result.ok ? checks.conditionStr(parent, index) : result.msg;
  }
});
</script>
<style scoped>
.node-config {
  --node-config-title-font-family: "PingFang SC", sans-serif;
  --node-config-title-color: #333333;
  display: grid;
  row-gap: 15px;
  padding-top: 15px;
}

.node-config > :deep(.el-form-item),
.member-settings > :deep(.el-form-item:last-child) {
  margin-bottom: 0;
}

.config-sections {
  --el-collapse-header-font-size: 14px;
  --el-collapse-border-color: var(--el-border-color);
  /* 每项已自带 1px 底边，避免末项与容器的底边叠加。 */
  border-bottom: 0;
  display: grid;
  row-gap: 0;
}

.node-config :deep(.el-form-item__label),
.config-sections :deep(.el-collapse-item__header),
.config-sections :deep(.el-card__header .card-header > span),
.marked-section .h2-titles {
  color: var(--node-config-title-color);
  font-family: var(--node-config-title-font-family);
  font-size: 14px;
  line-height: 22px;
  font-weight: var(--qt-font-weight-regular);
}

.node-config :deep(.el-form-item__label) {
  margin-bottom: 8px;
  padding: 0 12px 0 0;
}

.config-sections :deep(.el-collapse-item) {
  margin-bottom: 0;
}

.config-sections :deep(.el-collapse-item__header) {
  height: auto;
  padding: 8px 0;
}

.config-sections :deep(.el-collapse-item__arrow) {
  order: 1;
  margin: 0 var(--qt-space-2, 8px) 0 auto;
}

.config-sections :deep(.el-collapse-item__content) {
  padding-top: 8px;
  padding-bottom: 0;
}

.marked-section .h2-titles {
  margin: 0;
}

.config-sections :deep(.marked-section .h2-titles::before) {
  display: none;
}

.canvas-form-permissions {
  --form-permission-setting-width: 60%;
}

.canvas-form-permissions :deep(thead th) {
  font-weight: var(--qt-font-weight-regular);
}

.member-settings :deep(.el-input__inner[readonly]) {
  cursor: pointer;
}

.approval-setting-select {
  width: 100%;
}

.operation {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.operation:last-child {
  margin-bottom: 0;
}

.delay-settings :deep(.el-collapse-item__content) {
  padding-bottom: 8px;
}

.delay-settings :deep(.el-input) {
  width: 100%;
}
</style>
