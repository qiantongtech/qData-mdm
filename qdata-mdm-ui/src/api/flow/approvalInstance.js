import request from '@/utils/request';

/** 查询流程实例的提交来源和关联业务。 */
export function getApprovalInstance(processInstanceId) {
  return request({
    url: `/flow/approval/instance/${encodeURIComponent(processInstanceId)}`,
    method: 'get',
  });
}
