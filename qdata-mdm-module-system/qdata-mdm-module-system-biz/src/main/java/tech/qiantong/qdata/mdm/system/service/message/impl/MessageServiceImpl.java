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

package tech.qiantong.qdata.mdm.system.service.message.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tech.qiantong.qdata.mdm.common.exception.base.BaseException;
import tech.qiantong.qdata.mdm.common.utils.object.BeanUtils;
import tech.qiantong.qdata.mdm.system.api.message.dto.MessageSaveReqDTO;
import tech.qiantong.qdata.mdm.system.controller.admin.system.message.vo.MessagePageReqVO;
import tech.qiantong.qdata.mdm.system.controller.admin.system.message.vo.MessageSaveReqVO;
import tech.qiantong.qdata.mdm.system.controller.admin.system.message.websocket.WebSocketMessageServer;
import tech.qiantong.qdata.mdm.system.convert.message.MessageConvert;
import tech.qiantong.qdata.mdm.system.dal.dataobject.message.MessageDO;
import tech.qiantong.qdata.mdm.system.dal.dataobject.message.MessageTemplateDO;
import tech.qiantong.qdata.mdm.system.dal.dataobject.message.enums.MessageHasReadEnums;
import tech.qiantong.qdata.mdm.system.dal.mapper.message.MessageMapper;
import tech.qiantong.qdata.mdm.system.dal.mapper.message.MessageTemplateMapper;
import tech.qiantong.qdata.mdm.system.service.ISysMessageService;
import tech.qiantong.qdata.mdm.system.service.message.IMessageService;

import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static tech.qiantong.qdata.mdm.common.utils.SecurityUtils.getLoginUser;

