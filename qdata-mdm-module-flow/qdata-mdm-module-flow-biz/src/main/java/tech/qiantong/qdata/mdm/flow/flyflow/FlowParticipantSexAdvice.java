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

import cc.flyflow.biz.vo.NodeFormatResultVo;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.common.dto.R;
import cc.flyflow.web.controller.BaseController;
import org.springframework.beans.BeanUtils;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;
import tech.qiantong.qdata.mdm.common.core.domain.entity.SysUser;
import tech.qiantong.qdata.mdm.system.mapper.SysUserMapper;

import java.util.*;

@RestControllerAdvice(assignableTypes = BaseController.class)
public class FlowParticipantSexAdvice implements ResponseBodyAdvice<Object> {

    private final SysUserMapper userMapper;

    public FlowParticipantSexAdvice(SysUserMapper userMapper) {
        this.userMapper = userMapper;
    }

    private static void collectUserIds(List<NodeShowVo> nodes, Set<String> userIds) {
        if (nodes == null) {
            return;
        }
        for (NodeShowVo node : nodes) {
            if (node.getUserVoList() != null) {
                node.getUserVoList().forEach(user -> {
                    if (user != null) collectUserId(user.getId(), userIds);
                });
            }
            if (node.getApproveDescList() != null) {
                node.getApproveDescList().forEach(comment -> {
                    if (comment != null && comment.getUser() != null) collectUserId(comment.getUser().getId(), userIds);
                });
            }
            collectUserIds(node.getBranch(), userIds);
            collectUserIds(node.getChildren(), userIds);
        }
    }

    private static void collectUserId(String id, Set<String> userIds) {
        if (id != null && id.matches("[1-9][0-9]{0,18}")) {
            try {
                Long.parseLong(id);
                userIds.add(id);
            } catch (NumberFormatException ignored) {
                // 非系统用户 ID。
            }
        }
    }

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return returnType.getMethod() != null && "formatStartNodeShow".equals(returnType.getMethod().getName());
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType contentType,
                                  Class<? extends HttpMessageConverter<?>> converterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        if (!(body instanceof R<?>) || !(request instanceof ServletServerHttpRequest)
                || !"true".equals(((ServletServerHttpRequest) request).getServletRequest()
                .getParameter("includeParticipantSex"))) {
            return body;
        }
        R<?> result = (R<?>) body;
        if (!result.isOk() || !(result.getData() instanceof NodeFormatResultVo)) {
            return body;
        }

        NodeFormatResultVo nodes = (NodeFormatResultVo) result.getData();
        Set<String> userIds = new LinkedHashSet<>();
        collectUserIds(nodes.getProcessNodeShowDtoList(), userIds);
        Map<String, String> participantSex = new LinkedHashMap<>();
        for (String userId : userIds) {
            SysUser user = userMapper.selectUserById(Long.valueOf(userId));
            if (user != null && user.getSex() != null) {
                participantSex.put(userId, user.getSex());
            }
        }

        PreviewResult preview = new PreviewResult(participantSex);
        BeanUtils.copyProperties(nodes, preview);
        R<PreviewResult> enriched = new R<>();
        BeanUtils.copyProperties(result, enriched, "data");
        enriched.setData(preview);
        return enriched;
    }

    public static class PreviewResult extends NodeFormatResultVo {
        private final Map<String, String> participantSex;

        PreviewResult(Map<String, String> participantSex) {
            this.participantSex = participantSex;
        }

        public Map<String, String> getParticipantSex() {
            return participantSex;
        }
    }
}
