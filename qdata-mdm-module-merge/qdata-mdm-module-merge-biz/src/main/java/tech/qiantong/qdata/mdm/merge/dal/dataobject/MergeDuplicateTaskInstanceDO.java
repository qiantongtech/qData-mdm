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

package tech.qiantong.qdata.mdm.merge.dal.dataobject;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.qiantong.qdata.mdm.common.core.domain.BaseEntity;

import java.util.Date;

/**
 * 重复检测任务实例
 *
 * @author chentangwen
 * @date 2026-09-22
 */
@Data
@TableName(value = "MERGE_DUPLICATE_TASK_INSTANCE")
@EqualsAndHashCode(callSuper = true)
public class MergeDuplicateTaskInstanceDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long taskId;
    private String instanceNo;
    private Long modelId;
    private Long modelVersionId;
    private String status;
    private Long sourceCount;
    private Long groupCount;
    private Long singleCount;
    private Long historySourceCount;
    private String taskConfigSnapshot;
    private String matchRuleSnapshot;
    private String sourceDataSnapshot;
    private Date sourceSnapshotTime;
    private Date startTime;
    private Date endTime;
    private Long operatorId;
    private String errorMessage;
    /** 执行结束时从 Redis 归档的完整过程日志 JSON。 */
    private String logContent;
    private String validFlag;

    @TableLogic(value = "0", delval = "1")
    private String delFlag;
}
