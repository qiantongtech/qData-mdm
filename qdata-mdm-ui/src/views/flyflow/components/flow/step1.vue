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
  <section ref="formSection" class="pagecont-top flow-basic-card">
    <div class="flow-basic-main">
      <el-form ref="ruleForm" :model="form" :rules="rules" label-width="140px"
               class="column-form" @submit.prevent>
        <div class="h2-titles row-full">基础信息</div>
        <qt-form-item class="row-full" label="所属分组" prop="groupId">
          <el-select v-model="form.groupId" placeholder="请选择流程分组">
            <el-option v-for="item in groupList" :key="item.id" :label="item.groupName" :value="String(item.id)" />
          </el-select>
        </qt-form-item>
        <qt-form-item class="row-full" label="流程名称" prop="name">
          <el-input v-model="form.name" maxlength="20" placeholder="请输入流程名称，支持中文、英文字母、数字、下划线和短横线" />
        </qt-form-item>
        <qt-form-item class="row-full" label="流程编码" prop="uniqueId">
          <el-input :model-value="form.uniqueId" disabled>
            <template #append>
              <el-button :icon="DocumentCopy" aria-label="复制流程编码" title="复制流程编码" @click="copyUniqueId" />
            </template>
          </el-input>
        </qt-form-item>
        <qt-form-item class="row-full" label="流程图标" prop="logo"
                      tip="请上传小于 <span class='text-danger'>5MB</span> 的 <span class='text-danger'>png/jpg/jpeg</span> 图片，未上传时展示默认图标。">
          <source-icon-upload v-model="flowIcon" :default-icon="defaultFlowIcon" />
        </qt-form-item>
        <qt-form-item class="row-full" label="描述" prop="remark">
          <div class="el-textarea">
            <el-input v-model="form.remark" type="textarea" :rows="3" :maxlength="remarkLimit"
                      placeholder="请输入流程说明，用于描述流程的业务目的、适用范围" />
            <span class="el-input__count">{{ form.remark?.length || 0 }}/{{ remarkLimit }}个字符</span>
          </div>
        </qt-form-item>
        <qt-form-item class="row-full" label="谁可以发起该流程" prop="rangeList">
          <el-input :model-value="form.rangeList?.map(item => item.name).join('、')" readonly
                    placeholder="请选择可以发起该流程的人员" aria-haspopup="dialog" :suffix-icon="ArrowDown"
                    @click="starterOpen = true" @keydown.enter.prevent="starterOpen = true"
                    @keydown.space.prevent="starterOpen = true" />
        </qt-form-item>
        <qt-form-item class="row-full" label="管理员" prop="admin">
          <assignment-select v-model="form.admin" single label="选择管理员" />
        </qt-form-item>
      </el-form>
    </div>
    <div class="flow-basic-actions">
      <el-button type="primary" @click="emit('back')">返回列表</el-button>
      <el-button type="primary" plain @click="validate(valid => valid && emit('next'))">下一步</el-button>
    </div>
    <employees-dialog v-model:visible="starterOpen" :data="form.rangeList" org-tree-view
                      :append-to="formSection?.closest('.app-container')" @change="applyStarterRange" />
  </section>
</template>

<script lang="ts" setup>
import {ref, onMounted,computed,watch,reactive} from "vue";

import {queryGroupList} from "../../api/group";
import SourceIconUpload from "@/views/ingest/source/sourceIconUpload.vue";
import {getProjectIcon} from "@/utils/imageUrl";
import defaultFlowIcon from "@/assets/modules/flow/icons/group/flow-default.png";

import type {FormInstance, FormRules} from "element-plus";
import AssignmentSelect from "../orgselect/assignmentSelect.vue";
import EmployeesDialog from "../orgselect/employeesDialog.vue";



import {GroupVO} from "../../api/group/types";


import {useFlowStore} from "../../stores/flow";
import {DocumentCopy, ArrowDown} from "@element-plus/icons-vue";
import {copyToBoard, getRandomId, isBlank} from "../../utils/objutil";



const emit = defineEmits(['back', 'next']);
const formSection = ref<HTMLElement>();
const starterOpen = ref(false);
function applyStarterRange(items) {
  form.value.rangeList = items;
  starterOpen.value = false;
  ruleForm.value?.validateField('rangeList').catch(() => {});
}
const remarkLimit = 256;
const ruleForm=ref();

const validate = (f) => {
	 ruleForm.value.validate((valid, fields) => {
		var arr = [];
		if (!valid) {
			for (var err in fields) {
				arr.push(fields[err][0].message)
			}
		}


		f(valid, arr);
	});
};

// 暴露方法和属性给父组件
defineExpose({validate});
const rules = reactive<FormRules>({
	name: [
		{required: true, message: "请填写名称", trigger: "blur"},
		{min: 2, max: 20, message: "流程名称：2-20个字符", trigger: "blur"},
	],
	uniqueId: [
		{required: true, message: "请填写流程id", trigger: "blur"},
		{min: 10, max: 50, message: "流程id：10-50个字符", trigger: "blur"},
	],
	remark: [
		{required: false, message: "请填写描述", trigger: "blur"},
		{min: 2, max: remarkLimit, message: `描述：2-${remarkLimit}个字符`, trigger: "blur"},
	],
	groupId: [
		{
			required: true,
			message: "请选择流程分组",
			trigger: "change",
		},
	],
	rangeList: [
		{type: "array", required: true, min: 1, message: "请选择可以发起该流程的人员", trigger: "change"},
	],
	admin: [
		{
			type: "array", min: 1, required: true,
			message: "请选择管理员",
			trigger: "change",
		},
	],
});




const groupList = ref<GroupVO[]>([]);

onMounted(() => {
	queryGroupList().then(({data}) => {
		groupList.value = data;
	});
});



let props = defineProps({
	groupId: {
		type: String,
		default: undefined,
	},


});

watch(() => props.groupId, (val) => {
	if (!!val) {
		form.value.groupId = (val);
	}

})

let flowStore = useFlowStore();

var form = computed(() => {
	return flowStore.step1;
});
const flowIcon = computed({
	get: () => form.value.logo,
	set: (path: string) => { form.value.logo = path ? getProjectIcon(path) : ""; },
});
//复制唯一id
function copyUniqueId(){
	copyToBoard(form.value.uniqueId)
}
//生成新的唯一id
function produceNewUniqueId(){
	form.value.uniqueId=getRandomId();
}

</script>

<style scoped lang="scss">

.pagecont-top.flow-basic-card {
  height: 74vh;
  min-height: 480px;
  position: relative;
  padding-bottom: var(--qt-space-4);
  padding-left: 0;
  padding-right: 0;
}
.flow-basic-main {
  height: 100%;
  background: var(--qt-surface-background);
  padding: 0 25px 85px;
  padding-left: calc(var(--qt-space-5) * 2);
  padding-right: calc(var(--qt-space-5) * 2);
  overflow: auto;
}
.flow-basic-actions {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 25px 35px 25px 0;
  padding-left: calc(var(--qt-space-5) * 2);
  padding-right: calc(var(--qt-space-5) * 2);
  background: var(--qt-surface-background);
  text-align: right;
  z-index: 10;
}
</style>
