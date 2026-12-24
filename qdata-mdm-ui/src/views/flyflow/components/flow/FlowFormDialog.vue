<script setup>
const emit = defineEmits(['opened']);
const visible = defineModel({type: Boolean, required: true});

defineProps({
  title: {type: String, required: true},
  bodyLoading: Boolean,
  paneTitle: {type: String, default: '申请表单'},
  commentTitle: {type: String, default: '审批意见'},
});
</script>

<template>
  <div class="flow-form-dialog-host">
    <el-dialog
        v-model="visible"
        :title="title"
        class="flow-form-dialog"
        width="1100px"
        draggable
        destroy-on-close
        @opened="emit('opened')"
    >
      <div v-loading="bodyLoading" class="flow-form-layout" :aria-busy="bodyLoading">
        <section class="flow-form-pane">
          <div v-if="paneTitle" class="h2-title">{{ paneTitle }}</div>
          <div class="flow-form-content">
            <slot/>
            <div v-if="$slots.comment" class="flow-form-comment">
              <div class="h2-title">{{ commentTitle }}</div>
              <slot name="comment"/>
            </div>
          </div>
        </section>
        <section class="flow-form-pane flow-approval-pane">
          <div class="flow-form-content">
            <slot name="approval"/>
          </div>
        </section>
      </div>
      <template #footer>
        <div class="flow-form-footer">
          <slot name="footer"/>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.flow-form-dialog-host :deep(.flow-form-dialog) {
  max-width: calc(100vw - 32px);
}

.flow-form-dialog-host :deep(.flow-form-dialog .el-dialog__body) {
  padding-inline: 0 !important;
}

.flow-form-layout {
  display: grid;
  grid-template-columns: minmax(0, 8fr) minmax(330px, 3fr);
  height: min(58vh, 550px);
}

.flow-form-layout[aria-busy="true"] {
  min-height: 120px;
}

.flow-form-layout[aria-busy="true"] > .flow-form-pane {
  visibility: hidden;
}

.flow-form-pane {
  display: flex;
  flex-direction: column;
  min-height: 0;
  gap: 16px;
}

.flow-form-pane:not(.flow-approval-pane) {
  padding-inline: 40px 24px;
}

.flow-approval-pane {
  border-inline-start: 1px solid var(--el-border-color-light);
  padding-inline: 20px 40px;
}

.flow-form-content {
  overflow: auto;
  min-height: 0;
}

.flow-form-pane:not(.flow-approval-pane) > .flow-form-content {
  padding-inline-end: 12px;
}

.flow-approval-pane .flow-form-content {
  flex: 1;
}

.flow-form-comment {
  margin-top: 32px;
}

.flow-form-comment .h2-title {
  margin-bottom: 16px;
}

.flow-form-footer {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.flow-form-footer > :slotted(.el-button) {
  margin-left: 0;
}

@media (max-width: 768px) {
  .flow-form-layout {
    grid-template-columns: 1fr;
    gap: 24px;
    height: auto;
  }

  .flow-form-pane:not(.flow-approval-pane),
  .flow-approval-pane {
    border-inline-start: 0;
    padding-inline: 20px;
  }
}
</style>
