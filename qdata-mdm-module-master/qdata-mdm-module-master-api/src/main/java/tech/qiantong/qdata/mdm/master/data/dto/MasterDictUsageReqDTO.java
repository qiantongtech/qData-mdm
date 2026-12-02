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

package tech.qiantong.qdata.mdm.master.data.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/** 一个主模型引用字段中需要统计的参考数据项；表名和列名由 master 根据成功发布信息定位。 */
@Data
public class MasterDictUsageReqDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 已成功发布的普通或分类主模型ID，不是物化实例ID或子模型ID。 */
    private Long modelId;

    /** 该模型引用参考数据的稳定字段ID。 */
    private Long fieldId;

    /** 字段成功发布配置中的参考数据类型ID。 */
    private Long dictTypeId;

    /** 参考数据项的code，不是数据项ID或名称；不能为空或仅含空白，不裁剪字符串编码。 */
    private List<String> itemCodes;
}
