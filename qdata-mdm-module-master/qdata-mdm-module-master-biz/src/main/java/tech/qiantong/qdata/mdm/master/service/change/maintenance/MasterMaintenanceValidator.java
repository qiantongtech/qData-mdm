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
import tech.qiantong.qdata.mdm.common.core.domain.entity.SysUser;
import tech.qiantong.qdata.mdm.common.exception.ServiceException;
import tech.qiantong.qdata.mdm.master.api.instance.dto.MasterFieldRespDTO;
import tech.qiantong.qdata.mdm.master.api.instance.dto.MasterModelRespDTO;
import tech.qiantong.qdata.mdm.master.dal.repository.data.MasterDataConnectionProvider.RequestContext;
import tech.qiantong.qdata.mdm.master.dal.repository.data.MasterDataConnectionProvider.TableAccess;
import tech.qiantong.qdata.mdm.master.dal.repository.data.MasterDataQueryRepository;
import tech.qiantong.qdata.mdm.master.service.data.IMasterDataMetadataService;
import tech.qiantong.qdata.mdm.master.util.MasterFieldValueValidator;
import tech.qiantong.qdata.mdm.master.util.MasterLifecycleRules;
import tech.qiantong.qdata.mdm.master.util.MasterPublishedModelUtils;
import tech.qiantong.qdata.mdm.model.base.dto.ModelPublishedColumnRespDTO;
import tech.qiantong.qdata.mdm.model.base.dto.ModelPublishedRespDTO;
import tech.qiantong.qdata.mdm.model.base.dto.ModelPublishedStructureRespDTO;
import tech.qiantong.qdata.mdm.model.service.base.service.ModelPublishedApi;
import tech.qiantong.qdata.mdm.security.web.service.SysPermissionService;
import tech.qiantong.qdata.mdm.system.service.ISysUserService;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 新增、修改共用的字段校验与执行权限复核。
 */
@Component
@RequiredArgsConstructor
public class MasterMaintenanceValidator {
    private final ModelPublishedApi modelPublishedApi;
    private final IMasterDataMetadataService metadataService;
    private final MasterDataQueryRepository repository;
    private final ISysUserService userService;
    private final SysPermissionService permissionService;

    /**
     * 按已发布模型检查申请人及提交的业务字段，菜单权限由 validateApplicant 复核。
     */
    public void validateDataPermission(Long applicantId, MasterModelRespDTO model, String operation, Set<String> fields) {
        Map<String, String> errors = dataPermissionErrors(applicantId, model, operation, fields);
        if (!errors.isEmpty()) throw new ServiceException(errors.values().iterator().next());
    }

    public Map<String, String> dataPermissionErrors(Long applicantId, MasterModelRespDTO model, String operation, Set<String> fields) {
        Map<String, String> errors = new LinkedHashMap<>();
        SysUser user = userService.selectUserById(applicantId);
        if (user == null) {
            errors.put("permission", "维护申请人不存在");
            return errors;
        }
        if (permissionService.getMenuPermission(user).contains("*:*:*")) return errors;
        for (String code : fields) {
            if (isAllowedCategorySystemValue(model, code)) continue;
            MasterFieldRespDTO field = model.getFields().stream().filter(value -> code.equals(value.getCode()))
                    .findFirst().orElse(null);
            if (field == null) {
                errors.put(code, "申请包含未发布业务字段：" + code);
                continue;
            }
        }
        return errors;
    }

    /** 提交和审批通过后实际执行时均复核开源版的状态操作权限。 */
    public void validateStatusPermission(Long applicantId, String action) {
        if (!MasterLifecycleRules.isAction(action)) throw new ServiceException("状态操作无效");
        requireMenuPermission(applicantPermissions(applicantId), "master:instance:status");
    }

    /**
     * 按申请单类型复核；导入明细的新增、修改统一校验 BATCH_IMPORT 菜单权限。
     */
    public void validateApplicant(Long applicantId, String operation) {
        String required;
        switch (operation == null ? "" : operation) {
            case "CREATE":
            case "COPY":
                required = "master:instance:add";
                break;
            case "UPDATE":
            case "BATCH_UPDATE":
                required = "master:instance:edit";
                break;
            case "BATCH_IMPORT":
                required = "master:instance:import";
                break;
            case "STATUS_CHANGE":
            case "BATCH_STATUS":
            case "FREEZE":
            case "UNFREEZE":
            case "INVALIDATE":
            case "RECOVER":
            case "ARCHIVE":
                required = "master:instance:status";
                break;
            default:
                required = null;
        }
        requireMenuPermission(applicantPermissions(applicantId), required);
    }

