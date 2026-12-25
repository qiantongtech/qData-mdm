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
  <div class="flow-workspace flex-1" :class="{ expanded, 'is-resizing': panelResize }" :style="panelWidths"
       @pointermove="movePanelResize" @pointerup="stopPanelResize" @lostpointercapture="stopPanelResize">
    <aside ref="palettePanel" class="pagecont-top palette flex-column">
      <el-scrollbar class="flex-1" view-class="column-form">
        <div class="h2-titles row-full">流程组件</div>
        <el-collapse v-model="openGroups" class="component-palette row-full">
          <el-collapse-item v-for="group in groups" :key="group.name" :name="group.name" :title="group.name">
            <template #title>
              <el-icon class="palette-group-icon"><svg-icon :icon-class="group.icon" /></el-icon><span>{{ group.name }}</span>
            </template>
            <el-row :gutter="8" style="row-gap: 8px">
              <el-col v-for="item in group.items" :key="item.type" :span="12" class="flex-column">
                <el-button size="small" style="width: 100%" :disabled="!nodeConfig"
                           draggable="true" title="拖到画布插入，或点击添加"
                           @dragstart="startDrag($event, item.type)" @dragend="endDrag" @click="useComponent(item.type)">
                  <template #icon><svg-icon :icon-class="item.icon" /></template>
                  {{ item.name }}
                </el-button>
              </el-col>
            </el-row>
          </el-collapse-item>
        </el-collapse>
      </el-scrollbar>
    </aside>
    <div class="panel-resize-handle" role="separator" aria-orientation="vertical" aria-label="调整流程组件宽度"
         @pointerdown="startPanelResize($event, 'palette')" />
    <flow-canvas ref="canvasPanel" v-model:node-config="nodeConfig" v-model:expanded="expanded" class="pagecont-top"
                 @dragover="overCanvas" @dragleave="leaveCanvas" @drop="dropOnCanvas">
      <template #history>
          <el-button-group>
            <el-button :icon="RefreshLeft" aria-label="撤销" title="撤销" :disabled="historyIndex < 1" @click="restore(-1)" />
            <el-button :icon="RefreshRight" aria-label="重做" title="重做" :disabled="historyIndex >= history.length - 1" @click="restore(1)" />
          </el-button-group>
      </template>
    </flow-canvas>
    <div class="panel-resize-handle" role="separator" aria-orientation="vertical" aria-label="调整节点配置宽度"
         @pointerdown="startPanelResize($event, 'inspector')" />
    <aside ref="inspectorPanel" class="pagecont-top inspector">
      <div class="h2-titles">节点配置</div>
      <canvas-node-config v-if="selected" :key="selected.id" :node="selected" :branch-parent="branchParent" />
      <el-empty v-else :image-size="100" :description="selectedId === 'end' ? '结束节点无需配置' : '请选择画布中的节点'" />
    </aside>


  </div>
</template>

<script setup>
import { RefreshLeft, RefreshRight } from "@element-plus/icons-vue";
import FlowCanvas from "./flowCanvas.vue"
import { ref, computed, provide, watch, nextTick } from 'vue';
import CanvasNodeConfig from './components/design/canvasNodeConfig.vue';
import checks from '../../utils';
import { createCanvasNode } from '../../utils/createCanvasNode';

import {useFlowStore} from "../../stores/flow";



import {nodeData} from "../../utils/const.js";
import {getAllNodeExceptBranch} from "../../utils/nodeutil.js";
import {deepCopy} from "../../utils/objutil.js";


let tipList = ref([]);
let nodeConfig = ref();

const props = defineProps({ nodeConfigObj: [Object, Array] });
const groups = [
  { name: '基础节点', icon: 'node-basic', items: [
    { name: '审批人', type: 1, icon: 'node-approver' },
    { name: '抄送人', type: 2, icon: 'node-cc' },
  ] },
  { name: '分支节点', icon: 'node-branch', items: [
    { name: '条件分支', type: 4, icon: 'node-conditional' },
    { name: '并行分支', type: 5, icon: 'node-parallel' },
  ] },
  { name: '扩展节点', icon: 'node-extended', items: [
    { name: '延时器', type: 7, icon: 'node-delay' },
  ] },
];
const openGroups = ref(groups.map(group => group.name));
const palettePanel = ref();
const canvasPanel = ref();
const inspectorPanel = ref();
const panelWidths = ref({});
const panelResize = ref(null);

