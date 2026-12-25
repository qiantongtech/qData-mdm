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
import FlowNodeFormat from "./FlowNodeFormat.vue";
import {formatStartNodeShow} from "../../api/base";
import {getFlowDetail} from "../../api/flow";
import {onMounted, provide, ref, toRef} from "vue";
import {deepCopy} from "../../utils/objutil";

function applySavedDelaySchedules(nodes, definition) {
  const definitions = new Map();

  function indexDefinition(node) {
    if (!node) return;
    if (Number(node.type) === 7) definitions.set(node.id, node);
    for (const branch of node.conditionNodes ?? []) indexDefinition(branch);
    indexDefinition(node.childNode);
  }

  indexDefinition(definition);

  function enrich(nodes) {
    return nodes.map(node => {
      const config = definitions.get(node.id);
      return {
        ...node,
        ...(config && !node.delaySchedule ? {
          delaySchedule: {
            mode: config.mode,
            value: config.value,
            delayUnit: config.delayUnit
          }
        } : {}),
        ...(node.branch ? {
          branch: node.branch.map(branch => ({
            ...branch,
            children: enrich(branch.children ?? [])
          }))
        } : {})
      };
    });
  }

  return enrich(nodes);
}

function needsSavedDelaySchedule(nodes) {
  return nodes.some(node => (Number(node.type) === 7 && !node.delaySchedule) ||
      node.branch?.some(branch => needsSavedDelaySchedule(branch.children ?? [])));
}

const props = defineProps({
  instance: {type: Object, default: undefined},
  nodeCards: Boolean,
  parentLoadsInitially: Boolean,
  timelineTitle: {type: String, default: '审批流程'},
});

const row = ref([]);
const participantSex = ref({});
provide('flowParticipantSex', participantSex);
provide('flowNodeCards', toRef(props, 'nodeCards'));
const receivedAt = ref(Date.now());
const selectUserNodeIdList = ref([]);
const disableSelect = ref(true);
const loading = ref(false);
const failed = ref(false);
const initialQuerySettled = ref(false);

const paramMapData = ref({})

// 任务入口传 taskId，抄送入口传 ccId，让进程查询保留当前用户的查看上下文。
const queryData = (p, fid, pid, tid, f = undefined, ccId = undefined) => {
  const data = {
    flowId: fid,
    processInstanceId: pid,
    paramMap: p,
    taskId: tid,
    ccId,
    from: f
  }
  paramMapData.value = data;
  refresh();

}

const refresh = () => {
  // 以本次查询参数识别响应，切换流程实例后忽略旧请求。
  const request = paramMapData.value;
  loading.value = true;
  failed.value = false;
  formatStartNodeShow(request, true).then(res => {
    if (request !== paramMapData.value) return;
    receivedAt.value = Date.now();
    participantSex.value = res.data.participantSex ?? {};
    row.value = res.data.processNodeShowDtoList;
    disableSelect.value = res.data.disableSelectUser
    selectUserNodeIdList.value = res.data.selectUserNodeIdList;
    handleExistNodeUser(row.value)
    if (!request.flowId || !request.processInstanceId || !needsSavedDelaySchedule(row.value)) return;

    return getFlowDetail(request.flowId, false).then(({data}) => {
      if (request !== paramMapData.value || !data?.process) return;
      const definition = typeof data.process === 'string' ? JSON.parse(data.process) : data.process;
      row.value = applySavedDelaySchedules(row.value, definition);
    }).catch(() => {
      // 旧版接口的流程定义不可读取时，保留已经加载的运行节点。
    });
  }).catch(() => {
    if (request === paramMapData.value) failed.value = true;
  }).finally(() => {
    if (request === paramMapData.value) {
      loading.value = false;
      initialQuerySettled.value = true;
    }
  });
}

//处理已经存在的需要选择人员处理节点
function handleExistNodeUser(list) {
  nodeUser.value = {};
  let filter = list
      .filter(res => res.status == 0)
      .filter(res => res.selectUser == true)
      .filter(res => res.type == 1);

  for (const item of filter) {
    let userVoList = deepCopy(item.userVoList);
    if (userVoList && userVoList.length > 0) {
      for (const u of userVoList) {
        u.type = 'user'
      }
      nodeUser.value[item.id] = userVoList;
    }
    item.userVoList = [];
  }
}

onMounted(() => {
})

const validate = (op) => {
  if (op !== 'pass') {
    //只有通过 才校验
    return true;
  }

  return true;

}

const nodeUser = ref({})

const formatSelectNodeUser = () => {

  const obj = {}

  return obj;
}

defineExpose({validate, refresh, formatSelectNodeUser, queryData, initialQuerySettled, loading, failed, nodes: row});

</script>

<template>
  <div v-loading="loading && (!parentLoadsInitially || initialQuerySettled)" class="approval-timeline"
       :aria-busy="loading">
    <el-empty v-if="failed" description="审批流程加载失败">
      <el-button @click="refresh">重试</el-button>
    </el-empty>
    <flow-node-format v-show="!failed" :row="row" :node-user="nodeUser" :disableSelect="disableSelect"
                      :timeline-title="timelineTitle" :instance="instance" :received-at="receivedAt"
                      ref="flowNodeFormatRef"
    />
  </div>
</template>

<style scoped lang="less">
.approval-timeline[aria-busy="true"] {
  min-height: 120px;
}
</style>
