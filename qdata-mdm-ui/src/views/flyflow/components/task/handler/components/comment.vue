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

import { ref, type PropType } from 'vue';
import type { FormInstance } from 'element-plus';
import MultiUploadFile from "../../../Upload/MultiUploadFile.vue";

defineProps({
	content: {
		type: Object,
		required: true
	},
	approvalOptions: {
		type: Array as PropType<string[]>,
		required: true
	},
	disabled: Boolean,
	resultLabel: { type: String, default: "审批结果" },
	commentRequired: Boolean
});
const approvalSelection = defineModel<string>('approvalSelection', { required: true });

const formRef = ref<FormInstance>();
const opinionRule = { required: true, whitespace: true, message: '请填写审批意见' };

async function validateOpinion() {
	return (await formRef.value?.validateField('approveDesc').catch(() => false)) === true;
}

defineExpose({ validateOpinion });
</script>

<template>

	<el-form ref="formRef" :model="content" :disabled="disabled" label-width="80px" label-position="right" class="approval-comment-form">
		<el-form-item v-if="approvalOptions.length" :label="resultLabel" required>
			<el-radio-group v-model="approvalSelection" :aria-label="resultLabel" aria-required="true">
				<el-radio v-if="approvalOptions.includes('pass')" value="pass">通过</el-radio>
				<el-radio v-if="approvalOptions.includes('refuse')" value="refuse">不通过</el-radio>
			</el-radio-group>
		</el-form-item>
		<el-form-item label="审批意见" prop="approveDesc" :rules="commentRequired ? opinionRule : []">
			<div class="approval-comment-input">
				<el-input
					v-model="content.approveDesc"
					type="textarea"
					maxlength="100"
					:rows="4"
					resize="none"
					placeholder="请填写审批意见"
					:aria-required="commentRequired"
				/>
				<span class="approval-comment-input__count">{{ content.approveDesc?.length || 0 }}/100个字符</span>
			</div>
		</el-form-item>
		<el-form-item label="附件">
			<multi-upload-file v-model="content.approveFileList" :disabled="disabled" drag />
		</el-form-item>
	</el-form>
</template>

<style scoped>
.approval-comment-form :deep(.el-form-item:last-child) {
	margin-bottom: 0;
}

.approval-comment-input {
	position: relative;
	width: 100%;
}

.approval-comment-input__count {
	position: absolute;
	right: 10px;
	bottom: 6px;
	color: var(--el-text-color-secondary);
	font-size: 12px;
	line-height: 16px;
}
</style>
