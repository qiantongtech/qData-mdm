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

package tech.qiantong.qdata.mdm.merge.domain.detect;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;

/**
 * 参与本次检测的编译规则。
 *
 * @author chentangwen
 */
@Data
public class MergeCompiledRuleBO {

    /** 匹配规则编号。 */
    private Long id;

    /** 匹配规则名称。 */
    private String name;

    /** 规则类型，用于从策略注册表选择执行策略。 */
    private String type;

    /** 规则优先级，分数相同时数值较小者优先。 */
    private Long priority;

    /** 原始规则配置 JSON。 */
    private String snapshot;

    /** 整条规则的加权命中百分比阈值。 */
    private int finalThreshold = 100;

    /** 标准化精确匹配使用的显式转换选项。 */
    private List<String> standardOptions = new ArrayList<>();

    /** 按配置顺序编译的字段规则。 */
    private List<MergeMatchFieldBO> fields = new ArrayList<>();
}
