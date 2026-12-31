<script setup>
import {computed, onMounted, ref} from 'vue';
import OperUI from '../../components/task/show/oper.vue';
import CommentHandle from '../../components/task/handler/components/comment.vue';

const props = defineProps({
  taskId: {type: String, required: true},
  ready: Boolean,
  timeline: {type: Object, default: null},
  flowForm: {type: Object, default: null},
});
const emit = defineEmits(['submitted']);
const operations = ref();
const comment = ref();
const content = ref({});
const selection = ref('');
const visible = ref(false);
const actionName = computed(() => selection.value === 'refuse' ? '驳回' : '通过');

const initialized = computed(() => operations.value?.initialized);
defineExpose({initialized});

onMounted(() => operations.value.handle(props.taskId));

function open(operation) {
  selection.value = operation;
  visible.value = true;
}

// 普通流程沿用表单、节点选人校验和可选意见；系统业务仍要求填写意见。
async function validate(operation, done) {
  if (!props.ready || operation !== selection.value) return done(false);
  const nodes = props.timeline.formatSelectNodeUser();
  if (props.flowForm) {
    if (!props.timeline.validate(operation)) return done(false);
    return props.flowForm.validate((valid, values) => {
      // 关闭确认框，让用户看到并修正表单上的错误，保留已填写的意见。
      if (!valid) visible.value = false;
      done(valid && props.ready, {...values, ...nodes});
    });
  }
  done(await comment.value?.validateOpinion() && props.ready, nodes);
}

function submitted() {
  visible.value = false;
  emit('submitted');
}
</script>

<template>
  <OperUI ref="operations" :comment-content="content" @validate-form="validate" @task-submit-event="submitted">
    <template #default="{ options, delegated, submit }">
      <el-button v-if="options.includes('refuse')" type="danger" plain :disabled="!ready" @click="open('refuse')">驳回
      </el-button>
      <el-button v-if="delegated || options.includes('pass')" type="primary" :disabled="!ready" @click="open('pass')">
        {{ delegated ? '提交' : '通过' }}
      </el-button>
      <el-dialog v-model="visible" :title="delegated ? '提交审批意见' : actionName + '申请'"
                 width="800px" draggable destroy-on-close :close-on-click-modal="false"
                 :show-close="!operations?.submitting" :close-on-press-escape="!operations?.submitting"
      >
        <CommentHandle ref="comment" v-model:approval-selection="selection" :approval-options="[]"
                       :content="content" :comment-required="!flowForm" :disabled="operations?.submitting"
        />
        <template #footer>
          <div class="dialog-footer">
            <el-button :disabled="operations?.submitting" @click="visible = false">取消</el-button>
            <el-button :type="selection === 'refuse' ? 'danger' : 'primary'" :loading="operations?.submitting"
                       :disabled="!ready" @click="submit(selection)"
            >
              {{ delegated ? '确认提交' : '确认' + actionName }}
            </el-button>
          </div>
        </template>
      </el-dialog>
    </template>
  </OperUI>
</template>

<style scoped>
@media (max-width: 799px) {
  :deep(.el-dialog) {
    max-width: calc(100vw - 32px);
  }

  :deep(.el-dialog .el-dialog__body) {
    padding-inline: 16px !important;
  }

  :deep(.el-upload__text em) {
    white-space: nowrap;
  }
}
</style>