function startPanelResize(event, side) {
  if (event.button !== 0 || panelResize.value) return;
  event.preventDefault();
  event.currentTarget.setPointerCapture(event.pointerId);

  const panel = side === 'palette' ? palettePanel.value : inspectorPanel.value;
  const width = panel.getBoundingClientRect().width;
  const minWidth = parseFloat(getComputedStyle(panel).minWidth);
  const canvasWidth = canvasPanel.value.$el.getBoundingClientRect().width;
  const minCanvasWidth = parseFloat(getComputedStyle(canvasPanel.value.$el).minWidth);
  panelResize.value = {
    pointerId: event.pointerId,
    side,
    x: event.clientX,
    width,
    minWidth,
    maxWidth: width + Math.max(0, canvasWidth - minCanvasWidth),
  };
}

function movePanelResize(event) {
  const drag = panelResize.value;
  if (!drag || event.pointerId !== drag.pointerId) return;
  const delta = (event.clientX - drag.x) * (drag.side === 'palette' ? 1 : -1);
  const width = Math.min(drag.maxWidth, Math.max(drag.minWidth, drag.width + delta));
  panelWidths.value['--' + drag.side + '-width'] = width + 'px';
}

function stopPanelResize(event) {
  if (event.pointerId === panelResize.value?.pointerId) panelResize.value = null;
}

const expanded = ref(false);
const selectedId = ref();
const nodes = computed(() => {
  const result = new Map();
  function visit(node, parent) {
    if (!node?.id) return;
    result.set(node.id, { node, parent });
    node.conditionNodes?.forEach(branch => visit(branch, node));
    visit(node.childNode, node);
  }
  visit(nodeConfig.value);
  return result;
});
const selected = computed(() => nodes.value.get(selectedId.value)?.node);
const branchParent = computed(() => selected.value?.type === 3 ? nodes.value.get(selectedId.value)?.parent : undefined);
function select(id) { selectedId.value = id; }
const draggingType = ref(null);
const dropParent = ref(null);
provide('flowCanvas', { selectedId, select, draggingType, dropParent });
function focusNode(id) {
  select(id);
  nextTick(() => canvasPanel.value?.$el.querySelector(`[data-canvas-node="${CSS.escape(String(id))}"]`)?.scrollIntoView({ block: 'nearest', inline: 'nearest' }));
}
function insertionParent(id) {
  if (id !== 'end') return nodes.value.get(id)?.node || nodeConfig.value;
  let tail = nodeConfig.value;
  while (tail.childNode?.id) tail = tail.childNode;
  return tail;
}
function insertAfter(type, parent) {
  const node = createCanvasNode(type, parent);
  parent.childNode = node;
  focusNode(node.conditionNodes?.[0].id || node.id);
}
function useComponent(type) {
  insertAfter(type, insertionParent(selectedId.value));
}
function startDrag(event, type) {
  if (!nodeConfig.value) return event.preventDefault();
  event.dataTransfer.effectAllowed = 'copy';
  event.dataTransfer.setData('application/x-flow-node', String(type));
  draggingType.value = type;
}
function endDrag() { draggingType.value = null; dropParent.value = null; }
function parentAt(target) {
  const point = target.closest('[data-insert-after], [data-canvas-node]');
  const id = point?.dataset.insertAfter ?? point?.dataset.canvasNode;
  if (!id || id === 'end') return insertionParent('end');
  return nodes.value.get(id)?.node || (nodes.value.get(Number(id))?.node);
}
function overCanvas(event) {
  if (draggingType.value === null) return;
  const parent = parentAt(event.target);
  if (!parent) return;
  event.preventDefault();
  event.dataTransfer.dropEffect = 'copy';
  dropParent.value = parent.id;
}
function leaveCanvas(event) {
  if (!event.currentTarget.contains(event.relatedTarget)) dropParent.value = null;
}
function dropOnCanvas(event) {
  if (draggingType.value === null) return;
  event.preventDefault();
  const parent = parentAt(event.target);
  if (parent) insertAfter(draggingType.value, parent);
  endDrag();
}
const history = ref([]);
const historyIndex = ref(-1);
watch(() => props.nodeConfigObj, value => {
  if (!value) return;
  nodeConfig.value = deepCopy(Array.isArray(value) ? nodeData[0] : value);
  select(nodeConfig.value.id);
  history.value = [];
  historyIndex.value = -1;
}, { immediate: true });
watch(() => JSON.stringify(nodeConfig.value), snapshot => {
  if (!snapshot || snapshot === history.value[historyIndex.value]) return;
  history.value.splice(historyIndex.value + 1, Infinity, snapshot);
  if (history.value.length > 50) history.value.shift();
  historyIndex.value = history.value.length - 1;
}, { immediate: true, flush: 'post' });
function restore(delta) {
  historyIndex.value += delta;
  nodeConfig.value = JSON.parse(history.value[historyIndex.value]);
}
watch(nodes, map => {
  if (selectedId.value !== 'end' && !map.has(selectedId.value)) select(nodeConfig.value?.id);
});

