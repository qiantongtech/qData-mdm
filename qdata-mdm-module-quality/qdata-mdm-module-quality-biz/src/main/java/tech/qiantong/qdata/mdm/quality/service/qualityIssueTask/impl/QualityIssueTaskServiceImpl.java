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

package tech.qiantong.qdata.mdm.quality.service.qualityIssueTask.impl;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.mdm.common.constant.HttpStatus;
import tech.qiantong.qdata.mdm.common.core.domain.entity.SysUser;
import tech.qiantong.qdata.mdm.common.core.page.PageParam;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.common.exception.ServiceException;
import tech.qiantong.qdata.mdm.common.utils.SecurityUtils;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueTaskInfo.vo.QualityIssueTaskInfoSaveReqVO;
import tech.qiantong.qdata.mdm.quality.dal.dataobject.qualityIssue.QualityIssueDO;
import tech.qiantong.qdata.mdm.quality.dal.dataobject.qualityIssueInfo.QualityIssueInfoDO;
import tech.qiantong.qdata.mdm.quality.dal.dataobject.qualityIssueTask.QualityIssueTaskDO;
import tech.qiantong.qdata.mdm.quality.dal.dataobject.qualityIssueTaskInfo.QualityIssueTaskInfoDO;
import tech.qiantong.qdata.mdm.quality.dal.dataobject.qualityIssueTaskLog.QualityIssueTaskLogDO;
import tech.qiantong.qdata.mdm.quality.dal.dataobject.qualityTaskInstance.QualityTaskInstanceDO;
import tech.qiantong.qdata.mdm.quality.dal.mapper.qualityIssueTask.QualityIssueTaskMapper;
import tech.qiantong.qdata.mdm.quality.dal.mapper.qualityIssueTaskLog.QualityIssueTaskLogMapper;
import tech.qiantong.qdata.mdm.quality.dal.mapper.qualityTaskInstance.QualityTaskInstanceMapper;
import tech.qiantong.qdata.mdm.quality.service.qualityIssueTask.IQualityIssueTaskService;
import tech.qiantong.qdata.mdm.quality.service.qualityIssueTaskInfo.IQualityIssueTaskInfoService;
import tech.qiantong.qdata.mdm.model.base.dto.ModelPublishedColumnRespDTO;
import tech.qiantong.qdata.mdm.model.base.dto.ModelPublishedPageReqDTO;
import tech.qiantong.qdata.mdm.model.base.dto.ModelPublishedRespDTO;
import tech.qiantong.qdata.mdm.model.base.dto.ModelPublishedStructureRespDTO;
import tech.qiantong.qdata.mdm.model.service.base.service.ModelPublishedApi;
import tech.qiantong.qdata.mdm.rule.api.ruleQuality.dto.RuleQualityRespDTO;
import tech.qiantong.qdata.mdm.rule.api.service.rule.RuleModelApi;
import tech.qiantong.qdata.mdm.system.service.ISysUserService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.access.AccessDeniedException;
import tech.qiantong.qdata.mdm.common.utils.object.BeanUtils;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalApi;
import tech.qiantong.qdata.mdm.flow.api.approval.ApprovalStatusEnum;
import tech.qiantong.qdata.mdm.flow.api.approval.dto.ApprovalRespDTO;
import tech.qiantong.qdata.mdm.flow.api.approval.dto.ApprovalSubmitReqDTO;
import tech.qiantong.qdata.mdm.quality.controller.admin.qualityIssueTask.vo.*;
import tech.qiantong.qdata.mdm.quality.dal.dataobject.qualityIssueTask.QualityIssueTaskApprovalDO;
import tech.qiantong.qdata.mdm.quality.dal.mapper.qualityIssueTask.QualityIssueTaskApprovalMapper;
import tech.qiantong.qdata.mdm.security.web.service.PermissionService;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import static tech.qiantong.qdata.mdm.quality.enums.task.QualityIssueTaskConstants.*;

