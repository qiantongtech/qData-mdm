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

// 与后端 MasterLifecycleRules 保持一致：失效可恢复，归档为终态。
const transitions = {
  '1': { FREEZE: '2', INVALIDATE: '3' },
  '2': { UNFREEZE: '1', INVALIDATE: '3' },
  '3': { RECOVER: '1', ARCHIVE: '4' }
}
const lifecycleActions = new Set(Object.values(transitions).flatMap(Object.keys))

export function lifecycleTarget(status, action) {
  return Object.prototype.hasOwnProperty.call(transitions, String(status)) && Object.prototype.hasOwnProperty.call(transitions[String(status)], action)
    ? transitions[String(status)][action] : ''
}

export function hasPendingMaintenance(row) {
  if (!row.MASTER_APPROVAL_REQUEST_ID) return false
  const approval = String(row.MASTER_APPROVAL_STATUS)
  return approval === '0' || (approval === '1' && ['0', '1'].includes(String(row.MASTER_EXECUTE_STATUS)))
}

export function isStatusChanging(row) {
  return lifecycleActions.has(row.MASTER_APPROVAL_CHANGE_TYPE) && hasPendingMaintenance(row)
}

export function canModifyRecord(row) {
  return String(row.STATUS) === '1' && !hasPendingMaintenance(row)
}

export function canLifecycleAction(row, action) {
  return !hasPendingMaintenance(row) && Boolean(lifecycleTarget(row.STATUS, action))
}
