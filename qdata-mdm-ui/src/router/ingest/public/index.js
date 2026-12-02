/*
 * This file is part of qData-mdm.
 *
 * Copyright (c) 2026-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qData-mdm logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
 */

/*
 * Layout
 */
import Layout from '@/layout/index.vue';

/*
 * 数据接入模块
 */
export default [
    ...['add', 'edit', 'detail'].map((page) => ({
        path: `/ingest/task/${page}`,
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: page === 'detail'
                    ? () => import('@/views/ingest/task/detail/index.vue')
                    : () => import('@/views/ingest/task/config/index.vue'),
                name: page === 'detail' ? 'IngestTaskDetail' : page === 'add' ? 'IngestTaskAdd' : 'IngestTaskEdit',
                meta: {
                    title: page === 'detail' ? '接入任务详情' : page === 'add' ? '新增接入任务' : '修改接入任务',
                    activeMenu: '/ingest/task',
                    noCache: true,
                },
            },
        ],
    })),
    {
        path: '/ingest/source/task/add',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/ingest/task/config/index.vue'),
                name: 'IngestSourceTaskAdd',
                meta: {
                    title: '新增接入任务',
                    activeMenu: '/ingest/source',
                    noCache: true,
                },
            },
        ],
    },
    {
        path: '/ingest/source/detail',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/ingest/source/detail/index.vue'),
                name: 'IngestSourceDetail',
                meta: {
                    title: '来源系统详情',
                    activeMenu: '/ingest/source',
                },
            },
        ],
    },
    {
        path: '/ingest/sourceData/detail',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/ingest/sourceData/detail/index.vue'),
                name: 'IngestSourceDataDetail',
                props: route => ({
                    recordId: route.query.id,
                    modelId: route.query.modelId,
                    sourceSystemId: route.query.sourceSystemId,
                    sourceRecordKey: route.query.sourceRecordKey,
                }),
                meta: {
                    title: '来源数据详情',
                    activeMenu: '/ingest/sourceData',
                    noCache: true,
                },
            },
        ],
    },
];