/**
 * 整改任务业务处理。一条主任务关联本次下发的全部问题项明细。
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class QualityIssueTaskServiceImpl extends ServiceImpl<QualityIssueTaskMapper, QualityIssueTaskDO>
        implements IQualityIssueTaskService {
    private static final int DISPLAY_BATCH_SIZE = 500;
    private static final int RULE_MODEL_BATCH_SIZE = 500;
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();


    @Resource
    private PermissionService permissionService;

    @Resource
    private ApprovalApi approvalApi;

    @Resource
    private QualityIssueTaskApprovalMapper approvalMapper;

    @Resource
    private QualityIssueTaskMapper qualityIssueTaskMapper;

    @Resource
    private IQualityIssueTaskInfoService qualityIssueTaskInfoService;

    @Resource
    private QualityIssueTaskLogMapper qualityIssueTaskLogMapper;

    @Resource
    private QualityTaskInstanceMapper qualityTaskInstanceMapper;

    @Resource
    private ISysUserService sysUserService;

    @Resource
    private ModelPublishedApi modelPublishedApi;

    @Resource
    private RuleModelApi ruleModelApi;

    @Override
    public PageResult<QualityIssueTaskDO> getQualityIssueTaskPage(QualityIssueTaskPageReqVO request) {
        boolean unpaged = PageParam.PAGE_SIZE_NONE.equals(request.getPageSize());
        // 导出等不分页场景直接查全部，避免 new Page<>(1, -1) 在 maxLimit 拦截器下被当作空分页。
        if (unpaged) {
            List<QualityIssueTaskDO> rows = qualityIssueTaskMapper.selectDisplayList(request);
            fillDisplayStats(rows);
            fillAssigneeNames(rows);
            fillModelNames(rows);
            return new PageResult<>(rows, (long) rows.size());
        }
        int page = request.getPageNum() == null ? 1 : Math.max(1, request.getPageNum());
        int size = request.getPageSize() == null ? 10 : Math.max(1, Math.min(100, request.getPageSize()));
        Page<QualityIssueTaskDO> paging = new Page<>(page, size);
        qualityIssueTaskMapper.selectDisplayPage(paging, request);
        fillDisplayStats(paging.getRecords());
        fillAssigneeNames(paging.getRecords());
        fillModelNames(paging.getRecords());
        return new PageResult<>(paging.getRecords(), paging.getTotal());
    }

    @Override
    public QualityIssueTaskStatusCountRespVO getQualityIssueTaskStatusCount(QualityIssueTaskPageReqVO request) {
        QualityIssueTaskStatusCountRespVO result = new QualityIssueTaskStatusCountRespVO();
        for (Map<String, Object> count : qualityIssueTaskMapper.selectStatusCounts(request)) {
            long total = ((Number) count.get("total")).longValue();
            result.setAllCount(result.getAllCount() + total);
            switch (String.valueOf(count.get("status"))) {
                case TASK_STATUS_REJECTED: result.setRejectedCount(total); break;
                case TASK_STATUS_PENDING_APPROVAL: result.setPendingCount(total); break;
                case TASK_STATUS_IN_APPROVAL: result.setProcessingCount(total); break;
                case TASK_STATUS_COMPLETED: result.setCompletedCount(total); break;
                case TASK_STATUS_CANCELLED: result.setCancelledCount(total); break;
                case TASK_STATUS_RECTIFYING: result.setRectifyingCount(total); break;
                default: break;
            }
        }
        return result;
    }

    @Override
    public QualityIssueTaskDO getQualityIssueTaskDetail(Long id) {
        getQualityIssueTaskById(id);
        QualityIssueTaskDO detail = qualityIssueTaskMapper.selectDisplay(id);
        if (detail != null) {
            fillDisplayStats(Collections.singletonList(detail));
            fillAssigneeNames(Collections.singletonList(detail));
            List<QualityIssueTaskIssueItemRespVO> issueItems = qualityIssueTaskMapper.selectTaskIssueItems(id);
            fillIssueUpdaterPhones(issueItems);
            detail.setIssueItems(issueItems);
            fillIssueMetadata(detail, issueItems);
        }
        return detail;
    }

    /** 按本次结果中的模型去重读取，空值也在本次请求内缓存。 */
    private void fillModelNames(List<QualityIssueTaskDO> rows) {
        Map<Long, ModelPublishedRespDTO> models = new HashMap<>();
        for (QualityIssueTaskDO row : rows) {
            Long modelId = row.getModelId();
            if (!models.containsKey(modelId)) {
                models.put(modelId, findPublishedModel(modelId));
            }
            fillModelName(row, models.get(modelId));
        }
    }

    private void fillModelName(QualityIssueTaskDO task, ModelPublishedRespDTO model) {
        if (model != null) {
            task.setModelName(model.getName());
            task.setModelCode(model.getCode());
        }
    }

    /** 复用同一模型发布结构和同一份规则结果补充详情。 */
    private String fillIssueMetadata(QualityIssueTaskDO task, List<QualityIssueTaskIssueItemRespVO> items) {
        Long modelId = task.getModelId();
        if (items.isEmpty()) {
            fillModelName(task, findPublishedModel(modelId));
            return null;
        }
        ModelPublishedStructureRespDTO structure = findPublishedStructure(modelId);
        Map<Long, RuleQualityRespDTO> rules = loadRules(Collections.singletonList(modelId));
        Map<Long, ModelPublishedColumnRespDTO> fields = indexFields(structure);
        for (QualityIssueTaskIssueItemRespVO item : items) {
            ModelPublishedColumnRespDTO field = fields.get(item.getModelColumnId());
            if (field != null) {
                item.setModelColumnName(field.getName());
            }
            RuleQualityRespDTO rule = rules.get(item.getQualityRuleId());
            if (rule != null) {
                item.setQualityRuleName(rule.getRuleName());
                item.setRuleType(rule.getRuleType());
            }
        }
        if (structure != null) {
            fillModelName(task, structure.getModel());
            return fillMasterInfo(modelId, items, structure.getFields());
        }
        return null;
    }

    /** 模型未发布或已不可用时，保留历史问题，仅缺少模型展示信息。 */
    private ModelPublishedRespDTO findPublishedModel(Long modelId) {
        if (modelId == null || modelId <= 0) {
            return null;
        }
        ModelPublishedPageReqDTO request = new ModelPublishedPageReqDTO();
        request.setId(modelId);
        request.setPageNum(1);
        request.setPageSize(1);
        PageResult<ModelPublishedRespDTO> result = modelPublishedApi.getPublishedModelPage(request);
        return result.getRows().isEmpty() ? null : result.getRows().get(0);
    }

    /** 只为仍有发布版本的模型读取结构，未发布时跳过补充信息。 */
    private ModelPublishedStructureRespDTO findPublishedStructure(Long modelId) {
        return findPublishedModel(modelId) == null ? null : modelPublishedApi.getPublishedModelStructure(modelId);
    }

    private Map<Long, ModelPublishedColumnRespDTO> indexFields(ModelPublishedStructureRespDTO structure) {
        if (structure == null) {
            return Collections.emptyMap();
        }
        return Stream.concat(structure.getFields().stream(),
                        structure.getSubModels().stream().flatMap(model -> model.getFields().stream()))
                .collect(Collectors.toMap(ModelPublishedColumnRespDTO::getId, field -> field, (first, next) -> first));
    }

    /** 规则 API 包含已删除规则，展示时排除它们并保留已停用规则的历史标签。 */
    private Map<Long, RuleQualityRespDTO> loadRules(Collection<Long> modelIds) {
        List<Long> ids = modelIds.stream().filter(id -> id != null && id > 0)
                .distinct().collect(Collectors.toList());
        Map<Long, RuleQualityRespDTO> rules = new HashMap<>();
        for (int start = 0; start < ids.size(); start += RULE_MODEL_BATCH_SIZE) {
            int end = Math.min(start + RULE_MODEL_BATCH_SIZE, ids.size());
            for (RuleQualityRespDTO rule : ruleModelApi.getModelRules(ids.subList(start, end)).getQuality()) {
                if (Boolean.FALSE.equals(rule.getDelFlag())) {
                    rules.put(rule.getId(), rule);
                }
            }
        }
        return rules;
    }

    /** 仅统计当前页任务的问题项和最近处理时间。 */
    private void fillDisplayStats(List<QualityIssueTaskDO> rows) {
        if (rows == null || rows.isEmpty()) {
            return;
        }
        List<Long> taskIds = rows.stream().map(QualityIssueTaskDO::getId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, QualityIssueTaskDO> countsById = new HashMap<>();
        Map<Long, QualityIssueTaskDO> latestById = new HashMap<>();
        for (int start = 0; start < taskIds.size(); start += DISPLAY_BATCH_SIZE) {
            List<Long> batchIds = taskIds.subList(start, Math.min(start + DISPLAY_BATCH_SIZE, taskIds.size()));
            for (QualityIssueTaskDO counts : qualityIssueTaskMapper.selectDisplayCounts(batchIds)) {
                countsById.put(counts.getId(), counts);
            }
            for (QualityIssueTaskDO latest : qualityIssueTaskMapper.selectLastHandledTimes(batchIds)) {
                latestById.put(latest.getId(), latest);
            }
        }
        for (QualityIssueTaskDO row : rows) {
            QualityIssueTaskDO counts = countsById.get(row.getId());
            row.setMasterDataCount(counts == null ? 0L : counts.getMasterDataCount());
            row.setIssueDataCount(counts == null ? 0L : counts.getIssueDataCount());
            row.setCompletedIssueCount(counts == null ? 0L : counts.getCompletedIssueCount());
            QualityIssueTaskDO latest = latestById.get(row.getId());
            row.setLastHandledTime(latest == null || latest.getLastHandledTime() == null
                    ? row.getCreateTime() : latest.getLastHandledTime());
        }
    }

    /** 用户信息归系统模块管理；同一请求内重复或缺失的用户只读取一次。 */
    private void fillAssigneeNames(List<QualityIssueTaskDO> rows) {
        Map<Long, SysUser> users = new HashMap<>();
        for (QualityIssueTaskDO row : rows) {
            Long userId = row.getAssigneeId();
            if (userId != null && !users.containsKey(userId)) {
                SysUser user = sysUserService.selectUserById(userId);
                // 历史任务允许展示停用用户的姓名，但不展示已删除用户。
                users.put(userId, user != null && "0".equals(user.getDelFlag()) ? user : null);
            }
            SysUser user = users.get(userId);
            row.setAssigneeName(user == null ? null : user.getNickName());
            row.setAssigneePhone(user == null ? null : user.getPhonenumber());
        }
    }

    private void fillIssueUpdaterPhones(List<QualityIssueTaskIssueItemRespVO> items) {
        Map<Long, String> phones = new HashMap<>();
        for (QualityIssueTaskIssueItemRespVO item : items) {
            Long userId = item.getUpdaterId();
            if (userId != null && !phones.containsKey(userId)) {
                SysUser user = sysUserService.selectUserById(userId);
                phones.put(userId, user != null && "0".equals(user.getDelFlag()) ? user.getPhonenumber() : null);
            }
            item.setUpdaterPhone(phones.get(userId));
        }
    }

    /** 为整改任务的问题项解析主数据记录编码与名称。 */
    private String fillMasterInfo(Long modelId, List<QualityIssueTaskIssueItemRespVO> issueItems,
                                  List<ModelPublishedColumnRespDTO> columns) {
        List<ModelPublishedColumnRespDTO> activeFields = columns.stream()
                .filter(Objects::nonNull)
                .filter(column -> !Boolean.TRUE.equals(column.getDelFlag())
                        && !Boolean.TRUE.equals(column.getPrimaryKeyFlag()))
                .filter(column -> column.getCode() != null && !column.getCode().trim().isEmpty())
                .collect(Collectors.toList());
        List<ModelPublishedColumnRespDTO> names = activeFields.stream()
                .filter(column -> Boolean.TRUE.equals(column.getNameFlag()))
                .collect(Collectors.toList());
        String nameField = names.size() == 1 ? names.get(0).getCode() : null;
        List<String> automaticCodeFields = activeFields.stream()
                .filter(column -> column.getColumnCategory() == null
                        || "BUSINESS".equalsIgnoreCase(column.getColumnCategory()))
                .filter(column -> "AUTOMATIC".equalsIgnoreCase(column.getEncodingMode())
                        && column.getEncodingVersionId() != null)
                .map(ModelPublishedColumnRespDTO::getCode)
                .collect(Collectors.toList());
        // 多个自动编码字段时不展示编码。
        String codeField = automaticCodeFields.size() == 1 ? automaticCodeFields.get(0) : null;
        if (codeField == null && nameField == null) {
            return null;
        }
        // 一条主数据可对应多个问题项，按记录去重查询后仍逐条回填，不能合并问题明细。
        List<Long> recordIds = issueItems.stream().map(QualityIssueTaskIssueItemRespVO::getMasterRecordId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, Map<String, String>> recordValues = loadSnapshotFieldValues(
                modelId, recordIds, Arrays.asList(codeField, nameField));
        for (QualityIssueTaskIssueItemRespVO item : issueItems) {
            Map<String, String> values = recordValues.get(item.getMasterRecordId());
            if (values != null) {
                item.setMasterCode(codeField == null ? null : values.get(codeField));
                item.setMasterName(nameField == null ? null : values.get(nameField));
            }
        }
        return nameField == null ? null : names.get(0).getName();
    }
    /** 每次调用只查询同一主数据记录的快照一次。 */
    private Map<Long, Map<String, String>> loadSnapshotFieldValues(Long modelId, Collection<Long> recordIds,
                                                                    Collection<String> fieldCodes) {
        Map<Long, Map<String, String>> valuesByRecordId = new HashMap<>();
        for (Long recordId : recordIds) {
            if (recordId == null || valuesByRecordId.containsKey(recordId)) {
                continue;
            }
            Map<String, String> values = new HashMap<>();
            valuesByRecordId.put(recordId, values);
            String snapshot = qualityIssueTaskMapper.selectSnapshotData(modelId, recordId);
            if (snapshot == null || snapshot.trim().isEmpty()) {
                continue;
            }
            try {
                JsonNode node = OBJECT_MAPPER.readTree(snapshot);
                if (node != null && node.isObject()) {
                    for (String fieldCode : fieldCodes) {
                        if (fieldCode != null) {
                            values.put(fieldCode, getSnapshotField(node, fieldCode));
                        }
                    }
                }
            } catch (JsonProcessingException ex) {
                log.warn("解析主数据快照失败，modelId={}, masterRecordId={}", modelId, recordId, ex);
            }
        }
        return valuesByRecordId;
    }

    /** 大小写不敏感地从快照 JSON 中取字段值。 */
    private String getSnapshotField(JsonNode node, String fieldCode) {
        JsonNode value = node.get(fieldCode);
        if (value != null && !value.isNull()) {
            return value.asText();
        }
        Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> entry = fields.next();
            if (fieldCode.equalsIgnoreCase(entry.getKey())) {
                JsonNode v = entry.getValue();
                return v == null || v.isNull() ? null : v.asText();
            }
        }
        return null;
    }

    @Override
    public QualityIssueTaskDO getQualityIssueTaskById(Long id) {
        QualityIssueTaskDO task = qualityIssueTaskMapper.selectById(id);
        if (task == null) {
            throw new ServiceException("整改任务不存在");
        }
        return task;
    }

    @Override
    public Long createQualityIssueTask(QualityIssueTaskSaveReqVO request) {
        String taskName = request.getTaskName();
        if (taskName == null || taskName.trim().isEmpty() || taskName.length() > 128) {
            throw new ServiceException("请填写128个字符以内的整改任务名称", HttpStatus.WARN);
        }
        if (request.getAssigneeId() == null || request.getAssigneeId() <= 0) {
            throw new ServiceException("请选择整改负责人", HttpStatus.WARN);
        }
        List<QualityIssueInfoDO> selected = resolveDispatchItems(request);
        Map<Long, QualityIssueDO> issues = new LinkedHashMap<>();
        // 所有入口先按父问题 ID 加锁，再锁问题项，避免批量下发锁顺序相反。
        for (Long issueId : selected.stream().map(QualityIssueInfoDO::getIssueId).distinct().sorted().collect(Collectors.toList())) {
            QualityIssueDO issue = qualityIssueTaskMapper.lockIssue(issueId);
            if (issue == null || "3".equals(issue.getStatus()) || Boolean.FALSE.equals(issue.getValidFlag())) {
                throw new ServiceException("所选问题不存在、已失效或已关闭，未下发任何任务", HttpStatus.WARN);
            }
            if (issue.getModelId() == null || issue.getMasterRecordId() == null) {
                throw new ServiceException("问题关联的模型或主数据记录信息缺失，不能下发");
            }
            issues.put(issueId, issue);
        }
        Long modelId = issues.values().iterator().next().getModelId();
        if (issues.values().stream().anyMatch(issue -> !modelId.equals(issue.getModelId()))) {
            throw new ServiceException("同一整改任务请选择同一主数据模型的问题", HttpStatus.WARN);
        }
        ModelPublishedStructureRespDTO structure = findPublishedStructure(modelId);
        if (structure == null) {
            throw new ServiceException("问题关联的模型不存在或未发布，不能下发", HttpStatus.WARN);
        }
        SysUser assignee = sysUserService.selectUserById(request.getAssigneeId());
        if (assignee == null || !"0".equals(assignee.getDelFlag()) || !"0".equals(assignee.getStatus())) {
            throw new ServiceException("整改负责人不存在或已停用", HttpStatus.WARN);
        }
        List<QualityIssueInfoDO> items = new ArrayList<>();
        for (QualityIssueInfoDO candidate : selected) {
            QualityIssueInfoDO item = qualityIssueTaskMapper.lockIssueItem(candidate.getId());
            if (item == null || !Objects.equals(item.getIssueId(), candidate.getIssueId())) {
                throw new ServiceException("所选问题项已变化，请刷新后重新下发", HttpStatus.WARN);
            }
            if (!"1".equals(item.getStatus()) || Boolean.FALSE.equals(item.getValidFlag()) || item.getQualityRuleId() == null) {
                throw new ServiceException("所选问题项已解决、失效或缺少规则，未下发任何任务", HttpStatus.WARN);
            }
            items.add(item);
        }
        for (QualityIssueInfoDO item : items) {
            validateRedispatch(issues.get(item.getIssueId()), item,
                    qualityIssueTaskInfoService.listByIssueInfoId(item.getId()));
        }
        QualityIssueTaskDO task = new QualityIssueTaskDO();
        task.setTaskNo("RT" + UUID.randomUUID().toString().replace("-", ""));
        task.setTaskName(taskName.trim());
        String taskDescription = request.getTaskDescription();
        task.setRequirement(taskDescription == null || taskDescription.trim().isEmpty() ? null : taskDescription.trim());
        task.setModelId(modelId);
        task.setAssigneeId(request.getAssigneeId());
        task.setPriority(request.getPriority());
        task.setRectificationTime(request.getRectificationTime());
        task.setStatus(TASK_STATUS_RECTIFYING);
        task.setValidFlag(true);
        task.setDelFlag(false);
        task.setCreatorId(request.getCreatorId());
        task.setCreateBy(request.getCreateBy());
        task.setCreateTime(request.getCreateTime());
        task.setUpdatorId(request.getCreatorId());
        task.setUpdateBy(request.getCreateBy());
        task.setUpdateTime(request.getCreateTime());
        if (qualityIssueTaskMapper.insert(task) != 1) {
            throw new ServiceException("整改任务下发失败");
        }
        List<Long> recordIds = issues.values().stream().map(QualityIssueDO::getMasterRecordId)
                .distinct().collect(Collectors.toList());
        List<Long> fieldIds = items.stream().map(QualityIssueInfoDO::getModelColumnId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        LogMetadata logMetadata = loadLogMetadata(modelId, structure, recordIds, fieldIds);
        for (QualityIssueInfoDO item : items) {
            QualityIssueDO issue = issues.get(item.getIssueId());
            QualityIssueTaskInfoDO info = new QualityIssueTaskInfoDO();
            info.setTaskId(task.getId());
            info.setIssueInfoId(item.getId());
            info.setIssueId(item.getIssueId());
            info.setQualityRuleId(item.getQualityRuleId());
            info.setMasterRecordId(issue.getMasterRecordId());
            info.setStatus(INFO_STATUS_PENDING);
            info.setValidFlag(true);
            info.setDelFlag(false);
            info.setCreatorId(request.getCreatorId());
            info.setCreateBy(request.getCreateBy());
            info.setCreateTime(request.getCreateTime());
            info.setUpdatorId(request.getCreatorId());
            info.setUpdateBy(request.getCreateBy());
            info.setUpdateTime(request.getCreateTime());
            if (!qualityIssueTaskInfoService.save(info)) {
                throw new ServiceException("整改问题项下发失败");
            }
            appendLog(task, info, "ASSIGN", "下发整改任务", request.getCreatorId(), request.getCreateBy(),
                    item.getModelColumnId(), logMetadata);
        }
        for (Long issueId : issues.keySet()) {
            if (qualityIssueTaskMapper.markIssueDispatched(issueId, request.getCreatorId(),
                    request.getCreateBy()) != 1) {
                throw new ServiceException("问题状态更新失败");
            }
        }
        return task.getId();
    }

    /** 新版按问题项主键下发；旧版单项参数必须唯一定位，不按规则猜测多个候选项。 */
    private List<QualityIssueInfoDO> resolveDispatchItems(QualityIssueTaskSaveReqVO request) {
        List<QualityIssueInfoDO> items;
        if (request.getIssueInfoIds() != null) {
            List<Long> ids = request.getIssueInfoIds();
            if (request.getIssueId() != null || request.getQualityRuleId() != null) {
                throw new ServiceException("问题项集合与旧版单项参数不能同时传入", HttpStatus.WARN);
            }
            if (ids.isEmpty() || ids.size() > 500 || ids.stream().anyMatch(id -> id == null || id <= 0)) {
                throw new ServiceException("一次请选择1至500个有效问题项", HttpStatus.WARN);
            }
            ids = ids.stream().distinct().sorted().collect(Collectors.toList());
            items = qualityIssueTaskMapper.selectIssueItemsByIds(ids);
            if (items.size() != ids.size()) {
                throw new ServiceException("部分问题项不存在或已删除，请刷新后重新选择", HttpStatus.WARN);
            }
        } else {
            if (request.getIssueId() == null || request.getIssueId() <= 0
                    || request.getQualityRuleId() == null || request.getQualityRuleId() <= 0) {
                throw new ServiceException("请选择具体问题项", HttpStatus.WARN);
            }
            // 旧入口也先锁父问题，保持与新版相同的锁顺序。
            if (qualityIssueTaskMapper.lockIssue(request.getIssueId()) == null) {
                throw new ServiceException("问题不存在，不能下发", HttpStatus.WARN);
            }
            items = qualityIssueTaskMapper.selectIssueItemsForUpdate(request.getIssueId(), request.getQualityRuleId());
            if (items.size() != 1) {
                throw new ServiceException("问题项关联缺失或不唯一，请核对问题数据");
            }
        }
        if (items.stream().anyMatch(item -> item.getId() == null || item.getIssueId() == null)) {
            throw new ServiceException("问题项缺少主键或所属问题，不能下发");
        }
        return items.stream().sorted(java.util.Comparator.comparing(QualityIssueInfoDO::getId)).collect(Collectors.toList());
    }

    /** 已整改的问题项必须有后续检测仍失败的证据，不能把整改完成当作问题解决。 */
    private void validateRedispatch(QualityIssueDO issue, QualityIssueInfoDO item,
            List<QualityIssueTaskInfoDO> previous) {
        if (previous.stream().anyMatch(info -> info.getQualityRuleId() == null
                || Arrays.asList(INFO_STATUS_PENDING, INFO_STATUS_PROCESSING).contains(info.getStatus()))) {
            throw new ServiceException("同一问题项存在未完成任务，或旧任务关联不明确，不能重复下发", HttpStatus.WARN);
        }
        Date completed = previous.stream().filter(info -> INFO_STATUS_COMPLETED.equals(info.getStatus()))
                .map(QualityIssueTaskInfoDO::getRectificationTime).filter(Objects::nonNull).max(Date::compareTo).orElse(null);
        if (previous.stream().anyMatch(info -> INFO_STATUS_COMPLETED.equals(info.getStatus()) && info.getRectificationTime() == null)) {
            throw new ServiceException("旧任务缺少完成时间，无法确认再次检测结果");
        }
        if (completed != null) {
            QualityTaskInstanceDO check = item.getLastCheckInstanceId() == null ? null
                    : qualityTaskInstanceMapper.selectById(item.getLastCheckInstanceId());
            if (check == null || !Objects.equals(check.getModelId(), issue.getModelId())
                    || !Arrays.asList("3", "4").contains(check.getStatus()) || check.getStartTime() == null
                    || !check.getStartTime().after(completed) || check.getEndTime() == null
                    || item.getLastFoundTime() == null || item.getLastFoundTime().before(check.getStartTime())
                    || item.getLastFoundTime().after(check.getEndTime()) || Boolean.FALSE.equals(check.getValidFlag())) {
                throw new ServiceException("尚无任务完成后再次检测仍失败的有效结果", HttpStatus.WARN);
            }
        }
    }

    @Override
    public int deleteQualityIssueTasks(List<Long> ids, Long userId, String userName) {
        if (ids == null || ids.isEmpty() || ids.size() > 500 || ids.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new ServiceException("一次请选择1至500条有效整改任务", HttpStatus.WARN);
        }

        List<Long> taskIds = ids.stream().distinct().sorted().collect(Collectors.toList());
        List<QualityIssueTaskInfoDO> items = new ArrayList<>();
        for (Long taskId : taskIds) {
            QualityIssueTaskDO task = qualityIssueTaskMapper.lockTask(taskId);
            if (task == null) {
                throw new ServiceException("部分整改任务不存在或已删除，请刷新后重试", HttpStatus.WARN);
            }
            List<QualityIssueTaskInfoDO> taskItems = qualityIssueTaskInfoService.listByTaskId(taskId);
            if (!TASK_STATUS_RECTIFYING.equals(task.getStatus())
                    || taskItems.stream().anyMatch(item -> !INFO_STATUS_PENDING.equals(item.getStatus()))) {
                throw new ServiceException("仅可删除尚未开始整改的任务", HttpStatus.WARN);
            }
            items.addAll(taskItems);
        }

        List<Long> issueIds = items.stream().map(QualityIssueTaskInfoDO::getIssueId)
                .filter(Objects::nonNull).distinct().sorted().collect(Collectors.toList());
        // 与下发共用父问题锁，避免恢复问题状态时覆盖新下发的任务。
        for (Long issueId : issueIds) {
            qualityIssueTaskMapper.lockIssue(issueId);
        }
        qualityIssueTaskInfoService.remove(new LambdaQueryWrapper<QualityIssueTaskInfoDO>()
                .in(QualityIssueTaskInfoDO::getTaskId, taskIds));
        qualityIssueTaskLogMapper.delete(new LambdaQueryWrapper<QualityIssueTaskLogDO>()
                .in(QualityIssueTaskLogDO::getQualityIssueTaskId, taskIds));
        int deleted = qualityIssueTaskMapper.delete(new LambdaQueryWrapper<QualityIssueTaskDO>()
                .in(QualityIssueTaskDO::getId, taskIds));
        if (deleted != taskIds.size()) {
            throw new ServiceException("整改任务删除失败，请刷新后重试");
        }
        for (Long issueId : issueIds) {
            qualityIssueTaskMapper.restoreUndispatchedIssue(issueId, userId, userName);
        }
        return deleted;
    }

    @Override
    public int updateQualityIssueTaskStatus(QualityIssueTaskInfoSaveReqVO request) {
        if (request.getId() == null || !Arrays.asList(INFO_STATUS_PROCESSING, INFO_STATUS_COMPLETED).contains(request.getStatus())) {
            throw new ServiceException("仅支持开始整改和完成整改", HttpStatus.WARN);
        }
        // 统一先锁主任务，再锁明细，避免与提交审批同时修改问题项。
        QualityIssueTaskInfoDO candidate = qualityIssueTaskInfoService.getById(request.getId());
        if (candidate == null) {
            throw new ServiceException("整改问题项不存在", HttpStatus.WARN);
        }
        QualityIssueTaskDO task = qualityIssueTaskMapper.lockTask(candidate.getTaskId());
        QualityIssueTaskInfoDO info = qualityIssueTaskInfoService.lockInfo(request.getId());
        if (task == null || info == null || !Objects.equals(info.getTaskId(), task.getId())
                || Boolean.FALSE.equals(task.getValidFlag()) || Boolean.FALSE.equals(info.getValidFlag())) {
            throw new ServiceException("整改任务或问题项不存在、已失效", HttpStatus.WARN);
        }
        if (TASK_STATUS_COMPLETED.equals(task.getStatus()) || TASK_STATUS_CANCELLED.equals(task.getStatus())) {
            throw new ServiceException("整改任务已经结束", HttpStatus.WARN);
        }
        if (TASK_STATUS_IN_APPROVAL.equals(task.getStatus())) {
            throw new ServiceException("请先撤回整改审批再修改结果", HttpStatus.WARN);
        }
        if (!Objects.equals(task.getAssigneeId(), SecurityUtils.getUserId())) {
            throw new ServiceException("仅负责人可以处理本人任务", HttpStatus.WARN);
        }
        String targetStatus = request.getStatus();
        String currentStatus = info.getStatus();
        // 开始整改：待整改 -> 整改中；修改结果：已整改 -> 整改中；完成整改：整改中 -> 已整改。
        boolean validTransition = INFO_STATUS_PROCESSING.equals(targetStatus)
                ? INFO_STATUS_PENDING.equals(currentStatus) || INFO_STATUS_COMPLETED.equals(currentStatus)
                : INFO_STATUS_PROCESSING.equals(currentStatus);
        if (!validTransition) {
            throw new ServiceException("问题项状态已变化，请刷新后重试", HttpStatus.WARN);
        }
        if (request.getRequirement() != null && request.getRequirement().length() > NOTE_MAX_LENGTH) {
            throw new ServiceException("整改说明长度不能超过512个字符", HttpStatus.WARN);
        }
        Date now = request.getUpdateTime() == null ? new Date() : request.getUpdateTime();
        int rows = qualityIssueTaskInfoService.updateInfoStatus(info.getId(), currentStatus,
                targetStatus, request.getRequirement(),
                INFO_STATUS_COMPLETED.equals(targetStatus) ? now : null,
                request.getUpdatorId(), request.getUpdateBy(), now);
        if (rows != 1) {
            throw new ServiceException("问题项状态已变化，请刷新后重试", HttpStatus.WARN);
        }
        if (INFO_STATUS_COMPLETED.equals(targetStatus) && TASK_STATUS_RECTIFYING.equals(task.getStatus())) {
            List<QualityIssueTaskInfoDO> items = qualityIssueTaskInfoService.listByTaskId(task.getId());
            if (!items.isEmpty() && items.stream().allMatch(item -> INFO_STATUS_COMPLETED.equals(item.getStatus()))
                    && qualityIssueTaskMapper.markReadyForApproval(task.getId(), request.getUpdatorId(),
                    request.getUpdateBy(), now) != 1) {
                throw new ServiceException("整改任务状态已变化，请刷新后重试", HttpStatus.WARN);
            }
        }
        // 已整改回退为整改中时，将待审批或已驳回的任务回退为处理中。
        if (INFO_STATUS_PROCESSING.equals(targetStatus) && INFO_STATUS_COMPLETED.equals(currentStatus)
                && (TASK_STATUS_PENDING_APPROVAL.equals(task.getStatus())
                || TASK_STATUS_REJECTED.equals(task.getStatus()))) {
            if (qualityIssueTaskMapper.revertToRectifying(task.getId(), request.getUpdatorId(),
                    request.getUpdateBy(), now) != 1) {
                throw new ServiceException("整改任务状态已变化，请刷新后重试", HttpStatus.WARN);
            }
        }
        // 已整改回退为整改中时记录「修改结果」，其余沿用开始/完成整改语义。
        String action;
        String description;
        if (INFO_STATUS_PROCESSING.equals(targetStatus) && INFO_STATUS_COMPLETED.equals(currentStatus)) {
            action = "MODIFY";
            description = "修改结果";
        } else {
            action = INFO_STATUS_PROCESSING.equals(targetStatus) ? "START" : "COMPLETE";
            description = INFO_STATUS_PROCESSING.equals(targetStatus) ? "开始整改" : "完成整改";
        }
        Long fieldId = qualityIssueTaskMapper.selectIssueFieldId(info.getIssueInfoId());
        LogMetadata logMetadata = loadLogMetadata(task.getModelId(),
                findPublishedStructure(task.getModelId()),
                Collections.singletonList(info.getMasterRecordId()), Collections.singletonList(fieldId));
        appendLog(task, info, action, description, request.getUpdatorId(), request.getUpdateBy(), fieldId, logMetadata);
        return 1;
    }

    @Override
    public void finishApproval(ApprovalRespDTO approval) {
        if (approval.getStatus() == null || !approval.getStatus().isFinished()
                || approval.getProcessInstanceId() == null) {
            return;
        }
        // 任务锁和流程实例校验避免重复回调或旧流程回调覆盖当前状态。
        QualityIssueTaskDO task = qualityIssueTaskMapper.lockTask(Long.valueOf(approval.getBizId()));
        if (task == null || !TASK_STATUS_IN_APPROVAL.equals(task.getStatus())
                || !Objects.equals(task.getProcessInstanceId(), approval.getProcessInstanceId())) {
            return;
        }
        String target;
        String action;
        String description;
        String opinion = null;
        switch (approval.getStatus()) {
            case APPROVED:
                target = TASK_STATUS_COMPLETED;
                action = "APPROVE";
                description = "整改审批通过";
                opinion = approvalApi.getLatestApprovalComment(approval.getProcessInstanceId(), approval.getStatus());
                break;
            case REJECTED:
                target = TASK_STATUS_REJECTED;
                action = "REJECT";
                description = "整改审批驳回";
                opinion = approvalApi.getRejectionReason(approval.getProcessInstanceId());
                break;
            case CANCELLED:
                target = TASK_STATUS_PENDING_APPROVAL;
                action = "WITHDRAW_APPROVAL";
                description = "撤回整改审批";
                break;
            default:
                return;
        }
        // 回调在线程池中执行，保留最近一次业务操作人，避免把申请人记为审批人。
        Long actor = task.getUpdatorId();
        String name = task.getUpdateBy();
        List<QualityIssueTaskInfoDO> active = activeTaskItems(task.getId());
        updateApprovalInstance(task, target, null, actor, name);
        finishApprovalRecord(task, approval.getStatus(), opinion, approval.getEndTime(), actor, name);
        for (QualityIssueTaskInfoDO item : active) {
            appendOperationLog(task, item, action, description, null, null);
        }
    }

    private QualityIssueTaskDO lockTask(Long id) {
        QualityIssueTaskDO task = qualityIssueTaskMapper.lockTask(id);
        if (task == null || Boolean.FALSE.equals(task.getValidFlag())) {
            throw new ServiceException("整改任务不存在或已失效");
        }
        return task;
    }

    private List<QualityIssueTaskInfoDO> activeTaskItems(Long taskId) {
        return qualityIssueTaskInfoService.listByTaskId(taskId).stream()
                .filter(info -> !Boolean.FALSE.equals(info.getValidFlag()))
                .collect(Collectors.toList());
    }

    @Override
    public int updateApprovalStatus(Long id, boolean submit, Long updaterId, String updateBy) {
        QualityIssueTaskDO task = lockTask(id);
        if (!SecurityUtils.isAdmin(updaterId) && !Objects.equals(task.getAssigneeId(), updaterId)) {
            throw new ServiceException("仅整改负责人可以提交或撤回审批");
        }
        boolean allowed = submit
                ? Arrays.asList(TASK_STATUS_PENDING_APPROVAL, TASK_STATUS_REJECTED).contains(task.getStatus())
                : TASK_STATUS_IN_APPROVAL.equals(task.getStatus());
        if (!allowed) {
            throw new ServiceException("整改任务状态已变化，请刷新后重试", HttpStatus.WARN);
        }
        List<QualityIssueTaskInfoDO> active = activeTaskItems(id);
        if (submit && (active.isEmpty() || active.stream().anyMatch(item -> !INFO_STATUS_COMPLETED.equals(item.getStatus())))) {
            throw new ServiceException("所有有效明细完成整改后才能提交审批", HttpStatus.WARN);
        }
        if (submit) {
            submitApproval(task, active, updaterId, updateBy);
        } else {
            cancelApproval(task, "撤回整改审批", updaterId, updateBy);
            updateApprovalInstance(task, TASK_STATUS_PENDING_APPROVAL, null, updaterId, updateBy);
        }
        for (QualityIssueTaskInfoDO item : active) {
            appendOperationLog(task, item, submit ? "SUBMIT_APPROVAL" : "WITHDRAW_APPROVAL",
                    submit ? "提交整改审批" : "撤回整改审批", updaterId, updateBy);
        }
        return 1;
    }

    /**
     * 发起整改审批，并保存本次提交的快照和审批单号。
     */
    private void submitApproval(QualityIssueTaskDO task, List<QualityIssueTaskInfoDO> active, Long actor, String name) {
        String content = serializeApprovalSnapshot(task, active);
        Map<String, Object> formData = new HashMap<>();
        formData.put("taskNo", task.getTaskNo());
        formData.put("taskName", task.getTaskName());
        ApprovalRespDTO approval = approvalApi.submit(ApprovalSubmitReqDTO.builder()
                .bizType(APPROVAL_BIZ_TYPE).bizId(task.getId().toString())
                .starterUserId(actor).starterName(name).formData(formData).build());
        updateApprovalInstance(task, TASK_STATUS_IN_APPROVAL, approval.getProcessInstanceId(), actor, name);

        Date now = approval.getStartTime() == null ? new Date() : approval.getStartTime();
        QualityIssueTaskApprovalDO record = new QualityIssueTaskApprovalDO();
        record.setTaskId(task.getId());
        record.setProcessInstanceId(approval.getProcessInstanceId());
        record.setApprovalNo("PENDING");
        record.setApplicantId(actor);
        record.setApplicantName(name);
        record.setApplyTime(now);
        record.setStatus(String.valueOf(ApprovalStatusEnum.RUNNING.getCode()));
        record.setContentJson(content);
        record.setCreatorId(actor);
        record.setCreateBy(name);
        record.setCreateTime(now);
        record.setValidFlag(true);
        record.setDelFlag(false);
        if (approvalMapper.insert(record) != 1 || record.getId() == null) {
            throw new ServiceException("整改审批记录保存失败");
        }
        // 审批单号由申请月份与入库后生成的记录 ID 组成。
        LocalDate date = now.toInstant().atZone(ZoneId.of("Asia/Shanghai")).toLocalDate();
        String approvalNo = "AP" + date.format(DateTimeFormatter.ofPattern("yyyyMM", Locale.ROOT))
                + String.format(Locale.ROOT, "%06d", record.getId());
        if (approvalMapper.update(null, new LambdaUpdateWrapper<QualityIssueTaskApprovalDO>()
                .eq(QualityIssueTaskApprovalDO::getId, record.getId())
                .set(QualityIssueTaskApprovalDO::getApprovalNo, approvalNo)) != 1) {
            throw new ServiceException("整改审批单号保存失败");
        }
    }

    private void cancelApproval(QualityIssueTaskDO task, String reason, Long actor, String name) {
        // 旧版的审批中状态未关联流程，仍可直接撤回或取消，之后按新流程提交。
        if (task.getProcessInstanceId() == null) {
            return;
        }
        approvalApi.cancel(APPROVAL_BIZ_TYPE, task.getId().toString(), reason);
        ApprovalRespDTO latest = approvalApi.getLatest(APPROVAL_BIZ_TYPE, task.getId().toString());
        if (latest == null || !task.getProcessInstanceId().equals(latest.getProcessInstanceId())
                || latest.getStatus() != ApprovalStatusEnum.CANCELLED) {
            throw new ServiceException("整改审批已变化，请刷新后重试");
        }
        finishApprovalRecord(task, ApprovalStatusEnum.CANCELLED, null, latest.getEndTime(), actor, name);
    }

    /**
     * 仅结束当前流程实例中仍处于审批中的记录。
     */
    private void finishApprovalRecord(QualityIssueTaskDO task, ApprovalStatusEnum status, String opinion,
                                      Date endTime, Long actor, String name) {
        if (approvalMapper.update(null, new UpdateWrapper<QualityIssueTaskApprovalDO>().set("UPDATER_ID", actor).lambda()
                .eq(QualityIssueTaskApprovalDO::getTaskId, task.getId())
                .eq(QualityIssueTaskApprovalDO::getProcessInstanceId, task.getProcessInstanceId())
                .eq(QualityIssueTaskApprovalDO::getStatus, String.valueOf(ApprovalStatusEnum.RUNNING.getCode()))
                .set(QualityIssueTaskApprovalDO::getStatus, String.valueOf(status.getCode()))
                .set(QualityIssueTaskApprovalDO::getOpinion, StringUtils.truncate(opinion, 512))
                .set(QualityIssueTaskApprovalDO::getEndTime, endTime == null ? new Date() : endTime)
                .set(QualityIssueTaskApprovalDO::getUpdateBy, name)
                .set(QualityIssueTaskApprovalDO::getUpdateTime, new Date())) != 1) {
            throw new ServiceException("整改审批记录状态已变化");
        }
    }

    /**
     * 按原状态和原流程实例同时校验，避免其他操作覆盖审批状态。
     */
    private void updateApprovalInstance(QualityIssueTaskDO task, String target, String instanceId, Long actor, String name) {
        LambdaUpdateWrapper<QualityIssueTaskDO> update = new UpdateWrapper<QualityIssueTaskDO>()
                .set("UPDATER_ID", actor).lambda()
                .eq(QualityIssueTaskDO::getId, task.getId())
                .eq(QualityIssueTaskDO::getStatus, task.getStatus())
                .set(QualityIssueTaskDO::getStatus, target)
                .set(QualityIssueTaskDO::getProcessInstanceId, instanceId)
                .set(QualityIssueTaskDO::getUpdateBy, name)
                .set(QualityIssueTaskDO::getUpdateTime, new Date());
        if (task.getProcessInstanceId() == null) {
            update.isNull(QualityIssueTaskDO::getProcessInstanceId);
        } else {
            update.eq(QualityIssueTaskDO::getProcessInstanceId, task.getProcessInstanceId());
        }
        if (qualityIssueTaskMapper.update(null, update) != 1) {
            throw new ServiceException("整改任务状态已变化，请刷新后重试");
        }
    }

    /**
     * 固化本次提交的有效整改明细及前后值，供历史审批查看。
     */
    private String serializeApprovalSnapshot(QualityIssueTaskDO task, List<QualityIssueTaskInfoDO> active) {
        Map<Long, QualityIssueTaskInfoDO> activeById = active.stream()
                .collect(Collectors.toMap(QualityIssueTaskInfoDO::getId, item -> item));
        // 详情查询可能包含已失效的问题项，只有本次送审的有效明细可以写入快照。
        List<QualityIssueTaskIssueItemRespVO> items = qualityIssueTaskMapper.selectTaskIssueItems(task.getId()).stream()
                .filter(row -> activeById.containsKey(row.getTaskInfoId()))
                .collect(Collectors.toList());
        String masterNameLabel = fillIssueMetadata(task, items);
        // 日志按 ID 升序读取，每条明细分别保留最近一次整改前和完成记录。
        Map<Long, QualityIssueTaskLogDO> before = new HashMap<>();
        Map<Long, QualityIssueTaskLogDO> after = new HashMap<>();
        qualityIssueTaskLogMapper.selectList(new LambdaQueryWrapper<QualityIssueTaskLogDO>()
                        .eq(QualityIssueTaskLogDO::getQualityIssueTaskId, task.getId())
                        .in(QualityIssueTaskLogDO::getOperationType, "ASSIGN", "START", "MODIFY", "COMPLETE")
                        .orderByAsc(QualityIssueTaskLogDO::getId))
                .forEach(entry -> {
                    if ("COMPLETE".equals(entry.getOperationType())) {
                        after.put(entry.getTaskInfoId(), entry);
                    } else {
                        before.put(entry.getTaskInfoId(), entry);
                    }
                });
        List<QualityIssueTaskApprovalItemRespVO> rows = new ArrayList<>();
        for (QualityIssueTaskIssueItemRespVO item : items) {
            QualityIssueTaskApprovalItemRespVO row = new QualityIssueTaskApprovalItemRespVO();
            row.setMasterRecordId(Objects.toString(item.getMasterRecordId(), null));
            row.setMasterCode(item.getMasterCode());
            row.setMasterName(item.getMasterName());
            row.setFailReason(item.getFailReason());
            row.setTaskStatus(item.getTaskStatus());
            row.setFieldName(item.getModelColumnName());
            row.setRuleType(item.getRuleType());
            row.setRequirement(activeById.get(item.getTaskInfoId()).getRequirement());
            QualityIssueTaskLogDO previous = before.get(item.getTaskInfoId());
            QualityIssueTaskLogDO completed = after.get(item.getTaskInfoId());
            if (previous != null) {
                row.setBeforeValue(previous.getBeforeValue());
                if (row.getFieldName() == null) {
                    row.setFieldName(previous.getRectificationField());
                }
            }
            if (completed != null) {
                // 缺少前序日志时，仅当完成日志同时区分前后值，才从中补取整改前值。
                if (previous == null && completed.getAfterValue() != null) {
                    row.setBeforeValue(completed.getBeforeValue());
                }
                // 兼容旧版完成日志，其中整改后值保存在 beforeValue。
                row.setAfterValue(completed.getAfterValue() == null ? completed.getBeforeValue() : completed.getAfterValue());
            }
            rows.add(row);
        }
        QualityIssueTaskApprovalDetailRespVO detail = new QualityIssueTaskApprovalDetailRespVO();
        detail.setTaskNo(task.getTaskNo());
        detail.setTaskName(task.getTaskName());
        detail.setModelId(Objects.toString(task.getModelId(), null));
        detail.setModelName(task.getModelName());
        detail.setModelCode(task.getModelCode());
        detail.setModelVersion(task.getModelVersion());
        detail.setMasterNameLabel(masterNameLabel);
        fillApprovalTaskInfo(detail, task);
        detail.setItems(rows);
        try {
            return OBJECT_MAPPER.writeValueAsString(detail);
        } catch (JsonProcessingException e) {
            throw new ServiceException("整改审批快照生成失败");
        }
    }

    /**
     * 补齐整改任务的关联质量任务、负责人和期限。提交时写入快照，读取历史时仅用于缺少这些信息的旧版快照。
     */
    private void fillApprovalTaskInfo(QualityIssueTaskApprovalDetailRespVO detail, QualityIssueTaskDO task) {
        fillAssigneeNames(Collections.singletonList(task));
        detail.setQualityTaskNames(qualityIssueTaskMapper.selectQualityTaskNames(task.getId()));
        detail.setPriority(task.getPriority());
        detail.setAssigneeName(task.getAssigneeName());
        detail.setAssigneePhone(task.getAssigneePhone());
        detail.setCreateTime(task.getCreateTime());
        detail.setRectificationTime(task.getRectificationTime());
    }

    /**
     * 按整改任务和流程实例读取提交快照。只读入口允许业务授权，办理入口必须命中本人待办。
     */
    @Override
    @Transactional(readOnly = true)
    public QualityIssueTaskApprovalDetailRespVO getApprovalDetail(Long id, String processInstanceId,
                                                                  String taskId, boolean readOnly) {
        String bizId = id.toString();
        // 只读入口也允许具备业务和模型权限的用户查看，办理入口要求当前待办权限。
        boolean allowed = readOnly
                ? approvalApi.canViewTask(APPROVAL_BIZ_TYPE, bizId, processInstanceId, taskId)
                || canViewApprovalAsBusinessUser(id)
                : StringUtils.isNotBlank(taskId) && approvalApi.canHandleTask(APPROVAL_BIZ_TYPE, bizId, processInstanceId, taskId);
        if (!allowed) {
            throw new AccessDeniedException("无权查看该整改审批详情");
        }
        QualityIssueTaskApprovalDO record = approvalMapper.selectOne(new LambdaQueryWrapper<QualityIssueTaskApprovalDO>()
                .select(QualityIssueTaskApprovalDO::getContentJson)
                .eq(QualityIssueTaskApprovalDO::getTaskId, id)
                .eq(QualityIssueTaskApprovalDO::getProcessInstanceId, processInstanceId)
                .eq(QualityIssueTaskApprovalDO::getValidFlag, true));
        if (record == null) {
            throw new ServiceException("整改审批记录不存在");
        }
        try {
            QualityIssueTaskApprovalDetailRespVO detail = OBJECT_MAPPER.readValue(
                    record.getContentJson(), QualityIssueTaskApprovalDetailRespVO.class);
            detail.setRequestNo(processInstanceId);
            return detail;
        } catch (JsonProcessingException e) {
            throw new ServiceException("整改审批快照解析失败");
        }
    }

    private boolean canViewApprovalAsBusinessUser(Long id) {
        if (!permissionService.hasPermi("quality:issueTask:query")) {
            return false;
        }
        Long userId = SecurityUtils.getUserId();
        QualityIssueTaskDO task = qualityIssueTaskMapper.selectById(id);
        if (task == null || Boolean.FALSE.equals(task.getValidFlag()) || !isApprovalBusinessUser(task, userId)) {
            return false;
        }
        return true;
    }

    private boolean isApprovalBusinessUser(QualityIssueTaskDO task, Long userId) {
        return userId != null && (SecurityUtils.isAdmin(userId)
                || userId.equals(task.getAssigneeId()) || userId.equals(task.getCreatorId()));
    }

    /**
     * 查询单个整改任务的历次申请。按编号搜索时先限定可见实例，再统计和分页；
     * 未按编号搜索时保留记录摘要，对不可查看的记录隐藏流程实例和节点。
     */
    @Override
    @Transactional(readOnly = true)
    public PageResult<QualityIssueTaskApprovalRecordRespVO> getApprovalRecords(
            Long id, QualityIssueTaskApprovalPageReqVO page) {
        Long userId = SecurityUtils.getUserId();
        QualityIssueTaskDO task = getQualityIssueTaskById(id);
        if (Boolean.FALSE.equals(task.getValidFlag())) {
            throw new ServiceException("整改任务不存在或已失效");
        }
        boolean businessViewer = isApprovalBusinessUser(task, userId);
        QueryWrapper<QualityIssueTaskApprovalDO> query = new QueryWrapper<QualityIssueTaskApprovalDO>()
                .eq("TASK_ID", id).eq("VALID_FLAG", true)
                .eq(StringUtils.isNotBlank(page.getApprovalStatus()), "STATUS", page.getApprovalStatus());
        String keyword = StringUtils.trimToEmpty(page.getRequestNo()).toLowerCase(Locale.ROOT);
        Map<String, String> viewerTasks = new HashMap<>();
        if (!keyword.isEmpty()) {
            query.apply("INSTR(LOWER(PROCESS_INSTANCE_ID), {0}) > 0", keyword);
        }
        if (!keyword.isEmpty() && !businessViewer) {
            // 非业务用户只能搜索本人有权查看的实例，先鉴权再分页，避免通过总数泄露隐藏编号。
            List<QualityIssueTaskApprovalDO> candidates = approvalMapper.selectList(
                    query.clone().select("PROCESS_INSTANCE_ID"));
            for (QualityIssueTaskApprovalDO candidate : candidates) {
                String processId = candidate.getProcessInstanceId();
                String ownTask = approvalApi.findViewableTaskId(APPROVAL_BIZ_TYPE, id.toString(), processId);
                if (StringUtils.isNotBlank(ownTask)) viewerTasks.put(processId, ownTask);
            }
            List<String> matched = new ArrayList<>(viewerTasks.keySet());
            if (matched.isEmpty()) return new PageResult<>(Collections.emptyList(), 0L);
            query.and(filter -> {
                for (int start = 0; start < matched.size(); start += DISPLAY_BATCH_SIZE) {
                    if (start > 0) filter.or();
                    filter.in("PROCESS_INSTANCE_ID", matched.subList(start, Math.min(start + DISPLAY_BATCH_SIZE, matched.size())));
                }
            });
        }
        String column = page.getOrderByColumn();
        boolean ascending = "asc".equals(page.getIsAsc());
        if ("submitTime".equals(column) || "applyTime".equals(column)) {
            query.orderBy(true, ascending, "APPLY_TIME");
        } else if ("finishTime".equals(column) || "endTime".equals(column)) {
            query.orderByAsc("CASE WHEN END_TIME IS NULL THEN 1 ELSE 0 END").orderBy(true, ascending, "END_TIME");
        }
        // 默认最新记录为编号 1，编号降序时反转记录顺序。兼容原有排序字段。
        query.orderBy(true, ("index".equals(column) || "rowNumber".equals(column)) && !ascending, "ID");
        Page<QualityIssueTaskApprovalDO> records = approvalMapper.selectPage(
                new Page<>(page.getPageNum(), page.getPageSize()), query);
        // 分页后只批量查询当前页在审实例的节点，是否向用户展示还需逐条判断。
        String runningStatus = String.valueOf(ApprovalStatusEnum.RUNNING.getCode());
        List<String> running = records.getRecords().stream()
                .filter(record -> runningStatus.equals(record.getStatus()))
                .map(QualityIssueTaskApprovalDO::getProcessInstanceId).collect(Collectors.toList());
        Map<String, String> nodes = approvalApi.getCurrentNodeNames(running);
        Map<Long, SysUser> applicants = new HashMap<>();
        List<QualityIssueTaskApprovalRecordRespVO> rows = new ArrayList<>();
        for (QualityIssueTaskApprovalDO entry : records.getRecords()) {
            QualityIssueTaskApprovalRecordRespVO record = BeanUtils.toBean(entry, QualityIssueTaskApprovalRecordRespVO.class);
            Long applicantId = entry.getApplicantId();
            if (applicantId != null && !applicants.containsKey(applicantId)) {
                applicants.put(applicantId, sysUserService.selectUserById(applicantId));
            }
            SysUser applicant = applicants.get(applicantId);
            if (applicant != null && "0".equals(applicant.getDelFlag())) {
                record.setApplicantPhone(applicant.getPhonenumber());
            }
            // 流程展示编号不授予查看权限。非业务用户仍需使用本人的任务 ID 查看对应快照。
            String processId = entry.getProcessInstanceId();
            String ownTask = businessViewer ? null : viewerTasks.computeIfAbsent(processId,
                    key -> approvalApi.findViewableTaskId(APPROVAL_BIZ_TYPE, id.toString(), key));
            record.setTaskId(ownTask);
            record.setViewable(StringUtils.isNotBlank(processId) && (businessViewer || StringUtils.isNotBlank(ownTask)));
            if (record.isViewable()) {
                record.setRequestNo(processId);
                record.setCurrentNode(nodes.get(processId));
            } else {
                record.setProcessInstanceId(null);
            }
            rows.add(record);
        }
        return new PageResult<>(rows, records.getTotal());
    }


    /** 在一次状态操作或下发中复用模型标签和主数据字段值。 */
    private LogMetadata loadLogMetadata(Long modelId, ModelPublishedStructureRespDTO structure,
                                        Collection<Long> recordIds, Collection<Long> fieldIds) {
        Map<Long, ModelPublishedColumnRespDTO> fields = indexFields(structure);
        List<String> fieldCodes = fieldIds.stream().map(fields::get).filter(Objects::nonNull)
                .map(ModelPublishedColumnRespDTO::getCode).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, Map<String, String>> values = fieldCodes.isEmpty() ? Collections.emptyMap()
                : loadSnapshotFieldValues(modelId, recordIds, fieldCodes);
        ModelPublishedRespDTO model = structure == null ? null : structure.getModel();
        return new LogMetadata(model == null ? null : model.getName(), fields, values);
    }

    private static final class LogMetadata {
        private final String modelName;
        private final Map<Long, ModelPublishedColumnRespDTO> fields;
        private final Map<Long, Map<String, String>> values;

        private LogMetadata(String modelName, Map<Long, ModelPublishedColumnRespDTO> fields,
                            Map<Long, Map<String, String>> values) {
            this.modelName = modelName;
            this.fields = fields;
            this.values = values;
        }
    }

    private void appendLog(QualityIssueTaskDO task, QualityIssueTaskInfoDO info,
                           String action, String description, Long actorId, String actorName,
                           Long fieldId, LogMetadata metadata) {
        QualityIssueTaskLogDO entry = operationEntry(task, info, action,
                "问题项 " + info.getIssueInfoId() + "：" + description, actorId, actorName);
        ModelPublishedColumnRespDTO field = metadata.fields.get(fieldId);
        Map<String, String> values = metadata.values.get(info.getMasterRecordId());
        // 现有整改记录在操作发生时以 beforeValue 保存当时的字段值。
        entry.setBeforeValue(field == null || values == null ? null : values.get(field.getCode()));
        entry.setRemark("rectification:v1:" + action);
        entry.setRectificationField(field == null ? null : field.getName());
        entry.setMasterDataObject(metadata.modelName);
        saveLog(entry);
    }

    private void appendOperationLog(QualityIssueTaskDO task, QualityIssueTaskInfoDO info, String action,
                                    String description, Long actorId, String actorName) {
        saveLog(operationEntry(task, info, action, description, actorId, actorName));
    }

    private QualityIssueTaskLogDO operationEntry(QualityIssueTaskDO task, QualityIssueTaskInfoDO info, String action,
                                                 String description, Long actorId, String actorName) {
        Date now = new Date();
        QualityIssueTaskLogDO entry = new QualityIssueTaskLogDO();
        entry.setQualityIssueTaskId(task.getId());
        entry.setIssueId(info.getIssueId());
        entry.setTaskInfoId(info.getId());
        entry.setTaskSendId(task.getCreatorId());
        entry.setTaskHandlerId(actorId);
        entry.setSendTime(task.getCreateTime());
        entry.setHandlerTime(now);
        entry.setCreateTime(now);
        entry.setCreatorId(actorId);
        entry.setCreateBy(actorName);
        entry.setUpdateTime(now);
        entry.setUpdatorId(actorId);
        entry.setUpdateBy(actorName);
        entry.setDescription(description);
        entry.setOperationType(action);
        entry.setValidFlag(true);
        entry.setDelFlag(false);
        return entry;
    }

    private void saveLog(QualityIssueTaskLogDO entry) {
        if (qualityIssueTaskLogMapper.insert(entry) != 1) {
            throw new ServiceException("处理记录保存失败");
        }
    }

    @Override
    public List<QualityIssueTaskDO> getQualityIssueTaskList() {
        QualityIssueTaskPageReqVO request = new QualityIssueTaskPageReqVO();
        request.setPageSize(PageParam.PAGE_SIZE_NONE);
        return getQualityIssueTaskPage(request).getRows();
    }

    @Override
    public Map<Long, QualityIssueTaskDO> getQualityIssueTaskMap() {
        return getQualityIssueTaskList().stream().collect(Collectors.toMap(
                QualityIssueTaskDO::getId, task -> task, (existing, replacement) -> existing));
    }
}
