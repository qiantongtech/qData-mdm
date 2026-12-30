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

// QtTable 在数据返回后分页，先按整份快照的编号排序，保留原数组供取消排序时使用。
export function sortApprovalRowsByNumber(rows, {orderByColumn, isAsc} = {}, key = 'number') {
    if (orderByColumn !== key || !isAsc) return rows
    const direction = isAsc === 'descending' ? -1 : 1
    return [...rows].sort((left, right) => direction * (left[key] - right[key]))
}

// 原先使用表格行索引的明细，按送审顺序绑定编号，使编号随行移动。
export function numberApprovalRows(rows, params) {
    const numbered = rows.map((row, index) => ({...row, number: index + 1}))
    return sortApprovalRowsByNumber(numbered, params)
}
