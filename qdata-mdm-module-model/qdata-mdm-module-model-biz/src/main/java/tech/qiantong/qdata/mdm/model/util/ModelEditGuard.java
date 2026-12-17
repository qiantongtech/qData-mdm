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

package tech.qiantong.qdata.mdm.model.util;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import tech.qiantong.qdata.mdm.common.constant.HttpStatus;
import tech.qiantong.qdata.mdm.common.exception.ServiceException;

/** 主数据域、模型目录和参考数据的普通编辑只允许写入已停用的记录。 */
public final class ModelEditGuard {
    private ModelEditGuard() {
    }

    public static <T> int updateIfDisabled(BaseMapper<T> mapper, Long id, T entity, UpdateWrapper<T> update, String label) {
        // 在同一条更新语句中判断数据库状态，避免编辑期间被启用或请求伪造状态。
        int updated = mapper.update(entity, update.eq("id", id).eq("valid_flag", false));
        if (updated == 0 && mapper.selectCount(new QueryWrapper<T>().eq("id", id).eq("valid_flag", true)) > 0) {
            throw new ServiceException(label + "已启用，请先停用后再修改", HttpStatus.WARN);
        }
        return updated;
    }
}
