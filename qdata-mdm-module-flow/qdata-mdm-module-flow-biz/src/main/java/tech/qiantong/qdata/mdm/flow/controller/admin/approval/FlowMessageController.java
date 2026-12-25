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

package tech.qiantong.qdata.mdm.flow.controller.admin.approval;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.flowable.engine.TaskService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tech.qiantong.qdata.mdm.common.core.controller.BaseController;
import tech.qiantong.qdata.mdm.common.core.domain.CommonResult;
import tech.qiantong.qdata.mdm.flow.flyflow.FlowMessageNotifier;
import tech.qiantong.qdata.mdm.system.service.ISysMessageService;

import javax.annotation.Resource;
import javax.validation.constraints.Pattern;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;

/**
 * 流程提醒：当前用户的未读提醒数量，以及进入页签、办理任务后的已读处理。
 *
 * @author qdata
 */
@Tag(name = "流程提醒")
@RestController
@RequestMapping("/flow/message")
@Validated
public class FlowMessageController extends BaseController {

    /** 待办提醒跳转地址中的任务 id */
    private static final java.util.regex.Pattern TASK_ID_IN_URL = java.util.regex.Pattern.compile("[?&]taskId=([A-Za-z0-9-]{1,64})&");

    @Resource
    private ISysMessageService sysMessageService;
    @Resource
    private TaskService taskService;

    @Operation(summary = "当前用户各页签的未读提醒数")
    @GetMapping("/unread")
    public CommonResult<Map<String, Long>> unread() {
        Map<Integer, Long> counts = sysMessageService.countUnreadByEntityType(getUserId(),
                Arrays.asList(FlowMessageNotifier.ENTITY_TYPE_CC, FlowMessageNotifier.ENTITY_TYPE_RESULT));
        Map<String, Long> result = new HashMap<>();
        result.put("cc", counts.getOrDefault(FlowMessageNotifier.ENTITY_TYPE_CC, 0L));
        result.put("started", counts.getOrDefault(FlowMessageNotifier.ENTITY_TYPE_RESULT, 0L));
        return CommonResult.success(result);
    }

    @Operation(summary = "进入页签后，把该页签的提醒置为已读")
    @PostMapping("/read")
    public CommonResult<Boolean> read(@RequestParam @Pattern(regexp = "cc|started") String tab) {
        int entityType = "cc".equals(tab) ? FlowMessageNotifier.ENTITY_TYPE_CC : FlowMessageNotifier.ENTITY_TYPE_RESULT;
        sysMessageService.readByEntityUrl(entityType, null, getUserId());
        return CommonResult.success(true);
    }

    @Operation(summary = "把当前用户已不存在的任务（已办理、被他人办理、流程已结束）的待办提醒置为已读")
    @PostMapping("/sync-todo")
    public CommonResult<Boolean> syncTodo() {
        Long userId = getUserId();
        for (String url : sysMessageService.listUnreadEntityUrls(userId, FlowMessageNotifier.ENTITY_TYPE_TODO)) {
            Matcher matcher = TASK_ID_IN_URL.matcher(url);
            if (!matcher.find()) {
                continue;
            }
            String taskId = matcher.group(1);
            if (taskService.createTaskQuery().taskId(taskId).count() == 0) {
                sysMessageService.readByEntityUrl(FlowMessageNotifier.ENTITY_TYPE_TODO, FlowMessageNotifier.taskKeyword(taskId), userId);
            }
        }
        return CommonResult.success(true);
    }
}
