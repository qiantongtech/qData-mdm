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
import {ChatLineSquare, CircleCloseFilled, Finished, Loading} from '@element-plus/icons-vue';
import {computed, h, inject, reactive, ref} from 'vue';
import SvgIcon from '@/components/SvgIcon/index.vue';
import moment from 'moment';

import approvedEndImage from '@/assets/modules/flow/icons/timeline/end-approved-blue.svg?url';
import rejectedEndImage from '@/assets/modules/flow/icons/timeline/end-rejected.svg?url';
import withdrawnEndImage from '@/assets/modules/flow/icons/timeline/end-withdrawn-orange.svg?url';
import maleParticipant from '@/assets/modules/flow/icons/start/participant-male.png';
import femaleParticipant from '@/assets/modules/flow/icons/start/participant-female.png';

const participantSex = inject('flowParticipantSex', null);
const nodeCards = inject('flowNodeCards', ref(false));
const participantIcons = new Map([['0', maleParticipant], ['1', femaleParticipant]]);
const ParticipantIcon = ({user, size = 18}) => {
  const icon = participantIcons.get(String(participantSex?.value?.[user?.id] ?? user?.sex));
  return icon ? h('img', {src: icon, alt: '', width: size, height: size})
      : h(SvgIcon, {iconClass: 'start-participant'});
};
const displayFormat = 'YYYY-MM-DD HH:mm';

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

