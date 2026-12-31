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

package tech.qiantong.qdata.mdm.master.service.change.maintenance;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tech.qiantong.qdata.mdm.common.constant.HttpStatus;
import tech.qiantong.qdata.mdm.common.exception.ServiceException;
import tech.qiantong.qdata.mdm.master.api.instance.dto.MasterFieldRespDTO;
import tech.qiantong.qdata.mdm.master.api.instance.dto.MasterModelRespDTO;
import tech.qiantong.qdata.mdm.master.dal.dataobject.change.MasterChangeRequestDO;
import tech.qiantong.qdata.mdm.master.dal.dataobject.change.MasterChangeRequestItemDO;
import tech.qiantong.qdata.mdm.master.dal.dataobject.change.MasterExecuteTaskDO;
import tech.qiantong.qdata.mdm.master.dal.repository.data.MasterDataQueryRepository;
import tech.qiantong.qdata.mdm.master.dal.repository.data.maintenance.RecordMutation;
import tech.qiantong.qdata.mdm.master.service.data.IMasterSubmodelService;

import java.sql.Timestamp;
import java.util.*;

/** 普通及分类模型新增；主子数据沿用同一目标库事务。 */
@Component
@RequiredArgsConstructor
public class CreateMasterStrategy implements MaintenanceStrategy {
    private final MasterDataQueryRepository repository;
    private final MasterMaintenanceValidator validator;
    private final IMasterSubmodelService submodelService;

    @Override
    public String changeType() {
        return "CREATE";
    }

    @Override
    public MaintenanceResult execute(MasterExecuteTaskDO task, MasterChangeRequestDO request,
            MasterChangeRequestItemDO item, MasterModelRespDTO model) {
        MaintenanceWritePlan plan = plan(task, request, item, model);
        RecordMutation mutation = plan.getMutation();
        Long recordId = repository.insertRecordWithChildren(model.getDatasourceId(), MaintenanceData.table(model),
                mutation.getRecordId(), mutation.getValues(), model.getColumnMappings(), mutation.getChildren());
        if (recordId == null) {
            throw new ServiceException("主数据正式表新增失败");
        }
        return plan.getResult().withRecordId(recordId);
    }

    /** 草稿提交时复核新增字段和子模型。 */
    public void validateDraft(MasterChangeRequestDO request, MasterChangeRequestItemDO item, MasterModelRespDTO model) {
        validateCreateValues(request, item, model, true);
        submodelService.planChanges(model, "CREATE", null, item.getProposedData(), request, null);
    }

    @Override
    public MaintenanceWritePlan plan(MasterExecuteTaskDO task, MasterChangeRequestDO request,
            MasterChangeRequestItemDO item, MasterModelRespDTO model) {
        Long recordId = MaintenanceData.targetRecordId(item.getProposedData());
        Map<String, String> submittedValues = validateCreateValues(request, item, model, false);
        Map<String, Object> after = new LinkedHashMap<>(submittedValues);
        if (request.getSubmitTime() == null) throw new ServiceException("新增申请缺少提交时间");
        Date writeDate = task.getWriteTime() == null ? request.getSubmitTime() : task.getWriteTime();
        Timestamp writeTime = new Timestamp(writeDate.getTime());
        IMasterSubmodelService.WritePlan children = submodelService.planChanges(model, "CREATE", recordId,
                item.getProposedData(), request, writeTime);
        if (!children.getWrites().isEmpty()) {
            after.put("submodelChanges", children.getAfter());
        }
        Map<String, Object> values = new LinkedHashMap<>();
        for (MasterFieldRespDTO field : model.getFields()) {
            if (!"SYSTEM".equalsIgnoreCase(field.getCategory())) {
                values.put(field.getCode(), MaintenanceData.convert(submittedValues.get(field.getCode()), field.getDataType()));
            }
        }
        if ("CATEGORY".equalsIgnoreCase(model.getModelType())) {
            MasterFieldRespDTO parentField = model.getFields().stream()
                    .filter(field -> "CATEGORY_ID".equalsIgnoreCase(field.getCode()))
                    .findFirst().orElse(null);
            String parentType = parentField == null ? "BIGINT" : parentField.getDataType();
            values.put("CATEGORY_ID", MaintenanceData.convert(submittedValues.get("CATEGORY_ID"), parentType));
            after.put("CATEGORY_ID", submittedValues.get("CATEGORY_ID"));
        }
        // 历史待执行申请仍携带预分配 ID；新申请省略 ID，由数据库自增列生成。
        if (recordId != null) values.put("ID", recordId);
        values.put("STATUS", "1");
        systemValue(model, values, "DEL_FLAG", false);
        systemValue(model, values, "DATA_SOURCE", "MERGE".equals(request.getChangeSource()) ? "MERGE" : "MANUAL");
        systemValue(model, values, "CREATED_BY", request.getApplicantName());
        systemValue(model, values, "CREATED_BY_ID", String.valueOf(request.getApplicantId()));
        systemValue(model, values, "UPDATED_BY", request.getApplicantName());
        systemValue(model, values, "UPDATED_BY_ID", String.valueOf(request.getApplicantId()));
        systemValue(model, values, "CREATED_TIME", writeTime);
        systemValue(model, values, "UPDATED_TIME", writeTime);
        RecordMutation mutation = RecordMutation.insert(item.getId(), recordId, values,
                MaintenanceData.json(after), children.getWrites());
        return new MaintenanceWritePlan(new MaintenanceResult(recordId, Collections.emptyMap(), after, "0", "1"), mutation);
    }

    private Map<String, String> validateCreateValues(MasterChangeRequestDO request, MasterChangeRequestItemDO item,
            MasterModelRespDTO model, boolean draft) {
        if (item.getMasterRecordId() != null) {
            throw new ServiceException("新增申请不能指定已有主数据ID");
        }
        if (!draft) {
            validator.validateApplicant(request.getApplicantId(), request.getChangeType());
        }
        Map<String, String> values = MaintenanceData.values(item.getProposedData());
        validator.validateDataPermission(request.getApplicantId(), model, "CREATE", values.keySet());
        String parentId = values.get("CATEGORY_ID");
        // 草稿优先提示字段错误，执行优先确认分类父级仍有效。
        if (!draft) {
            validator.validateCategoryParent(model, parentId);
        }
        Map<String, String> errors = validator.validate(model, values, null);
        if (!errors.isEmpty()) {
            String reason = errors.values().iterator().next();
            if (draft) {
                throw new ServiceException("新增申请校验未通过：" + reason, HttpStatus.WARN);
            }
            throw new ServiceException("新增执行校验未通过：" + reason);
        }
        if (draft) {
            validator.validateCategoryParent(model, parentId);
        }
        return values;
    }

    private void systemValue(MasterModelRespDTO model, Map<String, Object> values, String key, Object value) {
        if (model.getColumnMappings().containsKey(key)) {
            values.put(key, value);
        }
    }

}
