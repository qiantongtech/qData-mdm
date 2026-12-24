import request from '@/utils/request';

/** 当前用户“我的发起”“抄送给我”两个页签的未读提醒数。 */
export function getFlowUnread() {
  return request({ url: '/flow/message/unread', method: 'get' });
}

// 已读类请求可能在短时间内连续触发（如点击提醒后页签和铃铛同时同步），不做重复提交拦截

/** 进入页签后，把该页签（started 或 cc）的提醒置为已读。 */
export function readFlowTab(tab) {
  return request({ url: '/flow/message/read', method: 'post', params: { tab }, keepOnRouteChange: true, headers: { repeatSubmit: false } });
}

/** 把已不存在的任务的待办提醒置为已读。 */
export function syncTodoMessages() {
  return request({ url: '/flow/message/sync-todo', method: 'post', keepOnRouteChange: true, headers: { repeatSubmit: false } });
}
