<script setup>
import {computed, ref, shallowRef, watch, watchPostEffect} from 'vue';
import {useRoute, useRouter} from 'vue-router';
import useTagsViewStore from '@/store/system/tagsView';
import {parseTime} from '@/utils/anivia';
import {queryHeaderShow} from '../../api/base';
import {resolveApprovalPage} from '../../components/task/business/approvalDetails';
import FlowNodeFormatData from '../../components/flow/FlowNodeFormatData.vue';
import {notifyFlowTaskChanged} from '../../utils/taskEvent';
import ApprovalModelInfo from './ApprovalModelInfo.vue';
import ApprovalActions from './ApprovalActions.vue';
import TaskApprovalForm from '../../components/task/handler/TaskApprovalForm.vue';

defineOptions({name: 'FlowTaskApproval'});
const route = useRoute();
const router = useRouter();
const tags = useTagsViewStore();
const task = shallowRef();
const detailComponent = shallowRef();
const business = shallowRef();
const actions = ref();
const modelInfo = ref();
const timeline = ref();
const header = ref({});
const loading = ref(true);
const failed = ref(false);
const reload = ref(0);
const snapshot = computed(() => business.value?.detail);
// 优先传递入口已获准查看的快照，尤其不能把单条主数据的明细重新查成整批申请。
const businessProps = computed(() => {
  if (task.value?.requestDetail) {
    return {requestDetail: task.value.requestDetail, recordOnly: task.value.recordOnly, onReload: () => reload.value++};
  }
  if (task.value?.initialDetail) return {initialDetail: task.value.initialDetail};
  if (task.value?.modelDetail || snapshot.value?.bizType === 'MODEL_PUBLISH') {
    return {initialDetail: task.value?.modelDetail, currentModel: modelInfo.value?.model};
  }
  return {};
});
// 普通表单没有业务快照，表单和审批进程都就绪后才可办理。
const ready = computed(() => !loading.value && !!business.value && (task.value.useFlowForm || !!snapshot.value) &&
    !business.value.loading && !business.value.failed && !!timeline.value?.initialQuerySettled &&
    !timeline.value.loading && !timeline.value.failed);
const title = computed(() => business.value?.dialogLabels?.title || header.value.processName || '审批详情');

const results = {
  1: {label: '已通过', type: 'success'},
  2: {label: '已驳回', type: 'danger'},
  3: {label: '已撤回', type: 'info'},
};
const status = computed(() => results[header.value.processInstanceResult] ||
    (header.value.endTime ? {label: '已结束', type: 'info'} : {label: '待审批', type: 'warning'}));

// 并行分支可能同时有多个办理节点，按流程树顺序收集各分支的在办节点。
function runningNodes(nodes) {
  return (nodes || []).flatMap(node => [
    ...(Number(node.status) === 1 && node.name ? [node.name] : []),
    ...(node.branch || []).flatMap(branch => runningNodes(branch.children)),
  ]);
}

const currentNode = computed(() => {
  if (!task.value?.processInstanceId) return '—';
  // 以实例终态为准，已结束的流程不再显示分支中残留的在办节点。
  if (header.value.endTime || results[header.value.processInstanceResult]) return '流程结束';
  return runningNodes(timeline.value?.nodes).join('、') || '—';
});

// 直达和刷新都重新校验业务归属，记录入口不接受待办参数。
watch([() => route.fullPath, reload], async (_, __, onCleanup) => {
  if (route.name !== 'FlowTaskApproval') return;
  let current = true;
  onCleanup(() => {
    current = false;
  });
  loading.value = true;
  failed.value = false;
  task.value = undefined;
  detailComponent.value = undefined;
  header.value = {};
  try {
    const {context, load, task: data} = await resolveApprovalPage(route.query);
    if (!current) return;
    if (!data.useFlowForm && (!load || !data.bizId)) throw new Error('未找到审批业务');
    const headerRequest = context.processInstanceId ? queryHeaderShow(context) : null;
    // 历史流程头部不可用时仍展示已鉴权的业务快照。
    const hasSnapshot = data.requestDetail || data.modelDetail || data.initialDetail;
    const [component, response] = await Promise.all([
      load?.(),
      hasSnapshot ? headerRequest?.catch(() => null) : headerRequest,
    ]);
    if (!current) return;
    header.value = response?.data || {};
    detailComponent.value = component?.default;
    task.value = data;
  } catch {
    if (current) {
      failed.value = true;
      loading.value = false;
    }
  }
}, {immediate: true});

