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

/* Layout */
import Layout from '@/layout/index.vue';

export default [
  {
    path: '/quality',
    component: Layout,
    hidden: true,
    children: [
      {
        path: 'issueTask/detail',
        component: () => import('@/views/quality/issueTask/detail/index.vue'),
        name: 'QualityIssueTaskDetail',
        meta: { title: '整改任务详情', activeMenu: '/quality/issueTask' }
      }
    ]
  },
  {
    path: '/quality',
    component: Layout,
    hidden: true,
    children: [
      {
        path: 'task/detail',
        component: () => import('@/views/quality/task/detail/index.vue'),
        name: 'qualityTaskDetail',
        meta: { title: '质量任务详情', activeMenu: '/quality/task' }
      }
    ]
  },
  {
    path: '/quality',
    component: Layout,
    hidden: true,
    children: [
      {
        path: 'issue/detail',
        component: () => import('@/views/quality/issue/detail/index.vue'),
        name: 'qualityIssueDetail',
        meta: { title: '问题数据详情', activeMenu: '/quality/issue' }
      }
    ]
  },
];
