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
  <el-form class="column-form" ref="basicInfoForm" :model="info" :rules="rules" label-width="150px">
    <qt-form-item class="row-full" :label="td('sys.tool.genBasic.tableName')" prop="tableName">
      <el-input
        :placeholder="td('sys.tool.genBasic.tableNamePlaceholder')"
        v-model="info.tableName"
      />
    </qt-form-item>
    <qt-form-item class="row-full" :label="td('sys.tool.genBasic.tableDesc')" prop="tableComment">
      <el-input
        :placeholder="td('sys.tool.genBasic.tableDescRequired')"
        v-model="info.tableComment"
      />
    </qt-form-item>
    <qt-form-item class="row-full" :label="td('sys.tool.genBasic.entityName')" prop="className">
      <el-input
        :placeholder="td('sys.tool.genBasic.entityNameRequired')"
        v-model="info.className"
      />
    </qt-form-item>
    <qt-form-item class="row-full" :label="td('sys.tool.genBasic.author')" prop="functionAuthor">
      <el-input
        :placeholder="td('sys.tool.genBasic.authorRequired')"
        v-model="info.functionAuthor"
      />
    </qt-form-item>
    <qt-form-item class="row-full" :label="td('common.texts.remark')" prop="remark">
      <el-input type="textarea" :rows="3" v-model="info.remark" />
    </qt-form-item>
  </el-form>
</template>

<script setup>
import QtFormItem from '@/components/QtFormItem/index.vue';

import useDefaultLang from '@/composables/useDefaultLang';

const { td } = useDefaultLang();
defineProps({
  info: {
    type: Object,
    default: null
  }
});

// form validation
const rules = ref({
  tableName: [
    { required: true, message: td('sys.tool.genBasic.tableNameRequired'), trigger: 'blur' }
  ],
  tableComment: [
    { required: true, message: td('sys.tool.genBasic.tableDescRequired'), trigger: 'blur' }
  ],
  className: [
    { required: true, message: td('sys.tool.genBasic.entityNameRequired'), trigger: 'blur' }
  ],
  functionAuthor: [
    { required: true, message: td('sys.tool.genBasic.authorRequired'), trigger: 'blur' }
  ]
});
</script>

<style scoped lang="scss">
.sys-dialog-host {
  margin: 0;
  padding: 0;
  min-height: 0;
}

.column-form {
  display: flex;
  flex-direction: column;
}

.row-full {
  width: 100%;
  margin-right: 0;
}

.sys-panel {
  padding: 15px;
  background: var(--qt-surface-background);
  border-radius: var(--qt-radius-small);
}

.sys-panel-heading {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 15px;
}
</style>
