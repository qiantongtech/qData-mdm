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
import {computed} from 'vue';
import {setTypes} from '../../../utils/const';
import {useFlowStore} from '../../../stores/flow';
import AssignmentSelect from '../../orgselect/assignmentSelect.vue';
import SelectShow from '../../orgselect/selectAndShow.vue';

const props = defineProps({
  approverConfig: {type: Object, required: true},
  excludeAssignType: Array,
});
const flowStore = useFlowStore();
const assignmentTypes = computed(() => setTypes.filter(({value}) => !props.excludeAssignType?.includes(value)));
const formFields = computed(() => {
  const types = props.approverConfig.assignedType === 9 ? ['SelectDept', 'SelectMultiDept'] : ['SelectUser', 'SelectMultiUser'];
  return flowStore.step2.filter(field => types.includes(field.type));
});
const formFieldId = computed({
  get: () => props.approverConfig.formUserId,
  set(id) {
    props.approverConfig.formUserId = id ?? '';
    props.approverConfig.formUserName = formFields.value.find(field => field.id === id)?.name ?? '';
  },
});

function assignedTypeChangeEvent() {
  props.approverConfig.nodeUserList = [];
  formFieldId.value = '';
}
</script>

<template>
  <div>
    <el-radio-group v-model="approverConfig.assignedType" @change="assignedTypeChangeEvent" class="ml-4">
      <el-row>
        <el-col v-for="{ value, label } in assignmentTypes" :key="value" :span="8" style="margin-top: 5px;">
          <el-radio :label="value">{{ label }}</el-radio>
        </el-col>
      </el-row>
    </el-radio-group>

    <template v-if="approverConfig.assignedType===1">
      <h4>选择成员</h4>

      <assignment-select v-model="approverConfig.nodeUserList"/>

    </template>
    <template v-if="[8, 9].includes(approverConfig.assignedType)">
      <h4>{{ approverConfig.assignedType === 9 ? '部门控件' : '人员控件' }}</h4>
      <el-select v-model="formFieldId" clearable class="assignment-select"
                 :aria-label="approverConfig.assignedType === 9 ? '部门控件' : '人员控件'"
                 :placeholder="approverConfig.assignedType === 9 ? '请选择部门控件' : '请选择人员控件'">
        <el-option v-for="field in formFields" :key="field.id" :label="field.name" :value="field.id"/>
      </el-select>
    </template>
    <template v-if="approverConfig.assignedType===15">
      <h4>选择部门</h4>
      <select-show :disable-select-children-dept="false" v-model:orgList="approverConfig.nodeUserList"
                   placeholder="请选择部门" type="dept" :multiple="true"></select-show>


    </template>
    <!--	//表单中的部门 指定部门  指定成员（包含部门）-->
    <template v-if="approverConfig.assignedType===9">
      <h4>是否包含下级部门</h4>
      <el-switch
          v-model="approverConfig.containChildrenDept"
          size="large"
          active-text="当前部门以及下级部门"
          inactive-text="仅限当前部门"
      />
    </template>

    <template v-if="approverConfig.assignedType===15||approverConfig.assignedType===9">
      <h4>选择部门属性</h4>
      <el-select v-model="approverConfig.deptUserType" class="assignment-select" aria-label="选择部门属性">
        <el-option value="allUser" label="部门人员"/>
        <el-option value="leader" label="部门主管"/>
        <el-option value="role" label="部门下的角色"/>
      </el-select>


    </template>
    <template v-if="[9, 15].includes(approverConfig.assignedType) && approverConfig.deptUserType === 'role'">
      <h4>选择角色</h4>
      <assignment-select v-model="approverConfig.roleList" role/>
    </template>

    <template v-if="approverConfig.assignedType===3">
      <h4>选择角色</h4>

      <assignment-select v-model="approverConfig.nodeUserList" role/>

    </template>

    <template v-if="approverConfig.assignedType===7">

      <h4>审批终点</h4>
      <span style="font-size: 14px;margin-right: 5px;">到第</span>
      <el-input-number v-model="approverConfig.deptLeaderLevel" :step="1" :min="1" :max="20" step-strictly
                       size="small"/>
      <span style="font-size: 14px;margin-left: 5px;">级部门主管终止</span>
    </template>
    <template v-if="approverConfig.assignedType===2">

      <h4>指定审批层级</h4>
      <span style="font-size: 14px;margin-right: 5px;">第</span>
      <el-input-number v-model="approverConfig.deptLeaderLevel" :step="1" :min="1" :max="20" step-strictly
                       size="small"/>
      <span style="font-size: 14px;margin-left: 5px;">级部门主管</span>
    </template>
  </div>
</template>

<style scoped lang="less">
.assignment-select {
  width: 100%;
}
</style>