function formatTime(value) {
  return parseTimestamp(value)?.format(displayFormat) ?? '';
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

const props = defineProps({
  nodeUser: {type: Object, default: () => ({})},
  row: {type: Array, default: () => []},
  disableSelect: {type: Boolean, default: false},
  instance: {type: Object, default: undefined},
  receivedAt: {type: Number, default: undefined},
  receiptSchedule: {type: Map, required: true}
});

const statusMarkers = {
  1: {type: 'primary', icon: Loading},
  2: {type: 'primary', icon: Finished},
  3: {type: 'info', icon: CircleCloseFilled}
};
const selectedBranchIds = reactive(new Map());
const delayType = 7;
const endType = -1;
const endResults = {
  1: {label: '已通过', type: 'primary', tagType: 'success', image: approvedEndImage},
  2: {label: '不通过', cardLabel: '已驳回', type: 'danger', image: rejectedEndImage},
  3: {label: '已撤回', type: 'warning', image: withdrawnEndImage}
};
const approvalResults = {pass: '通过', resolve: '通过', refuse: '不通过'};
const commentResults = {passDesc: '通过', refuseDesc: '不通过'};
// 仅抄送等流程可以正常结束，但没有审批结果。
const finishedWithoutResult = {label: '已结束', type: 'primary', tagType: 'success', icon: 'timeline-end-approved'};
const endResult = computed(() => endResults[props.instance?.processInstanceResult] ??
    (props.instance?.endTime ? finishedWithoutResult : undefined));

const activeBranch = (node) =>
    node.branch?.find(branch => branch.id === selectedBranchIds.get(node.id)) ?? node.branch?.[0];

const nodeUsers = (node) => props.nodeUser[node.id]?.length ? props.nodeUser[node.id] : node.userVoList;
const isApprovalDetail = (node) => Boolean(props.instance && Number(node.type) === 1);
const showNodeHint = (node) =>
    node.placeholder && !(nodeUsers(node)?.length && /^用户\s*[:：]/.test(node.placeholder.trim()));

function reasonText(comment) {
  if (comment.sys || !comment.desc) return '';
  try {
    const content = JSON.parse(comment.desc)?.content;
    return typeof content === 'string' ? content.trim() : '';
  } catch {
    return comment.desc.trim();
  }
}

// 按用户 ID 归集意见，保留只出现在意见记录中的办理人，避免会签意见串到其他人名下。
function approvalPeople(node) {
  const people = (nodeUsers(node) ?? []).map(user => ({user, comments: []}));
  if (!isApprovalDetail(node)) return people;

  const peopleById = new Map(people.map(person => [String(person.user.id), person]));
  for (const comment of node.approveDescList ?? []) {
    const id = comment.user?.id;
    let person = id == null ? undefined : peopleById.get(String(id));
    if (!person) {
      person = {user: comment.user, comments: []};
      people.push(person);
      if (id != null) peopleById.set(String(id), person);
    }
    person.comments.push(comment);
  }

  return people.map(({user, comments}) => {
    // 优先取办理人的操作结果，缺失时取最后一条意见的结果，只展示与该结果一致的原因。
    const result = approvalResults[user?.operType] || commentResults[comments.at(-1)?.descType];
    const reasons = comments
        .filter(comment => commentResults[comment.descType] === result)
        .map(reasonText)
        .filter(Boolean);
    return {user, result, reasons};
  });
}

// 单人审批可把结果放在卡片标题旁；会签等多人节点仍逐人展示结果。
function cardStatus(node, people) {
  if (!nodeCards.value || Number(node.status) !== 2) return;
  if (Number(node.type) === 0) return {label: '已提交', type: 'primary'};
  if (!isApprovalDetail(node) || people.length !== 1) return;
  if (people[0].result === '通过') return {label: '已通过', type: 'success'};
  if (people[0].result === '不通过') return {label: '已驳回', type: 'danger'};
}

const hasAttachments = (comment) =>
    comment.approveImageList?.length || comment.approveFileList?.length || comment.signUrlList?.length;

// 实例进程隐藏延迟节点；流程驳回后跳过未走到的业务节点，保留结束标记。
const timeline = computed(() => {
  const visible = [];
  let rejected = false;
  for (const node of props.row) {
    if (rejected && !isEnd(node)) continue;
    if (props.instance && Number(node.type) === delayType) continue;
    const followsDelay = props.receiptSchedule.has(node.id) && !isEnd(node);
    const receivedTime = followsDelay ? formatTime(props.receiptSchedule.get(node.id)) : '';
    const waitingForReceipt = followsDelay && Number(node.status) === 0 && !endResult.value;
    const people = approvalPeople(node);
    visible.push({
      node,
      marker: nodeMarker(node),
      receivedTime,
      waitingForReceipt,
      time: headingTime(node, receivedTime),
      people,
      statusTag: cardStatus(node, people)
    });
    if (endsAtRejectedApproval(node)) rejected = true;
  }
  return visible;
});

const formatLegacyTime = (value) => formatTime(parseLegacyTimelineTime(value, props.receivedAt));
const isEnd = (node) => Number(node.type) === endType;
const isPendingApproval = (node) => Number(node.type) === 1 && Number(node.status) === 1;
const isRejected = (node) => Number(node.type) === 1 &&
    (nodeUsers(node)?.some(user => user.operType === 'refuse') ||
        node.approveDescList?.some(comment => comment.descType === 'refuseDesc'));

function endsAtRejectedApproval(node) {
  if (Number(node.type) === 1 && Number(node.status) === 2 && isRejected(node)) return true;
  return node.branch?.some(branch => (branch.children ?? []).some(endsAtRejectedApproval)) ?? false;
}

/** 优先使用流程结束结果和节点实际操作决定时间线图标。 */
function nodeMarker(node) {
  const type = Number(node.type);
  const completed = Number(node.status) === 2;
  if (isEnd(node) && endResult.value) return endResult.value;
  if (node.cancellation) return {icon: 'timeline-withdrawn', type: 'warning'};
  if (isRejected(node)) return {icon: 'timeline-rejected', type: 'danger'};
  if (props.instance && isPendingApproval(node)) return {icon: 'timeline-preview', type: 'primary', pending: true};
  if (type === 2 && completed) return {icon: 'timeline-cc', type: 'primary'};
  if ((type === 0 && (props.instance || completed)) || ([1, 4, 5].includes(type) && completed)) {
    return {icon: 'timeline-approved', type: 'primary'};
  }
  if (props.instance && (isEnd(node) || Number(node.status) === 0 || Number(node.status) === 1)) {
    return {icon: 'timeline-preview', type: 'info'};
  }
  if (!statusMarkers[node.status]) return {icon: 'timeline-preview', type: 'primary'};
}

function tailColor(marker) {
  if (marker?.pending) return 'var(--el-border-color)';
  const type = marker?.type === 'info' && ['danger', 'warning'].includes(endResult.value?.type)
      ? endResult.value.type : marker?.type;
  return type === 'info' ? 'var(--el-border-color)'
      : type === 'danger' || type === 'warning' ? `var(--el-color-${type})` : 'var(--el-color-primary)';
}

function headingTime(node, receivedTime) {
  if (receivedTime && !node.endTime && Number(node.status) === 1) return '';
  const time = isEnd(node) ? props.instance?.endTime || node.endTime : node.endTime || node.startTime;
  return formatTime(time) || formatLegacyTime(node.showTimeStr);
}
</script>

<template>
  <template v-for="{ node, marker, receivedTime, waitingForReceipt, time, people, statusTag } in timeline"
            :key="node.id">
    <el-timeline-item
        class="approval-node"
        :class="{
          'approval-node--instance': instance,
          'approval-node--card': nodeCards,
          'approval-node--pending': marker?.pending,
          'approval-node--rejected': marker?.type === 'danger',
          'approval-node--withdrawn': marker?.type === 'warning'
        }"
        :style="{ '--approval-tail-color': tailColor(marker) }"
        size="large"
        :type="statusMarkers[node.status]?.type"
        :icon="statusMarkers[node.status]?.icon"
    >
      <template v-if="marker" #dot>
        <img v-if="marker.image" :src="marker.image" alt="" class="approval-node__marker"/>
        <svg-icon v-else :icon-class="marker.icon" class="approval-node__marker"
                  :style="{ color: `var(--el-color-${marker.type})` }"
        />
      </template>

      <div class="approval-node__heading">
        <span :class="{
          'approval-node__required': (!disableSelect && node.selectUser && !nodeUsers(node)?.length) ||
              (!nodeCards && instance && isRejected(node)),
          'approval-node__unreached': marker?.type === 'info',
          'approval-node__cancelled': node.cancellation
        }"
        >
          {{ node.name }}
        </span>
        <span v-if="isEnd(node) && endResult" class="approval-node__end-result">
          <el-tag :type="endResult.tagType ?? endResult.type" size="small">
            {{ nodeCards && endResult.cardLabel || endResult.label }}
          </el-tag>
          <span v-if="time" class="approval-node__time">{{ time }}</span>
        </span>
        <template v-else>
          <el-tag v-if="marker?.pending" type="primary" size="small">待审批</el-tag>
          <el-tag v-else-if="statusTag" :type="statusTag.type" size="small">{{ statusTag.label }}</el-tag>
          <span v-if="time" class="approval-node__time">{{ time }}</span>
        </template>
      </div>
      <div v-if="showNodeHint(node)" class="approval-node__hint">{{ node.placeholder }}</div>

      <ul v-if="people.length" class="approval-node__users">
        <li v-for="({ user, result, reasons }, index) in people" :key="index" class="approval-node__person">
          <div v-if="user" class="approval-node__user">
            <el-icon :size="18">
              <ParticipantIcon :user="user"/>
            </el-icon>
            <span>{{ user.name }}</span>
          </div>
          <div v-if="result && (!statusTag || reasons.length)" class="approval-node__outcome"
               :class="{ 'approval-node__required': result === '不通过' }"
          >
            <div v-if="!statusTag">审批结果：{{ result }}</div>
            <div v-for="(reason, reasonIndex) in reasons" :key="reasonIndex" class="approval-node__reason">
              <el-icon v-if="nodeCards">
                <ChatLineSquare/>
              </el-icon>
              审批意见：{{ reason }}
            </div>
          </div>
        </li>
      </ul>
      <div v-if="instance && Number(node.type) === 2 && Number(node.status) === 2" class="approval-node__result">
        审批结果：已抄送
      </div>
      <div v-if="receivedTime || waitingForReceipt" class="approval-node__result">
        接收时间：{{ receivedTime || '待接收' }}
      </div>
      <div v-if="node.cancellation && instance?.cancellationReason"
           class="approval-node__result approval-node__cancelled"
      >
        撤回原因：{{ instance.cancellationReason }}
      </div>

      <template v-if="node.branch?.length">
        <el-select
            class="approval-node__branch"
            :model-value="activeBranch(node)?.id"
            :aria-label="node.name"
            size="small"
            @change="selectedBranchIds.set(node.id, $event)"
        >
          <el-option
              v-for="(branch, index) in node.branch"
              :key="branch.id"
              :label="branch.name || ('分支' + (index + 1))"
              :value="branch.id"
          />
        </el-select>
        <div v-if="activeBranch(node)?.placeholder" class="approval-node__hint">
          {{ activeBranch(node).placeholder }}
        </div>
      </template>

      <template v-for="(comment, index) in node.approveDescList" :key="index">
        <div v-if="!isApprovalDetail(node) || hasAttachments(comment)" style="margin-top: 10px">

          <template v-if="!isApprovalDetail(node)">
            <div style="display: flex; padding-left: 10px;">
              <div class="f1">
                <el-icon :size="30">
                  <ParticipantIcon :user="comment.user" :size="30"/>
                </el-icon>
              </div>
              <div class="f2">
                <div class="f211">
                  {{ comment.user?.name }}
                  <el-tag size="small" type="danger">{{ comment.descTypeStr }}</el-tag>
                </div>
                <div class="f212">{{ formatTime(comment.date) || formatLegacyTime(comment.showTimeStr) }}</div>
              </div>
            </div>
            <div v-if="!comment.sys">
              <el-text size="small" style="margin-left: 10px" type="primary">{{
                  JSON.parse(comment.desc).title
                }}
              </el-text>
            </div>
          </template>

          <div :class="{ 'approval-node__comment': !isApprovalDetail(node) }">
            <template v-if="!isApprovalDetail(node)">
              <el-tag v-if="comment.sys" type="success" style="margin-right: 6px;">系统</el-tag>
              <el-text type="info">{{ JSON.parse(comment.desc).content }}</el-text>
            </template>
            <div v-if="comment.approveImageList?.length" style="margin: 10px 0;">
              <el-image
                  v-for="(image, imageIndex) in comment.approveImageList" :key="imageIndex"
                  style="width: 60px; height: 60px"
                  :src="image.url" :zoom-rate="1.2" :max-scale="7" :min-scale="0.2"
                  :preview-src-list="[image.url]" :initial-index="4" fit="cover"
              />
            </div>
            <div v-for="(file, fileIndex) in comment.approveFileList" :key="fileIndex">
              <el-link target="_blank" :href="file.url" type="primary">{{ file.name }}</el-link>
            </div>
            <div v-for="(signature, signatureIndex) in comment.signUrlList" :key="signatureIndex">
              <el-row>
                <el-col :span="8">
                  <div style="height: 66px; line-height: 66px;">签字：</div>
                </el-col>
                <el-col :span="16">
                  <el-image
                      style="width: 150px;"
                      :src="signature" :zoom-rate="1.2" :max-scale="7" :min-scale="0.2"
                      :preview-src-list="[signature]" :initial-index="4" fit="cover"
                  />
                </el-col>
              </el-row>
            </div>
          </div>
          <el-divider v-if="!isApprovalDetail(node) && index !== node.approveDescList.length - 1"/>
        </div>
      </template>
    </el-timeline-item>
    <flow-node-format-content
        v-if="activeBranch(node)?.children?.length"
        :key="activeBranch(node).id"
        :node-user="nodeUser"
        :disable-select="disableSelect"
        :row="activeBranch(node).children"
        :instance="instance"
        :received-at="receivedAt"
        :receipt-schedule="receiptSchedule"
    />
  </template>