    private Set<String> applicantPermissions(Long applicantId) {
        if (applicantId == null || applicantId <= 0) {
            throw new ServiceException("维护申请缺少申请人");
        }
        SysUser user = userService.selectUserById(applicantId);
        if (user == null || !"0".equals(user.getStatus()) || !"0".equals(user.getDelFlag())) {
            throw new ServiceException("维护申请人不存在或已停用");
        }
        return permissionService.getMenuPermission(user);
    }

    private void requireMenuPermission(Set<String> permissions, String required) {
        if (required == null || (!permissions.contains("*:*:*") && !permissions.contains(required))) {
            throw new ServiceException("申请人已无主数据维护权限");
        }
    }

    public Map<String, String> withDefaults(MasterModelRespDTO model, Map<String, String> submitted) {
        Map<String, String> values = submitted == null ? new LinkedHashMap<>() : new LinkedHashMap<>(submitted);
        for (MasterFieldRespDTO field : model.getFields()) {
            if (!"SYSTEM".equalsIgnoreCase(field.getCategory()) && !values.containsKey(field.getCode())
                    && field.getDefaultValue() != null) {
                values.put(field.getCode(), field.getDefaultValue());
            }
        }
        return values;
    }

    /**
     * 新增表单只接受自动编码字段之外的默认值和用户输入。
     */
    public Map<String, String> withDefaultsForCreate(MasterModelRespDTO model, Map<String, String> submitted) {
        Set<String> automaticFields = automaticFieldCodes(model);
        Map<String, String> values = submitted == null ? new LinkedHashMap<>() : new LinkedHashMap<>(submitted);
        values.keySet().removeIf(code -> code != null && automaticFields.contains(code.toUpperCase(Locale.ROOT)));
        for (MasterFieldRespDTO field : model.getFields()) {
            if (!"SYSTEM".equalsIgnoreCase(field.getCategory()) && field.getCode() != null
                    && !automaticFields.contains(field.getCode().toUpperCase(Locale.ROOT))
                    && !values.containsKey(field.getCode()) && field.getDefaultValue() != null) {
                values.put(field.getCode(), field.getDefaultValue());
            }
        }
        return values;
    }

    /**
     * 返回当前成功发布版本中由编码方案维护的字段编码（统一大写）。
     */
    public Set<String> automaticFieldCodes(MasterModelRespDTO model) {
        return automaticFieldCodes(requireStructure(model));
    }

    /**
     * 核对模型、发布实例和版本三者是否一致，避免用新版字段规则校验旧申请。
     *
     * @return 供同一批次复用的正式发布结构
     */
    public ModelPublishedStructureRespDTO requireStructure(MasterModelRespDTO model) {
        ModelPublishedStructureRespDTO structure = modelPublishedApi.getPublishedModelStructure(model.getModelId());
        if (structure == null || !Objects.equals(model.getModelId(), structure.getModelId())
                || !Objects.equals(model.getInstanceId(), structure.getInstanceId())
                || !Objects.equals(model.getModelVersionId(), structure.getVersionId())) {
            throw new ServiceException("维护申请与当前成功发布版本不一致");
        }
        return structure;
    }

    /**
     * 从已校验的发布结构中提取自动编码字段，统一转大写以匹配导入表头和批量编辑字段。
     */
    public Set<String> automaticFieldCodes(ModelPublishedStructureRespDTO structure) {
        return structure.getFields().stream()
                .filter(field -> "AUTOMATIC".equalsIgnoreCase(field.getEncodingMode()))
                .filter(field -> field.getCode() != null)
                .map(field -> field.getCode().toUpperCase(Locale.ROOT))
                .collect(Collectors.toSet());
    }

    /**
     * 校验单条记录的业务字段。修改时以记录 ID 排除自身的唯一值冲突。
     */
    public Map<String, String> validate(MasterModelRespDTO model, Map<String, String> values, Long recordId) {
        return validate(model, values, recordId, false);
    }

    /**
     * 在自动编码尚未生成的新增预校验阶段，可暂时允许自动编码为空。
     */
    public Map<String, String> validate(MasterModelRespDTO model, Map<String, String> values, Long recordId,
                                        boolean allowUnassignedAutomatic) {
        return validate(model, values, recordId, allowUnassignedAutomatic, false);
    }

