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

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import tech.qiantong.qdata.mdm.common.core.domain.BaseEntity;

/**
 * 容器管理-服务器配置 创建/修改 Request VO CONTAINER_SERVER
 *
 * @author CHAOS
 * @date 2025-09-02
 */
@Schema(description = "容器管理-服务器配置 Response VO")
@Data
public class ContainerServerSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "服务器名称", example = "")
    @Size(max = 256, message = "服务器名称长度不能超过256个字符")
    @NotBlank(message = "serverName blank")
    private String serverName;

    @Schema(description = "服务器地址", example = "")
    @Size(max = 256, message = "服务器地址长度不能超过256个字符")
    @NotBlank(message = "sshHost blank")
    private String sshHost;

    @Schema(description = "SSH端口号", example = "")
    @NotNull(message = "sshPort null")
    private Integer sshPort;

    @Schema(description = "用户名", example = "")
    @Size(max = 256, message = "用户名长度不能超过256个字符")
    @NotBlank(message = "userName blank")
    private String userName;

    @Schema(description = "密码", example = "")
    @Size(max = 2048, message = "密码长度不能超过256个字符")
    @NotBlank(message = "sshPassword blank")
    private String sshPassword;

    @Schema(description = "状态 0：不启用，1：启用", example = "")
    @Size(max = 1, message = "状态长度不能超过1个字符")
    private String serverStatus;

}
