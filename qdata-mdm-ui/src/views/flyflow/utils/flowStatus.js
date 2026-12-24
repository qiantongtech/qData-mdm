/** Shared process-instance status labels for the task management lists. */
export const flowStatuses = {
  1: {label: '进行中', type: 'primary'},
  2: {label: '已结束', type: 'success'},
  3: {label: '已撤销', type: 'warning'},
};

export function getFlowStatus(status) {
  return flowStatuses[Number(status)];
}
