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

import {computed, getCurrentInstance, onMounted, ref, watch} from "vue";

import {bgColors} from "../../../utils/const";

import addNode from "../addNode.vue"
import nodeWrap from "../nodeWrap.vue"

import $func from "../../../utils";
import {useStore} from "../../../stores";
import * as util from "../../../utils/objutil";


let isInputList = ref([]);
let props = defineProps({


	nodeConfig: {
		type: Object, default: () => {

		}
	}

});
let emits = defineEmits(['updateData']);

const readOnly = inject('readOnlyAtFlow') // 导入


const updateParentData = (d) => {
	emits("updateData", d);

}
const resetConditionNodesErr = () => {
	if (readOnly) return;
	props.nodeConfig.conditionNodes.forEach((branch, index) => {
		const result = $func.checkCondition(props.nodeConfig, index);
		branch.error = !result.ok;
		branch.errorMsg = result.msg;
		branch.placeHolder = result.ok ? $func.conditionStr(props.nodeConfig, index) : result.msg;
	});
}

const arrTransfer = (index, type = 1) => {
	//向左-1,向右1
	props.nodeConfig.conditionNodes[index] = props.nodeConfig.conditionNodes.splice(
			index + type,
			1,
			props.nodeConfig.conditionNodes[index]
	)[0];
	props.nodeConfig.conditionNodes.map((item, index) => {
		item.priorityLevel = index + 1;
	});
	resetConditionNodesErr()
	updateParentData(props.nodeConfig);
};

const blurEvent = (index) => {

	isInputList.value[index] = false;
	props.nodeConfig.conditionNodes[index].nodeName = props.nodeConfig.conditionNodes[index].nodeName || "条件";

};
const clickEvent = (index) => {

	if (!readOnly) isInputList.value[index] = true;

};
const reData = (data, addData) => {
	if (!data.childNode) {
		data.childNode = addData;
	} else {
		reData(data.childNode, addData);
	}
};

const delTerm = (index) => {
	props.nodeConfig.conditionNodes.splice(index, 1);
	props.nodeConfig.conditionNodes.map((item, index) => {
		item.priorityLevel = index + 1;
		item.nodeName = `条件${index + 1}`;
	});
	resetConditionNodesErr()
	updateParentData(props.nodeConfig);
	if (props.nodeConfig.conditionNodes.length == 1) {
		if (props.nodeConfig.childNode) {
			if (props.nodeConfig.conditionNodes[0].childNode) {
				reData(props.nodeConfig.conditionNodes[0].childNode, props.nodeConfig.childNode);
			} else {
				props.nodeConfig.conditionNodes[0].childNode = props.nodeConfig.childNode;
			}
		}
		updateParentData(props.nodeConfig.conditionNodes[0].childNode);
	}
};


let store = useStore();
let {

	//TODO 2
	setCondition,

	setConditionsConfig,

} = store;

let conditionsConfig1 = computed(() => store.conditionsConfig1)


watch(conditionsConfig1, (condition) => {
	if (condition.flag && condition.id === _uid) {
		updateParentData(condition.value);
	}
});

let _uid = getCurrentInstance().uid;

const openConfigDrawer = (priorityLevel) => {


	if (readOnly) {
		return;
	}


	setConditionsConfig({
		value: JSON.parse(JSON.stringify(props.nodeConfig)),
		priorityLevel,
		flag: false,
		id: _uid,
	});

	setCondition(true);
};

const addTerm = () => {
	if (readOnly) {
		return
	}


	let len = props.nodeConfig.conditionNodes.length + 1;
	props.nodeConfig.conditionNodes.push({
		nodeName: "条件" + len,
		type: 3,
		parentId: props.nodeConfig.id,
		mode: true,
		"groupRelationMode": true,
		"groupRelation": [],
		id: util.getRandomId(),
		priorityLevel: len,
		conditionList: [{
			mode: true,
			conditionList: [{
				key: '',

				expression: ''
			}]
		}],
		nodeUserList: [],
		childNode: null,
	});
	resetConditionNodesErr()
	updateParentData(props.nodeConfig);
};
onMounted(() => {

	resetConditionNodesErr()

});

import {useFlowStore} from '../../../stores/flow'

let flowStore = useFlowStore();


const step2FormList = computed(() => {
	let step2 = flowStore.step2;
	return step2;
})

if (!readOnly) watch(() => step2FormList.value, (val) => {

	let nodeConfig = props.nodeConfig;


	//条件分支
	for (var node of nodeConfig.conditionNodes) {
		for (var item1 of node.conditionList) {
			for (var item2 of item1.conditionList) {
				if (item2.key === 'rootUser') {
					continue
				}
				var exist = true;
				//明细汇总的处理
				if (item2.key?.indexOf('||')>0) {
					let split = item2.key.split('||');
					let layoutFormId = split[0];
					let innerFormId = split[1];
					let length = val.filter(res => res.id === layoutFormId).length;
					if (length > 0) {
						let length1 = val.filter(res => res.id === layoutFormId)[0].props.oriForm.filter(res => res.id === innerFormId).length;
						exist = length1 > 0
					} else {
						exist = false;
					}
				} else {
					let length = val.filter(res => res.id === item2.key).length;
					exist = length > 0
				}
				if (!exist) {
					item2.key = ''
					item2.expression = ''
					item2.keyType = ''
					item2.value = ''
					node.error = true;
					node.errorMsg = '请设置条件';
				}
			}
		}

	}
},{deep:true})