</template>

<style scoped lang="less">
.f1 {
  width: 40px;
  text-align: center;

  padding-top: 5px;
}

.f2 {
  height: 50px;
  font-size: 10px;
  margin-left: 5px;
  width: calc(100% - 45px);
  padding-top: 5px;

}

.f211 {
  font-weight: bold;
  font-size: 12px;
}

.f212 {
  font-size: 10px;
}

.approval-node {
  box-sizing: border-box;
  min-height: 106px;
  padding-bottom: 24px;
}

.approval-node:last-child {
  min-height: 0;
  padding-bottom: 0;
}

.approval-node :deep(.el-timeline-item__tail) {
  border-color: var(--approval-tail-color, var(--el-color-primary));
  top: 24px;
  height: calc(100% - 32px);
}

.approval-node__marker {
  width: 16px;
  height: 16px;
  margin-left: -3px;
  border-radius: 50%;
  background-color: var(--el-bg-color);
}

.approval-node__heading {
  display: flex;
  align-items: baseline;
  flex-wrap: wrap;
  gap: 2px 8px;
  font-size: 14px;
  font-weight: 600;
  line-height: 24px;
}

.approval-node__end-result {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  white-space: nowrap;
}

.approval-node__required {
  color: var(--el-color-danger);
}

.approval-node__time,
.approval-node__hint {
  color: var(--el-text-color-secondary);
  font-size: 12px;
  font-weight: 400;
  overflow-wrap: anywhere;
}

