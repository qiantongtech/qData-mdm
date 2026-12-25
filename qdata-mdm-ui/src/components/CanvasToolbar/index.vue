<template>
  <div class="view-controls" role="group" aria-label="画布工具">
    <div v-for="group in groups" :key="group.name" class="tool-group" role="group" :aria-label="group.name">
      <el-tooltip v-for="tool in group.tools" :key="tool.icon" :content="tool.label"
                  placement="bottom" :teleported="teleported"
      >
        <span class="tool-trigger">
          <el-button class="canvas-tool" :aria-label="tool.label" :disabled="tool.disabled" @click="tool.run">
            <i class="iconfont" :class="[tool.icon, {'graph-line-icon': !tool.usePlatformFont}]" aria-hidden="true"/>
          </el-button>
        </span>
      </el-tooltip>
    </div>
  </div>
</template>

<script setup>
defineProps({ groups: { type: Array, required: true }, teleported: { type: Boolean, default: true } });
</script>

<style scoped lang="scss">
/* 项目两套 iconfont 共用字体名，单独指定旧图集，避免同码位显示成其他图标。 */
@font-face {
  font-family: "qdata-graph-line";
  src: url("@/assets/common/icons/iconfont/font/iconfont.woff2") format("woff2");
}
.graph-line-icon { font-family: "qdata-graph-line" !important; }
.tool-trigger, .tool-group { display: inline-flex; align-items: center; }

.tool-group + .tool-group::before {
  content: "";
  height: var(--qt-space-4);
  margin: 0 var(--qt-space-1);
  border-left: 1px solid var(--qt-border-color);
}

.view-controls {
  display: inline-flex;
  flex-wrap: wrap;
  align-items: center;
  max-width: 100%;
  padding: 0 2px;
  border: 1px solid var(--qt-border-color);
  border-radius: var(--qt-radius-medium);
  background: var(--qt-surface-background);
  box-shadow: 0 2px 6px color-mix(in srgb, var(--qt-text-primary) 8%, transparent);
  pointer-events: auto;

  .canvas-tool {
    margin: 0;
    width: var(--qt-control-height);
    height: calc(var(--qt-control-height) - 2px);
    padding: 0;
    border: 0;
    background: transparent;
    color: var(--qt-text-regular);

    &:hover:not(:disabled), &:focus-visible {
      background: var(--qt-primary-light);
      color: var(--qt-primary);
    }
    &:disabled { color: var(--qt-control-disabled-text); }
    .iconfont { font-size: 16px; line-height: 1; }
  }
}
</style>
