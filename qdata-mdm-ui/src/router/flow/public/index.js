import Layout from '@/layout/index.vue';

export default [{
    path: '/flowTask/approval',
    component: Layout,
    hidden: true,
    children: [{
        path: '',
        name: 'FlowTaskApproval',
        component: () => import('@/views/flyflow/task/detail/index.vue'),
        meta: {title: '审批详情', activeMenu: '/flowTask', noCache: true},
    }],
}, {
    path: '/processes/flowGroup/detail',
    component: Layout,
    hidden: true,
    children: [{
        path: '',
        name: 'FlowGroupDetail',
        component: () => import('@/views/flyflow/flow/groupDetail.vue'),
        meta: {title: '流程详情', activeMenu: '/processes/flowGroup', noCache: true},
    }],
}];
