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
  <el-tag
    :type="currentStatusInfo.type"
    :size="size"
    :class="[
      currentStatusInfo.className,
      { 'status-tag--small': size === 'small' },
    ]"
  >
    <span class="tag-content">
      <el-icon
        v-if="currentStatusInfo.component"
        class="status-icon"
        :class="{ 'is-loading': currentStatusInfo.name === '运行中' }"
      >
        <component :is="currentStatusInfo.component" />
      </el-icon>
      <img v-else :src="currentStatusInfo.icon" class="status-icon" />
      <span class="status-text">{{ currentStatusInfo.name }}</span>
    </span>
  </el-tag>
</template>

<script setup>
import { computed } from "vue";
import { Loading, Clock, CircleCloseFilled } from "@element-plus/icons-vue";
import iconSuccess from "@/assets/common/icons/status-tag/success.svg";
import iconFailed from "@/assets/common/icons/status-tag/failed.svg";
import iconIdle from "@/assets/common/icons/status-tag/idle.svg";

const props = defineProps({
  status: {
    type: [String, Number],
    default: "idle",
  },
  size: {
    type: String,
    default: "default",
  },
});

const statusMap = {
  "1": { type: "primary", component: Loading, name: "运行中" },
  "2": { type: "danger", icon: iconFailed, name: "失败" },
  "3": { type: "danger", icon: iconFailed, name: "失败" },
  "4": { type: "success", icon: iconSuccess, name: "成功" },
  waiting: {
    type: "warning",
    component: Clock,
    name: "等待",
  },
  running: { type: "primary", component: Loading, name: "运行中" },
  success: { type: "success", icon: iconSuccess, name: "成功" },
  failed: { type: "danger", icon: iconFailed, name: "失败" },
  passed: { type: "success", icon: iconSuccess, name: "通过" },
  notPassed: { type: "danger", icon: iconFailed, name: "未通过" },
  stopped: {
    type: "info",
    component: CircleCloseFilled,
    name: "停止",
  },
  idle: {
    type: "",
    className: "status-tag--idle",
    icon: iconIdle,
    name: "空闲",
  },
};

const currentStatusInfo = computed(() => {
  const canonicalStatus = statusMap[props.status] ? props.status : "idle";
  return statusMap[canonicalStatus];
});
</script>

<style scoped lang="scss">
.el-tag {
  cursor: pointer;
}

.tag-content {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.status-text {
  position: relative;
  //top: 1px;
}

.status-icon {
  width: 15px;
  height: 15px;
  &.is-loading {
    animation: rotating 2s linear infinite;
  }
}

.status-tag--idle {
  --el-tag-bg-color: #f3e8ff;
  --el-tag-border-color: #d8b4fe;
  --el-tag-text-color: #7e22ce;
}

:deep(.el-tag) {
  display: inline-flex;
  align-items: center;
  vertical-align: middle;
}

:deep(.el-tag__content) {
  display: inline-flex;
  align-items: center;
  vertical-align: middle;
}

@keyframes rotating {
  0% {
    transform: rotateZ(0deg);
  }
  100% {
    transform: rotateZ(360deg);
  }
}

.status-tag--small {
  :deep(.el-tag) {
    height: 20px;
    padding: 3px 6px;
    font-size: 10px !important;
    line-height: 18px;
    vertical-align: middle;
  }
  :deep(.el-tag__content) {
    display: inline-flex;
    align-items: center;
    vertical-align: middle;
  }
  .tag-content {
    gap: 0;
  }
  .status-text {
    font-size: 12px;
  }
  .status-icon {
    width: 12px;
    height: 12px;
    margin-right: 3px;
  }
}
</style>
