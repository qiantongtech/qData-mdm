<!--
  This file is part of qData-mdm.

  Copyright (c) 2026-present Jiangsu Qiantong Technology Co., Ltd.

  Use, reproduction, modification, and distribution of this file are
  subject to the terms of the LICENSE file in the project root directory.

  For both commercial and non-commercial use, you must comply with the
  requirements in LICENSE to retain the qData-mdm logo, copyright notices,
  license notices, and attribution information. Any removal, concealment,
  obscuring, replacement, or modification of such marks or notices requires
  a separate commercial license obtained in advance from
  Jiangsu Qiantong Technology Co., Ltd.

  When reproducing, modifying, or distributing this file or derivative
  source code, you must retain this file header notice in its entirety.

  This notice is a summary of the license terms. The LICENSE file governs
  the specific rights and obligations.

  Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
-->

<template>
  <!-- 搜索在上；页签与列表在同一个卡片内，切换页签时搜索项随之变化 -->
  <keep-alive>
    <component :is="current.component" :key="current.name">
      <template #tabs>
        <el-tabs v-model="active" class="task-tabs" @tab-change="onTabChange">
          <el-tab-pane v-for="tab in tabs" :key="tab.name" :name="tab.name">
            <template #label>
              <span>{{ tab.label }}</span>
              <el-badge v-if="countOf(tab.name) > 0" :value="countOf(tab.name)" :max="99" class="tab-badge"/>
            </template>
          </el-tab-pane>
        </el-tabs>
      </template>
    </component>
  </keep-alive>
</template>

<script setup>
import {computed, onMounted, ref, watch} from 'vue';
import {useRoute, useRouter} from 'vue-router';
import Pending from './pending.vue';
import Started from './started.vue';
import Cc from './cc.vue';
import Completed from './completed.vue';
import {flowCounts, loadFlowCounts, markFlowTabRead} from '../utils/flowNotify';

defineOptions({name: 'FlyflowTask'});

const tabs = [
  {name: 'pending', label: '待办任务', component: Pending},
  {name: 'started', label: '我的发起', component: Started},
  {name: 'cc', label: '抄送给我', component: Cc},
  {name: 'completed', label: '我的已办', component: Completed},
];
const route = useRoute();
const router = useRouter();
const pagePath = route.path;

/** 地址上的 tab 参数决定当前页签，缺省或无效时为待办任务。 */
function tabOf(value) {
  return tabs.some(tab => tab.name === value) ? value : 'pending';
}

const active = ref(tabOf(route.query.tab));
const current = computed(() => tabs.find(tab => tab.name === active.value));
// 从顶部消息入口再次进入时，按地址参数切换页签
watch(() => route.query.tab, value => {
  if (route.path === pagePath) active.value = tabOf(value);
});

// 切换页签时保留地址上的其他参数（如来源菜单 menuPath）
function onTabChange(name) {
  if (route.query.tab !== name) router.replace({path: pagePath, query: {...route.query, tab: name}});
}

/** 页签上的数字：待办任务数，以及“我的发起”“抄送给我”的未读提醒数。 */
function countOf(name) {
  return name === 'pending' ? flowCounts.todo : flowCounts[name] || 0;
}

// 停在“我的发起”或“抄送给我”页签时，该页签的提醒视为已读
// 子页面先根据新增的未读数刷新列表，离开任务页后不再自动已读。
watch([active, () => route.path, () => flowCounts.started, () => flowCounts.cc], () => {
  if (route.path === pagePath) markFlowTabRead(active.value);
}, {immediate: true, flush: 'post'});

onMounted(loadFlowCounts);
</script>

<style scoped lang="scss">
.task-tabs {
  :deep(.el-tabs__header) {
    margin-bottom: 8px;
  }

  // 页签只作切换用，内容由下方列表承载
  :deep(.el-tabs__content) {
    display: none;
  }
}

.tab-badge {
  margin-left: 6px;
  vertical-align: middle;
}
</style>
