/** 待办任务数量发生变化（如办理了任务）时在 window 上派发的事件，顶部消息入口和“我的任务”页据此刷新数量。 */
export const FLOW_TASK_CHANGED_EVENT = 'qdata-flow-task-changed';

export function notifyFlowTaskChanged() {
  window.dispatchEvent(new CustomEvent(FLOW_TASK_CHANGED_EVENT));
}