// 首屏等各分区完成首次请求（含失败）再一起显示，后续局部重试不遮挡整页。
watchPostEffect(() => {
  if (!loading.value || !task.value) return;
  if (!business.value || business.value.loading || business.value.dictLoading) return;
  if (snapshot.value && !modelInfo.value?.initialized) return;
  if (task.value.processInstanceId && !timeline.value?.initialQuerySettled) return;
  if (task.value.mode === 'todo' && task.value.taskId && !actions.value?.initialized) return;
  loading.value = false;
});

// 首次加载查询实例进程；只有待办表单的修改才触发后续节点重算。
function queryNodes(values, from) {
  if (!task.value || (values && task.value.mode !== 'todo')) return;
  const {flowId, processInstanceId, taskId, ccId} = task.value;
  timeline.value?.queryData(values || {}, flowId, processInstanceId, taskId, from, ccId);
}

watch(timeline, view => {
  if (view) queryNodes();
}, {flush: 'post'});

// 返回业务详情时还原审批记录页签；从工作台办理成功后才通知任务列表刷新。
async function back(submitted = false) {
  const {
    tab,
    menuPath,
    masterDataId,
    instanceId,
    modelId,
    modelVersionId,
    from,
    requestId,
    issueTaskId,
    pendingId
  } = route.query;
  await tags.delView(route);
  if (tab === 'mergeRecord' && typeof pendingId === 'string' && /^[1-9]\d*$/.test(pendingId)) {
    return router.replace({name: 'mergeManageDetail', query: {id: pendingId, view: '1', tab: 'approval'}});
  }
  if (tab === 'qualityRecord' && typeof issueTaskId === 'string' && /^[1-9]\d*$/.test(issueTaskId)) {
    return router.replace({name: 'QualityIssueTaskDetail', query: {id: issueTaskId, tab: 'approval'}});
  }
  if (tab === 'modelRecord' && typeof modelId === 'string' && /^[1-9]\d*$/.test(modelId)) {
    return router.replace({name: 'modelBaseDetail', query: {id: modelId, tab: 'approvals'}});
  }
  if (tab === 'myRequest' && typeof requestId === 'string' && /^[1-9]\d*$/.test(requestId)) {
    return router.replace({name: 'masterChangeRequestDetail', params: {requestId}, query: {tab: 'approvals'}});
  }
  if (tab === 'masterRecord' && masterDataId) {
    return router.replace({
      name: 'masterInstanceRecordDetail', params: {masterDataId},
      query: {instanceId, modelId, modelVersionId, from, tab: 'approvals'},
    });
  }
  await router.replace({path: '/flowTask', query: {tab, menuPath}});
  if (submitted) notifyFlowTaskChanged();
}
</script>

<template>
  <main v-loading="loading" class="task-approval-page" :aria-busy="loading">
    <header class="approval-header">
      <div class="app-container approval-heading">
        <div class="infotop">
          <div class="infotop-title">
            <div class="task-item">
              <h2 class="task-name">{{ title }}</h2>
              <dict-tag v-if="task?.requestDetail" dict="master_change_request_status"
                        :value="task.requestDetail.approvalStatus"
              />
              <dict-tag v-else-if="task" :type="status.type">{{ status.label }}</dict-tag>
            </div>
          </div>
        </div>
        <div class="approval-controls">
          <el-button @click="back()">返回</el-button>
          <ApprovalActions v-if="task?.mode === 'todo'" ref="actions" :task-id="task.taskId" :ready="ready"
                           :timeline="timeline" :flow-form="task.useFlowForm ? business : null" @submitted="back(true)"
          />
        </div>
      </div>
      <div v-if="task" class="approval-summary">
        <span>提交人：{{ task.submitterName || snapshot?.applicantName || header.starterName || '—' }}</span>
        <span>提交时间：{{ parseTime(task.submitTime || snapshot?.submitTime || header.startTime) || '—' }}</span>
        <span>申请编号：{{ task.processInstanceId || '—' }}</span>
        <span>当前节点：{{ currentNode }}</span>
      </div>
    </header>
    <el-empty v-if="failed" class="approval-section" description="无法加载审批详情">
      <el-button @click="reload++">重试</el-button>
    </el-empty>
    <template v-else-if="task">
      <section v-if="task.useFlowForm" class="approval-section approval-form">
        <h3 class="h2-titles">申请表单</h3>
        <TaskApprovalForm ref="business" :task="task" @form-value-change="queryNodes"/>
      </section>
      <div v-else class="approval-business" :aria-busy="!!business?.loading">
        <section v-if="snapshot" class="approval-section">
          <ApprovalModelInfo ref="modelInfo" :snapshot="snapshot"/>
        </section>
        <section v-show="business?.hasContent !== false" class="approval-section">
          <component :is="detailComponent" ref="business" :biz-id="task.bizId"
                     :process-instance-id="task.processInstanceId"
                     :task-id="task.taskId" :mode="task.mode" standalone
                     v-bind="businessProps"
          />
        </section>
      </div>
      <section v-if="task.processInstanceId" class="approval-section approval-timeline-section">
        <FlowNodeFormatData ref="timeline" :instance="header" timeline-title="审批进程"
                            node-cards parent-loads-initially
        />
      </section>
    </template>
  </main>
