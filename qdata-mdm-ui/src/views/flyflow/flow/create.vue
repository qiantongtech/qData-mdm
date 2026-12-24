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
  <div class="app-container" :class="{ 'flow-design-layout flex-column': activeStep > 0 }">
    <div class="flow-steps-card">
      <Steps :active-step="activeStep" :steps="flowSteps" @update:active-step="changeStep"/>
    </div>
    <step1
        @back="router.push('/processes/flowGroup')"
        @next="activeStep = 1"
        v-show="activeStep === 0"
        :groupId="paramGroupId"
        ref="step1Ref"
    />
    <step2 v-show="activeStep === 1" ref="step2Ref"
           @back="router.push('/processes/flowGroup')" @previous="activeStep = 0" @next="changeStep(2)"/>
    <step3
        v-show="activeStep === 2"
        :nodeConfigObj="step3NodeConfig"
        ref="step3Ref"
    />

    <el-card v-show="activeStep === 2" class="design-actions" shadow="never">
      <div class="justify-end">
        <el-button class="action-btn" :disabled="saving" @click="router.push('/processes/flowGroup')">返回列表
        </el-button>
        <el-button class="action-btn" :disabled="saving" @click="changeStep(1)">上一步</el-button>
        <el-button class="action-btn" type="primary" :loading="saving" @click="saveDraft">保存并退出</el-button>
      </div>
    </el-card>

  </div>
</template>

<script lang="ts" setup>
import {onMounted, provide, ref} from 'vue';
import {ElMessage} from 'element-plus';
import {addFlow, getFlowDetail} from '../api/flow/index';

import * as util from '../utils/objutil';
import {assiginObj, getRandomId} from '../utils/objutil';

import Steps from '@/components/Steps/index.vue';
import Step1 from '../components/flow/step1.vue';
import Step2 from '../components/flow/step2.vue';
import Step3 from '../components/flow/step3.vue';

import {LocationQuery, LocationQueryValue, onBeforeRouteLeave, useRoute, useRouter} from 'vue-router';
import {useFlowStore} from '../stores/flow';
import {formGroupConfig} from '../api/form/data';

// 监听路由离开
onBeforeRouteLeave((to, from, next) => {
  store.$reset();
  next();
});

let store = useFlowStore();
const step1Ref = ref();
const step2Ref = ref();
const step3Ref = ref();

const flowSteps = ['基础信息', '表单设计', '流程设计'].map(title => ({title}));
const activeStep = ref(0);

function changeStep(step: number) {
  if (step <= activeStep.value) {
    activeStep.value = step;
  } else if (activeStep.value === 0) {
    step1Ref.value.validate((valid) => {
      if (valid) activeStep.value = step;
    });
  } else {
    step2Ref.value.validate((valid, errors) => {
      if (valid) activeStep.value = step;
      else ElMessage.warning(errors[0]);
    });
  }
}

const route = useRoute();
onMounted(() => {
  const query: LocationQuery = route.query;

  const groupId = (query.groupId as LocationQueryValue) ?? '';
  const flowId = (query.flowId as LocationQueryValue) ?? '';
  const id = (query.id as LocationQueryValue) ?? '';
  const cp = (query.cp as LocationQueryValue) ?? '';

  //保存到store
  provide('currentFlowId', flowId);

  if (util.isNotBlank(id)) {
    store.step1.uniqueId = id;
  } else {
    store.step1.uniqueId = getRandomId();
  }

  if (util.isNotBlank(groupId)) {
    paramGroupId.value = groupId;
  }
  if (util.isNotBlank(flowId)) {
    getFlowDetail(flowId).then((res) => {
      var {data} = res;

      store.step1.admin = JSON.parse(data.admin);
      store.step1.rangeList = data.rangeList;
      store.step1.name = data.name;
      store.step1.logo = /^\/flow-default\.(svg|png)$/.test(data.logo) ? '' : (data.logo || '');
      if (!cp || !(parseInt(cp) === 1)) {
        //复制
        store.step1.flowId = flowId;
      }
      store.step1.remark = data.remark;
      store.step1.groupId = data.groupId;

      let formItemList = JSON.parse(data.formItemsPc);
      //处理默认新增字段
      {
        var arr = [];

        for (var n of formItemList) {
          for (var item of formGroupConfig) {
            for (var f of item.formList) {
              if (f.type === n.type) {
                let v = assiginObj(util.deepCopy(f), util.deepCopy(n));
                arr.push(v);
                break;
              }
            }
          }
        }

        store.setStep2Form(arr);
      }

      step3NodeConfig.value = JSON.parse(data.process);
    });
  } else {
    //新增
    step3NodeConfig.value = [];
    store.step1.admin = [];
  }
});

const step3NodeConfig = ref();

var paramGroupId = ref('');

const router = useRouter();
const saving = ref(false);

async function saveDraft() {
  if (saving.value) return;
  saving.value = true;
  try {
    const steps = [step1Ref, step2Ref, step3Ref];
    for (const [index, step] of steps.entries()) {
      const {valid, messages} = await new Promise<{ valid: boolean; messages?: string[] }>(resolve => {
        step.value.validate((valid: boolean, messages?: string[]) => resolve({valid, messages}));
      });
      if (!valid) {
        activeStep.value = index;
        ElMessage.warning(messages?.[0] || `请完善${flowSteps[index].title}配置`);
        return;
      }
    }

    const process = await step3Ref.value.getProcessData();
    const flow = {
      ...util.deepCopy(store.step1),
      logo: store.step1.logo?.trim() ? store.step1.logo : '/flow-default.png',
      formItems: JSON.stringify(store.step2),
      formItemsPc: JSON.stringify(store.step2Form),
      process: JSON.stringify(process),
      admin: JSON.stringify(store.step1.admin),
      publish: false,
    };
    try {
      await addFlow(flow);
    } catch (error) {
      if (typeof error === 'string') ElMessage.error('草稿保存失败：' + error);
      return;
    }
    ElMessage.success('草稿保存成功');
    await router.push('/processes/flowGroup');
  } finally {
    saving.value = false;
  }
}
</script>
<style scoped lang="scss">
@use "element-plus/theme-chalk/src/common/var" as element;

.flow-steps-card {
  width: 100%;
  height: 100px;
  padding: 34px 40px 26px;
  background: var(--qt-surface-background);
  box-sizing: border-box;
  margin-bottom: var(--qt-space-4);
  @media (max-width: element.$lg) {
    padding-inline: calc(var(--qt-space-5) + var(--qt-space-1));
  }
  @media (max-width: element.$md) {
    height: auto;
    padding: calc(var(--qt-space-5) + var(--qt-space-1)) var(--qt-space-3);
  }
  flex-shrink: 0;
}

.flow-design-layout {
  height: calc(100% - 30px);

  :deep(.h2-titles) {
    margin: 0;
  }

  :deep(.design-actions) {
    border: none;
    border-radius: 2px;
  }
}
</style>
