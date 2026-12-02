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

package tech.qiantong.qdata.mdm.system.core.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 读取yml后端监控配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "monitor")
public class MonitorProperties {

    private DsConfig ds = new DsConfig();
    private RabbitMqConfig rabbitmq = new RabbitMqConfig();
    private SparkConfig spark = new SparkConfig();

    @Data
    public static class DsConfig {
        private String host;
        private String port;
        private String username;
        private String password;
        private Integer timeout;
        private String token;
    }

    @Data
    public static class RabbitMqConfig {
        private String host;
        private int port;
        private String username;
        private String password;
        private Integer  timeout;
    }

    @Data
    public static class SparkConfig {
        private String masterUrl;
        private String masterWebUrl;
        private String mainJar;
        private String mainClass;
        private String allDbMainClass;
        private Integer  timeout;
    }
}