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

import request from '@/utils/request.js'

export const listDataAuthorizations = (params) => request({ url: '/auth/data-grants/list', method: 'get', params })
export const getDataAuthorization = (id) => request({ url: '/auth/data-grants/info', method: 'get', params: { id } })
export const createDataAuthorization = (data) => request({ url: '/auth/data-grants', method: 'post', data })
export const batchGrantDataAuthorizations = (data) => request({ url: '/auth/data-grants/batch-grant', method: 'post', data })
export const updateDataAuthorization = (data) => request({ url: '/auth/data-grants', method: 'put', data })
export const revokeDataAuthorization = (id) => request({ url: `/auth/data-grants/${id}/revoke`, method: 'post' })
export const batchRevokeDataAuthorizations = (ids) => request({ url: '/auth/data-grants/batch-revoke', method: 'post', data: ids })
export const batchDeleteDataAuthorizations = (ids) => request({ url: '/auth/data-grants/batch', method: 'delete', data: ids })
