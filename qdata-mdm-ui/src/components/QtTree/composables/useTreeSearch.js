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

import { ref, watch } from 'vue';

export function useTreeSearch({ props, emit, resolvedTreeProps, deptTreeRef, resolvedTreeData, modelNodeTypes }) {
  const innerDeptName = ref(props.deptName || '');
  let expandedBeforeSearch = null;

  function filterNode(value, data) {
    if (typeof props.filterNodeMethod === 'function') return props.filterNodeMethod(value, data);
    if (!value) return true;
    const label = data[resolvedTreeProps.value.label] || data.name || '';
    if (modelNodeTypes.has(data.nodeType)) {
      const term = value.toLowerCase();
      return [label, data.engName, data.code].some(field => field != null && String(field).toLowerCase().includes(term));
    }
    return String(label).includes(value) || Boolean(data.engName && String(data.engName).includes(value));
  }

  function visitBranches(nodes, visit) {
    for (const node of nodes) {
      if (!node.childNodes.length) continue;
      visit(node);
      visitBranches(node.childNodes, visit);
    }
  }

  watch([innerDeptName, deptTreeRef, resolvedTreeData], ([value, tree], [previousValue]) => {
    if (!tree) return;
    const roots = tree.root.childNodes;
    const modelTree = roots.some(node => modelNodeTypes.has(node.data.nodeType));
    const term = modelTree ? value.trim() : value;
    if (!term && !previousValue && !expandedBeforeSearch) return;
    if (modelTree && term && !expandedBeforeSearch) {
      expandedBeforeSearch = new Set();
      visitBranches(roots, node => {
        if (node.expanded) expandedBeforeSearch.add(node.key);
      });
    }
    tree.filter(term);
    if (!term && expandedBeforeSearch) {
      visitBranches(roots, node => {
        if (expandedBeforeSearch.has(node.key)) node.expand();
        else node.collapse();
      });
      expandedBeforeSearch = null;
    }
  }, { flush: 'post' });

  watch(innerDeptName, value => emit('update:deptName', value));
  watch(() => props.deptName, value => {
    innerDeptName.value = value || '';
  });

  return { innerDeptName, filterNode };
}
