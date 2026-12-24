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

package tech.qiantong.qdata.mdm.flow.service.approval;

import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.stereotype.Component;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalHandler;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 审批处理器注册表：收集所有 {@link ApprovalHandler}，按 bizType 索引，启动时校验不重复。
 * 与具体工作流引擎无关。
 *
 * @author qdata
 */
@Slf4j
@Component
public class ApprovalHandlerRegistry implements SmartInitializingSingleton {

    private final ObjectProvider<ApprovalHandler> provider;

    private volatile Map<String, ApprovalHandler> handlers = Collections.emptyMap();

    public ApprovalHandlerRegistry(ObjectProvider<ApprovalHandler> provider) {
        this.provider = provider;
    }

    @Override
    public void afterSingletonsInstantiated() {
        Map<String, ApprovalHandler> map = new LinkedHashMap<>();
        provider.orderedStream().forEach(h -> {
            if (StrUtil.isBlank(h.bizType())) {
                throw new IllegalStateException("ApprovalHandler 的 bizType 不能为空：" + h.getClass().getName());
            }
            ApprovalHandler old = map.put(h.bizType(), h);
            if (old != null) {
                throw new IllegalStateException(StrUtil.format("bizType [{}] 存在多个 ApprovalHandler：{}、{}",
                        h.bizType(), old.getClass().getName(), h.getClass().getName()));
            }
        });
        handlers = Collections.unmodifiableMap(map);
        log.info("业务审批处理器已注册：{}", handlers.keySet());
    }

    public ApprovalHandler get(String bizType) {
        return handlers.get(bizType);
    }

    public boolean contains(String bizType) {
        return handlers.containsKey(bizType);
    }

    public List<ApprovalHandler> list() {
        return new ArrayList<>(handlers.values());
    }
}
