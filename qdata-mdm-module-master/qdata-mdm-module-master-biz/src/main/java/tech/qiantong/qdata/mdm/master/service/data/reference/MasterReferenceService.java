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

package tech.qiantong.qdata.mdm.master.service.data.reference;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.mdm.common.exception.ServiceException;
import tech.qiantong.qdata.mdm.master.api.instance.dto.MasterModelRespDTO;
import tech.qiantong.qdata.mdm.master.controller.admin.data.vo.*;
import tech.qiantong.qdata.mdm.master.dal.repository.data.MasterDataQueryRepository;
import tech.qiantong.qdata.mdm.master.service.change.maintenance.MaintenanceData;
import tech.qiantong.qdata.mdm.master.service.data.IMasterDataMetadataService;
import tech.qiantong.qdata.mdm.master.service.data.navigation.MasterClassificationNavigationService;
import tech.qiantong.qdata.mdm.model.base.dto.ModelPublishedRespDTO;
import tech.qiantong.qdata.mdm.model.service.base.service.ModelPublishedApi;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 导入、导出和列表共用发布配置、分类规则以及编码与名称映射。
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MasterReferenceService {
    private static final int MAX_OPTIONS = 10000;
    private final IMasterDataMetadataService metadataService;
    private final MasterClassificationNavigationService classifications;
    private final ModelPublishedApi publishedApi;
    private final MasterDataQueryRepository repository;

    /**
     * 显示映射只附在列定义上，列表和导入预览直接共用，不包装或替换业务行。
     */
    public void enrich(MasterDataMetadataRespVO metadata) {
        try {
            enrich(metadata.getColumns(), metadataService.getMaintenanceFormConfig(metadata.getInstanceId(),
                    metadata.getModelId(), metadata.getModelVersionId()).getColumns());
        } catch (ServiceException error) {
            metadata.getColumns().forEach(column -> column.setValueLabels(null));
            log.warn("引用字段显示配置不可用，modelId={}：{}", metadata.getModelId(), error.getMessage());
        }
    }

    /**
     * 复用已加载的维护配置，为导入预览补充显示映射。
     */
    public void enrich(MasterMaintenanceFormConfigRespVO config) {
        enrich(config.getColumns(), config.getColumns());
    }

    private void enrich(List<? extends MasterColumnRespVO> columns, List<MasterMaintenanceColumnRespVO> definitions) {
        Map<String, ReferenceValues> choices = load(definitions,
                columns.stream().map(MasterColumnRespVO::getProp).collect(Collectors.toSet()), true);
        columns.forEach(column -> {
            ReferenceValues values = choices.get(column.getProp());
            column.setValueLabels(values == null ? null : values.labels);
        });
    }

    public Map<String, ReferenceValues> load(MasterModelRespDTO model) {
        return load(model, null);
    }

    /**
     * 为申请快照提供显示映射，单个引用字段不可用时保留其原始值。
     */
    public Map<String, Map<String, String>> displayLabels(MasterModelRespDTO model) {
        return displayLabels(model.getInstanceId(), model.getModelId(), model.getModelVersionId());
    }

    /**
     * 合并快照只有模型和版本，不能用新发布版本的选项解释历史编码。
     */
    public Map<String, Map<String, String>> displayLabels(Long modelId, Long modelVersionId) {
        if (modelId == null || modelVersionId == null) return Collections.emptyMap();
        try {
            ModelPublishedRespDTO published = publishedApi.getPublishedModel(modelId);
            if (published != null && modelVersionId.equals(published.getVersionId())) {
                return displayLabels(published.getInstanceId(), modelId, modelVersionId);
            }
        } catch (ServiceException error) {
            log.warn("合并快照引用配置不可用，modelId={}：{}", modelId, error.getMessage());
        }
        return Collections.emptyMap();
    }

    /**
     * 按指定发布实例和版本加载全部引用字段，复制展示映射供审批快照使用，不改动原始编码。
     */
    private Map<String, Map<String, String>> displayLabels(Long instanceId, Long modelId, Long modelVersionId) {
        Map<String, ReferenceValues> choices = load(metadataService.getMaintenanceFormConfig(
                instanceId, modelId, modelVersionId).getColumns(), null, true);
        Map<String, Map<String, String>> labels = new LinkedHashMap<>();
        choices.forEach((code, values) -> labels.put(code, new LinkedHashMap<>(values.labels)));
        return labels;
    }

    /**
     * 按字段编码加载导入导出映射；fields 为 null 时加载全部引用字段。
     */
    public Map<String, ReferenceValues> load(MasterModelRespDTO model, Collection<String> fields) {
        return load(metadataService.getMaintenanceFormConfig(model.getInstanceId(),
                        model.getModelId(), model.getModelVersionId()).getColumns(),
                fields == null ? null : new HashSet<>(fields), false);
    }

    /**
     * 仅显示时允许单个字段失败并回退原值；导入导出遇到配置错误则直接报错。
     */
    private Map<String, ReferenceValues> load(List<MasterMaintenanceColumnRespVO> columns,
                                              Set<String> fields, boolean displayOnly) {
        Map<String, ReferenceValues> result = new LinkedHashMap<>();
        for (MasterMaintenanceColumnRespVO column : columns) {
            if (fields != null && !fields.contains(column.getProp())) continue;
            if (!"CLASS".equalsIgnoreCase(column.getColumnCategory())
                    && !"RELATION".equalsIgnoreCase(column.getColumnCategory())
                    && column.getDictTypeId() == null) continue;
            try {
                result.put(column.getProp(), choices(column));
            } catch (ServiceException error) {
                if (!displayOnly) throw error;
                log.warn("引用字段不可用，field={}，回退原值：{}", column.getProp(), error.getMessage());
            }
        }
        return result;
    }

    /**
     * 按分类、关联或参考数据分别生成选项。分类节点可用于展示路径，但未必允许被选中。
     */
    private ReferenceValues choices(MasterMaintenanceColumnRespVO column) {
        Map<String, String> labels = new LinkedHashMap<>();
        Set<String> selectable = new HashSet<>();
        if ("CLASS".equalsIgnoreCase(column.getColumnCategory())) {
            ModelPublishedRespDTO target = publishedApi.getPublishedModel(column.getRelatedModelId());
            if (target == null) throw new ServiceException("分类目标模型未成功发布：" + column.getLabel());
            MasterClassificationOptionsReqVO request = new MasterClassificationOptionsReqVO();
            request.setModelId(target.getId());
            request.setModelVersionId(target.getVersionId());
            request.setRelatedCode(column.getRelatedCode());
            request.setDisplayCode(column.getDisplayCode());
            request.setNodeRule(column.getNodeRule());
            request.setDisplayMode("FULL_PATH");
            collect(classifications.options(target.getInstanceId(), request).getNodes(), labels, selectable);
        } else if ("RELATION".equalsIgnoreCase(column.getColumnCategory())) {
            return relationChoices(column);
        } else {
            for (MasterMaintenanceColumnRespVO.ReferenceOption option : column.getReferenceOptions()) {
                put(labels, option.getValue(), option.getLabel());
                selectable.add(option.getValue());
            }
        }
        if (labels.size() > MAX_OPTIONS)
            throw new ServiceException("下拉选项超过" + MAX_OPTIONS + "项：" + column.getLabel());
        return new ReferenceValues(labels, selectable);
    }

    private ReferenceValues relationChoices(MasterMaintenanceColumnRespVO column) {
        if (column.getRelatedModelId() == null || column.getRelatedCode() == null || column.getDisplayCode() == null)
            throw new ServiceException("关联字段配置不完整：" + column.getLabel());
        ModelPublishedRespDTO target = publishedApi.getPublishedModel(column.getRelatedModelId());
        if (target == null || target.getInstanceId() == null || target.getVersionId() == null)
            throw new ServiceException("关联模型未成功发布：" + column.getLabel());
        MasterModelRespDTO model = metadataService.getModel(target.getInstanceId(), target.getId());
        if (!target.getVersionId().equals(model.getModelVersionId()))
            throw new ServiceException("关联模型已重新发布，请刷新后重试：" + column.getLabel());
        List<Map<String, Object>> rows = repository.selectReferenceOptions(model.getDatasourceId(),
                MaintenanceData.table(model), model.getColumnMappings(), column.getRelatedCode(),
                column.getDisplayCode(), MAX_OPTIONS);
        if (rows.size() > MAX_OPTIONS)
            throw new ServiceException("关联选项超过" + MAX_OPTIONS + "项：" + column.getLabel());
        Map<String, String> labels = new LinkedHashMap<>();
        Set<String> selectable = new HashSet<>();
        for (Map<String, Object> row : rows) {
            String value = fieldValue(row, column.getRelatedCode());
            String label = fieldValue(row, column.getDisplayCode());
            if (value == null || label == null || labels.putIfAbsent(value, label) != null)
                throw new ServiceException("关联键为空或重复，无法生成下拉选项：" + column.getLabel());
            selectable.add(value);
        }
        return new ReferenceValues(labels, selectable);
    }

    private String fieldValue(Map<String, Object> row, String code) {
        if (row == null) return null;
        for (Map.Entry<String, Object> entry : row.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(code)) {
                Object value = entry.getValue();
                return value == null ? null : String.valueOf(value);
            }
        }
        return null;
    }

    /**
     * 分类显示保留完整路径，只有可分配节点进入下拉和导入选项。
     */
    private void collect(List<MasterClassificationTreeRespVO.Node> nodes, Map<String, String> labels,
                         Set<String> selectable) {
        for (MasterClassificationTreeRespVO.Node node : nodes) {
            put(labels, node.getValue(), node.getPath());
            if (node.isAssignable()) selectable.add(node.getValue());
            collect(node.getChildren(), labels, selectable);
        }
    }

    private void put(Map<String, String> labels, String value, String label) {
        if (value == null || label == null || labels.putIfAbsent(value, label) != null)
            throw new ServiceException("参考数据或分类关联键重复，无法生成下拉选项");
    }

    /**
     * 同一份映射用于导出显示、导入还原和生成下拉，重复名称以编码区分。
     */
    public static class ReferenceValues {
        /**
         * 存储值 → 显示名称，包含仅展示、不可选择的分类节点。
         */
        private final Map<String, String> labels = new LinkedHashMap<>();
        /**
         * 可选名称 → 存储值，保留发布配置中的选项顺序。
         */
        private final Map<String, String> values = new LinkedHashMap<>();
        /**
         * 允许作为输入的存储值集合，不包含仅用于展示层级的节点。
         */
        private final Set<String> selectableValues = new HashSet<>();

        /**
         * 用编码区分重名选项，生成双向映射；仅可选项参与展示名称到存储值的反查。
         */
        public ReferenceValues(Map<String, String> names, Set<String> selectable) {
            Map<String, Integer> counts = new HashMap<>();
            names.values().forEach(name -> counts.merge(name, 1, Integer::sum));
            Set<String> used = new HashSet<>();
            names.forEach((value, name) -> {
                String label = counts.get(name) > 1 ? name + "（" + value + "）" : name;
                while (!used.add(label)) label += "（" + value + "）";
                labels.put(value, label);
                // 仅作层级展示的分类节点可以回显名称，但不能通过导入名称反查成可提交值。
                if (selectable.contains(value)) {
                    values.put(label, value);
                    selectableValues.add(value);
                }
            });
        }

        /**
         * 未知编码保留原值，避免已有数据在列表或导出中丢失显示。
         */
        public String display(Object value) {
            if (value == null) return "";
            String code = String.valueOf(value);
            return labels.getOrDefault(code, code);
        }

        public Map<String, String> options() {
            return values;
        }

        /**
         * 优先使用文件绑定还原编码，并以当前可选值校验；未命中的原值交给后续字段校验。
         */
        public String resolve(String input, Map<String, String> bindings) {
            if (input == null || input.isEmpty()) return input;
            // 优先使用下载文件时绑定的编码，再按当前可选范围复核，防止名称变更后误选其他记录。
            if (bindings != null && bindings.containsKey(input)) {
                String code = bindings.get(input);
                if (!selectableValues.contains(code))
                    throw new ServiceException("选项已失效，请重新下载文件并选择有效值：" + input);
                return code;
            }
            String code = values.get(input);
            if (code != null) {
                // 同一文本既是某个选项的名称，又是另一项的编码时，不能擅自选择其中一项。
                if (!code.equals(input) && selectableValues.contains(input))
                    throw new ServiceException("名称与编码存在歧义，请使用新下载文件的下拉选项：" + input);
                return code;
            }
            return input;
        }
    }
}
