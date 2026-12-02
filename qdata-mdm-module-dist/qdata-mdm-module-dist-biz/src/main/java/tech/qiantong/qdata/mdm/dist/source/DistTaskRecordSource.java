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

package tech.qiantong.qdata.mdm.dist.source;

import java.util.Date;
import java.util.Map;
import tech.qiantong.qdata.mdm.dist.dal.dataobject.task.DistTaskDO;

/** 分发读取入口；模型数据接口接入后由对应实现提供记录。 */
public interface DistTaskRecordSource {
    boolean supports(Long modelId);

    Iterable<Record> read(DistTaskDO task, Date cutoff);

    final class Record {
        private final Long id;
        private final String code;
        private final String name;
        private final Date updateTime;
        private final Map<Long, Object> fields;

        public Record(Long id, String code, String name, Date updateTime, Map<Long, Object> fields) {
            this.id = id;
            this.code = code;
            this.name = name;
            this.updateTime = updateTime;
            this.fields = fields;
        }

        public Long getId() { return id; }
        public String getCode() { return code; }
        public String getName() { return name; }
        public Date getUpdateTime() { return updateTime; }
        public Map<Long, Object> getFields() { return fields; }
    }
}
