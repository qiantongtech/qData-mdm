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

import {useFlowStore} from '../../../stores/flow'
import * as util from '../../../utils/objutil'
import * as formUtil from '../../../utils/form'

import {ref, onMounted} from 'vue'

let flowStore = useFlowStore();


const step2FormList = computed(() => {
	let step2 = flowStore.step2;

	return step2;
})


//表单
const formList = computed(() => {

	return formUtil.getAboveSameTypeFormList(props.aboveFormId,undefined,true);

})
//aboveFormId  表示 只能取这个表单上面的当做条件
let props = defineProps({
	compact: Boolean,
	condition: {
		type: Object,
		default: () => {
		},
	},
	aboveFormId: {
		type: String, default: ''
	}
});


const formIdObj = computed(() => {
	var obj = {}
	for (var item of formList.value) {
		obj[item.id] = item;
	}
	return obj
})


import selectShow from "../../orgselect/selectAndShow.vue";

import {conditionExpression} from '../../../utils/const'
import {computed} from "vue";
import {getAreaValue} from "../../../utils/area/area";
import {deepCopy} from "../../../utils/objutil";

var userFieldList = ref([])

onMounted(() => {

		userFieldList.value.push({
			key: 'rangeUser', type: 'SelectUser', name: '人员[系统]'
		})
		userFieldList.value.push({
			key: 'rangeDept', type: 'SelectDept', name: '部门[系统]'
		})
		userFieldList.value.push({
			key: 'empty', type: '', name: '为空[系统]'
		})
		userFieldList.value.push({
			key: 'notempty', type: '', name: '不为空[系统]'
		})
		userFieldList.value.push({
			key: 'role', type: 'Role', name: '角色[系统]'
		})

		props.condition.userKeyFieldList = userFieldList.value;




})
//第一个选项变化了
const firstSelectChangeEvent = () => {
	props.condition.expression = ''
	props.condition.value = undefined
	props.condition.userKey = ''
}
const userKeySelectChangeEvent = () => {
	props.condition.expression = ''
	props.condition.value = undefined
}

//处理第一个选项表单类型
const conditionTypeFirst = computed(() => {
	let type = formIdObj.value[props.condition.key]?.type;

	return type
})
//处理表单值类型
const conditionTypeObj = computed(() => {
	let type = formIdObj.value[props.condition.key]?.type;
	if (type != 'SelectUser') {
		return type;
	}
	if (util.isBlank(props.condition.userKey)) {
		return ''
	}
	let filter = userFieldList.value.filter(res => res.key === props.condition.userKey);
	if (!filter || filter.length == 0) {
		return ''
	}
	return filter[0].type

})
//处理表单选项
const conditionOptionsObj = computed(() => {


	let type = formIdObj.value[props.condition.key]?.type;
	if (type != 'SelectUser') {
		let options = formIdObj.value[props.condition.key].props.options;

		return options;
	}

	if (util.isBlank(props.condition.userKey)) {
		return []
	}

	let props1 = JSON.parse(userFieldList.value.filter(res => res.key === props.condition.userKey)[0].props);
	return props1.options;


})
//处理数字表单精度
const numberFormPrecision = computed(() => {


	let valueElement = formIdObj.value[props.condition.key];
	let type = valueElement?.type;
	if (type != 'SelectUser') {

		return valueElement.props.radixNum;
	}

	if (util.isBlank(props.condition.userKey)) {
		return []
	}

	let props1 = JSON.parse(userFieldList.value.filter(res => res.key === props.condition.userKey)[0].props);
	return props1.radixNum;


})




var cascadeValue = computed({
	get() {
		let value = props.condition.value;


		return value?.value;
	},
	set(t) {
		let options = formIdObj.value[props.condition.key].props.options;
		let treeData = getCascadeTreeData(t[t.length - 1], options);
		let d = deepCopy(treeData);
		d.value = t;

		var arr = []
		for (var k of t) {
			arr.push(getCascadeTreeData(k, options).label)
		}
		d.labelList = arr;

		props.condition.value = d
		//props.condition.value = getAreaValue(areaList, t);
	}
})

const getCascadeTreeData = (key, arr) => {

	for (var item of arr) {

		if (item.key === key) {
			return item;
		}
		let treeData = getCascadeTreeData(key, item.children);
		if (treeData) {
			return treeData
		}
	}
	return undefined;
}

