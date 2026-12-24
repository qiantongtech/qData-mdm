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

package tech.qiantong.qdata.mdm.flow.flyflow;

import cc.flyflow.common.constants.MessageTypeEnum;
import cc.flyflow.common.dto.third.MessageDto;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.TaskService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tech.qiantong.qdata.mdm.system.api.message.dto.MessageSaveReqDTO;
import tech.qiantong.qdata.mdm.system.service.ISysMessageService;

import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 把工作流的消息（待办、抄送、审批结果、撤销）按模板写入站内消息并实时提醒。
 * <p>
 * 在审批事务提交后由独立线程处理，失败只记日志，不影响审批本身。
 *
 * @author qdata
 */
@Slf4j
@Component
public class FlowMessageNotifier {

    /** 站内消息的实体类型：待办、抄送、审批结果、撤销 */
    public static final int ENTITY_TYPE_TODO = 201;
    public static final int ENTITY_TYPE_CC = 202;
    public static final int ENTITY_TYPE_RESULT = 203;
    public static final int ENTITY_TYPE_CANCEL = 204;

    /** 预置消息模板 id，与升级脚本一致 */
    private static final long TEMPLATE_TODO = 101L;
    private static final long TEMPLATE_CC = 102L;
    private static final long TEMPLATE_RESULT = 103L;
    private static final long TEMPLATE_CANCEL = 104L;

    /** “我的任务”页面地址 */
    private static final String TASK_PAGE = "/flowTask";

    @Resource
    private ISysMessageService sysMessageService;
    @Resource
    private TaskService taskService;

    private final ExecutorService executor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "flow-message-notifier");
        thread.setDaemon(true);
        return thread;
    });

    @PreDestroy
    public void shutdown() {
        executor.shutdown();
    }

    /** 事务提交后异步处理；不在事务中时直接异步处理。 */
    public void notify(MessageDto message) {
        if (message == null || StrUtil.isBlank(message.getType())) {
            return;
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    submit(message);
                }
            });
        } else {
            submit(message);
        }
    }

    private void submit(MessageDto message) {
        executor.execute(() -> {
            try {
                handle(message);
            } catch (Exception e) {
                log.error("流程消息发送失败 type={} processInstanceId={}", message.getType(), message.getProcessInstanceId(), e);
            }
        });
    }

    private void handle(MessageDto message) {
        String type = message.getType();
        String processInstanceId = message.getProcessInstanceId();
        Map<String, String> variables = new HashMap<>();
        variables.put("starterName", StrUtil.nullToEmpty(message.getStartUserName()));
        variables.put("flowName", StrUtil.nullToEmpty(message.getFlowName()));
        variables.put("groupName", StrUtil.nullToEmpty(message.getGroupName()));

        if (MessageTypeEnum.TODO_TASK.getType().equals(type)) {
            String taskId = message.getBizUniqueId();
            // 发起时就自动办结的任务不提醒
            if (StrUtil.isBlank(taskId) || taskService.createTaskQuery().taskId(taskId).count() == 0) {
                return;
            }
            send(TEMPLATE_TODO, ENTITY_TYPE_TODO, toUserId(message.getUserId()),
                    TASK_PAGE + "?tab=pending&" + taskKeyword(taskId) + processQuery(message), variables,
                    "[${starterName}]提交的“${flowName}”待您处理", "[${starterName}]提交的“${flowName}”需要您来处理，请及时查看。");
        } else if (MessageTypeEnum.CC.getType().equals(type)) {
            send(TEMPLATE_CC, ENTITY_TYPE_CC, toUserId(message.getUserId()),
                    TASK_PAGE + "?tab=cc&ccId=" + StrUtil.nullToEmpty(message.getBizUniqueId()) + "&" + processQuery(message), variables,
                    "[${starterName}]提交的“${flowName}”抄送给您", "[${starterName}]提交的“${flowName}”抄送给您，请知悉。");
        } else if (MessageTypeEnum.PROCESS_PASS.getType().equals(type) || MessageTypeEnum.PROCESS_REFUSE.getType().equals(type)) {
            // 流程已结束，剩余的待办提醒不再需要处理
            sysMessageService.readByEntityUrl(ENTITY_TYPE_TODO, processKeyword(processInstanceId), null);
            boolean passed = MessageTypeEnum.PROCESS_PASS.getType().equals(type);
            variables.put("result", passed ? "已通过" : "被驳回");
            send(TEMPLATE_RESULT, ENTITY_TYPE_RESULT, toUserId(message.getUserId()),
                    TASK_PAGE + "?tab=started&result=" + (passed ? "pass" : "refuse") + "&" + processQuery(message), variables,
                    "您提交的“${flowName}”${result}", "您提交的“${flowName}”${result}，可在“我的发起”中查看详情。");
        } else if (MessageTypeEnum.PROCESS_CANCEL.getType().equals(type)) {
            // 撤销：告知还没办理的审批人无需再处理
            List<Long> receivers = sysMessageService.readByEntityUrl(ENTITY_TYPE_TODO, processKeyword(processInstanceId), null);
            Long starterId = toUserId(message.getStartUserId());
            for (Long receiver : receivers) {
                if (receiver.equals(starterId)) {
                    continue;
                }
                send(TEMPLATE_CANCEL, ENTITY_TYPE_CANCEL, receiver, null, variables,
                        "[${starterName}]提交的“${flowName}”已撤销", "[${starterName}]提交的“${flowName}”已撤销，无需再处理。");
            }
        }
    }

    private void send(long templateId, int entityType, Long receiverId, String url, Map<String, String> variables,
                      String defaultTitle, String defaultContent) {
        if (receiverId == null) {
            return;
        }
        MessageSaveReqDTO dto = new MessageSaveReqDTO();
        dto.setSenderId(1L);
        dto.setReceiverId(receiverId);
        dto.setEntityType(entityType);
        dto.setEntityUrl(url);
        sysMessageService.sendByTemplate(templateId, dto, variables, defaultTitle, defaultContent);
    }

    private static Long toUserId(String userId) {
        try {
            return StrUtil.isBlank(userId) ? null : Long.valueOf(userId.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** 跳转地址中的流程参数：流程 id 在前，流程实例 id 固定放在最后 */
    private static String processQuery(MessageDto message) {
        return "flowId=" + StrUtil.nullToEmpty(message.getFlowId()) + "&" + processKeyword(message.getProcessInstanceId());
    }

    /** 跳转地址中流程实例参数的匹配关键字 */
    public static String processKeyword(String processInstanceId) {
        return "processInstanceId=" + processInstanceId;
    }

    /** 跳转地址中任务参数的匹配关键字 */
    public static String taskKeyword(String taskId) {
        return "taskId=" + taskId + "&";
    }
}
