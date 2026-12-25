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
import { ArrowDown } from '@element-plus/icons-vue';
import employeesDialog from "./employeesDialog.vue";
import orgItem from "./orgItem.vue";
import {ref, computed, inject} from "vue";

const isStartFlowForm = inject('isStartFlowForm', false);
const pickerHost = ref<HTMLElement>();
let selectUserDialogVisible = ref(false);
function openPicker() {
  if (!props.disabled) selectUserDialogVisible.value = true;
}
const afterSelectUser = (data) => {
	//选择人员变化
	selectUserDialogVisible.value = false;
	emits("update:orgList", data)
};

var defaultValue = computed(
		{
			get: () => {
				let orgList = props.orgList;
				return orgList;
			},
			set: (r) => {
				emits("update:orgList", r)

			}
		}
)
let emits = defineEmits(['update:orgList'])


let props = defineProps({
	orgTreeView: Boolean,
	disableSelectChildrenDept:{ //禁止选择下级部门
		type:Boolean,
		default:true
	},
	orgList: {
		type: Array,
		default: () => []
	},
	disableUser: {
		type: Array,
		default: () => []
	},
	type: {
		type: String,
		default: 'org'
	},
	multiple: {
		type: Boolean,
		default: true
	},
	disabled: {
		type: Boolean,
		default: false
	},
	showStyle:{
		type:Number,
		default:1
	},
	placeholder:{
		type:String,
		default:'请选择'
	}
});

const useOrgTree = computed(() => props.orgTreeView || (isStartFlowForm && ['user', 'dept'].includes(props.type)));
const dialogTarget = computed(() => useOrgTree.value && pickerHost.value?.closest('.app-container') || 'body');

const inputShowValue=computed(()=>{
		if(!defaultValue.value){
				return ''
		}
	return defaultValue.value.map(re=>re.name).join(",");
})

</script>

<template>
	<div ref="pickerHost">
		<employees-dialog
				:org-tree-view="useOrgTree"
				:append-to="dialogTarget"
				v-model:visible="selectUserDialogVisible"
				:data="defaultValue"
				:type="type"
				:disable-select-children-dept="disableSelectChildrenDept"
				:multiple="multiple"
				:disable-user="disableUser"
				@change="afterSelectUser"
		/>
	</div>
	<template v-if="showStyle===1">
		<div class="org-list">
			<org-item v-model:data="defaultValue" :disabled="disabled"/>
		</div>

		<el-button :type="disabled?'info':'primary'" :disabled="disabled" :icon="$icon['Plus']" circle size="large" @click="selectUserDialogVisible=true"
		>
		</el-button>
	</template>
	<template v-if="showStyle===2">
    <el-input :model-value="inputShowValue" :placeholder="placeholder" readonly :disabled="disabled"
              :suffix-icon="ArrowDown" aria-haspopup="dialog" class="org-picker-input"
              @click="openPicker" @keydown.enter.prevent="openPicker" @keydown.space.prevent="openPicker" />
	</template>

</template>

<style scoped lang="less">
.org-picker-input { width: var(--org-picker-input-width, 200px); max-width: 100%; }

</style>
