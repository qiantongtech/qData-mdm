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
	<div class="add-node-btn-box" :data-insert-after="currentNode.id" :class="{ 'drop-target': designer?.dropParent.value === currentNode.id }">
		<div class="add-node-btn">
			<el-popover trigger="hover"  placement="right-start" :disabled="readOnly || designer?.draggingType.value != null" v-model="visible" width="290px">
				<div class="add-node-popover-body">


					<a class="add-node-popover-item" @click="addType(1)">
						<div class="item-wrapper" :style="{color:'rgb('+(bgColors[1])+')'}">
							<span class="iconfont"></span>
						</div>
						<p>审批人</p>
					</a>
					<a class="add-node-popover-item  " @click="addType(2)">
            <div class="item-wrapper" :style="{color:'rgb('+(bgColors[2])+')'}">

            <span class="iconfont"></span>
						</div>
						<p>抄送人</p>
					</a>



					<a class="add-node-popover-item  " @click="addType(4)">
            <div class="item-wrapper" :style="{color:'rgb('+(bgColors[4])+')'}">

            <span class="iconfont"></span>
						</div>
						<p>条件分支</p>
					</a>


					<a class="add-node-popover-item  " @click="addType(5)">
						<div class="item-wrapper" :style="{color:'rgb('+(bgColors[5])+')'}">

							<i class="icon icon-icon_share_fill iconfont"></i>


						</div>
						<p>并行分支</p>
					</a>



					<a class="add-node-popover-item  " @click="addType(7)">
            <div class="item-wrapper" :style="{color:'rgb('+(bgColors[7])+')'}">

            <i class="icon icon-icon_check iconfont"></i>


						</div>
						<p>延时器</p>
					</a>





				</div>
				<template #reference>
					<button class="btn" type="button" :disabled="readOnly">
						<span class="iconfont"></span>
					</button>
				</template>
			</el-popover>
		</div>


	</div>
</template>
<script setup>
import {ref,inject} from 'vue'

let props = defineProps({
	childNodeP: {
		type: Object,
		default: () => ({})
	},
	currentNode: {
		type: Object,
		default: () => ({})
	}
})

const designer = inject('flowCanvas', null);
const readOnly = inject('readOnlyAtFlow') // 导入

import { bgColors } from '../../utils/const';
import { createCanvasNode } from '../../utils/createCanvasNode';

const emits = defineEmits(['update:childNodeP']);
const visible = ref(false);
function addType(type) {
  if (readOnly) return;
  visible.value = false;
  emits('update:childNodeP', createCanvasNode(type, props.currentNode));
}
</script>
<style scoped lang="less">
.add-node-btn-box.drop-target .btn {
  outline: 4px solid var(--el-color-primary-light-7);
  transform: scale(1.15);
}

.add-node-btn-box {
	width: 240px;
	display: -webkit-inline-box;
	display: -ms-inline-flexbox;
	display: inline-flex;
	-ms-flex-negative: 0;
	flex-shrink: 0;
	-webkit-box-flex: 1;
	-ms-flex-positive: 1;
	position: relative;

	&:before {
		content: "";
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		z-index: -1;
		margin: auto;
		width: 2px;
		height: 100%;
		background-color: #cacaca
	}

	.add-node-btn {
		user-select: none;
		width: 240px;
		padding: 20px 0 32px;
		display: flex;
		-webkit-box-pack: center;
		justify-content: center;
		flex-shrink: 0;
		-webkit-box-flex: 1;
		flex-grow: 1;

		.btn {
			outline: none;
			box-shadow: 0 2px 4px 0 rgba(0, 0, 0, .1);
			width: 30px;
			height: 30px;
			background: var(--el-color-primary);
			border-radius: 50%;
			position: relative;
			border: none;
			line-height: 30px;
			-webkit-transition: all .3s cubic-bezier(.645, .045, .355, 1);
			transition: all .3s cubic-bezier(.645, .045, .355, 1);

			.iconfont {
				color: var(--qt-text-inverse);
				font-size: 16px
			}

			&:hover {
				transform: scale(1.3);
				box-shadow: 0 13px 27px 0 rgba(0, 0, 0, .1)
			}

			&:active {
				transform: none;
				background: var(--el-color-primary);
				box-shadow: 0 2px 4px 0 rgba(0, 0, 0, .1)
			}
		}
	}
}
</style>
<style lang="less" scoped>
@import "../../css/workflow.css";
@import "../../css/temp/icon.css";

.add-node-popover-body {
	display: flex;
	flex-direction: row;
	flex-wrap: wrap;
	text-align: center;


	.add-node-popover-item {
		margin: 10px 5px 10px 5px;
		cursor: pointer;
		text-align: center;
	display: flex;
		flex-direction: row;
		background-color: #f5f5f7;
		line-height: 30px;
		padding: 5px;
		width: 120px;
		//color: #191f25!important;
		.item-wrapper {
			user-select: none;
			display: inline-block;
			width: 30px;
			height: 30px;
			background: #fff;
			border: 1px solid #e2e2e2;
			border-radius: 50%;
			transition: all .3s cubic-bezier(.645, .045, .355, 1);

			margin-right: 5px;
			.iconfont {
				font-size: 15px;
				line-height: 30px;
			}
		}



		&:hover {
			.item-wrapper {
				background: var(--el-color-primary);
				box-shadow: 0 10px 20px 0 rgba(50, 150, 250, .4)
			}

			.iconfont {
				color: var(--qt-text-inverse)
			}
		}

		&:active {
			.item-wrapper {
				box-shadow: none;
				background: #eaeaea
			}

			.iconfont {
				//color: inherit
			}
		}
	}
}
</style>
