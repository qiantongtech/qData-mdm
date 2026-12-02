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

import { onBeforeUnmount, onMounted, ref } from 'vue';
import { getPublishedModelTree } from '@/api/model/base/base';

/** 域、目录和模型的业务 ID 可能重复，树节点键需要区分类型。 */
export function withModelTreeKeys(nodes) {
  return nodes.map(node => ({
    ...node,
    treeKey: `${node.nodeType}:${node.id}`,
    children: withModelTreeKeys(node.children || []),
  }));
}

/** 模型业务页面负责取数，QtTree 只接收树数据并提供通用交互。 */
export function usePublishedModelTree(transform = nodes => nodes, autoLoad = true) {
  const data = ref([]);
  const loading = ref(false);
  let pending = null;
  let disposed = false;

  function reload() {
    if (disposed) return Promise.resolve(data.value);
    if (pending) return pending;
    loading.value = true;
    pending = getPublishedModelTree().then(response => {
      if (!disposed) data.value = transform(response.data || []);
      return data.value;
    }).finally(() => {
      pending = null;
      if (!disposed) loading.value = false;
    });
    return pending;
  }

  onMounted(() => {
    if (autoLoad) reload().catch(() => {});
  });
  onBeforeUnmount(() => { disposed = true; });
  return { data, loading, reload };
}