    /**
     * 回调只能处置已经确认的字段错误；元数据/关联查询异常交由发件箱重试。
     */
    public Map<String, String> validateCreateValues(Long instanceId, Map<String, String> values) {
        MasterModelRespDTO model = metadataService.getModel(instanceId);
        return validate(model, withDefaultsForCreate(model, values), null, true, true);
    }

    /**
     * 将单条校验转换为单行输入。新增时记录 ID 为 null，关联查询异常按调用场景抛出或记入字段错误。
     */
    private Map<String, String> validate(MasterModelRespDTO model, Map<String, String> values, Long recordId,
                                         boolean allowUnassignedAutomatic, boolean propagateRelationFailure) {
        return validateRows(model, requireStructure(model), Collections.singletonMap(recordId, values),
                allowUnassignedAutomatic, propagateRelationFailure, null).get(recordId);
    }

    /**
     * 批量修改与单条校验共用字段规则，仅将库内检查按字段合并。
     */
    public Map<Long, Map<String, String>> validateUpdates(MasterModelRespDTO model,
                                                          ModelPublishedStructureRespDTO structure, Map<Long, Map<String, String>> rows, RequestContext context) {
        return validateRows(model, structure, rows, false, false, Objects.requireNonNull(context));
    }

    /**
     * 按列校验一批记录：先转换字段类型，再检查唯一性、参考数据和关联节点。
     * 失败的值不再进入后续检查，避免覆盖更具体的错误。
     *
     * @param model 当前发布实例的模型、业务字段和物理列映射
     * @param structure 与当前模型版本匹配的发布结构，提供编码和关联配置
     * @param rows 记录 ID 到整行候选值的映射，新增单行允许使用 null 作为键
     * @param allowUnassignedAutomatic 是否允许新增记录暂时缺少自动编码
     * @param propagateRelationFailure 是否直接抛出关联查询异常，而不是记录为字段错误
     * @param context 批量查询共用的请求上下文；单条校验时为空
     * @return 按记录 ID、字段编码索引的错误，校验成功的记录保留空错误表
     */
    private Map<Long, Map<String, String>> validateRows(MasterModelRespDTO model,
                                                        ModelPublishedStructureRespDTO structure, Map<Long, Map<String, String>> rows,
                                                        boolean allowUnassignedAutomatic, boolean propagateRelationFailure, RequestContext context) {
        Map<String, ModelPublishedColumnRespDTO> definitions = structure.getFields().stream()
                .filter(field -> field.getCode() != null)
                .collect(Collectors.toMap(field -> field.getCode().toUpperCase(Locale.ROOT), field -> field));
        Map<String, MasterFieldRespDTO> business = model.getFields().stream()
                .filter(field -> !"SYSTEM".equalsIgnoreCase(field.getCategory()))
                .collect(Collectors.toMap(field -> field.getCode().toUpperCase(Locale.ROOT), field -> field));
        Map<Long, Map<String, String>> errors = new LinkedHashMap<>();
        rows.forEach((id, values) -> {
            Map<String, String> rowErrors = new LinkedHashMap<>();
            errors.put(id, rowErrors);
            for (String code : values.keySet()) {
                if (code == null) continue;
                String normalized = code.toUpperCase(Locale.ROOT);
                if (!business.containsKey(normalized) && !isAllowedCategorySystemValue(model, normalized)) {
                    rowErrors.put(code, "包含当前模型未配置的业务字段");
                }
            }
        });
        Map<Long, MasterModelRespDTO> relatedModels = new HashMap<>();
        TableAccess main = context == null ? null : table(context, model);
        // 按字段收集通过类型校验的值，后续可按列批量检查唯一性和关联关系，避免逐行查库。
        for (MasterFieldRespDTO field : model.getFields()) {
            String code = field.getCode();
            if (code == null || !business.containsKey(code.toUpperCase(Locale.ROOT))) continue;
            ModelPublishedColumnRespDTO definition = definitions.get(code.toUpperCase(Locale.ROOT));
            if (definition == null) throw new ServiceException("维护字段缺少发布配置：" + code);
            Map<Long, Object> typed = new LinkedHashMap<>();
            rows.forEach((id, values) -> {
                Object value = validateValue(field, definition, values.get(code),
                        id == null && allowUnassignedAutomatic, errors.get(id));
                if (value != null) typed.put(id, value);
            });
            if (typed.isEmpty()) continue;
            if (Boolean.TRUE.equals(field.getUnique())) {
                Set<Long> conflicts;
                if (main != null) {
                    conflicts = repository.findUniqueConflicts(main, code, typed);
                } else {
                    Map.Entry<Long, Object> single = typed.entrySet().iterator().next();
                    conflicts = repository.countByColumn(model.getDatasourceId(), MaintenanceData.table(model),
                            code, single.getValue(), single.getKey(), model.getColumnMappings()) > 0
                            ? Collections.singleton(single.getKey()) : Collections.emptySet();
                }
                // 从后续校验中移除已冲突的值，避免把唯一性错误覆盖成参考数据或关联错误。
                for (Long id : conflicts) {
                    errors.get(id).put(code, field.getName() + "已存在");
                    typed.remove(id);
                }
            }
            if (definition.getDictTypeId() != null) {
                Set<String> options = structure.getReferenceItems().stream()
                        .filter(item -> definition.getDictTypeId().equals(item.getTypeId())
                                && Boolean.TRUE.equals(item.getValidFlag()) && !Boolean.TRUE.equals(item.getDelFlag()))
                        .map(item -> item.getCode()).collect(Collectors.toSet());
                // 参考数据按提交的原始编码匹配，不能用类型转换后的值替代带前导零的编码。
                typed.keySet().removeIf(id -> {
                    if (options.contains(rows.get(id).get(code))) return false;
                    errors.get(id).put(code, field.getName() + "请选择有效的参考数据");
                    return true;
                });
            }
            if (!typed.isEmpty() && ("RELATION".equalsIgnoreCase(field.getCategory())
                    || "CLASS".equalsIgnoreCase(field.getCategory()))) {
                try {
                    Set<Object> valid;
                    if (context == null) {
                        Object value = typed.values().iterator().next();
                        valid = validRelation(definition, value) ? Collections.singleton(value) : Collections.emptySet();
                    } else {
                        // 相同关联值只查一次，仍按每条记录的 ID 回填错误，保留逐行校验结果。
                        valid = validRelations(context, relatedModels, definition, new LinkedHashSet<>(typed.values()));
                    }
                    typed.forEach((id, value) -> {
                        if (!valid.contains(value))
                            errors.get(id).put(code, field.getName() + "关联数据不存在、已停用或不符合节点规则");
                    });
                } catch (ServiceException ex) {
                    if (propagateRelationFailure) throw ex;
                    typed.keySet().forEach(id -> errors.get(id).put(code, field.getName() + "关联数据校验失败：" + ex.getMessage()));
                }
            }
        }
        return errors;
    }

