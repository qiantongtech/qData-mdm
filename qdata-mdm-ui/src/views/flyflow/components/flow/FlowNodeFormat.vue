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

<script setup lang="ts">

const props = defineProps({

  timelineTitle: {type: String, required: true},
  instance: Object,
  receivedAt: Number,
  nodeUser: {
    type: Object,
    default: () => ({})
  },
  row: {
    type: Array,
    default: () => []
  },
  disableSelect: {
    type: Boolean,
    default: false
  }

});


import {computed} from "vue";
import FlowNodeFormatContent from "./FlowNodeFormatContent.vue";
import moment from 'moment';

const displayFormat = 'YYYY-MM-DD HH:mm';
const durationUnits = {Y: 'years', M: 'months', D: 'days', TH: 'hours', TM: 'minutes', TS: 'seconds'};

function parseTimestamp(value) {
  if (!value) return null;
  let time;
  if (typeof value === 'number' || /^\d+$/.test(value)) {
    const epoch = Number(value);
    time = moment(String(value).length === 10 ? epoch * 1000 : epoch);
  } else if (typeof value === 'string') {
    time = moment(value, [moment.ISO_8601, 'YYYY-MM-DD HH:mm:ss', displayFormat], true);
  } else {
    time = moment(value);
  }
  return time.isValid() ? time : null;
}

// 旧版 Flyflow 隐去了当天日期，近期跨年记录也可能省略年份。
function parseLegacyTimelineTime(value, receivedAt) {
  if (!value) return null;
  const received = moment(receivedAt);
  if (/^\d{2}:\d{2}$/.test(value)) return parseTimestamp(received.format('YYYY-MM-DD') + ' ' + value);
  if (/^\d{2}-\d{2} \d{2}:\d{2}$/.test(value)) {
    const year = received.year() - Number(value.slice(0, 5) > received.format('MM-DD'));
    return parseTimestamp(year + '-' + value);
  }
  return parseTimestamp(value);
}

// 定时到达直接读取目标时间；相对延迟从前序时间或节点开始时间累加，旧流程兼容展示时间。
function calculateDelay(node, previousTime, receivedAt) {
  const config = node.delaySchedule;
  if (!config) return null;
  if (config.mode === false) return parseTimestamp(config.value);

  const duration = Number(config.value);
  const unit = durationUnits[config.delayUnit];
  if (config.mode !== true || !unit || config.value == null || config.value === '' || !Number.isFinite(duration) || duration < 0) return null;
  const base = previousTime ?? parseTimestamp(node.startTime) ??
      (Number(node.status) === 1 ? parseLegacyTimelineTime(node.showTimeStr, receivedAt) : null);
  return base?.clone().add(duration, unit) ?? null;
}

// 进程不单列延迟节点，将预计接收时间标在后续业务节点上。并行分支汇合时取最晚的延迟时间。
function buildDelayReceipts(nodes, receivedAt) {
  const receipts = new Map();

  function visit(nodes, previousTime = null) {
    let delayed = false;
    let scheduled = null;
    for (const node of nodes) {
      if (Number(node.type) === 7) {
        scheduled = calculateDelay(node, delayed ? scheduled : previousTime, receivedAt);
        delayed = true;
        continue;
      }

      if (delayed) receipts.set(node.id, scheduled?.valueOf() ?? null);
      previousTime = parseTimestamp(node.endTime) ?? (Number(node.status) === 2
          ? parseLegacyTimelineTime(node.showTimeStr, receivedAt) ?? parseTimestamp(node.startTime)
          : null);
      const branchSchedules = (node.branch ?? [])
          .map(branch => visit(branch.children ?? [], previousTime))
          .filter(branch => branch.delayed);
      delayed = branchSchedules.length > 0;
      scheduled = branchSchedules.reduce((latest, branch) =>
          branch.scheduled && (!latest || branch.scheduled.isAfter(latest)) ? branch.scheduled : latest, null);
    }
    return {delayed, scheduled};
  }

  visit(nodes);
  return receipts;
}

const endNodeType = -1;
const endMarker = {id: Symbol("flow-end"), name: "流程结束", type: endNodeType};
const cancellationId = Symbol("flow-cancellation");

// 已保存的流程定义可能只包含业务节点，画布上的结束节点需要在展示时补齐。
const timelineNodes = computed(() => {
  const nodes = props.row;
  if (!nodes?.length) return nodes;

  const endIndex = nodes.findIndex(node => Number(node.type) === endNodeType);
  const timeline = endIndex < 0 ? [...nodes, endMarker] : nodes.map((node, index) =>
      index === endIndex ? {...node, name: endMarker.name} : node
  );
  if (Number(props.instance?.processInstanceResult) === 3) {
    timeline.splice(endIndex < 0 ? timeline.length - 1 : endIndex, 0, {
      id: cancellationId,
      name: "申请撤回",
      cancellation: true,
      endTime: props.instance.endTime
    });
  }
  return timeline;
});
const receiptSchedule = computed(() => props.instance ? buildDelayReceipts(timelineNodes.value ?? [], props.receivedAt) : new Map());

</script>

<template>
  <section class="approval-flow">
    <h3 class="h2-titles approval-flow__title">{{ timelineTitle }}</h3>
    <el-timeline class="approval-flow__timeline">
      <flow-node-format-content :disable-select="disableSelect" :node-user="nodeUser" :row="timelineNodes"
                                :instance="instance"
                                :received-at="receivedAt" :receipt-schedule="receiptSchedule"/>
    </el-timeline>
  </section>
</template>

<style scoped>
.approval-flow {
  padding-bottom: 10px;
}

.approval-flow__title {
  margin: 0 0 16px;
  line-height: normal;
}

.approval-flow__timeline {
  margin: 0;
  padding: 0 0 0 10px;
}

</style>
