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
import FlowFormDialog from './FlowFormDialog.vue';
import FlowNodeFormat from './FlowNodeFormatData.vue';
import {computed, nextTick, provide, ref} from 'vue';

import FormUI from '../task/handler/formUIPc.vue';
import {getFormDetail} from '../../api/form';

provide('isStartFlowForm', true);

const dialogTableVisible = ref(false);
const formUIRef = ref();
const loading = ref(false);
const submitProcess = () => {
  loading.value = true;

  let validate = flowNodeFormatRef.value.validate('pass');
  loading.value = validate;

  if (!validate) {
    return;
  }

  let param = flowNodeFormatRef.value.formatSelectNodeUser();

  formUIRef.value.validate(function (valid, fv) {
    if (valid) {
      var data = {
        flowId: flowId.value,
        uniqueId: uniqueId.value,
        paramMap: {...param, ...fv}
      };
      emit('complete', data);
      loading.value = false;
    } else {
      loading.value = false;
    }
  });
};
const emit = defineEmits(['complete']);

const complete = () => {
  dialogTableVisible.value = false;
};
const flowId = ref('');
const uniqueId = ref('');
const taskId = ref('');
const processInstanceId = ref('');
//发起人的部门
const startUserDeptList = ref([]);
const formReady = ref(false);
const formLoading = ref(false);
const flowNodeFormatRef = ref();
const bodyLoading = computed(() => formLoading.value || (formReady.value && !flowNodeFormatRef.value?.initialQuerySettled));
const submitDisabled = computed(() => !formReady.value || bodyLoading.value ||
    flowNodeFormatRef.value?.loading || flowNodeFormatRef.value?.failed);
let openVersion = 0;
const handle = (fId, tId, pId, uniId) => {
  uniqueId.value = uniId;
  flowId.value = fId;
  taskId.value = tId;
  processInstanceId.value = pId;

  openVersion++;
  formLoading.value = true;
  formReady.value = false;
  startUserDeptList.value = [];
  startUserMainDeptId.value = undefined;
  dialogTableVisible.value = true;
};

async function loadStartForm() {
  const version = openVersion;
  try {
    const {data} = await getFormDetail({
      flowId: flowId.value,
      processInstanceId: processInstanceId.value,
      taskId: taskId.value,
      from: 'start'
    }, false);
    if (!dialogTableVisible.value || version !== openVersion) return;

    const fields = data.formList ?? [];
    startUserDeptList.value = data.startUserDeptList ?? [];
    startUserMainDeptId.value = startUserDeptList.value[0]?.id;
    formUIRef.value.loadData(fields, flowId.value, undefined, undefined, undefined, undefined, data.dynamic);
    // 首次节点查询使用已挂载表单的默认值和发起部门，不依赖表单变更事件。
    await nextTick();
    if (!dialogTableVisible.value || version !== openVersion) return;
    formReady.value = true;
    formValueChange(formUIRef.value.getFormValue() ?? {});
  } catch (error) {
    // 请求层负责报错；详情未就绪时不允许提交。
    if (version === openVersion) formReady.value = false;
  } finally {
    if (version === openVersion) formLoading.value = false;
  }
}

defineExpose({handle, complete});

const formValueChange = (v) => {
  if (!dialogTableVisible.value || !formReady.value) return;
  flowNodeFormatRef.value.queryData(
      {...v, startUserMainDeptId: startUserMainDeptId.value},
      flowId.value,
      processInstanceId.value,
      taskId.value,
      'start'
  );
};

//发起的主部门id
const startUserMainDeptId = ref();

//发起人主部门id变化了
function startUserMainDeptChangeEvent() {
  formValueChange(formUIRef.value.getFormValue());
}

</script>

<template>
  <flow-form-dialog v-model="dialogTableVisible" title="发起流程" :body-loading="bodyLoading" @opened="loadStartForm">
    <el-form v-if="startUserDeptList.length > 1" label-width="110px">
      <el-form-item label="发起部门">
        <el-select v-model="startUserMainDeptId" placeholder="请选择您当前所在部门"
                   @change="startUserMainDeptChangeEvent">
          <el-option v-for="item in startUserDeptList" :key="item.id"
                     :label="item.name" :value="item.id"/>
        </el-select>
      </el-form-item>
    </el-form>
    <form-u-i :key="openVersion" ref="formUIRef" :emit-initial-values="false" label-position="right" label-width="110px" @formValueChange="formValueChange"/>
    <template #approval>
      <flow-node-format :key="openVersion" ref="flowNodeFormatRef" parent-loads-initially/>
    </template>
    <template #footer>
      <el-button @click="dialogTableVisible = false">取 消</el-button>
      <el-button type="primary" :loading="loading" :disabled="submitDisabled" @click="submitProcess">提交审批</el-button>
    </template>
  </flow-form-dialog>
</template>
