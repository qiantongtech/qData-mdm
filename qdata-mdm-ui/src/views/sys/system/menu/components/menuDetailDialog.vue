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
      v-model="open"
      :title="td('common.button.details')"
      width="800px"
      append-to-body
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
      class="dialog"
      @close="clearDetail"
    >
      <el-form
        v-loading="loading"
        class="column-form"
        :model="form"
        label-width="120px"
        :label-position="labelPosition"
      >
        <qt-form-item
          v-for="field in fields"
          :key="field.prop"
          class="row-full"
          :label="field.label"
          :label-position="labelPosition"
        >
          <div class="form-readonly">
            <dict-tag
              v-if="field.options && form[field.prop] != null"
              :options="field.options"
              :value="form[field.prop]"
            />
            <template v-else>{{ displayValue(field) }}</template>
          </div>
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

<script setup name="MenuDetailDialog">
import { computed, getCurrentInstance, ref } from 'vue';
import QtFormItem from '@/components/QtFormItem/index.vue';
import useDefaultLang from '@/composables/useDefaultLang';
import { parseTime } from '@/utils/anivia.js';
import { getMenu } from '@/api/system/system/menu.js';

const { td } = useDefaultLang();
const { sys_normal_disable, sys_show_hide } = getCurrentInstance().proxy.useDict(
  'sys_normal_disable',
  'sys_show_hide'
);
const open = ref(false);
const loading = ref(false);
const form = ref({});
let activeRequest = 0;
const fields = computed(() => [
  { prop: 'menuId', label: td('common.texts.number') },
  { prop: 'menuName', label: td('sys.system.menu.menuName') },
  {
    prop: 'menuType',
    label: td('sys.system.menu.menuType'),
    value: (data) =>
      ({
        M: td('sys.system.menu.directory'),
        C: td('sys.system.menu.menu'),
        F: td('sys.system.menu.button')
      })[data.menuType] || data.menuType
  },
  {
    prop: 'parentId',
    label: td('sys.system.menu.parentMenu'),
    value: (data) =>
      data.parentName ||
      (String(data.parentId) === '0' ? td('common.texts.topNode') : data.parentId)
  },
  { prop: 'orderNum', label: td('sys.system.menu.showSort') },
  { prop: 'icon', label: td('sys.system.menu.menuIcon') },
  { prop: 'routeName', label: td('sys.system.menu.routeName') },
  { prop: 'path', label: td('sys.system.menu.routePath') },
  { prop: 'component', label: td('sys.system.menu.componentPath') },
  { prop: 'perms', label: td('sys.system.menu.permissionChar') },
  { prop: 'visible', label: td('sys.system.menu.showStatus'), options: sys_show_hide.value },
  { prop: 'status', label: td('common.texts.status'), options: sys_normal_disable.value },
  { prop: 'remark', label: td('common.texts.remark') },
  { prop: 'createTime', label: td('common.texts.createdTime'), date: true },
  { prop: 'updateTime', label: td('common.texts.updatedTime'), date: true }
]);

function displayValue(field) {
  const value = field.value ? field.value(form.value) : form.value[field.prop];
  if (value == null || value === '') return '-';
  return field.date ? parseTime(value) : value;
}

async function openDialog(row) {
  const requestId = ++activeRequest;
  form.value = { ...row };
  open.value = true;
  loading.value = true;
  try {
    const response = await getMenu(row.menuId);
    if (requestId !== activeRequest) return;
    form.value = { ...row, ...response.data };
  } catch {
    if (requestId === activeRequest) open.value = false;
  } finally {
    if (requestId === activeRequest) loading.value = false;
  }
}

function clearDetail() {
  activeRequest += 1;
  form.value = {};
  loading.value = false;
}

defineExpose({ openDialog });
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
.form-readonly {
  width: 100%;
  min-height: 34px;
  padding: 0 10px;
  border: 1px solid var(--el-border-color);
  border-radius: var(--el-border-radius-base);
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}
</style>
