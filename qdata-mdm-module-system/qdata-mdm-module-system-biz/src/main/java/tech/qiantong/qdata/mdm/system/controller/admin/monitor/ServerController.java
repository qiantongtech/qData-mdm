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

package tech.qiantong.qdata.mdm.system.controller.admin.monitor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.qiantong.qdata.mdm.common.core.domain.AjaxResult;
import tech.qiantong.qdata.mdm.config.web.domain.Server;
import tech.qiantong.qdata.mdm.system.service.monitor.IResourceServerService;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 服务器监控
 *
 * @author qdata
 */
@RestController
@RequestMapping("/monitor/server")
public class ServerController
{
    @Resource
    private IResourceServerService  resourceServerService;
    @PreAuthorize("@ss.hasPermi('monitor:server:list')")
    @GetMapping()
    public AjaxResult getInfo() throws Exception
    {
        Server server = new Server();
        server.copyTo();
        return AjaxResult.success(server);
    }

//    @PreAuthorize("@ss.hasPermi('monitor:server:list')")

    /**
     * 资源监控后端,目前暂定DS\SPARK\FLINK\MQ
     * @return
     */
    @GetMapping("/resource")
    public AjaxResult getResource()
    {
        Map<String, Object> map = resourceServerService.resourceResult();
        return AjaxResult.success(map);
    }
}
