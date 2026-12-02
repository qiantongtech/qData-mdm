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

package tech.qiantong.qdata.mdm.dist.service.task;

import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.mdm.dist.controller.admin.task.vo.DistTaskFieldMappingSaveReqVO;
import tech.qiantong.qdata.mdm.dist.dal.dataobject.task.DistTaskFieldMappingDO;
/**
 * 分发字段映射Service接口
 *
 * @author qdata
 * @date 2026-10-13
 */
public interface IDistTaskFieldMappingService extends IService<DistTaskFieldMappingDO> {

    /** 校验完整映射列表，并在任务事务中替换该任务的全部已选字段。 */
    void replaceTaskFieldMappings(Long taskId, List<DistTaskFieldMappingSaveReqVO> mappings);
}
