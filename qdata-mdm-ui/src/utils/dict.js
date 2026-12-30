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

import useDictStore from '@/store/system/dict';
import { getDicts } from '@/api/system/system/dict/data';
import { i18n } from '@/plugins/vueI18n';

function translateLabel(dictType, value, fallback) {
  const key = `dict.${dictType}.${value}`;
  const translated = i18n.global.t(key);
  return translated !== key ? translated : fallback;
}

function translateRemark(dictType, value, fallback) {
  const key = `dict.${dictType}.remark.${value}`;
  const translated = i18n.global.t(key);
  return translated !== key ? translated : fallback;
}

function mapAndTranslate(dictType, items) {
  return items.map((p) => ({
    ...p,
    label: translateLabel(dictType, p.value, p.label),
    remark: translateRemark(dictType, p.value, p.label)
  }));
}

// 同一字典在多个组件中同时使用时，共用请求；失败后允许重新加载。
const pendingDictRequests = new Map();

/** 加载系统字典，供需要等待字典后再初始化表单的页面使用。 */
export function loadDict(dictType) {
  const store = useDictStore();
  const cached = store.getDict(dictType);
  if (cached) return Promise.resolve(mapAndTranslate(dictType, cached));
  if (!pendingDictRequests.has(dictType)) {
    const request = getDicts(dictType).then(resp => {
      const items = resp.data.map(p => ({
        label: p.dictLabel,
        value: p.dictValue,
        elTagType: p.listClass,
        elTagClass: p.cssClass,
        remark: p.remark
      }));
      store.setDict(dictType, items);
      return items;
    }).finally(() => pendingDictRequests.delete(dictType));
    pendingDictRequests.set(dictType, request);
  }
  return pendingDictRequests.get(dictType).then(items => mapAndTranslate(dictType, items));
}

/** 字典选项异步更新，模板和 computed 均可直接使用。 */
export function useDict(...args) {
  return resolveDicts(args);
}

/** 审批页首屏等待字典请求结束，复用已有缓存、翻译和请求去重。 */
export function useDictWithLoading(...args) {
  const pending = [];
  const dicts = resolveDicts(args, pending);
  const loading = ref(pending.length > 0);
  if (pending.length) Promise.allSettled(pending).then(() => { loading.value = false; });
  return {dicts, loading};
}

function resolveDicts(args, pending) {
  const res = ref({});
  args.forEach(dictType => {
    const cached = useDictStore().getDict(dictType);
    res.value[dictType] = cached ? mapAndTranslate(dictType, cached) : [];
    if (!cached) {
      const request = loadDict(dictType).then(items => {
        res.value[dictType] = items;
      }).catch(() => {
        // 请求失败由统一请求拦截器提示；保持空选项，不使用本地常量回退。
      });
      pending?.push(request);
    }
  });
  return toRefs(res.value);
}
