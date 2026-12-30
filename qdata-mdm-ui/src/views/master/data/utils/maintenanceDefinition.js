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

// 子表查询决定可用列及顺序，维护规则使用同次发布的表单配置。
export function mergeMaintenanceColumns(columns, configuredColumns) {
  const configured = new Map(configuredColumns.map(column => [column.prop.toUpperCase(), column]))
  return columns.map(column => {
    const config = configured.get(column.prop.toUpperCase())
    if (!config) {
      throw new Error(`字段 ${column.label || column.prop} 与成功发布配置不一致，请重新打开页面`)
    }
    return { ...column, ...config, prop: column.prop }
  })
}
