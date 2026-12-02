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

package tech.qiantong.qdata.mdm.ingest.mapping;

import tech.qiantong.qdata.mdm.common.exception.ServiceException;

/**
 * 数据接入字段的单项处理规则。
 *
 * <p>由 {@link FieldProcessors} 根据映射配置创建，支持去空格、空值替换、固定值、
 * 值映射、日期处理及配置指定的类型转换等操作。
 * {@link FieldMappingPlan} 将本规则与来源取值、目标模型转换组合为完整的字段映射流程，
 * 最终模型类型及约束由后续 {@link TypeConverter} 校验。</p>
 *
 * @author chentangwen
 */
@FunctionalInterface
public interface FieldProcessor {

    /**
     * 按已配置的单项规则处理字段值。
     *
     * <p>输入和输出均可为 {@code null}，空值的保留、替换或拒绝由具体规则决定。
     * 返回值的类型可以与输入不同；固定值规则可忽略输入，直接返回预先计算的值。</p>
     *
     * @param value 待处理的字段值，可以为 {@code null}
     * @return 处理后的字段值，可以为 {@code null}，不保证与输入类型一致
     * @throws ServiceException 字段值不符合当前规则要求或规则中的类型转换失败时抛出
     */
    Object process(Object value);
}