</template>

<style scoped lang="scss">
.task-approval-page {
  min-height: 100%;
  padding: 16px;
  background: #f0f2f5;
  color: var(--el-text-color-primary);
  font-size: 14px;
}

// 保留挂载和布局测量，避免表格在隐藏期间按零宽度初始化。
.task-approval-page[aria-busy="true"] {
  height: 100%;
  overflow: hidden;

  > .approval-header, > .approval-business, > .approval-section {
    visibility: hidden;
  }
}

.approval-header, .approval-section {
  background: var(--el-bg-color);
  padding: 0 20px;
}

.approval-heading, .approval-controls, .approval-summary {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.approval-heading {
  min-height: 64px;
  margin: 0;
  padding: 12px 0;
  background: transparent;

  .task-name {
    margin: 0;
    font: inherit;
    overflow-wrap: anywhere;
  }
}

.approval-controls {
  margin-left: auto;
}

.approval-summary {
  padding: 14px 0;
  gap: 10px 40px;
  border-top: 1px solid var(--el-border-color-light);
  color: var(--el-text-color-regular);
  overflow-wrap: anywhere;
}

.approval-section {
  margin-top: 15px;
  padding-block: 20px;
}

.approval-timeline-section {
  :deep(.approval-timeline .el-tag) {
    align-self: center;
    height: 20px;
    padding: 0 7px;
    border: 0;
    border-radius: var(--qt-radius-small);
    font-size: 10px;
    font-weight: var(--qt-font-weight-regular);
  }
}

.approval-business {
  // 各审批组件复用页面容器的主题样式，内容边距统一由外层分区提供。
  :deep(.app-container.m0) {
    margin: 0;
    min-height: 0;
    background: transparent;
  }

  // 快照表格在本地分页，业务数据就绪后不再显示表格和详情的残留遮罩。
  &[aria-busy="false"] :deep(.el-loading-mask) {
    display: none;
  }

  :deep(.el-descriptions) {
    container-type: inline-size;
    --el-text-color-regular: #333;
    --el-text-color-primary: #333;
  }

  :deep(.el-descriptions__table) {
    table-layout: fixed;
  }

  :deep(.el-descriptions__cell) {
    overflow-wrap: anywhere;
    white-space: pre-wrap;
  }

  :deep(.el-descriptions__label) {
    /* 三列时为六字字段名留足空间，宽屏沿用 DescriptionsInfo 的 200px。 */
    width: clamp(112px, 12.5cqi, 200px);
    font-weight: var(--qt-font-weight-medium);
  }

  :deep(.h2-titles) {
    margin: 0;
    line-height: normal;
  }

  :deep(.mb15) {
    margin-bottom: 15px;
  }
}

.approval-form {
  .h2-titles {
    margin: 0 0 20px;
    line-height: normal;
  }

  :deep(.el-form-item:last-child) {
    margin-bottom: 0 !important;
  }

  :deep(.el-textarea__inner) {
    min-height: 100px !important;
  }
}

@media (max-width: 799px) {
  .task-approval-page {
    padding: 8px;
  }
  .approval-header, .approval-section {
    padding-inline: 12px;
  }
}
</style>
