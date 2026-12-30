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

export function recordValue(row, code) {
  if (!row || !code) return undefined
  const key = Object.keys(row).find(name => name.toUpperCase() === String(code).toUpperCase())
  return key == null ? undefined : row[key]
}

export function relationOptions(rows, column) {
  const seen = new Set()
  return rows.filter(row => String(recordValue(row, 'STATUS')) === '1').map(row => {
    const value = recordValue(row, column.relatedCode)
    const label = recordValue(row, column.displayCode)
    if (value == null || label == null) throw new Error('关联模型未返回配置的关联键或展示字段')
    if (seen.has(String(value))) throw new Error('关联键存在重复数据，无法选择')
    seen.add(String(value))
    return { value: String(value), label: String(label) }
  })
}

// 使用完整层级判断叶子节点；非生效祖先保留用于展开，但禁止选择。
export function categoryOptions(tree, rows, column) {
  const available = new Map()
  relationOptions(rows, column)
  for (const row of rows) {
    if (String(recordValue(row, 'STATUS')) === '1') available.set(String(recordValue(row, 'ID')), row)
  }
  const visit = (nodes, parents = []) => (nodes || []).map(node => {
    const row = available.get(String(node.id))
    const name = row ? String(recordValue(row, column.displayCode)) : String(node.label || '')
    const path = [...parents, name]
    const children = visit(node.children, path)
    return {
      key: String(node.id),
      value: row ? String(recordValue(row, column.relatedCode)) : `__unavailable_${node.id}`,
      label: column.displayMode === 'FULL_PATH' ? path.join(' / ') : name,
      disabled: !row || (column.nodeRule === 'LEAF' && children.length > 0),
      children
    }
  })
  return visit(tree)
}

// 服务端按完整分类树判断有效性和叶子规则，关联键独立于节点ID。
export function classificationOptions(nodes) {
  return (nodes || []).map(node => ({
    key: String(node.id), value: String(node.value), label: node.label,
    disabled: !node.assignable, children: classificationOptions(node.children)
  }))
}