var conditionKey = computed({
	get() {
		return props.condition.key;
	},
	set(key) {
		props.condition.key = key;
		if (key.indexOf('||') >= 0) {
			//明细汇总
			let split = key.split('||');
			let layoutFormId = split[0];
			let innerFormId = split[1];

			let ele = step2FormList.value.filter(res => res.id === layoutFormId)[0];

			let fileterElement = ele.props.oriForm.filter(res => res.id === innerFormId)[0];
			props.condition.name = ele.name + '·总' + fileterElement.name
			props.condition.keyType = fileterElement.type

		} else if (key === 'rootUser') {
			props.condition.keyType = 'SelectUser'
			props.condition.name = '发起人'

		} else {
			let ele = step2FormList.value.filter(res => res.id === key);
			if (ele.length > 0) {
				props.condition.keyType = ele[0].type;
				props.condition.name = ele[0].name

			}
		}
	}
})

const conditionSelectVal = computed(
		{
			get() {

				let value = props.condition.value;
				return (value && value.length > 0) ? (value.map(res => res.key)) : undefined;

			},
			set(t) {


				let filterElement = conditionOptionsObj.value.filter(res => t.indexOf(res.key) >= 0);
				props.condition.value = filterElement
			}
		}
)

</script>

<template>
  <div class="rule-fields" :class="{ inline: compact }">
    <div class="rule-field">
      <el-select v-model="conditionKey" placeholder="选择表单" @change="firstSelectChangeEvent">
        <el-option v-for="f in formList" :key="f.id" :label="f.name" :value="f.id" />
      </el-select>
      <el-select v-if="conditionTypeFirst === 'SelectUser'" v-model="condition.userKey"
                 placeholder="选择用户属性" @change="userKeySelectChangeEvent">
        <el-option v-for="f in userFieldList" :key="f.key" :label="f.name" :value="f.key" />
      </el-select>
    </div>
    <el-select v-if="conditionExpression[conditionTypeObj]?.length" v-model="condition.expression"
               class="rule-operator" placeholder="选择关系">
      <el-option v-for="f in conditionExpression[conditionTypeObj]" :key="f.key" :label="f.name" :value="f.key" />
    </el-select>
    <template v-if="condition.expression?.indexOf('empty') < 0">
      <el-input v-if="['Input', 'Textarea'].includes(conditionTypeObj)" v-model="condition.value" placeholder="条件值" />
      <el-input-number v-else-if="['Money', 'Number'].includes(conditionTypeObj)" v-model="condition.value"
                       :precision="numberFormPrecision" controls-position="right" placeholder="条件值" />
      <el-date-picker v-else-if="conditionTypeObj === 'Date'" v-model="condition.value" class="formDate"
                      type="date" value-format="YYYY-MM-DD" placeholder="条件值" />
      <el-time-picker v-else-if="conditionTypeObj === 'Time'" v-model="condition.value" class="formDate"
                      arrow-control value-format="HH:mm:ss" placeholder="条件值" />
      <el-date-picker v-else-if="conditionTypeObj === 'DateTime'" v-model="condition.value" class="formDate"
                      type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="条件值" />
      <el-select v-else-if="['SingleSelect', 'MultiSelect'].includes(conditionTypeObj)" v-model="conditionSelectVal"
                 multiple collapse-tags collapse-tags-tooltip placeholder="请选择值">
        <el-option v-for="item in conditionOptionsObj" :key="item.key" :label="item.value" :value="item.key" />
      </el-select>
      <div v-else-if="['SelectDept', 'Role', 'SelectUser'].includes(conditionTypeObj)">
        <select-show v-model:orgList="condition.value" :org-tree-view="conditionTypeObj !== 'Role'"
                     :type="{ SelectDept: 'dept', Role: 'role', SelectUser: 'user' }[conditionTypeObj]" :multiple="true" />
      </div>
    </template>
  </div>
</template>
<style scoped lang="less">
.rule-fields, .rule-field { display: grid; gap: 20px; min-width: 0; }
.rule-fields > *, .rule-field > * { width: 100%; min-width: 0; }
.rule-fields.inline {
  display: flex;
  flex-wrap: wrap;
  align-items: start;
  gap: 5px;
  container-type: inline-size;
}
.inline > * { flex: 1 1 0; }
.inline .rule-field { gap: 5px; }
.inline .rule-operator { flex-grow: 0.8; }
.inline :deep(.el-select__wrapper), .inline :deep(.el-input__wrapper) { padding-inline: 6px; }
.inline :deep(.el-select__placeholder) { min-width: 0; }
@container (max-width: 220px) {
  .inline > * { flex: 1 1 100%; }
}


:deep( .formDate div.el-input__wrapper) {
	width: 100% !important;
}

:deep( .formDate) {
	width: 100% !important;
}
</style>
