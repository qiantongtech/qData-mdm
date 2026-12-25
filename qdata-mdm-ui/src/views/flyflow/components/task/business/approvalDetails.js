import {getApprovalInstance} from '@/api/flow/approvalInstance';

// 可在此注册自定义业务审批详情组件，键为业务类型或 ApprovalHandler.detailType()。
export const businessApprovalDetails = new Map();

// 只有系统发起且已注册详情组件的业务走独立审批页；普通流程保留原表单。
export function taskDetailLoader(instance) {
    if (instance?.submitSource === 'SYSTEM') {
        return businessApprovalDetails.get(instance.detailType ?? instance.bizType);
    }
}

// 列表识别业务后只交给本次导航使用，不把申请信息写入地址、浏览器历史或持久缓存。
let openingInstance;

export async function openApprovalPage(router, location, instance) {
    openingInstance = instance;
    try {
        return await router.push(location);
    } finally {
        // 连续打开两条任务时，先结束的导航不能清掉后一次导航的实例。
        if (openingInstance === instance) openingInstance = undefined;
    }
}

// 仅复用本次导航中同一流程的实例；刷新页面或从链接直达时重新查询。
export async function resolveApprovalInstance(processInstanceId) {
    if (openingInstance?.processInstanceId === processInstanceId) return openingInstance;
    return (await getApprovalInstance(processInstanceId)).data;
}

// 按入口构造进程查询参数、业务组件和任务上下文。只有携带任务 ID 的待办入口可办理。
export async function resolveApprovalPage(query) {
    const {processInstanceId, taskId, flowId, ccId, tab} = query;
    const context = {processInstanceId, taskId, flowId, ccId};
    if (!processInstanceId || Object.values(context).some(Array.isArray)) {
        throw new Error('无效的流程参数');
    }
    const instance = await resolveApprovalInstance(processInstanceId);
    const mode = tab === 'pending' && taskId ? 'todo' : 'view';
    return {context, load: taskDetailLoader(instance), task: {...context, ...instance, mode}};
}