    /**
     * 校验必填、长度和精度，将非空合法值转换为数据库比较所需的类型。
     *
     * @param field 业务字段的必填、类型、长度和精度约束
     * @param definition 对应的发布字段定义，提供自动编码方式
     * @param raw 表单或导入文件中尚未转换的字段值
     * @param allowUnassignedAutomatic 新增预校验时是否允许自动编码字段留空
     * @param errors 当前行的字段错误，校验失败时写入
     * @return 转换后的值；空值或校验失败时返回 null，跳过后续数据库校验
     */
    private Object validateValue(MasterFieldRespDTO field, ModelPublishedColumnRespDTO definition,
                                 String raw, boolean allowUnassignedAutomatic, Map<String, String> errors) {
        String code = field.getCode();
        if (raw == null || raw.trim().isEmpty()) {
            if (allowUnassignedAutomatic && "AUTOMATIC".equalsIgnoreCase(definition.getEncodingMode())) return null;
            if (Boolean.TRUE.equals(field.getRequired()) || Boolean.TRUE.equals(field.getNameField())) {
                errors.put(code, field.getName() + "不能为空");
            }
            return null;
        }
        if (raw.length() > 65535 || !MasterFieldValueValidator.valid(field.getDataType(), raw,
                field.getDataLength(), field.getDataScale())) {
            errors.put(code, field.getName() + "不符合模型字段类型、长度或精度");
            return null;
        }
        try {
            return MaintenanceData.convert(raw, field.getDataType());
        } catch (ServiceException ex) {
            errors.put(code, field.getName() + "不符合模型字段类型");
            return null;
        }
    }

    /**
     * 在本次请求内按模型发布配置绑定物理表及列映射，供同批字段查询复用。
     */
    private TableAccess table(RequestContext context, MasterModelRespDTO model) {
        return context.forTable(model.getDatasourceId(), MaintenanceData.table(model), model.getColumnMappings());
    }

