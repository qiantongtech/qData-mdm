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

import request from '@/utils/request.js';

export const listIngestTask = (params) =>
  request({ url: '/ingest/task/list', method: 'get', params });
export const getIngestTask = (id) =>
  request({ url: `/ingest/task/${id}`, method: 'get' });
export const listIngestTaskRuns = (id, params) =>
  request({ url: `/ingest/task/${id}/runs`, method: 'get', params });
export const getIngestRunLogs = (id, runId, afterSeq = 0) =>
  request({ url: `/ingest/task/${id}/runs/${runId}/logs`, method: 'get', params: { afterSeq } });
export const runIngestTask = (id) =>
  request({ url: `/ingest/task/${id}/run`, method: 'post' });
export const addIngestTask = (data) =>
  request({ url: '/ingest/task', method: 'post', data });
export const updateIngestTask = (data) =>
  request({ url: '/ingest/task', method: 'put', data });
export const copyIngestTask = (id) =>
  request({ url: `/ingest/task/${id}/copy`, method: 'post' });
export const changeIngestTaskStatus = (data) =>
  request({ url: '/ingest/task/status', method: 'put', data });
export const changeIngestTaskScheduleStatus = (data) =>
  request({ url: '/ingest/task/schedule/status', method: 'put', data });
export const delIngestTask = (ids) =>
  request({ url: `/ingest/task/${ids}`, method: 'delete' });
export const previewIngestTask = (data) =>
  request({ url: '/ingest/task/preview', method: 'post', data });
export function uploadIngestFile(file) {
  const data = new FormData();
  data.append('file', file);
  return request({
    url: '/ingest/task/file',
    method: 'post',
    data,
    headers: { 'Content-Type': 'multipart/form-data', repeatSubmit: false },
  });
}
