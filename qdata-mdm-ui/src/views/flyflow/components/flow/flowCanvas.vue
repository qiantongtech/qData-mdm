<template>
  <section class="canvas-panel" :class="{ 'canvas-fullscreen': expanded }">
    <canvas-toolbar v-if="readOnly" class="preview-tools" :groups="previewTools" :teleported="!expanded"/>
    <div v-else class="canvas-heading">
      <div class="h2-titles">流程画布</div>
      <div class="canvas-tools">
        <slot name="history"/>
        <el-button-group>
          <el-button :icon="Minus" aria-label="缩小流程图" title="缩小" :disabled="zoom <= 50" @click="zoom -= 10"/>
          <el-button aria-label="重置缩放" title="重置缩放" @click="zoom = 100">{{ zoom }}%</el-button>
          <el-button :icon="Plus" aria-label="放大流程图" title="放大" :disabled="zoom >= 300" @click="zoom += 10"/>
        </el-button-group>
        <el-button :icon="FullScreen" :aria-label="expanded ? '退出全屏' : '全屏画布'"
                   :title="expanded ? '退出全屏' : '全屏画布'" @click="expanded = !expanded"/>
      </div>
    </div>
    <div ref="viewport" class="dingflow-design" :class="{ 'preview-viewport': readOnly, 'is-panning': activePan }"
         @pointerdown="startPan" @pointermove="movePan" @lostpointercapture="stopPan"
         @dragover="$emit('dragover', $event)" @dragleave="$emit('dragleave', $event)" @drop="$emit('drop', $event)">
      <div ref="drawing" class="box-scale" :style="drawingStyle">
        <node-wrap v-if="nodeConfig" :node-config="nodeConfig"
                   @update:node-config="$emit('update:nodeConfig', $event)"/>
        <div class="end-node" data-canvas-node="end" :data-selected="designer?.selectedId.value === 'end'"
             @click="designer?.select('end')">
          <div class="end-node-circle"></div>
          <div class="end-node-text">流程结束</div>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import {computed, inject, nextTick, onBeforeUnmount, onMounted, provide, ref} from 'vue';
import {FullScreen, Minus, Plus} from '@element-plus/icons-vue';
import {ElMessage} from 'element-plus';
import CanvasToolbar from '@/components/CanvasToolbar/index.vue';
import NodeWrap from '../node/nodeWrap.vue';

const props = defineProps({nodeConfig: Object, readOnly: Boolean, loading: Boolean, name: String});
const emit = defineEmits(['refresh', 'update:nodeConfig', 'dragover', 'dragleave', 'drop']);
provide('readOnlyAtFlow', props.readOnly);
const designer = inject('flowCanvas', null);
const zoom = ref(100);
const expanded = defineModel('expanded', {type: Boolean, default: false});
const viewport = ref(null), drawing = ref(null), exporting = ref(false);
const pan = ref({x: 0, y: 0});
const activePan = ref(null);
const drawingStyle = computed(() => {
  const scale = zoom.value / 100;
  return {
    zoom: scale,
    // CSS zoom 同时缩放位移，将鼠标的视口位移换算到流程图坐标。
    translate: props.readOnly ? `${pan.value.x / scale}px ${pan.value.y / scale}px` : undefined,
  };
});
const previewTools = computed(() => [
  {
    name: '缩放', tools: [
      {
        label: '放大流程图', icon: 'icon-zoom-in-line', disabled: zoom.value >= 300, run: () => {
          zoom.value = Math.min(300, zoom.value + 10);
        }
      },
      {
        label: '缩小流程图', icon: 'icon-zoom-out-line', disabled: zoom.value <= 50, run: () => {
          zoom.value = Math.max(50, zoom.value - 10);
        }
      },
      {
        label: '实际大小（1:1）', icon: 'icon-checkbox-blank-line', run: () => {
          zoom.value = 100;
        }
      },
    ]
  },
  {
    name: '视图', tools: [
      {label: '查看全图', icon: 'icon-layout-4-line', run: fitGraph},
      {label: '恢复初始视图', icon: 'icon-home-4-line', run: resetView},
      {
        label: expanded.value ? '退出全屏' : '全屏画布',
        icon: expanded.value ? 'icon-fullscreen-exit-line' : 'icon-a-quanpingxianxing',
        usePlatformFont: true,
        run: () => {
          expanded.value = !expanded.value;
        }
      },
    ]
  },
  {
    name: '刷新', tools: [
      {
        label: '刷新流程数据',
        icon: 'icon-a-shuaxinxianxing',
        usePlatformFont: true,
        disabled: props.loading,
        run: () => emit('refresh')
      },
    ]
  },
  {
    name: '导出', tools: [
      {label: '导出全图为 PNG', icon: 'icon-download-line', disabled: exporting.value, run: exportGraph},
    ]
  },
]);

