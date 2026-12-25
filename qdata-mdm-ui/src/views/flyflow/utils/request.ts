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

import axios, {AxiosRequestConfig, AxiosResponse} from 'axios';
import {useUserStoreHook} from '../stores/user';
import {ElLoading,ElMessage,ElMessageBox} from 'element-plus'
import {getToken} from '@/utils/auth';
import {isRelogin} from '@/utils/request';
import useQDataUserStore from '@/store/system/user';



// 创建 axios 实例
const service = axios.create({
	// 工作流已内嵌到 qData 后端（flyflow-spring-boot-starter），与 qData 接口同源，统一在 /flyflow 下
	baseURL: import.meta.env.VITE_APP_BASE_API + '/flyflow',
	timeout: 60000,
	headers: {'Content-Type': 'application/json;charset=utf-8', 'FlyflowVersion': 'V9.9.9'},
	transformResponse: [data => {
		const res = JSON.parse(data)

		return res
	}]
});

var unloadingUrlList=[
	'message/unreadNum',
	'form/dynamicFormList',
	"org/tree",
	"base/queryTaskOperData",
	"base/queryHeaderShow",
	"base/formatStartNodeShow",
	"form/getFormList",
	"task/queryContractImg",
	"file/pdfToImgList",
	"process-instance/queryList",
	"process-instance/queryTaskListInProgress/",
	"combination/group/listGroupWithProcessMain",
	"combination/group/listCurrentUserStartGroup",
	"combination/group/searchFlowList",
	"combination/group/rp/queryInitiatedTaskList",
	"combination/group/rp/queryTodoTaskList",
	"combination/group/queryTodoTaskList",
	"combination/group/queryInitiatedTaskList",
	"combination/group/queryCopiedTaskList",
	"combination/group/queryFinishedTaskList",
	"combination/group/rp/queryCombinedTaskList",
	"combination/group/rp/queryFinishedTaskList"
]

var loadingFlag = undefined;

export type FlyflowRequestConfig = AxiosRequestConfig & {showLoading?: boolean};

function usesGlobalLoading(config?: FlyflowRequestConfig) {
	return config?.showLoading !== false &&
		!unloadingUrlList.some(url => config?.url?.includes(url));
}

// 请求拦截器
service.interceptors.request.use(
	(config: FlyflowRequestConfig) => {
		if (!loadingFlag && usesGlobalLoading(config)) {
			loadingFlag = ElLoading.service({
				lock: true,
				text: '加载中',
				background: 'rgba(0, 0, 0, 0.7)',
			})

		}


		const userStore = useUserStoreHook();
		// 直接使用 qData 的登录令牌，由 qData 的 Spring Security 鉴权
		const token = getToken();
		if (token) {
			config.headers.Authorization = 'Bearer ' + token;
		}
		if (userStore.tenantId) {
			config.headers['Flyflow-Tenant-Id'] = userStore.tenantId;
		}else{
			config.headers['Flyflow-Tenant-Id'] = 1;
		}
		return config;
	},
	(error: any) => {
		if(loadingFlag){
			loadingFlag.close();
			loadingFlag=undefined;
		}
		return Promise.reject(error);
	}
);

// 响应拦截器
service.interceptors.response.use(
	(response: AxiosResponse) => {
		if (loadingFlag && usesGlobalLoading(response.config)) {
			loadingFlag.close();
			loadingFlag=undefined;

		}

		let data = response.data;


		const {code, msg, ok} = data;
		if (ok === true) {
			return data;
		}
		// 响应数据为二进制流处理(Excel导出)
		if (data instanceof ArrayBuffer) {
			return response;
		}

		// 登录失效：401 为 qData 鉴权失败，402 为 flyflow 取不到当前用户；与 qData 的重新登录流程保持一致
		if (code === 401 || code === 402) {
			if (!isRelogin.show) {
				isRelogin.show = true;
				ElMessageBox.confirm('登录状态已过期，您可以继续留在该页面，或者重新登录', '系统提示', {
					confirmButtonText: '重新登录',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					isRelogin.show = false;
					useQDataUserStore().logOut().then(() => {
						location.href = '/index';
					});
				}).catch(() => {
					isRelogin.show = false;
				});
			}
		} else {
			ElMessage.warning(msg || '系统出错');
		}


		return Promise.reject(new Error(msg || 'Error'));
	},
	(error: any) => {

		if (loadingFlag && usesGlobalLoading(error.config)) {
			loadingFlag.close();
			loadingFlag=undefined;

		}


		return Promise.reject(error.message);
	}
);

// 导出 axios 实例
export default service;
