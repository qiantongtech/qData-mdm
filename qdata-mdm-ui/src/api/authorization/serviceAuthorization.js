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

export const listServiceAuthorizations = (params) => request({ url: '/auth/service-accesses/list', method: 'get', params })
export const listServiceAuthorizationsByServiceId = (serviceId) => request({ url: '/auth/service-accesses/list-by-service-id', method: 'get', params: { serviceId } })
export const getServiceAuthorization = (id) => request({ url: '/auth/service-accesses/info', method: 'get', params: { id } })
export const createServiceAuthorization = (data) => request({ url: '/auth/service-accesses', method: 'post', data })
export const batchGrantServiceAuthorizations = (data) => request({ url: '/auth/service-accesses/batch-grant', method: 'post', data })
export const updateServiceAuthorization = (data) => request({ url: '/auth/service-accesses', method: 'put', data })
export const revokeServiceAuthorization = (id) => request({ url: `/auth/service-accesses/${id}/revoke`, method: 'post' })
export const batchRevokeServiceAuthorizations = (ids) => request({ url: '/auth/service-accesses/batch-revoke', method: 'post', data: ids })
export const batchDeleteServiceAuthorizations = (ids) => request({ url: '/auth/service-accesses/batch', method: 'delete', data: ids })
