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

/** 模型版本状态，与后端状态值保持一致。 */
export const MODEL_STATUS = Object.freeze({
    DRAFT: 0, // 草稿，尚未发布。
    PUBLISHED: 1, // 已发布。
    REVISING: 2, // 修订中。
    SEALED: 3, // 已封存。
    HISTORY: 4, // 历史版本，再次发布后被新版本覆盖的版本。
    APPROVING: 5, // 模型修改、发布或停用审批中。
});

/** 状态展示和筛选统一使用这些名称。 */
// 标签颜色：草稿和历史版本灰色，已发布绿色，修订中橙色，已封存红色。
export const MODEL_STATUS_OPTIONS = Object.freeze([
    {label: '草稿', value: MODEL_STATUS.DRAFT, elTagType: 'info'},
    {label: '已发布', value: MODEL_STATUS.PUBLISHED, elTagType: 'success'},
    {label: '修订中', value: MODEL_STATUS.REVISING, elTagType: 'warning'},
    {label: '已封存', value: MODEL_STATUS.SEALED, elTagType: 'danger'},
    {label: '历史版本', value: MODEL_STATUS.HISTORY, elTagType: 'info'},
    {label: '审批中', value: MODEL_STATUS.APPROVING, elTagType: 'warning'},
]);
