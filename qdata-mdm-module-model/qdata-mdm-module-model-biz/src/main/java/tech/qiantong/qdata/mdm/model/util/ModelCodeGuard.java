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

import org.springframework.dao.DataAccessException;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tech.qiantong.qdata.mdm.common.constant.HttpStatus;
import tech.qiantong.qdata.mdm.common.exception.ServiceException;

import java.util.Locale;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/** 在同一实例内串行执行同类编码的查询和保存，数据库唯一索引覆盖多实例写入。 */
public enum ModelCodeGuard {
    PROJECT("主数据域", "UK_MODEL_PROJECT_CODE"),
    LAYER("模型目录", "UK_MODEL_LAYER_CODE"),
    DICT_TYPE("参考数据集合", "UK_MODEL_DICT_TYPE_CODE"),
    BASE("模型", "UK_MODEL_BASE_CODE");

    private final ReentrantLock lock = new ReentrantLock();
    private final String label;
    private final String indexName;

    ModelCodeGuard(String label, String indexName) {
        this.label = label;
        this.indexName = indexName;
    }

    /** 在第一次读库前调用，锁随当前事务提交或回滚释放。 */
    public void lockTransaction() {
        if (!TransactionSynchronizationManager.isSynchronizationActive() || lock.isHeldByCurrentThread()) return;
        lock.lock();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                lock.unlock();
            }
        });
    }

    public ServiceException duplicateCode(String code) {
        return new ServiceException(label + "“" + code + "”编码已存在", HttpStatus.WARN);
    }

    public <T> T write(String code, Supplier<T> action) {
        return write(action, () -> duplicateCode(code));
    }

    public <T> T write(Supplier<T> action, Supplier<ServiceException> codeConflict) {
        try {
            return action.get();
        } catch (DataAccessException ex) {
            String message = ex.getMostSpecificCause().getMessage();
            if (message != null && message.toUpperCase(Locale.ROOT).contains(indexName)) throw codeConflict.get();
            throw ex;
        }
    }
}
