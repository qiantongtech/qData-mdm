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


import {computed, ref} from "vue";

import {bgColors} from "../../../utils/const";

import addNode from "../addNode.vue"
import nodeWrap from "../nodeWrap.vue"

import checks from "../../../utils";

import * as util from "../../../utils/objutil";

let isInputList = ref([]);
let props = defineProps({


	nodeConfig: {
		type: Object, default: () => {

		}
	}

});
let emits = defineEmits(['updateData']);


const updateParentData = (d) => {
	emits("updateData", d);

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
	updateParentData(props.nodeConfig);
};

const blurEvent = (index) => {

	isInputList.value[index] = false;
	props.nodeConfig.conditionNodes[index].nodeName = props.nodeConfig.conditionNodes[index].nodeName || `分支${index + 1}`;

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
	const gateway = props.nodeConfig;
	gateway.conditionNodes.splice(index, 1);
	gateway.conditionNodes.forEach((branch, index) => {
		branch.priorityLevel = index + 1;
	});

	if (gateway.conditionNodes.length === 0) {
		updateParentData(gateway.childNode);
		return;
	}

	const remaining = gateway.conditionNodes[0];
	if (gateway.conditionNodes.length === 1 && !checks.hasBranchConditions(remaining)) {
		if (remaining.childNode) {
			if (gateway.childNode) reData(remaining.childNode, gateway.childNode);
			updateParentData(remaining.childNode);
		} else {
			updateParentData(gateway.childNode);
		}
		return;
	}

	updateParentData(gateway);
};


const readOnly = inject('readOnlyAtFlow') // 导入



const addTerm = () => {

  if(readOnly){
    return
  }

	let len = props.nodeConfig.conditionNodes.length + 1;
	props.nodeConfig.conditionNodes.push({
		nodeName: "分支" + len,
		type: 3,
		id: util.getRandomId('node'),
		parentId: props.nodeConfig.id,

		priorityLevel: len,
		mode: true,
		groupRelationMode: true,
		groupRelation: [],
		conditionList: [{
			mode: true,
			conditionList: [{ key: '', expression: '', value: '' }],
		}],
		nodeUserList: [],
		childNode: null,
	});
	updateParentData(  props.nodeConfig);

};

//节点状态
const nodeStatusMap = inject('nodeStatusMapAtFlow', null) // 导入
//边框颜色
const branchChecks = computed(() => props.nodeConfig.conditionNodes.map((branch, index) => {
	if (readOnly) return { ok: true, summary: branch.placeHolder || branch.nodeRemark || '无条件执行' };
	const result = checks.checkCondition(props.nodeConfig, index);
	return { ...result, summary: result.ok ? checks.conditionStr(props.nodeConfig, index) : result.msg };
}));
const outBorder = computed(() => {

	let conditionNodes = props.nodeConfig.conditionNodes;

	var arr = [];

	for (const [index, c] of conditionNodes.entries()) {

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

		} else if (!branchChecks.value[index].ok) {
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
				<button class="add-branch" :disabled="readOnly" :style="`color: rgb(${bgColors[nodeConfig.type]});`" @click="addTerm">添加分支
				</button>
				<div class="col-box" v-for="(item, index) in nodeConfig.conditionNodes" :key="item.id">

					<div class="condition-node">
						<div class="condition-node-box">
							<div class="auto-judge" :data-canvas-node="item.id" :data-selected="designer?.selectedId.value === item.id" @click="designer?.select(item.id)" :class=" outBorder[index]">
								<div class="sort-left" v-if="!readOnly&&index != 0" @click="arrTransfer(index, -1)">&lt;</div>
								<div class="title-wrapper">
									<input
											style="width: 50%"
											v-if="isInputList[index]&&!readOnly"
											type="text"
											class="ant-input editable-title-input"
											@blur="blurEvent(index)"
											@focus="$event.currentTarget.select()"
											v-focus
											v-model="item.nodeName"
									/>
									<div v-else class="tit-wrap">
										<span class="editable-title" @click="clickEvent(index)">{{ item.nodeName }}</span>
									</div>
									<button v-if="!readOnly" type="button" class="branch-delete" title="删除分支" :aria-label="`删除分支：${item.nodeName}`" @click.stop="delTerm(index)">
										<i class="anticon anticon-close" aria-hidden="true"></i>
									</button>

								</div>
								<div class="sort-right" v-if="!readOnly&&index != nodeConfig.conditionNodes.length - 1"
										 @click="arrTransfer(index)">&gt;
								</div>

								<div class="content">
									<div v-if="!branchChecks[index].ok" class="placeholderError" aria-hidden="true">!</div>
									{{ branchChecks[index].summary }}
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
