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

import Layout from '@/layout/index.vue';

export default [
  {
    path: '/dist/service/list',
    component: Layout,
    hidden: true,
    children: [
      {
        path: '',
        component: () => import('@/views/dist/service/index.vue'),
        name: 'DistServiceList',
        meta: { title: '数据服务', activeMenu: '/dist/dataService', noCache: true },
      },
    ],
  },
  {
    path: '/dist/service/detail',
    component: Layout,
    hidden: true,
    children: [
      {
        path: '',
        component: () => import('@/views/dist/service/detail/index.vue'),
        name: 'DistServiceDetail',
        meta: { title: '数据服务详情', activeMenu: '/dist/dataService', noCache: true },
      },
    ],
  },
  // 分发任务新增和修改共用四步整页向导，与接入任务的独立路由结构一致。
  ...['add', 'edit'].map((page) => ({
    path: `/dist/task/${page}`,
    component: Layout,
    hidden: true,
    children: [
      {
        path: '',
        component: () => import('@/views/dist/task/TaskCreatePage.vue'),
        name: page === 'add' ? 'DistTaskAdd' : 'DistTaskEdit',
        meta: {
          title: page === 'add' ? '新增分发任务' : '修改分发任务',
          activeMenu: '/dist/taskDistribute',
          noCache: true,
        },
      },
    ],
  })),
  {
    path: '/dist/task/detail',
    component: Layout,
    hidden: true,
    children: [
      {
        path: '',
        component: () => import('@/views/dist/task/detail/index.vue'),
        name: 'DistTaskDetail',
        meta: {
          title: '分发任务详情',
          // 分发任务菜单的实际路由为 taskDistribute，详情页沿用该菜单的选中态。
          activeMenu: '/dist/taskDistribute',
          noCache: true,
        },
      },
    ],
  },
  {
    path: '/dist/target/detail',
    component: Layout,
    hidden: true,
    children: [
      {
        path: '',
        component: () => import('@/views/dist/target/detail/index.vue'),
        name: 'DistTargetSystemDetail',
        meta: {
          title: '目标系统详情',
          activeMenu: '/dist/targetSystem',
          noCache: true,
        },
      },
    ],
  },
];
