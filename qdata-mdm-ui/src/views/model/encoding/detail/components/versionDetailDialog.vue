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
  <el-dialog
      v-model="visible"
      title="编码方案版本详情"
      width="800px"
      draggable
      destroy-on-close
      class="dialog"
  >
    <el-form
        :model="form"
        label-width="120px"
        class="column-form"
        @submit.prevent
    >
      <qt-form-item label="版本号" prop="versionNo" class="row-full">
        <div class="form-readonly">{{ form.versionNo || '-' }}</div>
      </qt-form-item>
      <qt-form-item label="状态" prop="status" class="row-full">
        <div class="form-readonly">{{ versionStatus(form.status) }}</div>
      </qt-form-item>
      <qt-form-item label="已产生编码" class="row-full">
        <div class="form-readonly">{{ form.status == 2 ? '否' : '是' }}</div>
      </qt-form-item>
      <qt-form-item label="创建时间" prop="createTime" class="row-full">
        <div class="form-readonly">{{ form.createTime || '-' }}</div>
      </qt-form-item>
      <qt-form-item label="备注" prop="remark" class="row-full">
        <div class="form-readonly textarea">{{ form.remark || '-' }}</div>
      </qt-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="visible = false">关 闭</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="VersionDetailDialog">
/** @description 编码方案版本详情弹窗。 */
import {getVersion} from "@/api/model/encoding/version";

const {proxy} = getCurrentInstance();
const {model_encoding_status} = proxy.useDict("model_encoding_status");
const visible = ref(false);
const createEmptyForm = () => ({
  id: null,
  encodingId: null,
  versionNo: null,
  status: null,
  remark: null,
  createTime: null,
});
const form = ref(createEmptyForm());

/** 将编码方案版本状态转换为字典展示名称。 */
function versionStatus(status) {
  return model_encoding_status.value.find((item) => item.value == status)?.label || "-";
}

/** 初始化并打开弹窗，按传入记录加载详情。 */
async function openDialog(id) {
  form.value = createEmptyForm();
  const response = await getVersion(id);
  form.value = response.data;
  visible.value = true;
}

defineExpose({openDialog});
</script>