    /**
     * 按目标模型批量核验去重后的关联值。分类字段还要求目标是分类模型，并按节点规则决定是否只允许叶子。
     *
     * @return 可以写入当前字段的关联值集合，不包含找不到目标列的值
     */
    private Set<Object> validRelations(RequestContext context, Map<Long, MasterModelRespDTO> models,
                                       ModelPublishedColumnRespDTO field, Set<Object> values) {
        if (field.getRelatedModelId() == null || field.getRelatedCode() == null) return Collections.emptySet();
        MasterModelRespDTO related = models.computeIfAbsent(field.getRelatedModelId(), this::relatedModel);
        String code = field.getRelatedCode().toUpperCase(Locale.ROOT);
        if (!related.getColumnMappings().containsKey(code)) return Collections.emptySet();
        boolean classification = "CLASS".equalsIgnoreCase(field.getColumnCategory());
        if (classification && !"CATEGORY".equalsIgnoreCase(related.getModelType())) return Collections.emptySet();
        boolean leaf = classification && "LEAF".equalsIgnoreCase(field.getNodeRule());
        return repository.validReferenceValues(table(context, related), code, values, leaf);
    }

    /**
     * 分类父级属于系统关系字段，不参与业务字段值校验，但执行前必须重新确认其有效性。
     */
    public void validateCategoryParent(MasterModelRespDTO model, String parentId) {
        if (!"CATEGORY".equalsIgnoreCase(model.getModelType())) return;
        if (model.getColumnMappings() == null || !model.getColumnMappings().containsKey("CATEGORY_ID"))
            throw new ServiceException("分类模型父级字段绑定不完整");
        if (parentId == null || parentId.trim().isEmpty()) return;
        long id;
        try {
            id = Long.parseLong(parentId.trim());
        } catch (NumberFormatException ex) {
            throw new ServiceException("父级节点ID格式无效");
        }
        if (id <= 0) throw new ServiceException("父级节点ID格式无效");
        long count = repository.countActiveByColumn(model.getDatasourceId(), MaintenanceData.table(model),
                "ID", id, model.getColumnMappings());
        if (count == 0) throw new ServiceException("父级节点不存在或不是生效状态");
        if (count > 1) throw new ServiceException("父级节点ID存在重复数据");
    }

    /**
     * 分类模型的父级 ID 单独校验，不按未定义的业务字段报错。
     */
    private boolean isAllowedCategorySystemValue(MasterModelRespDTO model, String code) {
        return "CATEGORY".equalsIgnoreCase(model.getModelType()) && "CATEGORY_ID".equals(code);
    }

    /**
     * 通过目标模型当前成功发布的实例加载关联字段配置，不读取尚未发布的模型定义。
     */
    private MasterModelRespDTO relatedModel(Long modelId) {
        ModelPublishedRespDTO published = modelPublishedApi.getPublishedModel(modelId);
        MasterPublishedModelUtils.requirePublication(published, modelId, null, null);
        return metadataService.getModel(published.getInstanceId(), modelId);
    }

    /**
     * 单条校验要求关联值唯一命中生效记录；分类字段还需满足目标模型类型和节点规则。
     */
    private boolean validRelation(ModelPublishedColumnRespDTO field, Object value) {
        if (field.getRelatedModelId() == null || field.getRelatedCode() == null) {
            return false;
        }
        MasterModelRespDTO related = relatedModel(field.getRelatedModelId());
        String code = field.getRelatedCode().toUpperCase(Locale.ROOT);
        if (!related.getColumnMappings().containsKey(code)) {
            return false;
        }
        String table = MaintenanceData.table(related);
        if (repository.countActiveByColumn(related.getDatasourceId(), table, code, value, related.getColumnMappings()) != 1) {
            return false;
        }
        if ("CLASS".equalsIgnoreCase(field.getColumnCategory())) {
            if (!"CATEGORY".equalsIgnoreCase(related.getModelType())) {
                return false;
            }
            if ("LEAF".equalsIgnoreCase(field.getNodeRule())) {
                List<Long> ids = repository.selectIdsByColumn(related.getDatasourceId(), table, code, value, related.getColumnMappings());
                return ids.size() == 1 && repository.selectIdsByColumn(related.getDatasourceId(), table,
                        "CATEGORY_ID", ids.get(0), related.getColumnMappings()).isEmpty();
            }
        }
        return true;
    }
}
