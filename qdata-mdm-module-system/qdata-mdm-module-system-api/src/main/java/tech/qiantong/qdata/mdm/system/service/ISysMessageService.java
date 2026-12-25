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

package tech.qiantong.qdata.mdm.system.service;

import tech.qiantong.qdata.mdm.system.api.message.dto.MessageSaveReqDTO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface ISysMessageService {
    public Boolean send(Long templateId, MessageSaveReqDTO messageSaveReqDTO, Object entity);

    /**
     * 数据发现使用
     * @param receiverId
     * @param entity
     * @return
     */
    public Boolean sendDbChangeMessage( Long receiverId, Object entity);

    /** 消息类别：审批 */
    Integer CATEGORY_APPROVAL = 2;

    /**
     * 按模板发送站内消息，并实时推送给接收人。
     * 模板的标题和内容都支持 ${变量名}；模板不存在时使用给定的默认标题和内容。
     *
     * @param templateId     模板 id，可为空
     * @param messageSaveReqDTO 接收人、实体类型、跳转地址等
     * @param variables      模板变量
     * @param defaultTitle   模板不存在时的标题
     * @param defaultContent 模板不存在时的内容
     * @return 消息 id，保存失败时为 null
     */
    Long sendByTemplate(Long templateId, MessageSaveReqDTO messageSaveReqDTO, Map<String, String> variables,
                        String defaultTitle, String defaultContent);

    /**
     * 把某类未读消息置为已读，并通知接收人刷新。
     *
     * @param entityType 实体类型
     * @param urlKeyword 跳转地址包含的关键字，为空时不按地址筛选
     * @param receiverId 接收人，为空时不限接收人
     * @return 被置为已读的消息的接收人（去重）
     */
    List<Long> readByEntityUrl(Integer entityType, String urlKeyword, Long receiverId);

    /**
     * 统计接收人各实体类型的未读消息数，没有未读的类型不出现在结果里。
     */
    Map<Integer, Long> countUnreadByEntityType(Long receiverId, Collection<Integer> entityTypes);

    /**
     * 接收人某实体类型的未读消息的跳转地址（去重，不含空地址）。
     */
    List<String> listUnreadEntityUrls(Long receiverId, Integer entityType);
}
