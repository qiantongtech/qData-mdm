import {getApprovalInstance} from '@/api/flow/approvalInstance';
import {getMergePending} from '@/api/merge/manage';
import {getModelApproval} from '@/api/model/base/base';
import {getQualityIssueTaskApprovalDetail} from '@/api/quality/issueTask/issueTask';
import {
    getMasterChangeRecordApprovalDetail,
    getMasterChangeRequestDetail,
    MASTER_MAINTENANCE_DRAFT_STATUS,
} from '@/api/master/change/request';

// 与各业务 ApprovalHandler.detailType() 对应。任务详情页与业务侧的只读弹窗复用同一份映射。
export const businessApprovalDetails = new Map([
    ['MODEL_BASE', () => import('@/views/model/base/approval/index.vue')],
    ['MERGE_RESULT_APPROVAL', () => import('@/views/merge/manage/components/MergeApprovalDetail.vue')],
    ['QUALITY_ISSUE_TASK_APPROVAL', () => import('@/views/quality/issueTask/components/QualityRectificationApprovalDetail.vue')],
    ['MASTER_CHANGE', () => import('@/views/master/change/request/components/MasterChangeApprovalDetail.vue')],
]);

// 只有系统发起且已注册的业务才加载专用详情组件。
export function taskDetailLoader(instance) {
    if (instance?.submitSource === 'SYSTEM') {
        return businessApprovalDetails.get(instance.detailType ?? instance.bizType);
    }
}

// 列表识别业务后只交给本次导航使用，不把申请信息写入地址、浏览器历史或持久缓存。
let openingInstance;

export async function openApprovalPage(router, location, instance) {
    // 普通流程可能没有业务登记，空结果也只复用到本次导航结束。
    const opening = {processInstanceId: location.query?.processInstanceId, instance};
    openingInstance = opening;
    try {
        return await router.push(location);
    } finally {
        // 连续打开两条任务时，先结束的导航不能清掉后一次导航的实例。
        if (openingInstance === opening) openingInstance = undefined;
    }
}

// 仅复用本次导航中同一流程的实例；刷新页面或从链接直达时重新查询。
export async function resolveApprovalInstance(processInstanceId) {
    if (openingInstance?.processInstanceId === processInstanceId) return openingInstance.instance;
    return (await getApprovalInstance(processInstanceId)).data;
}

// 按入口构造进程查询参数、业务组件和任务上下文。只有携带任务 ID 的待办入口可办理。
export async function resolveApprovalPage(query) {
    const {processInstanceId, taskId, flowId, ccId, tab} = query;
    if (tab === 'qualityRecord' || tab === 'mergeRecord') {
        const merge = tab === 'mergeRecord';
        const bizId = merge ? query.pendingId : query.issueTaskId;
        const bizType = merge ? 'MERGE_RESULT_APPROVAL' : 'QUALITY_ISSUE_TASK_APPROVAL';
        const getSnapshot = merge ? getMergePending : getQualityIssueTaskApprovalDetail;
        if (typeof bizId !== 'string' || !/^[1-9]\d*$/.test(bizId) ||
            typeof processInstanceId !== 'string' || !processInstanceId.trim() ||
            (taskId != null && typeof taskId !== 'string')) throw new Error('无效的审批参数');
        // 每次重新提交都有独立流程；只有当前用户本人的任务可以作为查看凭证。
        const context = {processInstanceId, taskId};
        const [instance, {data}] = await Promise.all([
            resolveApprovalInstance(processInstanceId),
            getSnapshot(bizId, {...context, readOnly: true}),
        ]);
        // 同一业务可反复提交，展示前同时核对业务类型、业务主键和本次流程实例。
        if (!data || instance?.bizType !== bizType || String(instance.bizId) !== bizId ||
            instance.processInstanceId !== processInstanceId) throw new Error('审批记录不匹配');
        return {
            context,
            load: taskDetailLoader(instance),
            task: {...instance, ...context, mode: 'view', initialDetail: data},
        };
    }
    if (tab === 'modelRecord') {
        const {modelId} = query;
        if (typeof modelId !== 'string' || !/^[1-9]\d*$/.test(modelId) ||
            typeof processInstanceId !== 'string' || !processInstanceId.trim()) throw new Error('无效的模型审批参数');
        // 模型历史只能查看。由模型接口校验流程归属和查看权限后，再加载审批进程。
        const [instance, {data}] = await Promise.all([
            resolveApprovalInstance(processInstanceId),
            getModelApproval(modelId, {processInstanceId, readOnly: true}),
        ]);
        // 模型修改、发布和停用共用详情组件，还需核对快照中的具体操作类型。
        if (!data || instance?.detailType !== 'MODEL_BASE' || String(instance.bizId) !== modelId ||
            instance.bizType !== data.bizType || instance.processInstanceId !== processInstanceId) throw new Error('模型审批记录不匹配');
        return {
            context: {processInstanceId},
            load: taskDetailLoader(instance),
            task: {...instance, processInstanceId, mode: 'view', modelDetail: data},
        };
    }
    if (tab !== 'masterRecord' && tab !== 'myRequest') {
        const context = {processInstanceId, taskId, flowId, ccId};
        if (!processInstanceId || Object.values(context).some(Array.isArray)) throw new Error('无效的流程参数');
        const instance = await resolveApprovalInstance(processInstanceId);
        const mode = tab === 'pending' && taskId ? 'todo' : 'view';
        const useFlowForm = instance?.submitSource !== 'SYSTEM';
        return {context, load: taskDetailLoader(instance), task: {...context, ...instance, mode, useFlowForm}};
    }

    // 本人申请查看整批，主数据入口仅查看当前记录。两者都以业务接口返回的流程为准。
    const {instanceId, masterDataId, requestId} = query;
    const recordOnly = tab === 'masterRecord';
    const ids = recordOnly ? [instanceId, masterDataId, requestId] : [requestId];
    if (!ids.every(id => typeof id === 'string' && /^[1-9]\d*$/.test(id))) {
        throw new Error('无效的主数据审批参数');
    }
    const {data} = recordOnly
        ? await getMasterChangeRecordApprovalDetail(instanceId, masterDataId, requestId)
        : await getMasterChangeRequestDetail(requestId);
    if (!data?.submitTime || String(data.approvalStatus) === MASTER_MAINTENANCE_DRAFT_STATUS) {
        throw new Error('申请尚未提交');
    }
    return {
        context: {processInstanceId: data.processInstanceId},
        load: businessApprovalDetails.get('MASTER_CHANGE'),
        task: {
            bizId: data.requestId,
            processInstanceId: data.processInstanceId,
            requestDetail: data,
            recordOnly,
            mode: 'view'
        },
    };
}
