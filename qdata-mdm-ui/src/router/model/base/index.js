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
    path: '/model/base/detail',
    component: Layout,
    hidden: true,
    children: [
      {
        path: '',
        component: () => import('@/views/model/base/detail/index.vue'),
        name: 'modelBaseDetail',
        meta: {title: '主数据模型详情', activeMenu: '/model/base'},
      },
    ],
  },
  {
    // 模型新增与修订共用该隐藏路由，通过 query.id 区分模式。
    path: '/model/base/add',
    component: Layout,
    hidden: true,
    children: [
      {
        path: '',
        component: () => import('@/views/model/base/form/index.vue'),
        name: 'modelBaseAdd',
        meta: {title: '主数据模型新增', activeMenu: '/model/base'},
      },
    ],
  },
  {
    // 模型新增与修订共用该隐藏路由，通过 query.id 区分模式。
    path: '/model/base/edit',
    component: Layout,
    hidden: true,
    children: [
      {
        path: '',
        component: () => import('@/views/model/base/form/index.vue'),
        name: 'modelBaseEdit',
        meta: {title: '主数据模型修改', activeMenu: '/model/base'},
      },
    ],
  },
];
