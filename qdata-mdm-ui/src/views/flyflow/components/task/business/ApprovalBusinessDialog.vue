<script setup>
import {computed, ref, shallowRef, watch} from 'vue';
import ApprovalApplicationInfo from './ApprovalApplicationInfo.vue';
import FlowFormDialog from '../../flow/FlowFormDialog.vue';
import FlowNodeFormat from '../../flow/FlowNodeFormatData.vue';
import OperUI from '../show/oper.vue';
import CommentHandle from '../handler/components/comment.vue';
import TaskApprovalForm from '../handler/TaskApprovalForm.vue';
import {queryHeaderShow} from '../../../api/base';
import {businessApprovalDetails} from './approvalDetails';

defineProps({showApplicationInfo: Boolean});
const emit = defineEmits(['taskSubmitEvent']);
const visible = ref(false);
const header = ref({});
const flowNodeFormatRef = ref();
const operUIRef = ref();
const commentContent = ref({});
const approvalSelection = ref('');
const detailComponent = shallowRef();
const businessDetailRef = shallowRef();
const task = shallowRef();
const commentRef = ref();
const mode = ref('todo');
const openVersion = ref(0);
const opening = ref(false);
const openFailed = ref(false);
const requiresBusinessComment = computed(() => !!detailComponent.value);
const needsTimeline = computed(() => !!(task.value?.useFlowForm || task.value?.processInstanceId));
const bodyLoading = computed(() => {
  if (opening.value) return true;
  if (openFailed.value || !task.value) return false;
  if ((task.value.useFlowForm || detailComponent.value) && (!businessDetailRef.value || businessDetailRef.value.loading)) return true;
  if (needsTimeline.value && !flowNodeFormatRef.value?.initialQuerySettled) return true;
  return mode.value === 'todo' && !!task.value.taskId && !operUIRef.value?.initialized;
});
// 业务内容或审批进程仍在加载、加载失败时，都不能提交审批。
const canSubmit = computed(() => !bodyLoading.value && !openFailed.value && !businessDetailRef.value?.failed &&
    !flowNodeFormatRef.value?.loading && !flowNodeFormatRef.value?.failed);

/** 先打开弹窗，再解析任务来源；关闭或切换任务后不回填旧结果。 */
async function open(row, displayMode = 'todo', resolveTask) {
  const version = ++openVersion.value;
  const isCurrent = () => visible.value && version === openVersion.value;
  mode.value = displayMode;
  task.value = undefined;
  commentContent.value = {};
  approvalSelection.value = '';
  detailComponent.value = undefined;
  header.value = {};
  openFailed.value = false;
  opening.value = true;
  visible.value = true;
  try {
    const resolved = resolveTask ? await resolveTask(row) : row;
    if (!isCurrent()) return;
    task.value = resolved;
    const {taskId, processInstanceId, flowId, ccId} = resolved;
    const loader = !resolved.useFlowForm && businessApprovalDetails.get(resolved.detailType ?? resolved.bizType);
    await Promise.all([
      queryHeaderShow({taskId, processInstanceId, flowId, ccId}).then(({data}) => {
        if (isCurrent()) header.value = data ?? {};
      }).catch(() => { /* 头部信息不可用时仍可展示正文。 */
      }),
      loader && loader().then(module => {
        if (isCurrent()) detailComponent.value = module.default;
      }),
    ]);
  } catch {
    if (isCurrent()) openFailed.value = true;
  } finally {
    if (isCurrent()) opening.value = false;
  }
}

// 只有办理时的表单修改需要重新计算后续节点，只读详情不随表单变动重算。
function queryNodes(values, from) {
  if (mode.value !== 'todo' || !visible.value || !task.value) return;
  const {taskId, processInstanceId, flowId, ccId} = task.value;
  flowNodeFormatRef.value?.queryData(values, flowId, processInstanceId, taskId, from, ccId);
}

watch(flowNodeFormatRef, timeline => {
  if (!timeline || !visible.value || !task.value) return;
  const {taskId, processInstanceId, flowId, ccId} = task.value;
  timeline.queryData({}, flowId, processInstanceId, taskId, undefined, ccId);
}, {flush: 'post'});
watch(operUIRef, operations => {
  if (visible.value && task.value) operations?.handle(task.value.taskId);
}, {flush: 'post'});

// 业务审批校验意见并传递选人结果；普通流程还需校验节点选人和流程表单。
async function validateForm(operation, callback) {
  if (!canSubmit.value || (requiresBusinessComment.value && operUIRef.value?.showComment && !(await commentRef.value?.validateOpinion()))) {
    callback(false);
    return;
  }
  const nodes = flowNodeFormatRef.value?.formatSelectNodeUser();
  if (task.value.useFlowForm) {
    if (!flowNodeFormatRef.value.validate(operation)) return callback(false);
    businessDetailRef.value.validate((valid, values) => callback(valid, {...values, ...nodes}));
    return;
  }
  callback(true, {...nodes});
}

function onTaskSubmit() {
  visible.value = false;
  emit('taskSubmitEvent');
}

defineExpose({open});
</script>

<template>
  <flow-form-dialog
      v-model="visible"
      :body-loading="bodyLoading"
      :title="businessDetailRef?.dialogLabels?.title || header.processName || task?.processName || '任务详情'"
      :comment-title="businessDetailRef?.dialogLabels?.commentTitle"
      :pane-title="task?.useFlowForm ? '申请表单' : ''"
  >
    <el-empty v-if="openFailed" description="任务详情加载失败"/>
    <task-approval-form v-else-if="task?.useFlowForm" :key="openVersion" ref="businessDetailRef" :task="task"
                        @form-value-change="queryNodes"
    />
    <component
        :is="detailComponent"
        v-else-if="detailComponent"
        ref="businessDetailRef"
        :key="openVersion"
        :biz-id="task.bizId"
        :process-instance-id="task.processInstanceId"
        :task-id="task.taskId"
        :mode="mode"
    >
      <template v-if="mode === 'todo' || showApplicationInfo" #application-info="{ modelName, modelCode }">
        <approval-application-info
            :model-name="modelName"
            :model-code="modelCode"
            :applicant-name="task.rootUserName"
            :applicant-id="task.rootUserId"
        />
      </template>
    </component>
    <el-empty v-else-if="task" description="该业务暂未提供审批详情"/>
    <template v-if="mode === 'todo' && operUIRef?.showComment" #comment>
      <comment-handle
          ref="commentRef"
          :key="openVersion"
          v-model:approval-selection="approvalSelection"
          :approval-options="operUIRef.approvalOptions"
          result-label="审批结果"
          :comment-required="requiresBusinessComment"
          :content="commentContent"
          :disabled="operUIRef.submitting"
      />
    </template>
    <template #approval>
      <flow-node-format :key="openVersion" v-if="needsTimeline" ref="flowNodeFormatRef" :instance="header"
                        parent-loads-initially
      />
    </template>
    <template #footer>
      <el-button @click="visible = false">取 消</el-button>
      <oper-u-i
          v-if="mode === 'todo' && task"
          v-show="canSubmit"
          :key="openVersion"
          ref="operUIRef"
          :comment-content="commentContent"
          :approval-selection="approvalSelection"
          result-label="审批结果"
          @validate-form="validateForm"
          @task-submit-event="onTaskSubmit"
      />
    </template>
  </flow-form-dialog>
</template>
