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

import request from '@/utils/request';

export function listRulesurvivor(query) {
  return request({ url: '/rule/rulesurvivor/list', method: 'get', params: query });
}

export function getRulesurvivor(id) {
  return request({ url: `/rule/rulesurvivor/${id}`, method: 'get' });
}

export function addRulesurvivor(data) {
  return request({ url: '/rule/rulesurvivor', method: 'post', data });
}

export function updateRulesurvivor(data) {
  return request({ url: '/rule/rulesurvivor', method: 'put', data });
}

export function delRulesurvivor(id) {
  return request({ url: `/rule/rulesurvivor/${id}`, method: 'delete' });
}

export function listSurvivorMergeRecords(id, query) {
  return request({ url: `/rule/rulesurvivor/${id}/merge-records`, method: 'get', params: query });
}