/**
 * 消息Service业务层处理
 *
 * @author qdata
 * @date 2024-10-31
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class MessageServiceImpl  extends ServiceImpl<MessageMapper, MessageDO> implements IMessageService, ISysMessageService {
    @Resource
    private MessageMapper messageMapper;
    @Resource
    private MessageTemplateMapper messageTemplateMapper;

    /**
     * 通过模版向某一个用户发送消息
     * @param templateId 模版id
     * @param messageSaveReqVO 消息创建
     * @param entity 实体对象
     * @return 是否发送成功
     */
    @Override
    public Boolean send(Long templateId, MessageSaveReqVO messageSaveReqVO, Object entity) {
        MessageTemplateDO messageTemplateDO = messageTemplateMapper.selectById(templateId); // 获取对应的模版
        if (messageTemplateDO == null) {
            throw new BaseException("消息模版不存在");
        }
        Map<?, ?> map = BeanUtils.toBean(entity, Map.class); // 将实体转换为键值对
        // 消息模版更新数值
        String message = messageTemplateDO.getContent();
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            message = message.replace("${" + entry.getKey().toString() + "}", entry.getValue().toString());
        }
        MessageDO messageDO = BeanUtils.toBean(messageSaveReqVO, MessageDO.class);
        // 设置模版基本数据
        messageDO.setCategory(messageTemplateDO.getCategory());
        messageDO.setMsgLevel(messageTemplateDO.getMsgLevel());
        messageDO.setTitle(messageTemplateDO.getTitle());
        // 实际消息
        messageDO.setContent(message);

        //兼容定时任务触发，指定为超级管理员
        if(messageSaveReqVO.getCreateBy() == null || messageSaveReqVO.getCreatorId() == null){
            messageDO.setCreatorId(getLoginUser().getUserId());
            messageDO.setCreateBy(getLoginUser().getUser().getNickName());
        }else {
            messageDO.setCreatorId(messageSaveReqVO.getCreatorId());
            messageDO.setCreateBy(messageSaveReqVO.getCreateBy());
        }
        boolean save = this.save(messageDO);
        if (save) {
            pushNewMessage(messageDO);
        }
        // 更新消息
        this.getReceiverWDNum(messageSaveReqVO.getReceiverId());
        return save;
    }

    @Override
    public Boolean send(Long templateId, MessageSaveReqDTO messageSaveReqDTO, Object entity) {
        MessageTemplateDO messageTemplateDO = messageTemplateMapper.selectById(templateId); // 获取对应的模版
        if (messageTemplateDO == null) {
            throw new BaseException("消息模版不存在");
        }
        Map<?, ?> map = BeanUtils.toBean(entity, Map.class); // 将实体转换为键值对
        // 消息模版更新数值
        String message = messageTemplateDO.getContent();
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            String key = entry.getKey().toString();
            String value = entry.getValue() != null ? entry.getValue().toString() : "";
            message = message.replace("${" + key + "}", value);
        }
        MessageDO messageDO = BeanUtils.toBean(messageSaveReqDTO, MessageDO.class);
        // 设置模版基本数据
        messageDO.setCategory(messageTemplateDO.getCategory());
        messageDO.setMsgLevel(messageTemplateDO.getMsgLevel());
        messageDO.setTitle(messageTemplateDO.getTitle());
        // 实际消息
        messageDO.setContent(message);

        //兼容定时任务触发，指定为超级管理员
        if(messageSaveReqDTO.getCreateBy() == null || messageSaveReqDTO.getCreatorId() == null){
            messageDO.setCreatorId(getLoginUser().getUserId());
            messageDO.setCreateBy(getLoginUser().getUser().getNickName());
        }else {
            messageDO.setCreatorId(messageSaveReqDTO.getCreatorId());
            messageDO.setCreateBy(messageSaveReqDTO.getCreateBy());
        }
        boolean save = this.save(messageDO);
        if (save) {
            pushNewMessage(messageDO);
        }
        // 更新消息
        this.getReceiverWDNum(messageSaveReqDTO.getReceiverId());
        return save;
    }

    @Override
    public Boolean sendDbChangeMessage( Long receiverId, Object entity) {
        MessageSaveReqDTO messageSaveReqDTO = new MessageSaveReqDTO();
        messageSaveReqDTO.setSenderId(1L);
        messageSaveReqDTO.setCreatorId(1L);
        messageSaveReqDTO.setCreateBy("超级管理员");
        messageSaveReqDTO.setReceiverId(receiverId);
        try {
            return this.send(3L,messageSaveReqDTO,entity);
        }catch (Exception e){

            return false;
        }
//        return this.send(3L,messageSaveReqDTO,entity);

    }

    /**
     * 查询消息数量
     * @param message 查询条件
     * @return 数量
     */
    @Override
    public Long getNum(MessagePageReqVO message) {
        message.setDelFlag(1);
        QueryWrapper<MessageDO> queryWrapper = new QueryWrapper<>(MessageConvert.INSTANCE.convertToDO(message));
        Long count = this.count(queryWrapper);
        WebSocketMessageServer.sendMessage(message.getReceiverId().toString(), count.toString()); // 消息更新
        return count;
    }

    /**
     * 设置已读
     * @param id 消息id
     * @return 是否成功
     */
    public Boolean read(Long id) {
        MessageDO messageDO = new MessageDO();
        messageDO.setId(id);
        messageDO.setHasRead(MessageHasReadEnums.YD.code);
        boolean b = this.updateById(messageDO);
        // 更新消息
        this.getReceiverWDNum(getLoginUser().getUserId());
        return b;
    }

    /**
     * 全部已读
     * @param receiverId 接收人id
     * @param category 消息类型
     * @param module 消息模块
     * @return 是否成功
     */
    public Boolean readAll(Long receiverId, Integer category, Integer module) {
        LambdaUpdateWrapper<MessageDO> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(MessageDO::getReceiverId, receiverId);
        if (category != null) {
            updateWrapper.eq(MessageDO::getCategory, category);
        }
        if (module != null) {
            updateWrapper.eq(MessageDO::getModule, module);
        }
        updateWrapper.set(MessageDO::getHasRead, MessageHasReadEnums.YD.code);
        this.update(updateWrapper);
        // 更新消息
        this.getReceiverWDNum(getLoginUser().getUserId());
        return true;
    }

    /**
     * 更新接收人未读消息
     *
     * @param receiverId 接收人id
     */
    public void getReceiverWDNum(Long receiverId) {
        MessagePageReqVO messagePageReqVO = new MessagePageReqVO();
        messagePageReqVO.setHasRead(MessageHasReadEnums.WD.code);
        messagePageReqVO.setReceiverId(receiverId);
        this.getNum(messagePageReqVO);
    }

    @Override
    public Long sendByTemplate(Long templateId, MessageSaveReqDTO messageSaveReqDTO, Map<String, String> variables,
                               String defaultTitle, String defaultContent) {
        MessageTemplateDO template = templateId == null ? null : messageTemplateMapper.selectById(templateId);
        String title = template != null && hasText(template.getTitle()) ? template.getTitle() : defaultTitle;
        String content = template != null && hasText(template.getContent()) ? template.getContent() : defaultContent;
        if (variables != null) {
            for (Map.Entry<String, String> entry : variables.entrySet()) {
                String placeholder = "${" + entry.getKey() + "}";
                String value = entry.getValue() == null ? "" : entry.getValue();
                title = title == null ? null : title.replace(placeholder, value);
                content = content == null ? null : content.replace(placeholder, value);
            }
        }
        MessageDO messageDO = BeanUtils.toBean(messageSaveReqDTO, MessageDO.class);
        messageDO.setId(null);
        messageDO.setCategory(template != null && template.getCategory() != null ? template.getCategory() : CATEGORY_APPROVAL);
        messageDO.setMsgLevel(template != null && template.getMsgLevel() != null ? template.getMsgLevel() : 1);
        messageDO.setTitle(truncate(title, 128));
        messageDO.setContent(truncate(content, 3000));
        messageDO.setHasRead(MessageHasReadEnums.WD.code);
        // 由后台线程发送时没有登录用户，创建人缺省为系统
        messageDO.setCreatorId(messageSaveReqDTO.getCreatorId() == null ? 1L : messageSaveReqDTO.getCreatorId());
        messageDO.setCreateBy(hasText(messageSaveReqDTO.getCreateBy()) ? messageSaveReqDTO.getCreateBy() : "系统");
        if (!this.save(messageDO)) {
            return null;
        }
        pushNewMessage(messageDO);
        return messageDO.getId();
    }

    @Override
    public List<Long> readByEntityUrl(Integer entityType, String urlKeyword, Long receiverId) {
        List<MessageDO> unread = this.lambdaQuery()
                .select(MessageDO::getId, MessageDO::getReceiverId)
                .eq(MessageDO::getEntityType, entityType)
                .eq(MessageDO::getHasRead, MessageHasReadEnums.WD.code)
                .eq(receiverId != null, MessageDO::getReceiverId, receiverId)
                .like(hasText(urlKeyword), MessageDO::getEntityUrl, urlKeyword)
                .list();
        if (unread.isEmpty()) {
            return Collections.emptyList();
        }
        this.lambdaUpdate()
                .set(MessageDO::getHasRead, MessageHasReadEnums.YD.code)
                .in(MessageDO::getId, unread.stream().map(MessageDO::getId).collect(Collectors.toList()))
                .update();
        List<Long> receivers = unread.stream().map(MessageDO::getReceiverId).distinct().collect(Collectors.toList());
        JSONObject event = new JSONObject();
        event.put("event", "messageRead");
        event.put("entityType", entityType);
        for (Long receiver : receivers) {
            pushAfterCommit(receiver, event);
        }
        return receivers;
    }

    @Override
    public Map<Integer, Long> countUnreadByEntityType(Long receiverId, Collection<Integer> entityTypes) {
        Map<Integer, Long> counts = new HashMap<>();
        if (receiverId == null || entityTypes == null || entityTypes.isEmpty()) {
            return counts;
        }
        List<MessageDO> unread = this.lambdaQuery()
                .select(MessageDO::getEntityType)
                .eq(MessageDO::getReceiverId, receiverId)
                .eq(MessageDO::getHasRead, MessageHasReadEnums.WD.code)
                .in(MessageDO::getEntityType, entityTypes)
                .list();
        for (MessageDO message : unread) {
            counts.merge(message.getEntityType(), 1L, Long::sum);
        }
        return counts;
    }

    @Override
    public List<String> listUnreadEntityUrls(Long receiverId, Integer entityType) {
        if (receiverId == null || entityType == null) {
            return Collections.emptyList();
        }
        return this.lambdaQuery()
                .select(MessageDO::getEntityUrl)
                .eq(MessageDO::getReceiverId, receiverId)
                .eq(MessageDO::getEntityType, entityType)
                .eq(MessageDO::getHasRead, MessageHasReadEnums.WD.code)
                .list().stream()
                .filter(message -> message != null && hasText(message.getEntityUrl()))
                .map(MessageDO::getEntityUrl).distinct().collect(Collectors.toList());
    }

    /** 向接收人实时推送新消息，页面据此刷新消息列表并弹出提醒。 */
    private void pushNewMessage(MessageDO messageDO) {
        if (messageDO.getReceiverId() == null) {
            return;
        }
        JSONObject event = new JSONObject();
        event.put("event", "message");
        event.put("id", messageDO.getId());
        event.put("title", messageDO.getTitle());
        event.put("content", messageDO.getContent());
        event.put("category", messageDO.getCategory());
        event.put("entityType", messageDO.getEntityType());
        event.put("entityUrl", messageDO.getEntityUrl());
        pushAfterCommit(messageDO.getReceiverId(), event);
    }

    // 铃铛收到事件后会立即重新查询，必须等消息已提交才能推送。
    private void pushAfterCommit(Long receiverId, JSONObject event) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            WebSocketMessageServer.sendMessageToUser(String.valueOf(receiverId), event.toJSONString());
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                WebSocketMessageServer.sendMessageToUser(String.valueOf(receiverId), event.toJSONString());
            }
        });
    }

    private static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private static String truncate(String value, int max) {
        return value != null && value.length() > max ? value.substring(0, max) : value;
    }
}