function startPan(event) {
  if (!props.readOnly || activePan.value || event.pointerType !== 'mouse' ||
      (event.button !== 0 && event.button !== 1) ||
      event.target.closest('[data-canvas-node], button, a')) return;
  event.preventDefault();
  event.currentTarget.setPointerCapture(event.pointerId);
  activePan.value = {
    pointerId: event.pointerId,
    startX: event.clientX - pan.value.x,
    startY: event.clientY - pan.value.y,
  };
}

function movePan(event) {
  const drag = activePan.value;
  if (drag?.pointerId !== event.pointerId) return;
  pan.value = {x: event.clientX - drag.startX, y: event.clientY - drag.startY};
}

function stopPan(event) {
  if (activePan.value?.pointerId === event.pointerId) activePan.value = null;
}

async function resetView() {
  pan.value = {x: 0, y: 0};
  zoom.value = 100;
  await nextTick();
  viewport.value?.scrollTo(0, 0);
}

async function fitGraph() {
  const box = drawing.value, view = viewport.value;
  // 只测流程本身的自然宽度，不把当前视口的留白算作图宽。
  const width = box.style.width;
  box.style.width = 'min-content';
  const w = box.scrollWidth, h = box.scrollHeight;
  box.style.width = width;
  pan.value = {x: 0, y: 0};
  zoom.value = Math.min(100, 100 * (view.clientWidth - 2) / w, 100 * (view.clientHeight - 2) / h);
  await nextTick();
  view.scrollTo(0, 0);
}

async function exportGraph() {
  if (exporting.value) return;
  exporting.value = true;
  try {
    const {toBlob} = await import('html-to-image');
    const box = drawing.value;
    if (!box) return;
    // 在独立副本上按原始尺寸导出，既不截取滚动视口，也不改变用户的缩放和位置。
    const copy = box.cloneNode(true);
    Object.assign(copy.style, {zoom: '1', width: 'min-content', translate: 'none'});
    const host = viewport.value.cloneNode(false);
    Object.assign(host.style, {
      position: 'fixed',
      left: '-100000px',
      top: '0',
      right: 'auto',
      bottom: 'auto',
      overflow: 'visible',
      pointerEvents: 'none'
    });
    host.setAttribute('aria-hidden', 'true');
    host.append(copy);
    viewport.value.parentElement.append(host);
    let blob;
    try {
      blob = await toBlob(copy, {
        width: copy.scrollWidth,
        height: copy.scrollHeight,
        pixelRatio: 1,
        backgroundColor: '#fff'
      });
    } finally {
      host.remove();
    }
    if (!blob) throw new Error('PNG export failed');
    const link = document.createElement('a');
    link.href = URL.createObjectURL(blob);
    link.download = `${props.name || '流程'}-流程图.png`;
    link.click();
    setTimeout(() => URL.revokeObjectURL(link.href), 1000);
  } catch {
    ElMessage.error('流程图导出失败，请重试');
  } finally {
    exporting.value = false;
  }
}

function escape(event) {
  if (event.key === 'Escape') expanded.value = false;
}

onMounted(() => window.addEventListener('keydown', escape));
onBeforeUnmount(() => window.removeEventListener('keydown', escape));
</script>

<style scoped>
@import '../../css/workflow.css';

.canvas-panel {
  position: relative;
  display: flex;
  flex-direction: column;
  min-width: 0;
  min-height: 0;
  background: white;
}

.canvas-panel.canvas-fullscreen {
  position: fixed;
  inset: 0;
  z-index: 2000;
  height: auto;
  margin: 0;
  padding: 15px;
}

.dingflow-design {
  flex: 1;
  min-height: 0;
}

.preview-viewport {
  cursor: grab;
}

.preview-viewport.is-panning, .preview-viewport.is-panning :deep(*) {
  cursor: grabbing;
  user-select: none;
}

.preview-tools {
  align-self: flex-start;
  margin: var(--qt-space-3) 0 0 var(--qt-space-3);
  flex-shrink: 0;
}

.preview-tools ~ .dingflow-design .box-scale {
  padding-top: 16px;
}

.canvas-heading, .canvas-tools {
  display: flex;
  align-items: center;
  gap: 6px;
}

.canvas-heading {
  justify-content: space-between;
  flex-wrap: wrap;
}

.canvas-heading > .h2-titles {
  font-size: 16px;
}

/* 工具按钮比标题行高，上下各收 2px，让“流程画布”标题与两侧面板标题对齐；右侧与面板内边距对齐 */
.canvas-tools {
  margin-block: -2px;
  margin-inline-end: 0;
}

.canvas-tools :deep(.el-button) {
  height: 26px;
  padding: 0 8px;
}

.canvas-panel :deep([data-selected="true"]) {
  outline: 2px solid var(--el-color-primary);
}

/* 结束节点按内容收拢并居中，选中描边贴合文字，不再横跨整个画布 */
.canvas-panel :deep(.end-node) {
  width: fit-content;
  margin-inline: auto;
  padding: 0 12px 4px;
  border-radius: 4px;
  cursor: pointer;
}

.canvas-panel :deep(.end-node[data-selected="true"]) {
  outline-offset: 2px;
}
</style>
