<script setup>
import {onDeactivated, onUnmounted, ref} from 'vue';
import {useRoute, useRouter} from 'vue-router';
import {openApprovalPage, taskDetailLoader} from './business/approvalDetails';
import ApprovalBusinessDialog from './business/ApprovalBusinessDialog.vue';
import {getTask} from '../../api/task';
import {getApprovalInstance} from '@/api/flow/approvalInstance';

const props = defineProps({readOnly: Boolean, showApplicationInfo: Boolean, taskTab: {type: String, default: ''}});
const emit = defineEmits(['taskSubmitEvent']);
const dialog = ref();
const router = useRouter();
const route = useRoute();
let opening = 0;
onDeactivated(() => {
  opening++;
});
onUnmounted(() => {
  opening++;
});

/** 消息入口可能只提供任务编号，先补齐流程上下文。 */
async function resolveTask(row) {
  const [taskResult, instanceResult] = await Promise.allSettled([
    row.taskId && (!row.processInstanceId || !row.flowId) ? getTask(row.taskId) : undefined,
    row.processInstanceId ? getApprovalInstance(row.processInstanceId) : undefined,
  ]);

  const data = taskResult.value?.data;
  const task = {
    ...row,
    processInstanceId: row.processInstanceId || data?.processInstanceId,
    flowId: row.flowId || data?.flowId,
  };
  if (!task.processInstanceId && taskResult.status === 'rejected') throw taskResult.reason;

  try {
    if (task.processInstanceId) {
      if (instanceResult.status === 'rejected') throw instanceResult.reason;
      const {data: instance} = row.processInstanceId
          ? instanceResult.value
          : await getApprovalInstance(task.processInstanceId);
      if (instance?.submitSource === 'SYSTEM') {
        return {
          ...task,
          instance,
          bizType: instance.bizType,
          detailType: instance.detailType,
          bizId: instance.bizId
        };
      }
      return {...task, instance, useFlowForm: true};
    }
  } catch (error) {
    if (props.taskTab) throw error;
    console.warn('审批来源查询失败，回退流程弹窗', error);
  }
  return {...task, useFlowForm: true};
}

// 工作台内置业务和普通流程使用独立详情页；未指定任务页签的入口仍沿用弹窗。
async function deal(row) {
  const mode = props.readOnly ? 'view' : 'todo';
  if (!props.taskTab) return dialog.value.open(row, mode, resolveTask);
  const version = ++opening;
  const from = route.fullPath;
  let task;
  try {
    task = await resolveTask(row);
  } catch {
    return; // 请求层已提示任务加载失败。
  }
  // 解析实例期间若已切换任务或离开列表，丢弃旧结果，避免将用户带回上一条任务。
  if (version !== opening || from !== route.fullPath) return;
  if (!task.processInstanceId || (!task.useFlowForm && !taskDetailLoader(task.instance))) {
    return dialog.value.open(task, mode);
  }
  const {processInstanceId, taskId, flowId, ccId} = task;
  const {menuPath, _t} = route.query;
  return openApprovalPage(router, {
    name: 'FlowTaskApproval',
    query: {processInstanceId, taskId, flowId, ccId, tab: props.taskTab, menuPath},
    // 从通知直接办理时，浏览器返回不再触发同一条通知。
    replace: !!_t && route.query.taskId === taskId,
  }, task.instance);
}

defineExpose({deal});
</script>

<template>
  <approval-business-dialog ref="dialog" :show-application-info="showApplicationInfo"
                            @task-submit-event="emit('taskSubmitEvent')"
  />
</template>
