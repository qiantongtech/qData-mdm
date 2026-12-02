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

package tech.qiantong.qdata.mdm.model.enums.materialization;

/** 整批DDL的业务库事务阶段，与平台发布状态分开保存，避免把事务内效果当作已提交。 */
public enum ModelDdlTransactionStatus {
    /** 没有使用事务型DDL，沿用逐条执行及安全补偿。 */
    NONE,
    /** 已开始业务库事务，SQL效果尚未提交。 */
    ACTIVE,
    /** 已保存提交意图；中断后不能假定提交成功或回滚成功。 */
    COMMITTING,
    /** 业务库提交已明确完成，仍需平台正式保存。 */
    COMMITTED,
    /** 正在回滚；中断后保留未知，不执行逆向删除SQL。 */
    ROLLING_BACK,
    /** 回滚正常返回且原物理结构已重新核验。 */
    ROLLED_BACK
}
