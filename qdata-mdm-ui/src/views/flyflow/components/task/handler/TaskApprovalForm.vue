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

<script setup>
import { onMounted, ref } from 'vue';
import FormUI from './formUIPc.vue';
import { getFormDetail } from '../../../api/form';

const props = defineProps({ task: { type: Object, required: true } });
const emit = defineEmits(['formValueChange']);
const formUIRef = ref();
const startUserDeptList = ref([]);
const startUserMainDeptId = ref();
const loading = ref(true);
const failed = ref(false);

async function load() {
  loading.value = true;
  failed.value = false;
  const { taskId, processInstanceId, flowId, ccId, nodeId } = props.task;
  try {
    const { data } = await getFormDetail({ taskId, processInstanceId, flowId, ccId }, false);
    if (!formUIRef.value) return;
    startUserDeptList.value = data.selectStartDept ? data.startUserDeptList ?? [] : [];
    startUserMainDeptId.value = startUserDeptList.value[0]?.id;
    formUIRef.value.loadData(data.formList ?? [], flowId, nodeId, processInstanceId, taskId, ccId, data.dynamic, data.formChangeRecord);
  } catch {
    failed.value = true;
  } finally {
    loading.value = false;
  }
}
function formValueChange(value, from) {
  emit('formValueChange', { ...value, startUserMainDeptId: startUserMainDeptId.value }, from);
}
function changeStartDept() {
  formValueChange(formUIRef.value.getFormValue(), 'start');
}
function validate(callback) {
  formUIRef.value.validate(callback);
}
onMounted(load);
defineExpose({ loading, failed, validate });
</script>

<template>
  <el-empty v-if="failed" description="申请表单加载失败"><el-button @click="load">重试</el-button></el-empty>
  <div v-show="!failed">
    <el-form v-if="startUserDeptList.length > 1" label-width="110px">
      <el-form-item label="发起部门">
        <el-select v-model="startUserMainDeptId" placeholder="请选择您当前所在部门" @change="changeStartDept">
          <el-option v-for="dept in startUserDeptList" :key="dept.id" :label="dept.name" :value="dept.id" />
        </el-select>
      </el-form-item>
    </el-form>
    <form-u-i
      ref="formUIRef"
      label-position="right"
      label-width="110px"
      :emit-initial-values="false"
      @form-value-change="formValueChange"
    />
  </div>
</template>
