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
import { checkPermi } from '@/utils/permission';

export default [
  {
    path: '/master/instance/model/detail',
    component: Layout,
    hidden: true,
    beforeEnter: () => checkPermi(['model:base:query']) || '/401',
    children: [
      {
        path: '',
        component: () => import('@/views/model/base/detail/index.vue'),
        name: 'masterInstanceModelDetail',
        meta: { title: '主数据模型详情', activeMenu: '/master/instance', noCache: true },
      },
    ],
  },
  {
    path: '/master/instance/data',
    component: Layout,
    hidden: true,
    beforeEnter: () => checkPermi(['master:instance:list']) || '/401',
    children: [
      {
        path: '',
        component: () => import('@/views/master/data/index.vue'),
        name: 'masterInstanceData',
        meta: { title: '主数据列表', activeMenu: '/master/instance' },
      },
    ],
  },
  {
    path: '/master/instance/category',
    component: Layout,
    hidden: true,
    beforeEnter: () => checkPermi(['master:instance:list']) || '/401',
    children: [
      {
        path: '',
        component: () => import('@/views/master/data/category/index.vue'),
        name: 'masterInstanceCategory',
        meta: { title: '主数据分类列表', activeMenu: '/master/instance' },
      },
    ],
  },
  {
    path: '/master/instance/detail',
    component: Layout,
    hidden: true,
    beforeEnter: () => checkPermi(['master:instance:query']) || '/401',
    children: [
      {
        path: ':masterDataId',
        component: () => import('@/views/master/data/detail/index.vue'),
        name: 'masterInstanceRecordDetail',
        meta: { title: '主数据详情', activeMenu: '/master/instance', noCache: true },
      },
    ],
  },
];
