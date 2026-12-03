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

export const DATA_AUTHORIZATION_SUBJECT_TYPES = [
  { value: 'user', label: '用户', elTagType: 'primary' },
  { value: 'role', label: '角色', elTagType: 'success' },
  { value: 'organization', label: '组织', elTagType: 'warning' }
]

export const DATA_AUTHORIZATION_OPERATIONS = {
  VIEW: '查看', CREATE: '新增', UPDATE: '修改', COPY: '复制', IMPORT: '导入', EXPORT: '导出',
  BATCH_UPDATE: '批量修改', FREEZE: '冻结', UNFREEZE: '解冻', INVALIDATE: '失效', RESTORE: '恢复', ARCHIVE: '归档'
}
