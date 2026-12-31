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

export const rectificationItemStatusOptions = [
  { value: '1', label: '待整改', elTagType: 'warning' },
  { value: '2', label: '整改中', elTagType: 'primary' },
  { value: '3', label: '已整改', elTagType: 'success' },
  { value: '4', label: '已撤回', elTagType: 'info', elTagClass: 'el-tag--off' }
];

export const rectificationPriorityOptions = [
  { value: 1, label: '高', elTagType: 'danger' },
  { value: 2, label: '中', elTagType: 'warning' },
  { value: 3, label: '低', elTagType: 'primary' }
];

/** 按已整改问题项数和总数计算进度，缺少有效统计时显示短横线。 */
export function getRectificationProgress(progress) {
  const total = Number(progress?.issueDataCount);
  const completed = Number(progress?.completedIssueCount);
  if (progress?.issueDataCount == null || progress?.completedIssueCount == null
      || !Number.isFinite(total) || !Number.isFinite(completed) || total <= 0) {
    return { completed: 0, total: 0, percentage: 0, label: '-' };
  }
  const percentage = Math.round((completed / total) * 100);
  return { completed, total, percentage, label: `${completed}/${total}` };
}

const numberCollator = new Intl.Collator('zh-CN', { numeric: true });

/** 在 QtTable 分页前排序，按数字字符串比较编号，避免长整型精度丢失。 */
export function sortIssueRowsById(rows, { orderByColumn, isAsc }, idField = 'id') {
  if (orderByColumn !== idField || !isAsc) return rows;
  const direction = isAsc === 'descending' ? -1 : 1;
  return [...rows].sort((left, right) => direction * numberCollator.compare(
    String(left[idField] ?? ''), String(right[idField] ?? '')
  ));
}
