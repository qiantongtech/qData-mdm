/*
 * This file is part of qData-mdm.
 *
 * Copyright (c) 2026-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qData-mdm logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
 */

import { login, logout, getInfo } from '@/api/system/login.js';
import { getToken, setToken, removeToken } from '@/utils/auth';
import useUserDirectoryStore from './userDirectory';
import defAva from '@/assets/common/images/avatar-default.png';
import { useUserStore as useFlyFlowStore } from '@/views/flyflow/stores/user';

const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken(),
    id: '',
    name: '',
    nickName: '',
    phonenumber: '',
    avatar: '',
    roles: [],
    permissions: [],
    projectId: ''
  }),
  actions: {
    // Login
    login(userInfo) {
      const username = userInfo.username.trim();
      const password = userInfo.password;
      const code = userInfo.code;
      const uuid = userInfo.uuid;
      return new Promise((resolve, reject) => {
        login(username, password, code, uuid)
          .then((res) => {
            setToken(res.token);
            this.token = res.token;
            const userFlyFlowStore = useFlyFlowStore();
            userFlyFlowStore.token = res.token;
            resolve();
          })
          .catch((error) => {
            reject(error);
          });
      });
    },
    // Get user information
    getInfo() {
      return new Promise((resolve, reject) => {
        getInfo()
          .then((res) => {
            const user = res.user;
            const avatar =
              user.avatar == '' || user.avatar == null
                ? defAva
                : import.meta.env.VITE_APP_BASE_API + user.avatar;

            if (res.roles && res.roles.length > 0) {
              this.roles = res.roles;
              this.permissions = res.permissions;
            } else {
              this.roles = ['ROLE_DEFAULT'];
            }
            this.id = user.userId;
            this.name = user.userName;
            this.avatar = avatar;
            this.nickName = user.nickName;
            this.phonenumber = user.phonenumber;

            const userFlyFlowStore = useFlyFlowStore();
            userFlyFlowStore.userId = user.userId;
            userFlyFlowStore.nickname = user.nickName;

            resolve(res);
          })
          .catch((error) => {
            reject(error);
          });
      });
    },
    // Exit the system
    logOut() {
      return new Promise((resolve, reject) => {
        logout(this.token)
          .then(() => {
            useUserDirectoryStore().clearCache();
            this.token = '';
            this.roles = [];
            this.permissions = [];
            localStorage.removeItem('qdataMdmProjectId');
            localStorage.removeItem('accessToken');
            localStorage.removeItem('tenantId');
            this.userId = '';
            this.nickname = '';
            this.perms = [];
            removeToken();
            resolve();
          })
          .catch((error) => {
            reject(error);
          });
      });
    },
    // Set Token
    setToken(token) {
      return new Promise((resolve, reject) => {
        setToken(token);
        this.token = token;
        const userFlyFlowStore = useFlyFlowStore();
        userFlyFlowStore.token = token;
        resolve();
      });
    }
  }
});

export default useUserStore;