.approval-node__time {
  margin-left: auto;
}

.approval-node--instance .approval-node__time {
  margin-left: 0;
}

.approval-node__unreached {
  color: var(--el-text-color-placeholder);
}

.approval-node__cancelled {
  color: var(--el-color-warning);
}

.approval-node__result {
  margin-top: 4px;
  font-size: 12px;
  overflow-wrap: anywhere;
}

.approval-node--instance .approval-node__users {
  flex-direction: column;
}

.approval-node__outcome {
  margin-top: 4px;
  line-height: 20px;
  font-size: 12px;
  overflow-wrap: anywhere;
}

.approval-node__reason {
  white-space: pre-line;
}

.approval-node__comment {
  display: flex;
  align-items: center;
  margin-left: 10px;
  padding: 5px;
  background-color: var(--el-fill-color-light);
}

.approval-node__users {
  display: flex;
  flex-wrap: wrap;
  gap: 6px 12px;
  margin: 4px 0 0;
  padding: 0;
  list-style: none;
}

.approval-node__user {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  min-width: 58px;
  font-size: 12px;
}

.approval-node__branch {
  width: min(100%, 180px);
}

.approval-node--card {
  max-width: 760px;

  :deep(.el-timeline-item__wrapper) {
    top: 0;
    padding-left: 24px;
  }

  :deep(.el-timeline-item__tail) {
    border-color: var(--el-border-color);
  }

  :deep(.el-timeline-item__content) {
    padding: 8px 12px;
    border: 1px solid var(--el-border-color);
    border-radius: var(--qt-radius-small);
    overflow-wrap: anywhere;
  }

  &.approval-node--pending :deep(.el-timeline-item__content) {
    border-color: var(--el-color-primary);
  }

  &.approval-node--rejected :deep(.el-timeline-item__content) {
    border-color: var(--el-color-danger);
  }

  &.approval-node--withdrawn :deep(.el-timeline-item__content) {
    border-color: var(--el-color-warning);
  }

  .approval-node__heading {
    align-items: center;
  }

  .approval-node__end-result {
    display: contents;
  }

  .approval-node__time {
    margin-left: auto;
    white-space: nowrap;
    color: var(--el-text-color-regular);
  }

  .approval-node__reason {
    margin-top: 4px;
    padding: 4px 8px;
    border-radius: var(--qt-radius-small);
    color: var(--el-text-color-regular);
    background: var(--el-fill-color-light);

    .el-icon {
      margin-right: 4px;
      vertical-align: middle;
    }
  }

  .approval-node__required .approval-node__reason {
    background: var(--el-color-danger-light-9);

    .el-icon {
      color: var(--el-color-danger);
    }
  }
}
</style>