//节点状态
const nodeStatusMap = inject('nodeStatusMapAtFlow', null) // 导入
//边框颜色
const outBorder = computed(() => {

	let conditionNodes = props.nodeConfig.conditionNodes;

	var arr = [];

	for (var c of conditionNodes) {

		if (readOnly && nodeStatusMap && nodeStatusMap.d) {
			let nodeStatusMapElement = nodeStatusMap.d[c.id];
			if (!nodeStatusMapElement) {
				arr.push('')
				continue
			}
			if (nodeStatusMapElement == 1) {
				arr.push('active being')
				continue

			}
			if (nodeStatusMapElement == 2) {
				arr.push('active finished')
				continue
			}
			if (nodeStatusMapElement == 3) {
				arr.push('active canceled')
				continue
			}

		} else if (c.error) {
			arr.push('active error ')
			continue

		}
		arr.push('')
		continue
	}

	return arr;
})
const designer = inject('flowCanvas', null);
</script>

<template>
	<div class="branch-wrap">
		<div class="branch-box-wrap">
			<div class="branch-box">
				<button class="add-branch" :disabled="readOnly" :style="`color: rgb(${bgColors[nodeConfig.type]});`" @click="addTerm">添加条件
				</button>
				<div class="col-box" v-for="(item, index) in nodeConfig.conditionNodes" :key="item.id">

					<div class="condition-node">
						<div class="condition-node-box">
							<div class="auto-judge" :data-canvas-node="item.id" :data-selected="designer?.selectedId.value === item.id" @click="designer?.select(item.id)" :class="outBorder[index]">
								<div class="sort-left" v-if="index != 0&&!readOnly" @click="arrTransfer(index, -1)">&lt;</div>
								<div class="title-wrapper" style="border: 0px solid red;">
									<input
											style="width: 50%"
											v-if="isInputList[index] && !readOnly"
											type="text"
											class="ant-input editable-title-input"
											@blur="blurEvent(index)"
											@focus="$event.currentTarget.select()"
											v-focus
											v-model="item.nodeName"
									/>
									<div class="tit-wrap" v-else>
										<span class="editable-title" :style="`color: rgb(${bgColors[nodeConfig.type]});`"
												@click="clickEvent(index)">{{ item.nodeName }}</span>
									<span class="priority-title" @click="!designer && openConfigDrawer(item.priorityLevel)">（优先级{{
											item.priorityLevel
										}}）</span>
									</div>
									<button v-if="!readOnly" type="button" class="branch-delete" title="删除分支" :aria-label="`删除分支：${item.nodeName}`" @click.stop="delTerm(index)">
										<i class="anticon anticon-close" aria-hidden="true"></i>
									</button>
								</div>
								<div class="sort-right" v-if="!readOnly&&index != nodeConfig.conditionNodes.length - 1"
										 @click="arrTransfer(index)">&gt;
								</div>

								<div class="content"
										 @click="!designer && openConfigDrawer(item.priorityLevel)">
									<div v-if="item.error" class="placeholderError">!</div>
									{{
										readOnly ?
												(item.placeHolder || item.errorMsg || item.nodeRemark) :
												(item.error ?
																(item.errorMsg)
																: ($func.conditionStr(nodeConfig, index))
												)
									}}
								</div>
								<div class="error_tip" v-if="item.error">
									<!--									<i class="anticon anticon-exclamation-circle"></i>-->

									<el-popover
											placement="top-start"
											:width="200"
											trigger="hover"
											:content="item.errorMsg"
									>
										<template #reference>
											<i class="anticon anticon-exclamation-circle"></i>

										</template>
									</el-popover>
								</div>
							</div>
							<addNode v-model:childNodeP="item.childNode" :current-node="item"/>
						</div>
					</div>
					<nodeWrap v-if="item.childNode" v-model:nodeConfig="item.childNode"/>
					<template v-if="index == 0">
						<div class="top-left-cover-line"></div>
						<div class="bottom-left-cover-line"></div>
					</template>
					<template v-if="index == nodeConfig.conditionNodes.length - 1">
						<div class="top-right-cover-line"></div>
						<div class="bottom-right-cover-line"></div>
					</template>
				</div>
			</div>
			<addNode v-model:childNodeP="nodeConfig.childNode" :current-node="nodeConfig"/>
		</div>
	</div>

</template>

<style scoped lang="less">
@import "../../../css/workflow.css";

.error_tip {
	position: absolute;
	top: 0px;
	right: 0px;
	transform: translate(150%, 0px);
	font-size: 24px;
}

.promoter_person .el-dialog__body {
	padding: 10px 20px 14px 20px;
}

.selected_list {
	margin-bottom: 20px;
	line-height: 30px;
}

.selected_list span {
	margin-right: 10px;
	padding: 3px 6px 3px 9px;
	line-height: 12px;
	white-space: nowrap;
	border-radius: 2px;
	border: 1px solid rgba(220, 220, 220, 1);
}

.selected_list img {
	margin-left: 5px;
	width: 7px;
	height: 7px;
	cursor: pointer;
}
</style>
