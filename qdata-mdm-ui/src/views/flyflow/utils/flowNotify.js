import { reactive } from 'vue';
import { queryMineTask } from '../api/task';
import { getFlowUnread, readFlowTab, syncTodoMessages } from '@/api/flow/message';

/**
 * 流程提醒数量，顶部消息入口和“我的任务”页共用。
 * todo 为待办任务数；started、cc 为“我的发起”“抄送给我”的未读提醒数。
 */
export const flowCounts = reactive({ todo: 0, started: 0, cc: 0 });

/** 重新读取数量，单项读取失败时保持原值。 */
export function loadFlowCounts() {
  queryMineTask({ pageNum: 1, pageSize: 1, includeFormSummary: false })
    .then(({ data }) => {
      flowCounts.todo = Number(data?.total) || 0;
    })
    .catch(() => {});
  getFlowUnread()
    .then(({ data }) => {
      flowCounts.started = Number(data?.started) || 0;
      flowCounts.cc = Number(data?.cc) || 0;
    })
    .catch(() => {});
}

const reading = new Set();

/** 进入“我的发起”或“抄送给我”页签后，把该页签的提醒置为已读。 */
export function markFlowTabRead(tab) {
  if (!['cc', 'started'].includes(tab) || !flowCounts[tab] || reading.has(tab)) return;
  reading.add(tab);
  readFlowTab(tab).then(() => {
    flowCounts[tab] = 0;
    window.dispatchEvent(new CustomEvent('qdata-message-changed'));
  }).catch(() => {}).finally(() => reading.delete(tab));
}

/** 任务办理后：已不存在的任务的待办提醒置为已读，再刷新数量。 */
export function syncAfterTaskChanged() {
  syncTodoMessages().catch(() => {}).finally(loadFlowCounts);
}
