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

<script setup lang="ts">

import {ArrowDown} from "@element-plus/icons-vue";
import {ElMessage} from 'element-plus';

import {computed, onBeforeUnmount, ref} from 'vue';

import {queryTaskOperData} from "../../../api/base";
import {completeTask, resolveTask} from '../../../api/task';

const props = defineProps<{
  commentContent: { approveDesc?: string; approveFileList?: object[] };
  approvalSelection?: string;
  resultLabel?: string;
}>();
const emit = defineEmits(["taskSubmitEvent", "validateForm"]);

//是否是委派任务
const delegationTask = ref(false);

const taskId = ref();
const processInstanceId = ref();

const taskExist = ref(false);
const initialized = ref(false);
const submitting = ref(false);
const submittingOperation = ref('');
let disposed = false;

onBeforeUnmount(() => {
  disposed = true;
});


// 按任务查询当前节点实际勾选的操作，不能仅凭流程类型决定可用按钮。
function handle(tId) {
  if (!tId || tId.length == 0) {
    return;
  }
  taskId.value = tId;

  queryTaskOperData(tId).then(res => {
    let data = res.data;

    processInstanceId.value = data.processInstanceId;

    delegationTask.value = data.frontJoinTask;
    taskExist.value = data.taskExist;
    operList.value = (data.node?.operList ?? []).filter(item => item.checked);
  }).catch(() => {
    // 请求层已提示错误。
  }).finally(() => {
    initialized.value = true;
  });
}

const operList = ref([]);
// 委派任务只显示“提交”，不使用普通审批的通过、驳回选项；已失效任务不提供办理入口。
const approvalOptions = computed(() => taskExist.value && !delegationTask.value
    ? operList.value.map(item => item.key).filter(key => key === 'pass' || key === 'refuse')
    : []);
const showComment = computed(() => taskExist.value && (
    delegationTask.value || approvalOptions.value.length > 0
));
const directOperations = computed(() => operList.value.slice(0, 2)
    .sort((first, second) => Number(first.key === 'pass') - Number(second.key === 'pass')));

// 从表单校验开始防止重复提交；等待校验时若已离开页面，本次操作作废。
async function executeOperMethod(op: string) {
  if (submitting.value || !taskExist.value || (op !== 'pass' && op !== 'refuse')) return;

  submitting.value = true;
  submittingOperation.value = op;
  try {
    const {valid, values} = await new Promise<{ valid: boolean; values?: object }>(resolve => {
      emit('validateForm', op, (valid: boolean, values?: object) => resolve({valid, values}));
    });
    if (!valid || disposed) return;

    const approveResult = op === 'pass';
    // 委派任务提交意见时调用 resolveTask，不直接完成原审批任务。
    const submit = approveResult && delegationTask.value ? resolveTask : completeTask;
    const {approveDesc, approveFileList} = props.commentContent;
    try {
      await submit({
        paramMap: values,
        approveResult,
        processInstanceId: processInstanceId.value,
        taskId: taskId.value,
        approveDesc,
        approveFileList
      });
    } catch {
      // 请求层已提示错误，保留审批意见及附件供重试。
      return;
    }
    if (!disposed) emit('taskSubmitEvent');
  } finally {
    submitting.value = false;
    submittingOperation.value = '';
  }
}

/** 校验审批结果后，提交选定的办理操作。 */
function submitSelection() {
  const operation = props.approvalSelection;
  if (!operation || !approvalOptions.value.includes(operation)) {
    ElMessage.warning(`请选择${props.resultLabel || '审批结果'}`);
    return;
  }
  executeOperMethod(operation);
}

defineExpose({initialized, handle, showComment, submitting, approvalOptions});
</script>

<template>
  <div class="task-approval-actions">
    <slot v-if="taskExist && $slots.default" :options="approvalOptions" :delegated="delegationTask"
          :submit="executeOperMethod"/>
    <template v-else-if="taskExist">
      <el-button v-if="delegationTask" type="primary" :loading="submitting" @click="executeOperMethod('pass')">
        提交
      </el-button>
      <template v-else-if="approvalSelection !== undefined">
        <el-button
            v-if="approvalOptions.length"
            type="primary"
            :loading="submitting"
            @click="submitSelection"
        >
          提交
        </el-button>
      </template>
      <template v-else>
        <el-dropdown v-if="operList.length > 2" :disabled="submitting" @command="executeOperMethod">
          <el-button :disabled="submitting">
            更多
            <el-icon class="el-icon--right">
              <arrow-down/>
            </el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item v-for="item in operList.slice(2)" :key="item.key" :command="item.key"
                                :icon="$icon[item.icon]">
                {{ item.name }}
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <template v-for="item in directOperations" :key="item.key">
          <slot v-if="item.key === 'refuse'" name="before-refuse"/>
          <el-button
              :type="item.key === 'refuse' ? undefined : item.type"
              :loading="submittingOperation === item.key"
              :disabled="submitting && submittingOperation !== item.key"
              @click="executeOperMethod(item.key)"
          >
            {{ item.name }}
          </el-button>
        </template>
      </template>
    </template>
    <slot v-if="!taskExist || delegationTask || !directOperations.some(item => item.key === 'refuse')"
          name="before-refuse"/>
  </div>
</template>

<style scoped>
.task-approval-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.task-approval-actions > .el-button,
.task-approval-actions > :slotted(.el-button) {
  margin-left: 0;
}
</style>