const reErr = (childNode) => {
  if (childNode) {

    let {type, error, nodeName, conditionNodes} = childNode;

    if (type == 3) {
      reErr(childNode.childNode);
    } else if (type == 4 || type == 5 || type == 8) {
      reErr(childNode.childNode);
      conditionNodes.forEach((branch, index) => {
        const result = checks.checkCondition(childNode, index);
        if (type == 5 && result.ok) branch.placeHolder = checks.conditionStr(childNode, index);
        if (!result.ok) tipList.value.push(branch.nodeName + '：' + result.msg);
        reErr(branch.childNode);
      });
      if (type == 5 && !conditionNodes.some(branch => branch.childNode || checks.hasBranchConditions(branch))) {
        tipList.value.push(nodeName + " ：分支下节点不能为空");
      }
    } else {
      if (error) {

        tipList.value.push(nodeName + " ：未配置完成");
      }
      reErr(childNode.childNode);
    }
  } else {
    childNode = null;
  }
};

let store = useFlowStore();


watch(() => nodeConfig.value, (v) => {
  store.setStep3(v)
}, {deep: true})
const getProcessData = async () => {

  return nodeConfig.value
};
const validate = (f) => {


  tipList.value = [];

  let allNodeExportBranch = getAllNodeExceptBranch(nodeConfig.value);

  if (allNodeExportBranch.length==0) {
    tipList.value = ['请完善流程节点']
  }


  reErr(nodeConfig.value);
  if (tipList.value.length != 0) {
    f(false, tipList.value)
    return
  }
  f(true)
}
defineExpose({validate, getProcessData});

</script>
<style scoped>
.component-palette {
  --el-collapse-header-height: 24px;
  display: grid;
  row-gap: 15px;
}

.component-palette :deep(.el-collapse-item__content) {
  padding-top: 15px;
  padding-bottom: 0;
}

.palette-group-icon {
  margin-right: var(--qt-space-2);
  flex-shrink: 0;
}

.component-palette :deep(.el-collapse-item__arrow) {
  order: -1;
  margin: 0 var(--qt-space-2) 0 0;
}

.component-palette,
.component-palette :deep(.el-collapse-item__header),
.component-palette :deep(.el-collapse-item__wrap) {
  border-width: 0px;
}
</style>
<style scoped>

.flow-workspace {
  --palette-default: clamp(195px, 16%, 300px);
  --inspector-default: clamp(280px, 25%, 480px);
  --canvas-min-width: 235px;
  display: flex;
  min-height: 0;
  overflow-x: auto;
}

.flow-workspace > .pagecont-top { overflow: auto; }

.flow-workspace > .palette {
  flex: 0 1 var(--palette-width, var(--palette-default));
  min-width: 156px;
}

.flow-workspace > .inspector {
  flex: 0 1 var(--inspector-width, var(--inspector-default));
  min-width: 240px;
}

.flow-workspace > .canvas-panel {
  display: flex;
  flex: 1 0 var(--canvas-min-width);
  flex-direction: column;
  min-width: var(--canvas-min-width);
  overflow: hidden;
}

/* 面板间距与平台卡片间距一致（15px），拖拽手柄占满这段间距 */
.panel-resize-handle {
  flex: 0 0 15px;
  cursor: ew-resize;
  touch-action: none;
}

.is-resizing {
  cursor: ew-resize;
  user-select: none;
}

.expanded .panel-resize-handle { visibility: hidden; }
.palette [draggable="true"] { cursor: grab; }
.palette [draggable="true"]:active { cursor: grabbing; }
@media (max-width: 1100px) {
  .flow-workspace {
    --palette-default: 156px;
    --inspector-default: 240px;
  }
}
</style>
