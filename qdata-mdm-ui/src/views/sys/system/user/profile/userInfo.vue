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
  <el-form
    class="column-form"
    label-width="120px"
    ref="userRef"
    :model="form"
    :rules="rules"
    :label-position="labelPosition"
  >
    <qt-form-item class="row-full" :label="td('sys.system.userInfo.userNickName')" prop="nickName">
      <el-input v-model="form.nickName" maxlength="30" />
    </qt-form-item>
    <qt-form-item class="row-full" :label="td('sys.system.userInfo.phone')" prop="phonenumber">
      <el-input v-model="form.phonenumber" maxlength="11" />
    </qt-form-item>
    <qt-form-item class="row-full" :label="td('sys.system.userInfo.email')" prop="email">
      <el-input v-model="form.email" maxlength="50" />
    </qt-form-item>
    <qt-form-item class="row-full" :label="td('sys.system.userInfo.gender')">
      <el-radio-group v-model="form.sex">
        <el-radio value="0">{{ td('sys.system.userInfo.male') }}</el-radio>
        <el-radio value="1">{{ td('sys.system.userInfo.female') }}</el-radio>
      </el-radio-group>
    </qt-form-item>
    <qt-form-item class="row-full">
      <el-button type="primary" @click="submit">{{ td('common.button.save') }}</el-button>
      <el-button type="danger" @click="close">{{ td('common.button.close') }}</el-button>
    </qt-form-item>
  </el-form>
</template>

<script setup>
import QtFormItem from '@/components/QtFormItem/index.vue';
import useDefaultLang from '@/composables/useDefaultLang';
import { updateUserProfile } from '@/api/system/system/user.js';

const { td } = useDefaultLang();
const props = defineProps({
  user: {
    type: Object
  }
});

const { proxy } = getCurrentInstance();

const form = ref({});
const rules = ref({
  nickName: [
    { required: true, message: td('sys.system.userInfo.userNameRequired'), trigger: 'blur' }
  ],
  email: [
    { required: true, message: td('sys.system.userInfo.emailRequired'), trigger: 'blur' },
    { type: 'email', message: td('sys.system.userInfo.emailFormat'), trigger: ['blur', 'change'] }
  ],
  phonenumber: [
    { required: true, message: td('sys.system.userInfo.phoneRequired'), trigger: 'blur' },
    {
      pattern: /^1[3|4|5|6|7|8|9][0-9]\d{8}$/,
      message: td('sys.system.userInfo.phoneFormat'),
      trigger: 'blur'
    }
  ]
});

/** submit button */
function submit() {
  proxy.$refs.userRef.validate((valid) => {
    if (valid) {
      updateUserProfile(form.value).then((response) => {
        proxy.$modal.msgSuccess(td('common.message.editSuccess'));
        props.user.phonenumber = form.value.phonenumber;
        props.user.email = form.value.email;
      });
    }
  });
}

/** close button */
function close() {
  proxy.$tab.closePage();
}

// Return current logged in user information
watch(
  () => props.user,
  (user) => {
    if (user) {
      form.value = {
        nickName: user.nickName,
        phonenumber: user.phonenumber,
        email: user.email,
        sex: user.sex
      };
    }
  },
  { immediate: true }
);
</script>

<style scoped lang="scss">
.column-form {
  display: flex;
  flex-direction: column;
}
.row-full {
  width: 100%;
  margin-right: 0;
}
</style>
