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
  <div ref="app-container" class="app-container sys-dialog-host">
    <el-dialog
      append-to-body
      :title="td('sys.monitor.operlog.operLogDetail')"
      v-model="open"
      width="800px"
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
    >
      <el-form
        class="column-form"
        :model="form"
        label-width="120px"
        :label-position="labelPosition"
      >
        <qt-form-item
          class="row-full"
          :label="td('sys.monitor.operlog.operModule')"
          :label-position="labelPosition"
        >
          <div class="form-readonly">
            {{ form.title }}
            /
            {{ typeFormat(form) }}
          </div>
        </qt-form-item>
        <qt-form-item
          class="row-full"
          :label="td('sys.monitor.operlog.loginInfo')"
          :label-position="labelPosition"
        >
          <div class="form-readonly">
            {{ form.operName }}
            /
            {{ form.operIp }}
            /
            {{ form.operLocation }}
          </div>
        </qt-form-item>
        <qt-form-item
          class="row-full"
          :label="td('sys.monitor.operlog.requestAddr')"
          :label-position="labelPosition"
        >
          <div class="form-readonly">
            {{ form.operUrl }}
          </div>
        </qt-form-item>
        <qt-form-item
          class="row-full"
          :label="td('sys.monitor.operlog.requestMethod')"
          :label-position="labelPosition"
        >
          <div class="form-readonly">
            {{ form.requestMethod }}
          </div>
        </qt-form-item>
        <qt-form-item
          class="row-full"
          :label="td('sys.monitor.operlog.operMethod')"
          :label-position="labelPosition"
        >
          <div class="form-readonly">
            {{ form.method }}
          </div>
        </qt-form-item>
        <qt-form-item
          class="row-full"
          :label="td('sys.monitor.operlog.requestParam')"
          :label-position="labelPosition"
        >
          <div class="form-readonly">
            {{ form.operParam }}
          </div>
        </qt-form-item>
        <qt-form-item
          class="row-full"
          :label="td('sys.monitor.operlog.returnParam')"
          :label-position="labelPosition"
        >
          <div class="form-readonly">
            {{ form.jsonResult }}
          </div>
        </qt-form-item>
        <qt-form-item
          class="row-full"
          :label="td('sys.monitor.operlog.operStatus')"
          :label-position="labelPosition"
        >
          <div class="form-readonly" v-if="form.status === 0">
            {{ td('sys.monitor.operlog.normal') }}
          </div>
          <div class="form-readonly" v-else-if="form.status === 1">
            {{ td('sys.monitor.operlog.failed') }}
          </div>
        </qt-form-item>
        <qt-form-item
          class="row-full"
          :label="td('sys.monitor.operlog.costTime')"
          :label-position="labelPosition"
        >
          <div class="form-readonly">
            {{ form.costTime }}{{ td('sys.monitor.operlog.millisecond') }}
          </div>
        </qt-form-item>
        <qt-form-item class="row-full" :label="td('sys.monitor.operlog.operTime')">
          <div class="form-readonly">{{ parseTime(form.operTime) }}</div>
        </qt-form-item>
        <qt-form-item
          class="row-full"
          :label="td('sys.monitor.operlog.exceptionInfo')"
          v-if="form.status === 1"
          :label-position="labelPosition"
        >
          <div class="form-readonly">{{ form.errorMsg }}</div>
        </qt-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="open = false">{{ td('common.button.close') }}</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>
<script setup name="OperlogDetailDialog">
import { ref, toRefs } from 'vue';
import useDefaultLang from '@/composables/useDefaultLang';
import QtFormItem from '@/components/QtFormItem/index.vue';

const { td } = useDefaultLang();
const props = defineProps({ state: { type: Object, required: true } });
const { open, form, typeFormat } = toRefs(props.state);

defineExpose({});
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
.column-form :deep(.el-select),
.column-form :deep(.el-tree-select) {
  width: 100%;
}
</style>
<style scoped lang="scss">
.form-readonly {
  width: 100%;
  border: 1px solid #c0c4cc;
  padding: 0px 10px;
  min-height: 34px;
}
</style>
