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

// Query announcement list
export function listNotice(query) {
  return request({
    url: '/system/notice/list',
    method: 'get',
    params: query
  });
}

// Check the announcement details
export function getNotice(noticeId) {
  return request({
    url: '/system/notice/' + noticeId,
    method: 'get'
  });
}

// New announcement
export function addNotice(data) {
  return request({
    url: '/system/notice',
    method: 'post',
    data: data
  });
}

// Modification notice
export function updateNotice(data) {
  return request({
    url: '/system/notice',
    method: 'put',
    data: data
  });
}

// Delete announcement
export function delNotice(noticeId) {
  return request({
    url: '/system/notice/' + noticeId,
    method: 'delete'
  });
}

// Home Announcement List
export function sortListNotice(query) {
  return request({
    url: '/system/notice/sortList',
    method: 'get',
    params: query
  });
}

// Home page special tips
export function alertNotice() {
  return request({
    url: '/system/notice/alertNotice',
    method: 'get'
  });
}

// Check the announcement details-new
export function getNoticeOne(noticeId) {
  return request({
    url: `/system/notice/one?noticeId=${noticeId}`,
    method: 'get'
  });
}

// 当前用户已读的通知公告 id
export function listReadNoticeIds() {
  return request({
    url: '/system/notice/readIds',
    method: 'get'
  });
}

// 当前用户把某条通知公告记为已读
export function readNotice(noticeId) {
  return request({
    url: `/system/notice/read/${noticeId}`,
    method: 'post',
    keepOnRouteChange: true,
    headers: { repeatSubmit: false }
  });
}
