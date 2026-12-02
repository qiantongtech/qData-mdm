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

package tech.qiantong.qdata.mdm.system.controller.admin.monitor.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.mdm.common.core.page.PageParam;

/**
 * 容器管理-服务器配置 Request VO 对象 CONTAINER_SERVER
 *
 * @author CHAOS
 * @date 2025-09-02
 */
@Schema(description = "容器管理-服务器配置 Request VO")
@Data
public class ContainerServerPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
    @Schema(description = "id", example = "")
    private Long id;

    @Schema(description = "服务器名称", example = "")
    private String serverName;

    @Schema(description = "服务器地址", example = "")
    private String sshHost;

    @Schema(description = "SSH端口号", example = "")
    private Integer sshPort;

    @Schema(description = "用户名", example = "")
    private String userName;

    @Schema(description = "状态", example = "")
    private String serverStatus;

}
