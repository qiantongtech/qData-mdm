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

import { deepCopy, getRandomId } from './objutil';
import { nodeData, placeholderList } from './const';

// 组件面板与连线上的加号共用节点结构，插入时保留原有下游节点。
export function createCanvasNode(type, parent) {
  const branchNames = { 4: '条件分支', 5: '并行分支', 8: '包容分支' };
  const branchName = branchNames[type];
  const id = branchName ? getRandomId('node') : getRandomId();
  const link = { id, type, parentId: parent.id, childNode: parent.childNode };
  if (link.childNode?.id) link.childNode.parentId = id;
  if (!branchName) return { ...deepCopy(nodeData[type]), ...link, nodeName: placeholderList[type] };

  const parallel = type === 5;
  const conditionNodes = [1, 2].map(priorityLevel => {
    const branch = {
      id: getRandomId('node'), type: 3, parentId: id, priorityLevel,
      nodeName: `${parallel ? '分支' : '条件'}${priorityLevel}`,
      error: !parallel, nodeUserList: [], childNode: null,
    };
    const rule = { key: '', expression: '', value: '' };
    return { ...branch, mode: true, groupRelationMode: true, groupRelation: [],
      conditionList: [{ mode: true, conditionList: [rule] }] };
  });
  return { ...link, nodeName: branchName, conditionNodes };
}
