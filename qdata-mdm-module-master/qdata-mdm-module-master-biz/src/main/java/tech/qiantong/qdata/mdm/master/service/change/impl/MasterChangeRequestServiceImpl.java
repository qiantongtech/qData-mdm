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

package tech.qiantong.qdata.mdm.master.service.change.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.EncryptedDocumentException;
import org.apache.poi.ooxml.POIXMLException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import tech.qiantong.qdata.mdm.common.constant.HttpStatus;
import tech.qiantong.qdata.mdm.common.core.domain.entity.SysUser;
import tech.qiantong.qdata.mdm.common.exception.ServiceException;
import tech.qiantong.qdata.mdm.common.utils.SecurityUtils;
import tech.qiantong.qdata.mdm.master.api.instance.dto.MasterFieldRespDTO;
import tech.qiantong.qdata.mdm.master.api.instance.dto.MasterModelRespDTO;
import tech.qiantong.qdata.mdm.master.controller.admin.change.vo.*;
import tech.qiantong.qdata.mdm.master.controller.admin.data.vo.MasterColumnRespVO;
import tech.qiantong.qdata.mdm.master.controller.admin.data.vo.MasterTreeNodeRespVO;
import tech.qiantong.qdata.mdm.master.dal.dataobject.change.MasterChangeImportDO;
import tech.qiantong.qdata.mdm.master.dal.dataobject.change.MasterChangeRequestDO;
import tech.qiantong.qdata.mdm.master.dal.dataobject.change.MasterChangeRequestItemDO;
import tech.qiantong.qdata.mdm.master.dal.dto.change.*;
import tech.qiantong.qdata.mdm.master.dal.dto.data.MasterDataQueryDTO;
import tech.qiantong.qdata.mdm.master.dal.mapper.change.MasterChangeImportMapper;
import tech.qiantong.qdata.mdm.master.dal.mapper.change.MasterChangeRequestMapper;
import tech.qiantong.qdata.mdm.master.dal.repository.data.MasterDataConnectionProvider.RequestContext;
import tech.qiantong.qdata.mdm.master.dal.repository.data.MasterDataQueryRepository;
import tech.qiantong.qdata.mdm.master.service.change.IMasterChangeRequestItemService;
import tech.qiantong.qdata.mdm.master.service.change.IMasterChangeRequestService;
import tech.qiantong.qdata.mdm.master.service.change.IMasterExecuteTaskService;
import tech.qiantong.qdata.mdm.master.approval.MasterChangeApprovalService;
import tech.qiantong.qdata.mdm.master.approval.MasterChangeApprovalType;
import tech.qiantong.qdata.mdm.master.service.change.maintenance.*;
import tech.qiantong.qdata.mdm.master.service.data.IMasterDataMetadataService;
import tech.qiantong.qdata.mdm.master.service.data.IMasterDataService;
import tech.qiantong.qdata.mdm.master.service.data.IMasterDataVersionService;
import tech.qiantong.qdata.mdm.master.service.data.IMasterSubmodelService;
import tech.qiantong.qdata.mdm.master.service.data.excel.MasterEditableWorkbook;
import tech.qiantong.qdata.mdm.master.service.data.reference.MasterReferenceService;
import tech.qiantong.qdata.mdm.master.service.data.reference.MasterReferenceService.ReferenceValues;
import tech.qiantong.qdata.mdm.master.util.MasterLifecycleRules;
import tech.qiantong.qdata.mdm.master.util.MasterRecordUtils;
import tech.qiantong.qdata.mdm.master.util.MasterTargetSummaryFormatter;
import tech.qiantong.qdata.mdm.model.base.dto.ModelBaseRespDTO;
import tech.qiantong.qdata.mdm.model.base.dto.ModelPublishedRespDTO;
import tech.qiantong.qdata.mdm.model.base.dto.ModelPublishedStructureRespDTO;
import tech.qiantong.qdata.mdm.model.service.base.service.ModelBaseApi;
import tech.qiantong.qdata.mdm.model.service.base.service.ModelPublishedApi;
import tech.qiantong.qdata.mdm.system.service.ISysUserService;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;

/**
 * MASTER_CHANGE_REQUEST 申请查询、校验、提交与审批业务。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MasterChangeRequestServiceImpl implements IMasterChangeRequestService {

    // 模型和记录维度的申请审批查询
    private static final Set<String> APPROVAL_STATUSES = new HashSet<>(Arrays.asList("0", "1", "2", "3", "4"));
    /**
     * 允许按申请头筛选的维护类型，批量操作与单条操作分别匹配。
     */
    private static final Set<String> APPROVAL_CHANGE_TYPES = new HashSet<>(Arrays.asList(
            "CREATE", "UPDATE", "BATCH_UPDATE", "BATCH_IMPORT", "STATUS_CHANGE", "VERSION_RESTORE"));
    // 批量维护申请预校验
    private static final int MAX_ROWS = 500;
    private static final Pattern BATCH_IDENTIFIER = Pattern.compile("[A-Za-z_][A-Za-z0-9_$]*");
    private static final DateTimeFormatter BATCH_DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    // 正式提交与申请持久化
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final DateTimeFormatter SUBMISSION_REQUEST_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private final IMasterDataMetadataService metadataService;
    private final MasterReferenceService references;
    private final ModelPublishedApi modelPublishedApi;
    private final ModelBaseApi modelBaseApi;
    private final IMasterDataService dataService;
    private final IMasterDataVersionService dataVersionService;
    private final IMasterSubmodelService submodelService;
    private final MasterDataQueryRepository dataQueryRepository;
    private final MasterChangeRequestMapper changeRequestMapper;

    // 当前登录人的申请查询。
    private final IMasterChangeRequestItemService changeRequestItemService;
    private final IMasterExecuteTaskService executeTaskService;
    private final MasterChangeApprovalService approvals;
    private final MasterMaintenanceValidator maintenanceValidator;
    private final CreateMasterStrategy createStrategy;
    private final UpdateMasterStrategy updateStrategy;
    private final MasterAutomaticEncodingGenerator automaticEncodingGenerator;
    private final TransactionTemplate transactionTemplate;
    private final ISysUserService sysUserService;
    private final MasterChangeImportMapper importMapper;

    /**
     * 分页查询当前登录人的申请及草稿。
     *
     * @param reqVO 分页及筛选参数
     * @return 当前登录人的申请分页列表及统计信息
     */
    @Override
    public MasterMyRequestPageRespVO getMyRequestPage(MasterMyRequestPageReqVO reqVO) {
        Long applicantId = myCurrentUserId();
        int page = reqVO == null || reqVO.getPageNum() == null ? 1 : Math.max(1, reqVO.getPageNum());
        int size = reqVO == null || reqVO.getPageSize() == null ? 10
                : Math.max(1, Math.min(100, reqVO.getPageSize()));
        String search = reqVO == null || reqVO.getKeyword() == null ? "" : reqVO.getKeyword().trim();
        if (search.length() > 100) throw new ServiceException("关键词不能超过100字");
        String type = reqVO == null || reqVO.getChangeType() == null ? ""
                : reqVO.getChangeType().trim().toUpperCase(Locale.ROOT);
        if (!type.isEmpty() && !Arrays.asList("CREATE", "UPDATE", "BATCH_UPDATE", "BATCH_IMPORT",
                "STATUS_CHANGE", "VERSION_RESTORE").contains(type)) {
            throw new ServiceException("申请类型无效");
        }
        String group = reqVO == null || reqVO.getStatusGroup() == null ? "ALL"
                : reqVO.getStatusGroup().trim().toUpperCase(Locale.ROOT);
        if (!Arrays.asList("ALL", "PROCESSING", "ENDED").contains(group)) throw new ServiceException("状态分组无效");
        Long modelId = reqVO == null ? null : reqVO.getModelId();
        if (modelId != null && modelId <= 0) throw new ServiceException("模型ID无效");
        Long selectedApplicantId = reqVO == null ? null : reqVO.getApplicantId();
        if (selectedApplicantId != null && selectedApplicantId <= 0) throw new ServiceException("申请人ID无效");
        String status = reqVO == null || reqVO.getApprovalStatus() == null ? ""
                : reqVO.getApprovalStatus().trim();
        if (!status.isEmpty() && !Arrays.asList("0", "1", "2", "3", "4",
                MasterChangeApprovalService.DRAFT_STATUS).contains(status)) {
            throw new ServiceException("审批状态无效");
        }
        String keywordLike = containsPattern(search);

        // 当前登录人限定查询范围，页面选择的申请人只能进一步筛选，不能替代登录人。
        MasterMyRequestQueryDTO query = new MasterMyRequestQueryDTO();
        query.setApplicantId(applicantId);
        query.setSelectedApplicantId(selectedApplicantId);
        query.setKeywordLike(keywordLike);
        Map<Long, ModelPublishedRespDTO> models = null;
        if (!search.isEmpty()) {
            models = myPublishedModels(changeRequestMapper.selectMyRequestModelIds(applicantId));
            final String keyword = search.toLowerCase(Locale.ROOT);
            List<Long> matchedIds = models.values().stream().filter(model ->
                            (model.getName() != null && model.getName().toLowerCase(Locale.ROOT).contains(keyword))
                                    || (model.getCode() != null && model.getCode().toLowerCase(Locale.ROOT).contains(keyword)))
                    .map(ModelPublishedRespDTO::getId).collect(java.util.stream.Collectors.toList());
            List<List<Long>> groups = new ArrayList<>();
            for (int offset = 0; offset < matchedIds.size(); offset += 500) {
                groups.add(matchedIds.subList(offset, Math.min(offset + 500, matchedIds.size())));
            }
            query.setKeywordModelIdGroups(groups);
        }
        query.setChangeType(type);
        query.setModelId(modelId);
        query.setApprovalStatus(status);
        query.setStatusGroup(group);
        query.setTargetNameLike(mySearchLike(reqVO == null ? null : reqVO.getTargetName(), "目标主数据名称"));
        query.setApplicantNameLike(mySearchLike(reqVO == null ? null : reqVO.getApplicantName(), "申请人名称"));
        query.setProjectId(reqVO == null ? null : reqVO.getProjectId());
        query.setLayerIds(reqVO == null ? null : reqVO.getLayerIds());
        // 展示编号来自工作流。先在本人申请范围内匹配流程实例，再用业务申请 ID 统一约束状态统计和分页。
        String processKeyword = approvalProcessKeyword(reqVO == null ? null : reqVO.getRequestNo());
        Map<String, String> matchedProcesses = null;
        if (!processKeyword.isEmpty()) {
            matchedProcesses = approvalProcessIds(changeRequestMapper.selectMyProcessCandidates(query));
            query.setProcessRequestIdGroups(matchingRequestGroups(matchedProcesses, processKeyword));
        }

        List<MasterMyRequestStatusCountDTO> counts =
                changeRequestMapper.selectMyRequestStatusCounts(query);
        MasterMyRequestPageRespVO result = new MasterMyRequestPageRespVO();
        long all = 0, processing = 0, ended = 0;
        // 草稿计入全部申请，尚未进入审批，因此既不计入处理中也不计入已结束。
        for (MasterMyRequestStatusCountDTO item : counts) {
            long count = item.getRowCount() == null ? 0L : item.getRowCount();
            all += count;
            if ("0".equals(item.getApprovalStatus())) processing += count;
            else if (!MasterChangeApprovalService.DRAFT_STATUS.equals(item.getApprovalStatus())) ended += count;
        }
        result.setAllCount(all);
        result.setProcessingCount(processing);
        result.setEndedCount(ended);
        IPage<MasterMyRequestRowDTO> dataPage = changeRequestMapper.selectMyRequestPage(
                new Page<>(page, size), query, reqVO);
        List<MasterMyRequestRowDTO> pageRows = dataPage.getRecords();
        // 先按申请头分页，再批量读取本页明细，避免一张批量申请占用多条分页记录。
        List<Long> requestIds = pageRows.stream().map(MasterMyRequestRowDTO::getRequestId)
                .collect(java.util.stream.Collectors.toList());
        Map<Long, Set<String>> masterDataIds = new HashMap<>();
        for (MasterChangeRequestItemQueryDTO detail : changeRequestItemService.getItemsForRequests(requestIds)) {
            if (detail.getRecordId() == null) continue;
            masterDataIds.computeIfAbsent(detail.getRequestId(), key -> new LinkedHashSet<>())
                    .add(toId(detail.getRecordId()));
        }
        Map<Long, ModelBaseRespDTO> displayModels = new HashMap<>();
        for (ModelBaseRespDTO model : modelBaseApi.getModelBaseList(pageRows.stream()
                .map(MasterMyRequestRowDTO::getModelId).collect(java.util.stream.Collectors.toList()))) {
            displayModels.put(model.getId(), model);
        }
        List<MasterMyRequestRespVO> rows = new ArrayList<>();
        Map<String, String> processIds = matchedProcesses != null ? matchedProcesses
                : approvals.getProcessInstanceIds(pageRows, MasterMyRequestRowDTO::getChangeType, MasterMyRequestRowDTO::getRequestId);
        SysUser applicant = sysUserService.selectUserById(applicantId);
        for (MasterMyRequestRowDTO row : pageRows) {
            MasterMyRequestRespVO item = new MasterMyRequestRespVO();
            item.setRequestId(toId(row.getRequestId()));
            item.setRequestNo(MasterChangeApprovalService.DRAFT_STATUS.equals(row.getApprovalStatus())
                    ? row.getRequestNo() : processIds.get(item.getRequestId()));
            item.setRequestName(row.getRequestName());
            item.setApplyReason(row.getApplyReason());
            item.setApplicantName(applicant == null ? null : applicant.getNickName());
            item.setApplicantPhone(applicant == null ? null : applicant.getPhonenumber());
            // 撤回和重新申请都要求尚未执行，不能只看审批结果决定可用操作。
            item.setCanWithdraw("0".equals(row.getApprovalStatus()) && "0".equals(row.getExecuteStatus()));
            item.setCanReapply(Arrays.asList("2", "3", "4").contains(row.getApprovalStatus())
                    && "0".equals(row.getExecuteStatus()));
            item.setModelId(toId(row.getModelId()));
            ModelBaseRespDTO model = displayModels.get(row.getModelId());
            item.setModel(model);
            item.setModelName(model == null ? null : model.getName());
            item.setModelCode(model == null ? null : model.getCode());
            item.setMasterDataIds(new ArrayList<>(masterDataIds.getOrDefault(row.getRequestId(), Collections.emptySet())));
            item.setChangeType(row.getChangeType());
            item.setApprovalStatus(row.getApprovalStatus());
            item.setExecuteStatus(row.getExecuteStatus());
            item.setSubmitTime(row.getSubmitTime());
            item.setFinishTime(row.getFinishTime());
            item.setExecuteMessage(myNormalizeExecuteMessage(row.getApprovalStatus(), row.getExecuteMessage()));
            item.setFlowInstanceId(flowInstanceId(processIds.get(item.getRequestId()), row.getFlowInstanceId()));
            item.setItemCount(row.getItemCount());
            rows.add(item);
        }
        result.setTotal(dataPage.getTotal());
        result.setRows(rows);
        return result;
    }

    private String mySearchLike(String value, String label) {
        String search = StringUtils.trimToEmpty(value);
        if (search.length() > 100) throw new ServiceException(label + "不能超过100字");
        return containsPattern(search);
    }

    /**
     * 查询当前登录人申请涉及的模型选项。
     *
     * @return 查询结果集合
     */
    @Override
    public List<MasterMyRequestModelRespVO> getMyRequestModelOptions() {
        List<MasterMyRequestModelRespVO> result = new ArrayList<>();
        Map<Long, ModelPublishedRespDTO> models = myPublishedModels(
                changeRequestMapper.selectMyRequestModelIds(myCurrentUserId()));
        for (ModelPublishedRespDTO model : models.values()) {
            MasterMyRequestModelRespVO item = new MasterMyRequestModelRespVO();
            item.setId(toId(model.getId()));
            item.setName(model.getName());
            result.add(item);
        }
        result.sort(Comparator.comparing(MasterMyRequestModelRespVO::getName,
                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
        return result;
    }

    private Map<Long, ModelPublishedRespDTO> myPublishedModels(Collection<Long> modelIds) {
        Map<Long, ModelPublishedRespDTO> models = new LinkedHashMap<>();
        for (Long modelId : new LinkedHashSet<>(modelIds)) {
            if (modelId == null) continue;
            try {
                models.put(modelId, modelPublishedApi.getPublishedModel(modelId));
            } catch (ServiceException ex) {
                // 申请历史独立保留，停用、删除或缺少成功记录的模型不阻断申请查询。
                log.warn("申请关联模型信息不可用，modelId={}", modelId, ex);
            }
        }
        return models;
    }

    /**
     * 查询本人申请详情，严格校验申请人归属。
     *
     * @param requestId 变更申请 ID
     * @return 申请详情及有效申请明细
     */
    @Override
    public MasterChangeRequestDetailRespVO getMyRequestDetail(Long requestId) {
        if (requestId == null || requestId <= 0) throw new ServiceException("申请ID无效");
        Long currentUserId = myCurrentUserId();
        MasterChangeRequestApprovalDTO detailRow =
                changeRequestMapper.selectMyRequestDetail(requestId, currentUserId);
        MasterChangeRequestDetailRespVO detail = assembleRequestDetail(detailRow, true, null, null);
        String processId = detail.getProcessInstanceId();
        if ("0".equals(detail.getApprovalStatus()) && approvalHasText(processId)) {
            detail.setCurrentNode(approvals.getCurrentNodeNames(Collections.singletonList(processId)).get(processId));
        } else if ("1".equals(detail.getApprovalStatus())) {
            String flowInstanceId = detail.getFlowInstanceId();
            MasterChangeApprovalType approvalType = MasterChangeApprovalType.forRequest(
                    detail.getChangeType(), detail.getChangeSource());
            detail.setApprovedTime(flowInstanceId == null ? detail.getSubmitTime()
                    : approvals.getApprovedTime(approvalType, requestId, flowInstanceId));
        }
        return detail;
    }

    /**
     * 在读取申请快照前校验工作流实例和任务归属，只有办理入口需要返回申请人联系方式。
     */
    @Override
    public MasterChangeRequestDetailRespVO getApprovalDetail(Long requestId, String processInstanceId,
                                                             String taskId, boolean readOnly) {
        MasterChangeRequestDO request = changeRequestMapper.selectById(requestId);
        approvals.checkDetailAccess(request, processInstanceId, taskId, readOnly);
        MasterChangeRequestApprovalDTO detailRow =
                changeRequestMapper.selectMyRequestDetail(requestId, request.getApplicantId());
        return assembleRequestDetail(detailRow, !readOnly, processInstanceId, null);
    }

    /**
     * 为本人申请、流程审批和单条主数据历史组装同一份申请详情。
     * 只使用与申请版本匹配的字段配置；模型不可用时仍保留原申请快照。
     *
     * @param detailRow 当前入口按查看权限查出的申请头
     * @param includeApplicantContact 是否允许返回申请人电话
     * @param verifiedProcessInstanceId 已通过鉴权的流程实例 ID，其他入口从工作流登记查询
     * @param masterRecordId 单条主数据历史的记录范围；为空时返回申请的全部有效明细
     * @return 与查看范围对应的申请详情，包含模型信息、申请快照和可见明细
     */
    private MasterChangeRequestDetailRespVO assembleRequestDetail(MasterChangeRequestApprovalDTO detailRow,
                                                                  boolean includeApplicantContact, String verifiedProcessInstanceId, Long masterRecordId) {
        if (detailRow == null) throw new ServiceException("申请不存在或无权查看");
        Long requestId = detailRow.getId();
        SysUser applicant = detailRow.getApplicantId() == null ? null
                : sysUserService.selectUserById(detailRow.getApplicantId());
        MasterChangeRequestDetailRespVO detail = approvalToDetail(detailRow,
                applicant == null ? null : applicant.getNickName(), verifiedProcessInstanceId);
        detail.setModelId(toId(detailRow.getModelId()));
        detail.setInstanceId(toId(detailRow.getInstanceId()));
        detail.setChangeSource(detailRow.getChangeSource());
        detail.setFields(Collections.emptyList());
        detail.setFieldValueLabels(Collections.emptyMap());
        if (includeApplicantContact && applicant != null) {
            detail.setApplicantPhone(applicant.getPhonenumber());
        }
        ModelPublishedRespDTO published = myPublishedModels(Collections.singletonList(detailRow.getModelId()))
                .get(detailRow.getModelId());
        if (published != null) {
            detail.setModelName(published.getName());
            detail.setModelCode(published.getCode());
        }
        try {
            MasterModelRespDTO model = metadataService.getModel(detailRow.getInstanceId());
            // 当前发布版本可能已变化，只有版本一致时才用它的字段和引用名称解释旧快照。
            if (java.util.Objects.equals(model.getModelId(), detailRow.getModelId())
                    && java.util.Objects.equals(model.getModelVersionId(), detailRow.getModelVersionId())) {
                if (approvalHasText(model.getModelName())) detail.setModelName(model.getModelName());
                if (approvalHasText(model.getModelCode())) detail.setModelCode(model.getModelCode());
                detail.setModelVersion(model.getVersionNo());
                detail.setFields(model.getFields());
                detail.setFieldValueLabels(references.displayLabels(model));
            }
        } catch (ServiceException ex) {
            // 模型停用或实例不可用时仍可查看申请历史，字段名称回退为快照编码。
            log.warn("申请历史字段配置不可用，requestId={}", requestId, ex);
        }
        detail.setExecuteMessage(myNormalizeExecuteMessage(
                detail.getApprovalStatus(), detail.getExecuteMessage()));
        // 主数据详情入口仅查询当前记录的快照，避免读取同一批次内的其他主数据。
        List<MasterChangeRequestItemRespVO> items;
        if (masterRecordId == null) {
            items = changeRequestItemService.getApplicationItems(requestId);
        } else {
            items = changeRequestItemService.getApplicationItemsForRecord(requestId, masterRecordId).stream()
                    .map(this::approvalToItem).collect(java.util.stream.Collectors.toList());
        }
        for (MasterChangeRequestItemRespVO item : items) {
            item.setExecuteMessage(myNormalizeExecuteMessage(
                    detail.getApprovalStatus(), item.getExecuteMessage()));
        }
        detail.setItems(items);
        if ("BATCH_IMPORT".equals(detail.getChangeType())) {
            MasterChangeImportDO imported = importMapper.selectByRequestId(requestId);
            if (imported != null) {
                MasterChangeRequestDetailRespVO.ImportInfo info = new MasterChangeRequestDetailRespVO.ImportInfo();
                info.setFileName(imported.getFileName());
                info.setImportMode(imported.getImportMode());
                info.setTemplateVersionNo(imported.getTemplateVersionNo());
                info.setTotalCount(imported.getTotalCount());
                // 本期只有整批校验通过才落库申请，不能使用执行成功数或新增/更新数代替校验通过数。
                info.setPassedCount(imported.getTotalCount());
                detail.setImportInfo(info);
            }
        }
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void withdrawMyRequest(Long requestId) {
        Long applicantId = myCurrentUserId();
        MasterChangeRequestDO request = requireOwnedRequest(requestId, applicantId);
        if (!"0".equals(request.getStatus()) || !"0".equals(request.getExecuteStatus())) {
            throw warning("申请当前状态无法撤回，请刷新后重试");
        }
        String reason = "申请人主动撤回";
        MasterChangeApprovalType approvalType = MasterChangeApprovalType.forRequest(
                request.getChangeType(), request.getChangeSource());
        String processInstanceId = approvals.getProcessInstanceId(approvalType, requestId);
        if (processInstanceId != null) {
            approvals.cancel(approvalType, requestId, processInstanceId, reason);
        }
        Date now = new Date();
        LambdaUpdateWrapper<MasterChangeRequestDO> update = new LambdaUpdateWrapper<>();
        update.eq(MasterChangeRequestDO::getId, requestId)
                .eq(MasterChangeRequestDO::getApplicantId, applicantId)
                .eq(MasterChangeRequestDO::getStatus, "0")
                .eq(MasterChangeRequestDO::getExecuteStatus, "0")
                .eq(MasterChangeRequestDO::getValidFlag, true)
                .eq(MasterChangeRequestDO::getDelFlag, false)
                .set(MasterChangeRequestDO::getStatus, "3")
                .set(MasterChangeRequestDO::getFinishTime, now)
                .set(MasterChangeRequestDO::getTerminateReason, reason)
                .set(MasterChangeRequestDO::getExecuteMessage, null)
                .set(MasterChangeRequestDO::getUpdateBy, String.valueOf(applicantId))
                .setSql("UPDATER_ID = {0}", applicantId)
                .set(MasterChangeRequestDO::getUpdateTime, now);
        int affected = changeRequestMapper.update(null, update);
        if (affected == 0) throw warning("申请当前状态无法撤回，请刷新后重试");
        if (affected != 1) throw new ServiceException("撤回申请失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public MasterChangeRequestSubmitRespVO reapplyMyRequest(Long requestId) {
        Long applicantId = myCurrentUserId();
        MasterChangeRequestDO source = requireOwnedRequest(requestId, applicantId);
        if (!Arrays.asList("MANUAL", "MERGE").contains(source.getChangeSource())) {
            throw warning("当前申请来源不支持重新申请");
        }
        if (!Arrays.asList("2", "3", "4").contains(source.getStatus())
                || !"0".equals(source.getExecuteStatus())) {
            throw warning("只有未执行的已驳回、已撤回或已终止申请可以重新申请");
        }
        maintenanceValidator.validateApplicant(applicantId, source.getChangeType());
        String modelChangedMessage = "主数据模型已变更，请从主数据工作区重新发起申请";
        MasterModelRespDTO model;
        try {
            model = metadataService.getModel(source.getInstanceId());
        } catch (ServiceException ex) {
            // 重新发布后，旧实例可能在读取模型配置时就被拒绝。
            if (!modelPublishedApi.isPublishedInstance(source.getModelId(), source.getInstanceId(), source.getModelVersionId())) {
                throw warning(modelChangedMessage);
            }
            throw ex;
        }
        if (!Objects.equals(model.getModelId(), source.getModelId())
                || !Objects.equals(model.getModelVersionId(), source.getModelVersionId())) {
            throw warning(modelChangedMessage);
        }
        List<MasterChangeRequestItemDO> sourceItems = changeRequestItemService.getItemsForReapply(requestId);
        if (sourceItems.isEmpty()) throw new ServiceException("原申请没有可重新提交的明细");
        if (MasterChangeApprovalType.forRequest(source.getChangeType(), source.getChangeSource())
                == MasterChangeApprovalType.STATUS_CHANGE) {
            String action = sourceItems.get(0).getChangeType();
            if (sourceItems.stream().anyMatch(item -> !Objects.equals(action, item.getChangeType()))) {
                throw warning("原申请包含不同的状态操作，请从主数据工作区重新发起申请");
            }
            MasterChangeRequestBatchSaveReqVO selection = new MasterChangeRequestBatchSaveReqVO();
            selection.setAction(action);
            selection.setApplyReason(source.getApplyReason());
            selection.setRecordIds(sourceItems.stream().map(item -> toId(item.getMasterRecordId()))
                    .collect(java.util.stream.Collectors.toList()));
            return submitStatusChange(source.getInstanceId(), selection, false, applicantId,
                    reapplyApplicantName(source, applicantId), source);
        }
        List<Long> recordIds = sourceItems.stream().map(MasterChangeRequestItemDO::getMasterRecordId)
                .filter(java.util.Objects::nonNull).distinct().collect(java.util.stream.Collectors.toList());
        lockAndCheckPendingMaintenance(source.getModelId(), recordIds);
        Map<Long, String> currentVersions = submissionCurrentVersions(source.getModelId(), recordIds);
        for (MasterChangeRequestItemDO sourceItem : sourceItems) {
            if (sourceItem.getMasterRecordId() == null) continue;
            String currentVersion = currentVersions.get(sourceItem.getMasterRecordId());
            if (!java.util.Objects.equals(currentVersion, sourceItem.getCurrentVersionNo())) {
                throw warning("主数据已发生变化，请从主数据工作区重新发起申请");
            }
        }
        String applicantName = reapplyApplicantName(source, applicantId);
        MasterChangeRequestDO request = new MasterChangeRequestDO();
        request.setRequestNo(submissionRequestNo());
        request.setModelId(source.getModelId());
        request.setModelVersionId(source.getModelVersionId());
        request.setInstanceId(source.getInstanceId());
        request.setSourceRequestId(source.getId());
        request.setChangeType(source.getChangeType());
        request.setChangeSource(source.getChangeSource());
        request.setRequestName(source.getRequestName());
        request.setApplyReason(source.getApplyReason());
        MasterChangeApprovalType approvalType = initializeRequest(request, applicantId, applicantName, sourceItems.size());
        request.setRemark("由申请 " + source.getRequestNo() + " 重新发起"
                + (approvalType == null ? "，审核通过后等待执行" : "，等待审批"));
        if (changeRequestMapper.insert(request) != 1 || request.getId() == null) {
            throw new ServiceException("重新建立申请失败");
        }
        List<MasterChangeRequestItemDO> newItems = new ArrayList<>(sourceItems.size());
        for (MasterChangeRequestItemDO sourceItem : sourceItems) {
            MasterChangeRequestItemDO item = new MasterChangeRequestItemDO();
            item.setRequestId(request.getId());
            item.setItemNo(sourceItem.getItemNo());
            item.setMasterRecordId(sourceItem.getMasterRecordId());
            item.setChangeType(sourceItem.getChangeType());
            item.setBeforeData(sourceItem.getBeforeData());
            item.setProposedData(sourceItem.getProposedData());
            item.setBeforeStatus(sourceItem.getBeforeStatus());
            item.setTargetStatus(sourceItem.getTargetStatus());
            item.setCurrentVersionId(sourceItem.getCurrentVersionId());
            item.setCurrentVersionNo(sourceItem.getCurrentVersionNo());
            item.setRemark("由申请 " + source.getRequestNo() + " 重新发起");
            changeRequestItemService.initializeItem(item, applicantId, applicantName);
            newItems.add(item);
        }
        if (!changeRequestItemService.insertItems(newItems)) throw new ServiceException("重新建立申请明细失败");
        if (approvalType != null && approvalType.usesDraft()) return submitMaintenanceDraft(request.getId());
        if (approvalType == MasterChangeApprovalType.BATCH_IMPORT) {
            MasterChangeImportDO importRecord = importMapper.selectByRequestId(source.getId());
            if (importRecord != null) {
                importRecord.setId(null);
                insertImportRecord(importRecord, request);
            }
        }
        return submitOrEnqueue(request, approvalType);
    }

    private String reapplyApplicantName(MasterChangeRequestDO source, Long applicantId) {
        SysUser user = sysUserService.selectUserById(applicantId);
        if (user == null) return source.getApplicantName();
        return approvalHasText(user.getNickName()) ? user.getNickName() : user.getUserName();
    }

    /**
     * 只读查询当前申请人名下的有效申请，不获取行锁。
     */
    private MasterChangeRequestDO requireOwnedRequest(Long requestId, Long applicantId) {
        return requireOwnedRequest(requestId, applicantId, false);
    }

    /**
     * 校验申请有效性和申请人归属。修改申请状态前可在事务内锁定同一行，避免并发提交。
     *
     * @param requestId 维护申请主键，不是流程实例 ID
     * @param applicantId 当前登录用户 ID，必须与原申请人一致
     * @param lock 是否在查询时获取申请行锁
     * @return 已确认有效且属于该申请人的申请记录
     */
    private MasterChangeRequestDO requireOwnedRequest(Long requestId, Long applicantId, boolean lock) {
        if (requestId == null || requestId <= 0) {
            throw new ServiceException("申请ID无效", HttpStatus.BAD_REQUEST);
        }
        MasterChangeRequestDO request = lock
                ? changeRequestMapper.selectOne(new LambdaQueryWrapper<MasterChangeRequestDO>()
                .eq(MasterChangeRequestDO::getId, requestId).last("FOR UPDATE"))
                : changeRequestMapper.selectById(requestId);
        if (request == null || !Boolean.TRUE.equals(request.getValidFlag()) || Boolean.TRUE.equals(request.getDelFlag())) {
            throw new ServiceException("申请不存在或已失效", HttpStatus.NOT_FOUND);
        }
        if (!applicantId.equals(request.getApplicantId())) {
            throw new ServiceException("无权操作他人的申请", HttpStatus.FORBIDDEN);
        }
        return request;
    }

    private Long myCurrentUserId() {
        Long id = SecurityUtils.getUserId();
        if (id == null || id <= 0) throw new ServiceException("请先登录");
        return id;
    }

    /**
     * 审批中尚无最终执行结果，隐藏可能残留的执行说明。
     */
    private String myNormalizeExecuteMessage(String approvalStatus, String value) {
        return "0".equals(approvalStatus) ? null : value;
    }

    /**
     * 仅返回当前记录实际关联的直接维护申请，批量申请用 EXISTS 去重。
     */
    @Override
    public MasterRecordRequestPageRespVO getRecordApprovalPage(Long instanceId, Long masterDataId,
                                                               MasterRecordRequestPageReqVO reqVO) {
        Long modelId = approvalCheckedRecordModelId(instanceId, masterDataId);
        String processKeyword = approvalProcessKeyword(reqVO == null ? null : reqVO.getRequestNo());
        int page = reqVO == null || reqVO.getPageNum() == null ? 1 : Math.max(1, reqVO.getPageNum());
        int size = reqVO == null || reqVO.getPageSize() == null ? 10
                : Math.max(1, Math.min(100, reqVO.getPageSize()));
        try {
            MasterRecordRequestPageRespVO response = new MasterRecordRequestPageRespVO();
            // 申请编号来自工作流，按编号搜索要先找出命中的申请主键，再分页才能得到正确总数。
            Map<String, String> matchedProcesses = processKeyword.isEmpty() ? null : approvalProcessIds(
                    changeRequestMapper.selectRecordProcessCandidates(modelId, masterDataId, reqVO));
            IPage<MasterChangeRequestApprovalDTO> dataPage = changeRequestMapper.selectRecordApprovalPage(
                    new Page<>(page, size), modelId, masterDataId,
                    matchedProcesses == null ? null : matchingRequestGroups(matchedProcesses, processKeyword), reqVO);
            response.setTotal(dataPage.getTotal());
            if (response.getTotal() == 0L) {
                response.setRows(Collections.emptyList());
                return response;
            }
            List<MasterChangeRequestRespVO> result = new ArrayList<>();
            Map<Long, SysUser> applicants = new HashMap<>();
            // 有编号筛选时复用匹配结果；无筛选时只查当前页的流程，避免遍历全部历史。
            Map<String, String> processIds = matchedProcesses != null ? matchedProcesses : approvalProcessIds(dataPage.getRecords());
            List<String> pendingIds = dataPage.getRecords().stream()
                    .filter(row -> "0".equals(row.getStatus()))
                    .map(row -> processIds.get(toId(row.getId()))).filter(this::approvalHasText)
                    .collect(java.util.stream.Collectors.toList());
            Map<String, String> currentNodes = approvals.getCurrentNodeNames(pendingIds);
            for (MasterChangeRequestApprovalDTO row : dataPage.getRecords()) {
                Long applicantId = row.getApplicantId();
                if (applicantId != null && !applicants.containsKey(applicantId)) {
                    applicants.put(applicantId, sysUserService.selectUserById(applicantId));
                }
                SysUser applicant = applicants.get(applicantId);
                String processId = processIds.get(toId(row.getId()));
                MasterChangeRequestRespVO item = approvalToRow(row,
                        applicant == null ? null : applicant.getNickName(), processId);
                item.setApplicantId(toId(applicantId));
                if (processId != null) item.setCurrentNode(currentNodes.get(processId));
                result.add(item);
            }
            response.setRows(result);
            return response;
        } catch (ServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("查询单条主数据审批记录失败，instanceId={}, masterDataId={}", instanceId, masterDataId, ex);
            throw new ServiceException("主数据审批记录查询失败");
        }
    }

    /**
     * 返回申请头信息，但申请明细严格限定为当前主数据，避免批量申请泄露其他记录。
     */
    @Override
    public MasterChangeRequestDetailRespVO getRecordApprovalDetail(Long instanceId, Long masterDataId, Long requestId) {
        if (requestId == null || requestId <= 0) throw new ServiceException("审批申请ID格式无效");
        Long modelId = approvalCheckedRecordModelId(instanceId, masterDataId);
        try {
            MasterChangeRequestApprovalDTO request = changeRequestMapper.selectRecordApprovalDetail(
                    modelId, masterDataId, requestId);
            if (request == null) throw new ServiceException("当前主数据无此维护审批申请");
            return assembleRequestDetail(request, false, null, masterDataId);
        } catch (ServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("查询单条主数据审批详情失败，instanceId={}, masterDataId={}, requestId={}",
                    instanceId, masterDataId, requestId, ex);
            throw new ServiceException("主数据审批详情查询失败");
        }
    }

    /**
     * 确认记录确实存在于指定发布实例的权威表中，再使用所属模型 ID 查询关联申请。
     */
    private Long approvalCheckedRecordModelId(Long instanceId, Long masterDataId) {
        if (masterDataId == null || masterDataId <= 0) throw new ServiceException("主数据ID格式无效");
        MasterModelRespDTO model = metadataService.getModel(instanceId);
        MasterRecordUtils.requireRecord(dataQueryRepository, model, masterDataId);
        return model.getModelId();
    }

    /**
     * 分页查询当前模型的维护审批申请。
     *
     * @param instanceId 模型物化实例 ID
     * @param req        查询参数
     * @return 当前模型的审批申请分页列表及统计信息
     */
    @Override
    public MasterChangeRequestPageRespVO getApprovalPage(Long instanceId, MasterChangeRequestPageReqVO req) {
        MasterModelRespDTO model = metadataService.getModel(instanceId);
        MasterChangeRequestQueryDTO query = new MasterChangeRequestQueryDTO();
        query.setModelId(model.getModelId());
        if (approvalHasText(req.getChangeType())) {
            String changeType = req.getChangeType().trim().toUpperCase(Locale.ROOT);
            if (!APPROVAL_CHANGE_TYPES.contains(changeType)) throw new ServiceException("无效的维护操作类型");
            query.setChangeType(changeType);
        }
        if (approvalHasText(req.getApprovalStatus())) {
            String status = req.getApprovalStatus().trim();
            if (!APPROVAL_STATUSES.contains(status)) throw new ServiceException("无效的审批状态");
            query.setApprovalStatus(status);
        }
        query.setRequestNameLike(containsPattern(StringUtils.trimToEmpty(req.getRequestName())));
        if (approvalHasText(req.getMasterDataId())) {
            try {
                query.setMasterDataId(Long.valueOf(req.getMasterDataId().trim()));
            } catch (NumberFormatException ex) {
                throw new ServiceException("主数据ID格式无效");
            }
        }
        try {
            applyApprovalRecordFilters(instanceId, model, req, query);
            MasterChangeRequestPageRespVO response = approvalSummary(model.getModelId());
            int pageNum = req.getPageNum() == null ? 1 : Math.max(1, req.getPageNum());
            int pageSize = req.getPageSize() == null ? 10 : Math.max(1, Math.min(100, req.getPageSize()));
            IPage<MasterChangeRequestApprovalDTO> dataPage = changeRequestMapper.selectApprovalPage(
                    new Page<>(pageNum, pageSize), query, req);
            response.setTotal(dataPage.getTotal());
            if (response.getTotal() == 0L) {
                response.setRows(Collections.emptyList());
                return response;
            }
            List<MasterChangeRequestApprovalDTO> rows = dataPage.getRecords();
            Map<String, String> processIds = approvalProcessIds(rows);
            Map<Long, SysUser> applicants = new HashMap<>();
            Map<Long, List<MasterChangeRequestItemQueryDTO>> itemsByRequest = pageApprovalItems(rows);
            List<MasterChangeRequestRespVO> result = new ArrayList<>();
            for (MasterChangeRequestApprovalDTO row : rows) {
                Long applicantId = row.getApplicantId();
                if (applicantId != null && !applicants.containsKey(applicantId)) {
                    applicants.put(applicantId, sysUserService.selectUserById(applicantId));
                }
                SysUser applicant = applicants.get(applicantId);
                MasterChangeRequestRespVO item = approvalToRow(row, applicant == null ? null : applicant.getNickName(),
                        processIds.get(toId(row.getId())));
                item.setApplicantId(toId(applicantId));
                List<MasterChangeRequestItemQueryDTO> items =
                        itemsByRequest.getOrDefault(row.getId(), Collections.emptyList());
                item.setMasterDataIds(items.stream().map(MasterChangeRequestItemQueryDTO::getRecordId)
                        .filter(Objects::nonNull).distinct().map(this::toId).collect(java.util.stream.Collectors.toList()));
                item.setTargetSummary(MasterTargetSummaryFormatter.format(row.getChangeType(), items));
                result.add(item);
            }
            response.setRows(result);
            return response;
        } catch (ServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("查询权威主数据维护审批失败，instanceId={}", instanceId, ex);
            throw new ServiceException("维护审批查询失败，请检查申请数据");
        }
    }

    /**
     * 在权威表上匹配名称和来源，再用记录 ID 筛选审批申请。
     */
    private void applyApprovalRecordFilters(Long instanceId, MasterModelRespDTO model, MasterChangeRequestPageReqVO req,
                                            MasterChangeRequestQueryDTO query) {
        Set<Long> recordIds = approvalHasText(req.getTreeId())
                ? dataService.getCategoryDescendantIds(instanceId, req.getTreeId()) : null;
        String dataSource = approvalHasText(req.getDataSource()) ? req.getDataSource().trim() : null;
        if (approvalHasText(req.getMasterDataName()) || dataSource != null) {
            MasterDataQueryDTO condition = new MasterDataQueryDTO();
            condition.setColumnMappings(model.getColumnMappings());
            condition.setCategoryIds(recordIds);
            if (query.getMasterDataId() != null)
                condition.setRecordIds(Collections.singletonList(query.getMasterDataId()));
            if (approvalHasText(req.getMasterDataName())) {
                condition.setName(req.getMasterDataName().trim());
                condition.setNameColumn(model.getFields().stream().filter(field -> Boolean.TRUE.equals(field.getNameField()))
                        .map(MasterFieldRespDTO::getCode).findFirst()
                        .orElseThrow(() -> new ServiceException("模型缺少主数据名称字段")));
            }
            recordIds = dataQueryRepository.selectApprovalRecordIds(model.getDatasourceId(),
                    MaintenanceData.table(model), condition, dataSource);
        }
        if (recordIds != null) query.setRecordIdBatches(approvalBatches(recordIds));
    }

    /**
     * 匹配的 ID 每 500 个一批。未命中时用不可能的 ID 占位，避免空条件查出所有申请。
     */
    private List<List<Long>> approvalBatches(Set<Long> recordIds) {
        List<Long> ids = new ArrayList<>(recordIds);
        List<List<Long>> result = new ArrayList<>();
        if (ids.isEmpty()) {
            result.add(Collections.singletonList(Long.MIN_VALUE));
            return result;
        }
        for (int start = 0; start < ids.size(); start += 500) {
            int end = Math.min(start + 500, ids.size());
            result.add(new ArrayList<>(ids.subList(start, end)));
        }
        return result;
    }

    /**
     * 只查询当前页申请的有效明细，避免逐行读取详情造成 N+1 查询。
     */
    private Map<Long, List<MasterChangeRequestItemQueryDTO>> pageApprovalItems(List<MasterChangeRequestApprovalDTO> requests) {
        List<Long> ids = requests.stream().map(MasterChangeRequestApprovalDTO::getId)
                .collect(java.util.stream.Collectors.toList());
        return changeRequestItemService.getItemsForRequests(ids).stream()
                .collect(java.util.stream.Collectors.groupingBy(MasterChangeRequestItemQueryDTO::getRequestId));
    }

    /**
     * 查询当前模型中的指定申请详情。
     *
     * @param instanceId 模型物化实例 ID
     * @param requestId  变更申请 ID
     * @return 申请详情及有效申请明细
     */
    @Override
    public MasterChangeRequestDetailRespVO getApprovalDetail(Long instanceId, Long requestId) {
        MasterModelRespDTO model = metadataService.getModel(instanceId);
        try {
            MasterChangeRequestApprovalDTO request = changeRequestMapper.selectApprovalDetail(
                    model.getModelId(), requestId);
            if (request == null) throw new ServiceException("维护审批申请不存在");
            SysUser applicant = request.getApplicantId() == null ? null
                    : sysUserService.selectUserById(request.getApplicantId());
            MasterChangeRequestDetailRespVO response = approvalToDetail(request,
                    applicant == null ? null : applicant.getNickName());
            response.setItems(changeRequestItemService.getApplicationItems(requestId));
            return response;
        } catch (ServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("查询维护审批详情失败，instanceId={}, requestId={}", instanceId, requestId, ex);
            throw new ServiceException("维护审批详情查询失败");
        }
    }

    /**
     * 按模型汇总有效申请数量。全部数量还包括撤回、终止等未单列的状态。
     */
    private MasterChangeRequestPageRespVO approvalSummary(Long modelId) {
        MasterChangeRequestPageRespVO response = new MasterChangeRequestPageRespVO();
        response.setPendingCount(0L);
        response.setPassedCount(0L);
        response.setRejectedCount(0L);
        response.setAllCount(0L);
        List<MasterChangeRequestStatusCountDTO> rows = changeRequestMapper.selectApprovalStatusCounts(modelId);
        for (MasterChangeRequestStatusCountDTO row : rows) {
            long count = row.getRowCount() == null ? 0L : row.getRowCount();
            response.setAllCount(response.getAllCount() + count);
            String status = row.getStatus();
            if ("0".equals(status)) response.setPendingCount(count);
            else if ("1".equals(status)) response.setPassedCount(count);
            else if ("2".equals(status)) response.setRejectedCount(count);
        }
        return response;
    }

    /**
     * 按维护操作类型批量查询业务申请 ID 对应的流程实例 ID，供编号筛选和列表展示复用。
     */
    private Map<String, String> approvalProcessIds(List<MasterChangeRequestApprovalDTO> rows) {
        return approvals.getProcessInstanceIds(rows,
                MasterChangeRequestApprovalDTO::getChangeType, MasterChangeRequestApprovalDTO::getId);
    }

    /**
     * 规范化流程编号查询词。去除首尾空白后限制为 100 个字符，并统一大小写进行字面匹配。
     */
    private String approvalProcessKeyword(String value) {
        String keyword = StringUtils.trimToEmpty(value);
        if (keyword.length() > 100) throw new ServiceException("申请编号不能超过100字");
        return keyword.toLowerCase(Locale.ROOT);
    }

    /**
     * 按流程实例 ID 在有权查询的申请中筛选，统计和分页共用相同的结果。
     */
    private List<List<Long>> matchingRequestGroups(Map<String, String> processIds, String keyword) {
        Set<Long> matches = new HashSet<>();
        processIds.forEach((requestId, processId) -> {
            if (approvalHasText(processId) && processId.toLowerCase(Locale.ROOT).contains(keyword)) {
                matches.add(Long.valueOf(requestId));
            }
        });
        return approvalBatches(matches);
    }

    // 审批列表及详情的申请编号与字段映射

    /**
     * 将申请头转换为审批列表行，使用流程编号作为展示编号，历史流程号仅用于兼容跳转。
     */
    private MasterChangeRequestRespVO approvalToRow(MasterChangeRequestApprovalDTO row, String applicantName,
                                                    String processInstanceId) {
        MasterChangeRequestRespVO item = new MasterChangeRequestRespVO();
        item.setRequestId(toId(row.getId()));
        item.setRequestNo(processInstanceId);
        item.setRequestName(row.getRequestName());
        item.setChangeType(row.getChangeType());
        item.setApplicantName(approvalHasText(applicantName) ? applicantName : null);
        item.setSubmitTime(row.getSubmitTime());
        item.setFinishTime(row.getFinishTime());
        item.setApprovalStatus(row.getStatus());
        item.setExecuteStatus(row.getExecuteStatus());
        item.setFlowInstanceId(flowInstanceId(processInstanceId, row.getFlowInstanceId()));
        item.setItemCount(row.getItemCount());
        return item;
    }

    /**
     * 从业务入口读取申请头，流程编号通过工作流登记解析。
     */
    private MasterChangeRequestDetailRespVO approvalToDetail(MasterChangeRequestApprovalDTO row, String applicantName) {
        return approvalToDetail(row, applicantName, null);
    }

    /**
     * 组装不含明细的申请头。优先复用已经核验的流程实例，只有草稿沿用业务申请单号。
     */
    private MasterChangeRequestDetailRespVO approvalToDetail(MasterChangeRequestApprovalDTO row, String applicantName,
                                                             String verifiedProcessInstanceId) {
        MasterChangeRequestDetailRespVO item = new MasterChangeRequestDetailRespVO();
        item.setRequestId(toId(row.getId()));
        item.setRequestName(row.getRequestName());
        item.setChangeType(row.getChangeType());
        item.setApprovalStatus(row.getStatus());
        item.setExecuteStatus(row.getExecuteStatus());
        item.setApplicantName(approvalHasText(applicantName) ? applicantName : null);
        item.setApplyReason(row.getApplyReason());
        String processInstanceId = verifiedProcessInstanceId;
        if (processInstanceId == null) {
            processInstanceId = approvals.getProcessInstanceId(
                    MasterChangeApprovalType.forRequest(row.getChangeType(), row.getChangeSource()), row.getId());
        }
        item.setProcessInstanceId(processInstanceId);
        item.setRequestNo(MasterChangeApprovalService.DRAFT_STATUS.equals(row.getStatus())
                ? row.getRequestNo() : processInstanceId);
        item.setFlowInstanceId(flowInstanceId(processInstanceId, row.getFlowInstanceId()));
        item.setItemCount(row.getItemCount());
        item.setSuccessItemCount(row.getSuccessItemCount());
        item.setFailItemCount(row.getFailItemCount());
        item.setSubmitTime(row.getSubmitTime());
        item.setFinishTime(row.getFinishTime());
        item.setTerminateReason(row.getTerminateReason());
        item.setExecuteMessage(row.getExecuteMessage());
        return item;
    }

    /**
     * 将审批明细转为只读快照，同时保留原记录和执行结果的主数据 ID。
     */
    private MasterChangeRequestItemRespVO approvalToItem(MasterChangeRequestItemQueryDTO row) {
        MasterChangeRequestItemRespVO item = new MasterChangeRequestItemRespVO();
        item.setItemId(toId(row.getId()));
        item.setItemNo(row.getItemNo());
        item.setMasterRecordId(toId(row.getMasterRecordId()));
        item.setResultMasterRecordId(toId(row.getResultMasterRecordId()));
        item.setChangeType(row.getChangeType());
        item.setBeforeStatus(row.getBeforeStatus());
        item.setTargetStatus(row.getTargetStatus());
        item.setCurrentVersionNo(row.getCurrentVersionNo());
        item.setTargetVersionNo(row.getTargetVersionNo());
        item.setBeforeData(row.getBeforeData());
        item.setProposedData(row.getProposedData());
        item.setExecuteStatus(row.getExecuteStatus());
        item.setExecuteMessage(row.getExecuteMessage());
        return item;
    }

    private String toId(Long value) {
        return value == null ? null : String.valueOf(value);
    }

    /**
     * 优先返回工作流登记的实例 ID；没有登记时兼容旧申请保存的数值流程号。
     */
    private String flowInstanceId(String processInstanceId, Long legacyId) {
        return processInstanceId == null ? toId(legacyId) : processInstanceId;
    }

    private boolean approvalHasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * 对应 Mapper 中的 ESCAPE '!'，把用户输入的通配符按字面量匹配。
     */
    private String containsPattern(String value) {
        return value.isEmpty() ? null : "%" + value.toLowerCase(Locale.ROOT)
                .replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }

    /**
     * 只读校验单条维护申请。
     *
     * @param instanceId 模型物化实例 ID
     * @param request    业务请求参数
     * @return 校验结果及问题明细
     */
    @Override
    public MasterChangeValidateRespVO validateMaintenance(Long instanceId,
                                                          MasterChangeRequestSaveReqVO request) {
        return validateMaintenance(instanceId, request, true);
    }

    /**
     * 按新增、修改或状态操作分派校验，返回字段级错误，不写入正式数据。
     *
     * @param instanceId 存放目标主数据的模型物化实例 ID
     * @param request 单条维护的操作类型、目标记录和提交值
     * @param allowUnassignedAutomatic 新增预校验时允许自动编码尚未分配，正式生成后必须重新校验
     * @return 单条申请的校验结果及各字段的失败原因
     */
    private MasterChangeValidateRespVO validateMaintenance(Long instanceId,
                                                           MasterChangeRequestSaveReqVO request, boolean allowUnassignedAutomatic) {
        if (request == null) throw new ServiceException("申请内容不能为空");
        MasterModelRespDTO model = metadataService.getModel(instanceId);
        MasterChangeValidateRespVO response = new MasterChangeValidateRespVO();
        Map<String, String> errors = response.getErrors();
        String mode = request.getMode();
        boolean create = "CREATE".equals(mode);
        boolean update = "UPDATE".equals(mode);
        boolean lifecycle = MasterLifecycleRules.isAction(mode);
        if (!update && !create && !lifecycle) {
            errors.put("mode", "不支持的申请类型");
            response.setValid(false);
            return response;
        }
        // 单条状态变更沿用批量入口的权限和状态流转规则，不按普通字段修改处理。
        if (lifecycle) {
            StatusSelection status = validateStatusSelection(model, singleStatusSelection(request), myCurrentUserId());
            MasterChangeValidateRespVO validation = singleStatusValidation(status.validation);
            validation.getErrors().putAll(singleStatusInputErrors(request));
            validation.setValid(validation.getErrors().isEmpty());
            return validation;
        }
        Long recordId = null;
        Map<String, Object> original = null;
        if (update) {
            recordId = parsePositiveId(request.getRecordId());
            if (recordId == null) {
                errors.put("recordId", "主数据ID格式无效");
            } else {
                original = dataService.getRecord(instanceId, recordId);
                if (!"1".equals(String.valueOf(original.get("STATUS")))) {
                    errors.put("recordId", "只有生效状态的主数据可修改");
                }
                List<MasterChangeRequestItemQueryDTO> pending = changeRequestMapper.selectPendingRecordRequests(
                        model.getModelId(), Collections.singletonList(recordId));
                if (pending != null && !pending.isEmpty()) {
                    errors.put("recordId", pendingMaintenanceMessage(pending.get(0)));
                }
            }
        } else if (approvalHasText(request.getRecordId())) {
            errors.put("recordId", "新增申请不能指定来源主数据ID");
        }
        Map<String, String> values = request.getValues();
        if (values == null) values = new HashMap<>();
        if (values.size() > 200) throw new ServiceException("申请字段数量超限");
        if (update) {
            Set<String> automaticFields = maintenanceValidator.automaticFieldCodes(model);
            values.keySet().stream()
                    .filter(Objects::nonNull)
                    .filter(code -> automaticFields.contains(code.toUpperCase(Locale.ROOT)))
                    .forEach(code -> errors.put(code, "自动编码字段由模型编码方案维护，不允许修改"));
        } else {
            if (!errors.isEmpty()) return response;
            values = allowUnassignedAutomatic
                    ? maintenanceValidator.withDefaultsForCreate(model, values)
                    : maintenanceValidator.withDefaults(model, values);
        }
        if (create || recordId != null) {
            errors.putAll(validateMaintenanceValues(model, recordId, original, values, allowUnassignedAutomatic));
            if (errors.containsKey("mode")) return response;
        }
        maintenanceValidateParent(model, instanceId, request.getParentId(), recordId, errors);
        submodelService.validateChanges(instanceId, model, mode, recordId, request.getSubmodelChanges(), errors);
        response.setValid(errors.isEmpty());
        return response;
    }

    /**
     * 单条维护和文件导入共用字段规则。新增校验补齐默认值后的数据，修改校验合并后的完整记录。
     *
     * @param model 当前发布的模型及业务字段
     * @param recordId 已核实的修改目标 ID，新增时为空
     * @param original 本次校验读取的原记录，仅修改时使用
     * @param values 待新增的值或本次修改的字段
     * @param allowUnassignedAutomatic 新增预校验时允许尚未生成自动编码
     * @return 字段校验错误，空映射表示通过
     */
    private Map<String, String> validateMaintenanceValues(MasterModelRespDTO model, Long recordId,
                                                          Map<String, Object> original, Map<String, String> values,
                                                          boolean allowUnassignedAutomatic) {
        if (recordId != null) {
            // 显式提交的空值表示清空，只有未提交的字段才保留原值。
            Map<String, String> effectiveValues = submissionBusinessSnapshot(model, original);
            effectiveValues.putAll(values);
            return maintenanceValidator.validate(model, effectiveValues, recordId);
        }
        if (!"NORMAL".equalsIgnoreCase(model.getModelType()) && !"CATEGORY".equalsIgnoreCase(model.getModelType())) {
            return Collections.singletonMap("mode", "当前模型类型不支持单条新增");
        }
        return maintenanceValidator.validate(model, values, null, allowUnassignedAutomatic);
    }

    private MasterChangeRequestBatchSaveReqVO singleStatusSelection(MasterChangeRequestSaveReqVO request) {
        MasterChangeRequestBatchSaveReqVO selection = new MasterChangeRequestBatchSaveReqVO();
        selection.setAction(request.getMode());
        selection.setRecordIds(Collections.singletonList(request.getRecordId()));
        selection.setApplyReason(request.getApplyReason());
        selection.setValues(request.getValues());
        return selection;
    }

    private Map<String, String> singleStatusInputErrors(MasterChangeRequestSaveReqVO request) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (request.getSubmodelChanges() != null && !request.getSubmodelChanges().isEmpty()) {
            errors.put("submodelChanges", "状态申请不能修改子模型数据");
        }
        if (approvalHasText(request.getParentId())) errors.put("parentId", "状态申请不能修改父级节点");
        return errors;
    }

    private MasterChangeValidateRespVO singleStatusValidation(MasterChangeBatchValidateRespVO batch) {
        MasterChangeValidateRespVO response = new MasterChangeValidateRespVO();
        response.getErrors().putAll(batch.getErrors());
        if (response.getErrors().isEmpty() && !batch.getRows().isEmpty()) {
            response.getErrors().putAll(batch.getRows().get(0).getErrors());
        }
        response.setValid(batch.isValid());
        return response;
    }

    /**
     * 普通模型不允许指定父级；分类模型只能选取存在且生效的节点，同时禁止选取自身和后代形成环。
     */
    private void maintenanceValidateParent(MasterModelRespDTO model, Long instanceId, String parent,
                                           Long recordId, Map<String, String> errors) {
        if (!"CATEGORY".equals(model.getModelType())) {
            if (approvalHasText(parent)) errors.put("parentId", "普通模型不能设置父级节点");
            return;
        }
        if (model.getColumnMappings() == null || !model.getColumnMappings().containsKey("CATEGORY_ID")) {
            errors.put("parentId", "分类模型父级字段绑定不完整，请检查模型发布配置");
            return;
        }
        if (!approvalHasText(parent)) return;
        Long parentId = parsePositiveId(parent);
        if (parentId == null) {
            errors.put("parentId", "父级节点ID格式无效");
            return;
        }
        List<MasterTreeNodeRespVO> tree = dataService.getTree(instanceId);
        // 移动分类时排除当前节点及其整棵子树，防止把节点挂到自己的后代下面。
        Set<String> forbidden = new HashSet<>();
        if (recordId != null) maintenanceCollectDescendants(maintenanceFind(tree, String.valueOf(recordId)), forbidden);
        if (forbidden.contains(String.valueOf(parentId))) errors.put("parentId", "不能选择当前节点或其后代作为父级");
        else if (maintenanceFind(tree, String.valueOf(parentId)) == null) {
            errors.put("parentId", "父级节点不存在");
        } else {
            try {
                Map<String, Object> parentRow = dataService.getRecord(instanceId, parentId);
                if (!"1".equals(String.valueOf(parentRow.get("STATUS")))) {
                    errors.put("parentId", "父级节点必须处于生效状态");
                }
            } catch (ServiceException ex) {
                errors.put("parentId", "父级节点不存在");
            }
        }
    }

    private MasterTreeNodeRespVO maintenanceFind(List<MasterTreeNodeRespVO> nodes, String id) {
        for (MasterTreeNodeRespVO node : nodes) {
            if (id.equals(node.getId())) return node;
            MasterTreeNodeRespVO child = maintenanceFind(node.getChildren(), id);
            if (child != null) return child;
        }
        return null;
    }

    private void maintenanceCollectDescendants(MasterTreeNodeRespVO node, Set<String> ids) {
        if (node == null || !ids.add(node.getId())) return;
        for (MasterTreeNodeRespVO child : node.getChildren()) maintenanceCollectDescendants(child, ids);
    }

    /**
     * 将表单或导入行中的主数据 ID 转成正整数，格式不合法时由调用处标注对应的字段错误。
     */
    private Long parsePositiveId(String text) {
        if (text == null) return null;
        try {
            long id = Long.parseLong(text.trim());
            return id > 0 ? id : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /**
     * 只读校验整批维护申请；提交时在写事务中再次校验。
     *
     * @param instanceId 模型物化实例 ID
     * @param request 业务请求参数
     * @return 校验结果及问题明细
     */
    @Transactional(readOnly = true)
    @Override
    public MasterChangeBatchValidateRespVO validateBatch(Long instanceId, MasterChangeRequestBatchSaveReqVO request) {
        Long applicantId = myCurrentUserId();
        if (request == null) throw new ServiceException("批量申请内容不能为空");
        return validateBatch(metadataService.getModel(instanceId), request, applicantId, new LinkedHashMap<>());
    }

    /**
     * 预校验与正式提交共用同一批量校验入口，按操作类型分派并汇总行错误。
     *
     * @param model 当前发布实例的模型、业务字段和物理列映射
     * @param request 批量修改、文件导入或状态变更的待校验内容
     * @param applicantId 本次校验使用的数据权限主体
     * @param records 批量修改和导入共用的原记录，供本次提交制作变更前快照
     * @return 批次错误和按输入顺序排列的逐行结果
     */
    private MasterChangeBatchValidateRespVO validateBatch(MasterModelRespDTO model,
                                                          MasterChangeRequestBatchSaveReqVO request,
                                                          Long applicantId, Map<Long, Map<String, Object>> records) {
        String mode = request.getMode();
        if ("BATCH_STATUS".equals(mode)) return validateStatusSelection(model, request, applicantId).validation;

        maintenanceValidator.validateApplicant(applicantId, mode);
        MasterChangeBatchValidateRespVO result = new MasterChangeBatchValidateRespVO();
        validateBatchReason(StringUtils.trimToEmpty(request.getApplyReason()), result);

        if ("BATCH_UPDATE".equals(mode)) {
            batchValidateUpdate(model, request, result, records);
        } else if ("BATCH_IMPORT".equals(mode)) {
            batchValidateImport(model, request, applicantId, result, records);
        } else {
            result.getErrors().put("mode", "不支持的批量申请类型");
        }
        completeBatchValidation(result);
        return result;
    }

    /**
     * 按 Unicode 码点检查批量申请原因，避免将一个补充字符计作两个字。
     */
    private void validateBatchReason(String reason, MasterChangeBatchValidateRespVO result) {
        if (reason.isEmpty()) result.getErrors().put("applyReason", "请输入申请原因");
        else if (reason.codePointCount(0, reason.length()) > 500) {
            result.getErrors().put("applyReason", "申请原因不能超过500字");
        }
    }

    /**
     * 按行错误汇总通过数，只有批次参数有效、明细非空且所有行均通过时才允许提交。
     */
    private void completeBatchValidation(MasterChangeBatchValidateRespVO result) {
        result.setTotal(result.getRows().size());
        result.setPassed((int) result.getRows().stream().filter(row -> row.getErrors().isEmpty()).count());
        result.setValid(result.getErrors().isEmpty() && result.getTotal() > 0
                && result.getPassed() == result.getTotal());
    }

    /**
     * 单条和批量状态申请共用选中记录校验，返回逐行结果及本次核验过的原始记录。
     */
    private StatusSelection validateStatusSelection(MasterModelRespDTO model,
                                                    MasterChangeRequestBatchSaveReqVO request, Long applicantId) {
        MasterChangeBatchValidateRespVO result = new MasterChangeBatchValidateRespVO();
        Map<Long, Map<String, Object>> records = new LinkedHashMap<>();
        String action = request.getAction();
        validateBatchReason(StringUtils.trimToEmpty(request.getApplyReason()), result);
        if (!MasterLifecycleRules.isAction(action)) result.getErrors().put("action", "状态操作无效");
        if (request.getValues() != null && !request.getValues().isEmpty()) {
            result.getErrors().put("values", "状态申请不能修改业务字段");
        }
        if (!"NORMAL".equalsIgnoreCase(model.getModelType()) && !"CATEGORY".equalsIgnoreCase(model.getModelType())) {
            result.getErrors().put("model", "当前模型类型不支持状态变更");
        }
        List<String> ids = request.getRecordIds();
        if (ids == null || ids.isEmpty()) {
            result.getErrors().put("recordIds", "请选择至少一条主数据");
            return new StatusSelection(result, records);
        }
        if (ids.size() > MAX_ROWS) throw warning("单批最多校验500条主数据");

        Map<Long, MasterChangeBatchValidateRespVO.RowResult> rows = new LinkedHashMap<>();
        for (int i = 0; i < ids.size(); i++) {
            MasterChangeBatchValidateRespVO.RowResult row = batchNewRow(i + 1, ids.get(i), action);
            result.getRows().add(row);
            Long recordId = parsePositiveId(ids.get(i));
            if (recordId == null) {
                row.getErrors().put("recordId", "主数据ID格式无效");
            } else if (rows.putIfAbsent(recordId, row) != null) {
                row.getErrors().put("recordId", "同一批次不能重复选择主数据");
            }
        }
        if (result.getErrors().isEmpty()) {
            validateStatusRecords(model, applicantId, action, rows, records);
        } else {
            rows.values().forEach(row -> row.getErrors().put("batch", "请先修正申请参数"));
        }
        completeBatchValidation(result);
        return new StatusSelection(result, records);
    }

    /**
     * 读取选中的正式记录，逐行核对数据权限、当前状态及在途申请。仅对已授权记录查询占用信息。
     */
    private void validateStatusRecords(MasterModelRespDTO model, Long applicantId, String action,
                                       Map<Long, MasterChangeBatchValidateRespVO.RowResult> rows, Map<Long, Map<String, Object>> records) {
        for (Map<String, Object> record : dataQueryRepository.selectRecordsByIds(model.getDatasourceId(),
                MaintenanceData.table(model), model.getColumnMappings(), rows.keySet())) {
            Long recordId = parsePositiveId(submissionValue(record.get("ID")));
            if (records.putIfAbsent(recordId, record) != null) {
                rows.get(recordId).getErrors().put("recordId", "主数据ID存在重复记录");
            }
        }
        maintenanceValidator.validateStatusPermission(applicantId, action);
        Map<Long, MasterChangeRequestItemQueryDTO> pending = pendingByRecord(model.getModelId(), records.keySet());
        rows.forEach((recordId, row) -> {
            Map<String, Object> record = records.get(recordId);
            if (record == null) {
                row.getErrors().put("recordId", "主数据不存在或已删除");
            } else if (MasterLifecycleRules.target(action, submissionValue(record.get("STATUS"))) == null) {
                row.getErrors().put("mode", "当前生命周期不允许此状态操作");
            } else if (pending.containsKey(recordId)) {
                row.getErrors().put("recordId", pendingMaintenanceMessage(pending.get(recordId)));
            }
        });
    }

    /**
     * 按记录 ID 批量索引未办结申请，多个命中项只保留查询结果中的第一条用于冲突提示。
     */
    private Map<Long, MasterChangeRequestItemQueryDTO> pendingByRecord(Long modelId, Set<Long> ids) {
        if (ids.isEmpty()) return Collections.emptyMap();
        Map<Long, MasterChangeRequestItemQueryDTO> pending = new LinkedHashMap<>();
        changeRequestMapper.selectPendingRecordRequests(modelId, new ArrayList<>(ids))
                .forEach(item -> pending.putIfAbsent(item.getRecordId(), item));
        return pending;
    }

    /**
     * 同一批次只读一次正式记录和未办结申请，校验及提交快照共用本次读取的原值。
     *
     * @param context 批次内共用的查询上下文
     * @param model 当前发布的模型及物理列映射
     * @param rows 按主数据 ID 索引的待校验行，不含新增行
     * @param records 以主数据 ID 保存原记录
     * @param missingMessage 指定 ID 不存在时展示的提示，导入文件需引导用户重新导出
     */
    private void loadBatchRecords(RequestContext context, MasterModelRespDTO model,
                                  Map<Long, MasterChangeBatchValidateRespVO.RowResult> rows,
                                  Map<Long, Map<String, Object>> records, String missingMessage) {
        Set<Long> updates = new LinkedHashSet<>();
        for (Map<String, Object> record : dataService.getRecords(context, model, rows.keySet())) {
            Long id = parsePositiveId(submissionValue(record.get("ID")));
            MasterChangeBatchValidateRespVO.RowResult row = rows.get(id);
            if (records.putIfAbsent(id, record) != null) {
                row.getErrors().put("recordId", "主数据ID存在重复记录");
            } else if ("UPDATE".equals(row.getOperation())) {
                updates.add(id);
            }
        }
        Map<Long, MasterChangeRequestItemQueryDTO> pending = pendingByRecord(model.getModelId(), updates);
        rows.forEach((id, row) -> {
            if (!row.getErrors().isEmpty()) return;
            Map<String, Object> original = records.get(id);
            if (original == null) {
                row.getErrors().put("recordId", missingMessage);
            } else if (pending.containsKey(id)) {
                row.getErrors().put("recordId", pendingMaintenanceMessage(pending.get(id)));
            } else if (updates.contains(id) && !"1".equals(String.valueOf(original.get("STATUS")))) {
                row.getErrors().put("recordId", "只有生效状态的主数据可修改");
            }
        });
    }

    /**
     * 校验批量修改的共用字段，再按记录 ID 批量读取原值并合并待改字段。
     * 校验使用合并后的完整业务值，错误仍回填到原始输入行。
     *
     * @param model 当前发布实例的模型、业务字段和物理列映射
     * @param request 选中的记录 ID 和统一赋值的业务字段
     * @param result 保存批次和行级错误，包括重复选中、在途冲突和实际未变更
     * @param records 按主数据 ID 回填本次读取的原值，避免正式提交时逐条重查
     */
    private void batchValidateUpdate(MasterModelRespDTO model, MasterChangeRequestBatchSaveReqVO request,
                                     MasterChangeBatchValidateRespVO result, Map<Long, Map<String, Object>> records) {
        List<String> ids = request.getRecordIds();
        if (ids == null || ids.isEmpty()) {
            result.getErrors().put("recordIds", "请选择至少一条主数据");
            return;
        }
        if (ids.size() > MAX_ROWS) throw new ServiceException("单批最多校验500条主数据");
        ModelPublishedStructureRespDTO structure = maintenanceValidator.requireStructure(model);
        Set<String> automaticFields = maintenanceValidator.automaticFieldCodes(structure);
        if (request.getValues() == null || request.getValues().isEmpty()) {
            result.getErrors().put("values", "请选择至少一个修改字段");
        }
        if (request.getValues() != null) {
            request.getValues().keySet().stream()
                    .filter(Objects::nonNull)
                    .filter(code -> automaticFields.contains(code.toUpperCase(Locale.ROOT)))
                    .forEach(code -> result.getErrors().put(code, "自动编码字段由模型编码方案维护，不允许修改"));
        }
        // 多条记录统一写入同一个非空唯一值会在批次内冲突，仅查库中已有值发现不了。
        if (ids.size() > 1 && request.getValues() != null) {
            for (MasterFieldRespDTO field : model.getFields()) {
                String batchValue = request.getValues().get(field.getCode());
                if (Boolean.TRUE.equals(field.getUnique()) && batchValue != null && !batchValue.trim().isEmpty()) {
                    result.getErrors().put(field.getCode(), "不能将多条主数据的唯一字段统一改为相同值");
                }
            }
        }
        // 结果列表保留所有输入行，索引只收录首次出现的有效 ID，避免重复行覆盖先前的错误。
        Map<Long, MasterChangeBatchValidateRespVO.RowResult> rows = new LinkedHashMap<>();
        for (int i = 0; i < ids.size(); i++) {
            MasterChangeBatchValidateRespVO.RowResult row = batchNewRow(i + 1, ids.get(i), "UPDATE");
            result.getRows().add(row);
            Long recordId = parsePositiveId(ids.get(i));
            if (recordId == null) {
                row.getErrors().put("recordId", "主数据ID格式无效");
            } else if (rows.putIfAbsent(recordId, row) != null) {
                row.getErrors().put("recordId", "同一批次不能重复选择主数据");
            } else if (!result.getErrors().isEmpty()) {
                row.getErrors().put("batch", "请先修正批次参数");
            } else if (request.getValues().size() > 200) {
                row.getErrors().put("recordId", "申请字段数量超限");
            }
        }
        if (rows.values().stream().noneMatch(row -> row.getErrors().isEmpty())) return;

        // 整批读取和后续关联校验共用查询上下文。保留原记录供提交时生成变更前快照。
        try (RequestContext context = dataQueryRepository.openRequest()) {
            loadBatchRecords(context, model, rows, records, "主数据不存在");
            Map<Long, Map<String, String>> effective = new LinkedHashMap<>();
            rows.forEach((id, row) -> {
                if (!row.getErrors().isEmpty()) return;
                Map<String, Object> original = records.get(id);
                // 统一赋值只覆盖勾选字段，必填和关联校验仍要针对每条记录合并后的完整值。
                Map<String, String> values = submissionBusinessSnapshot(model, original);
                values.putAll(request.getValues());
                effective.put(id, values);
            });
            if (effective.isEmpty()) return;
            maintenanceValidator.validateUpdates(model, structure, effective, context).forEach((id, errors) -> {
                MasterChangeBatchValidateRespVO.RowResult row = rows.get(id);
                row.getErrors().putAll(errors);
                maintenanceValidateParent(model, model.getInstanceId(), null, id, row.getErrors());
                try {
                    // 只有字段校验通过后才判断是否发生变化，避免用“值未变化”掩盖具体错误。
                    if (row.getErrors().isEmpty() && !batchHasActualChange(model, records.get(id), request.getValues())) {
                        row.getErrors().put("values", "所选字段修改后与当前数据一致");
                    }
                } catch (ServiceException ex) {
                    row.getErrors().put("recordId", ex.getMessage());
                }
            });
        } catch (ServiceException ex) {
            rows.values().forEach(row -> row.getErrors().putIfAbsent("recordId", ex.getMessage()));
        }
    }

    /**
     * 按导入模式和匹配键判定新增、修改或跳过，记录源文件行号以定位重复匹配和字段错误。
     */
    private void batchValidateImport(MasterModelRespDTO model, MasterChangeRequestBatchSaveReqVO request,
                                     Long applicantId, MasterChangeBatchValidateRespVO result,
                                     Map<Long, Map<String, Object>> records) {
        List<MasterChangeRequestBatchSaveReqVO.ImportRow> rows = request.getRows();
        if (rows == null || rows.isEmpty()) {
            result.getErrors().put("rows", "导入数据不能为空");
            return;
        }
        if (rows.size() > MAX_ROWS) throw new ServiceException("单批最多校验500行导入数据");
        boolean createOnly = "CREATE_ONLY".equals(request.getImportMode());
        boolean updateOnly = "UPDATE_ONLY".equals(request.getImportMode());
        Set<String> automaticFields = maintenanceValidator.automaticFieldCodes(model);
        if (!createOnly && !updateOnly && !"UPSERT".equals(request.getImportMode())) {
            result.getErrors().put("importMode", "导入方式无效");
        }
        List<MasterFieldRespDTO> businessKeys = model.getFields().stream()
                .filter(field -> Boolean.TRUE.equals(field.getUnique())
                        && !"SYSTEM".equalsIgnoreCase(field.getCategory()) && batchSafeIdentifier(field.getCode())
                        && !automaticFields.contains(field.getCode().toUpperCase(Locale.ROOT)))
                .collect(java.util.stream.Collectors.toList());
        String matchField = request.getMatchField();
        // 匹配方式按整份文件确定。只要有一行带主数据 ID，其余行也不再按业务键匹配。
        boolean recordIdImport = rows.stream().anyMatch(row -> row != null && approvalHasText(row.getRecordId()));
        // 没有手工唯一字段时，仅新增可以直接创建，无需匹配现有记录。
        boolean directCreate = createOnly && businessKeys.isEmpty() && !approvalHasText(matchField);
        MasterFieldRespDTO matchingField = businessKeys.stream()
                .filter(field -> field.getCode().equals(matchField)).findFirst().orElse(null);
        if (!recordIdImport && businessKeys.isEmpty() && !directCreate) {
            result.getErrors().put("matchField", "模型未配置唯一业务字段");
        } else if (!recordIdImport && !directCreate && (matchField == null || matchField.isEmpty())) {
            result.getErrors().put("matchField", "请选择匹配业务键");
        } else if (!recordIdImport && !directCreate && matchingField == null) {
            result.getErrors().put("matchField", "匹配业务键必须是当前模型配置的唯一业务字段");
        }
        // 分别记录业务键、文件行号和主数据 ID 首次出现的行，重复时同时标记两行。
        Map<String, MasterChangeBatchValidateRespVO.RowResult> matchValues = new HashMap<>();
        Map<Integer, MasterChangeBatchValidateRespVO.RowResult> sourceRows = new HashMap<>();
        Map<Long, MasterChangeBatchValidateRespVO.RowResult> recordRows = new HashMap<>();
        for (int i = 0; i < rows.size(); i++) {
            MasterChangeRequestBatchSaveReqVO.ImportRow source = rows.get(i);
            MasterChangeBatchValidateRespVO.RowResult row = batchNewRow(source != null && source.getRowNo() != null
                            ? source.getRowNo() : i + 2, null,
                    updateOnly ? "SKIP" : "CREATE");
            result.getRows().add(row);
            MasterChangeBatchValidateRespVO.RowResult firstSource = sourceRows.putIfAbsent(row.getRowNo(), row);
            if (row.getRowNo() < 2) row.getErrors().put("row", "文件行号不能小于2");
            if (firstSource != null) {
                firstSource.getErrors().put("row", "文件行号重复，请重新上传文件");
                row.getErrors().put("row", "文件行号重复，请重新上传文件");
            }
            if (source == null) {
                row.getErrors().put("values", "导入行不能为空");
                continue;
            }
            Map<String, String> values = source.getValues() == null ? Collections.emptyMap() : source.getValues();
            values.keySet().stream()
                    .filter(Objects::nonNull)
                    .filter(code -> automaticFields.contains(code.toUpperCase(Locale.ROOT)))
                    .forEach(code -> row.getErrors().put(code,
                            "自动编码字段由模型编码方案生成，导入文件不应包含该字段"));
            Long existing = null;
            if (recordIdImport) {
                if (approvalHasText(source.getRecordId())) {
                    existing = parsePositiveId(source.getRecordId());
                    if (existing == null) row.getErrors().put("recordId", "主数据ID格式无效");
                } else if (updateOnly) {
                    row.setMessage("未填写主数据ID，仅更新模式不处理");
                }
            } else if (!directCreate && !result.getErrors().containsKey("matchField")) {
                String key = values.get(matchField);
                if (key == null || key.trim().isEmpty()) {
                    row.getErrors().put(matchField, "匹配业务键不能为空");
                } else {
                    try {
                        // 先按模型类型转换再判重，数值业务键 1 和 1.00 应识别为同一个值。
                        Object typedKey = MaintenanceData.convert(key, matchingField.getDataType());
                        String comparableKey = typedKey instanceof java.math.BigDecimal
                                ? ((java.math.BigDecimal) typedKey).stripTrailingZeros().toPlainString() : String.valueOf(typedKey);
                        MasterChangeBatchValidateRespVO.RowResult firstMatch = matchValues.putIfAbsent(comparableKey, row);
                        if (firstMatch != null) {
                            firstMatch.getErrors().put(matchField, "导入文件中匹配业务键重复");
                            row.getErrors().put(matchField, "导入文件中匹配业务键重复");
                            continue;
                        }
                        existing = batchExistingRecordId(model, matchField, typedKey);
                        if (existing == null && updateOnly) row.setMessage("未匹配到现有数据，仅更新模式不处理");
                    } catch (ServiceException ex) {
                        row.getErrors().put(matchField, ex.getMessage());
                    }
                }
            }
            if (existing != null) {
                row.setRecordId(existing.toString());
                row.setOperation(createOnly ? "SKIP" : "UPDATE");
                // 业务键命中的仅新增行可以直接跳过，文件中显式填写的 ID 则必须核实是否存在。
                if (recordIdImport || !createOnly) {
                    MasterChangeBatchValidateRespVO.RowResult first = recordRows.putIfAbsent(existing, row);
                    if (first != null) {
                        first.getErrors().put("recordId", "导入文件中主数据ID重复");
                        row.getErrors().put("recordId", "导入文件中主数据ID重复");
                    }
                }
            }
            if (result.getErrors().containsKey("importMode") || result.getErrors().containsKey("matchField")) {
                row.getErrors().put("batch", "请先修正导入参数");
            }
        }

        if (!recordRows.isEmpty()) {
            try (RequestContext context = dataQueryRepository.openRequest()) {
                loadBatchRecords(context, model, recordRows, records,
                        recordIdImport ? "主数据ID不属于当前模型的有效记录，请重新导出" : "主数据不存在");
            } catch (ServiceException ex) {
                recordRows.values().forEach(row -> row.getErrors().putIfAbsent("recordId", ex.getMessage()));
            }
        }
        // 按原文件顺序校验，保留源行号和跳过项，避免生成申请明细时错位。
        for (int i = 0; i < rows.size(); i++) {
            MasterChangeBatchValidateRespVO.RowResult row = result.getRows().get(i);
            if (!row.getErrors().isEmpty()) continue;
            if ("SKIP".equals(row.getOperation())) {
                if (row.getRecordId() != null) row.setMessage("匹配到现有数据，仅新增模式不处理");
                continue;
            }
            Long recordId = parsePositiveId(row.getRecordId());
            Map<String, Object> original = records.get(recordId);
            MasterChangeRequestBatchSaveReqVO.ImportRow source = rows.get(i);
            Map<String, String> values = source.getValues() == null ? Collections.emptyMap() : source.getValues();
            if (recordId == null) values = maintenanceValidator.withDefaultsForCreate(model, values);
            try {
                row.getErrors().putAll(maintenanceValidator.dataPermissionErrors(applicantId, model,
                        row.getOperation(), values.keySet()));
            } catch (ServiceException ex) {
                row.getErrors().put("permission", ex.getMessage());
            }
            try {
                if (values.size() > 200) throw new ServiceException("申请字段数量超限");
                row.getErrors().putAll(validateMaintenanceValues(model, recordId, original, values, true));
                String parentId = source.getParentId();
                String oldParent = recordId == null ? null : submissionValue(original.get("CATEGORY_ID"));
                maintenanceValidateParent(model, model.getInstanceId(), parentId == null ? oldParent : parentId,
                        recordId, row.getErrors());
                // 仅调整分类父级也算变更。业务字段与父级均未变化时才跳过该行。
                if (row.getErrors().isEmpty() && recordId != null && !batchHasActualChange(model, original, values)
                        && (parentId == null || StringUtils.trimToEmpty(parentId).equals(StringUtils.trimToEmpty(oldParent)))) {
                    row.setOperation("SKIP");
                    row.setMessage("导入值与现有数据一致，不处理");
                }
            } catch (ServiceException ex) {
                row.getErrors().put("row", ex.getMessage());
            }
        }
        if (result.getRows().stream().allMatch(row -> "SKIP".equals(row.getOperation()))) {
            result.getErrors().put("rows", "当前导入方式下没有可处理的数据行");
        }
    }

    /**
     * 只比较本次选中的字段，按字段类型判断值是否等价，避免格式差异被当作业务变更。
     */
    private boolean batchHasActualChange(MasterModelRespDTO model, Map<String, Object> original,
                                         Map<String, String> changes) {
        if (changes == null || changes.isEmpty()) return false;
        for (Map.Entry<String, String> change : changes.entrySet()) {
            String dataType = model.getFields().stream()
                    .filter(field -> change.getKey().equals(field.getCode()))
                    .findFirst()
                    .map(MasterFieldRespDTO::getDataType)
                    .orElse(null);
            String before = batchValue(original.get(change.getKey().toUpperCase(Locale.ROOT)), dataType);
            String after = change.getValue();
            if (!MaintenanceData.sameValue(before, after, dataType)) return true;
        }
        return false;
    }

    /**
     * 按业务键查找唯一的正式记录。没有命中返回 null，命中多条时拒绝自动选择。
     */
    private Long batchExistingRecordId(MasterModelRespDTO model, String field, Object batchValue) {
        String table = batchTableName(model);
        List<Long> matches = dataQueryRepository.selectIdsByColumn(model.getDatasourceId(), table, field, batchValue, model.getColumnMappings());
        if (matches.size() > 1) throw new ServiceException("匹配字段在正式数据中不唯一");
        if (matches.isEmpty()) return null;
        return matches.get(0);
    }

    private MasterChangeBatchValidateRespVO.RowResult batchNewRow(int rowNo, String recordId, String operation) {
        MasterChangeBatchValidateRespVO.RowResult row = new MasterChangeBatchValidateRespVO.RowResult();
        row.setRowNo(rowNo);
        row.setRecordId(recordId);
        row.setOperation(operation);
        return row;
    }

    private String batchValue(Object input) {
        if (input == null) return null;
        if (input instanceof Timestamp) return ((Timestamp) input).toLocalDateTime().format(BATCH_DATE_TIME);
        if (input instanceof LocalDateTime) return ((LocalDateTime) input).format(BATCH_DATE_TIME);
        return String.valueOf(input);
    }

    private String batchValue(Object input, String dataType) {
        if (input == null) return null;
        String type = dataType == null ? "" : dataType.toUpperCase(Locale.ROOT);
        if (type.contains("DATE") && !type.contains("TIME")) {
            if (input instanceof Timestamp) return ((Timestamp) input).toLocalDateTime().toLocalDate().toString();
            if (input instanceof LocalDateTime) return ((LocalDateTime) input).toLocalDate().toString();
            if (input instanceof java.sql.Date) return ((java.sql.Date) input).toLocalDate().toString();
            if (input instanceof LocalDate) return input.toString();
            String text = String.valueOf(input).trim();
            if (text.matches("^\\d{4}-\\d{2}-\\d{2}(?:[ T].*)?$")) return text.substring(0, 10);
        }
        return batchValue(input);
    }

    private String batchTableName(MasterModelRespDTO model) {
        String name = model.getPhysicalTableName();
        String schema = model.getSchemaName();
        if (name != null && name.contains(".")) {
            String[] parts = name.split("\\.", -1);
            if (parts.length != 2 || !batchSafeIdentifier(parts[0]) || !batchSafeIdentifier(parts[1])) {
                throw new ServiceException("模型物理表标识无效");
            }
            return name;
        }
        if (!batchSafeIdentifier(name) || (schema != null && !schema.trim().isEmpty() && !batchSafeIdentifier(schema))) {
            throw new ServiceException("模型物理表标识无效");
        }
        return schema == null || schema.trim().isEmpty() ? name : schema + "." + name;
    }

    private boolean batchSafeIdentifier(String batchValue) {
        return batchValue != null && BATCH_IDENTIFIER.matcher(batchValue).matches();
    }

    /**
     * 先校验并固定申请内容，再在同一事务内保存申请、明细及执行任务。
     *
     * @param instanceId    模型物化实例 ID
     * @param request       业务请求参数
     * @param applicantId   申请人 ID
     * @param applicantName 申请人姓名
     * @return 申请提交结果
     */
    @Override
    public MasterChangeRequestSubmitRespVO submitSingle(Long instanceId,
                                                        MasterChangeRequestSaveReqVO request, Long applicantId, String applicantName) {
        return submitSingle(instanceId, request, applicantId, applicantName, "MANUAL");
    }

    /**
     * 按申请来源区分手工维护和合并写入。状态变更仅允许手工发起，其他操作按审批类型决定是否先保存草稿。
     */
    @Override
    public MasterChangeRequestSubmitRespVO submitSingle(Long instanceId,
                                                        MasterChangeRequestSaveReqVO request, Long applicantId, String applicantName, String changeSource) {
        String source = changeSource == null ? "" : changeSource.trim().toUpperCase(Locale.ROOT);
        if (!Arrays.asList("MANUAL", "MERGE").contains(source)) throw new ServiceException("申请来源无效");
        if (request != null && MasterLifecycleRules.isAction(request.getMode())) {
            if (!"MANUAL".equals(source)) throw new ServiceException("状态变更审批仅支持手工发起");
            Map<String, String> errors = singleStatusInputErrors(request);
            if (!errors.isEmpty()) throw warning(errors.values().iterator().next());
            return submissionTransaction().execute(status -> submitStatusChange(instanceId, singleStatusSelection(request),
                    true, applicantId, applicantName, null));
        }
        MasterChangeApprovalType approvalType = request == null ? null
                : MasterChangeApprovalType.forRequest(request.getMode(), source);
        boolean submitForApproval = approvalType != null && approvalType.usesDraft();
        return saveSingle(instanceId, request, applicantId, applicantName, source, submitForApproval);
    }

    /**
     * 只保存支持草稿的手工单条新增或修改，不启动审批。
     */
    @Override
    public MasterChangeRequestSubmitRespVO saveMaintenanceDraft(Long instanceId, MasterChangeRequestSaveReqVO request,
                                                                Long applicantId, String applicantName) {
        MasterChangeApprovalType approvalType = request == null ? null
                : MasterChangeApprovalType.forRequest(request.getMode(), "MANUAL");
        if (approvalType == null || !approvalType.usesDraft()) {
            throw new ServiceException("仅支持保存手工单条新增或修改申请草稿");
        }
        return saveSingle(instanceId, request, applicantId, applicantName, "MANUAL", false);
    }

    /**
     * 校验单条维护并保存申请头和明细。支持草稿的操作可在同一事务中继续送审。
     *
     * @param instanceId 存放目标主数据的模型物化实例 ID
     * @param request 待保存的单条新增或修改内容
     * @param applicantId 发起维护申请的用户 ID
     * @param applicantName 提交时记录的申请人姓名
     * @param source 申请来源，决定采用的审批规则
     * @param submitForApproval 是否在草稿落库后立即提交审批
     * @return 已保存的申请信息；启动审批时同时返回流程实例 ID
     */
    private MasterChangeRequestSubmitRespVO saveSingle(Long instanceId, MasterChangeRequestSaveReqVO request,
                                                       Long applicantId, String applicantName, String source, boolean submitForApproval) {
        submissionPositiveId(instanceId, "模型实例ID无效");
        submissionPositiveId(applicantId, "请先登录再保存申请");
        if (request == null) throw new ServiceException("申请内容不能为空");
        String mode = request.getMode();
        maintenanceValidator.validateApplicant(applicantId, mode);
        MasterChangeValidateRespVO validation = validateMaintenance(instanceId, request);
        if (!validation.isValid()) {
            throw warning(submissionValidationMessage(validation));
        }

        boolean create = "CREATE".equals(mode);
        MasterModelRespDTO model = metadataService.getModel(instanceId);
        // 预校验允许自动编码留空，生成实际编码后必须重新检查必填、格式和唯一性。
        if (create) {
            Map<String, String> values = maintenanceValidator.withDefaultsForCreate(model, request.getValues());
            automaticEncodingGenerator.generate(model, values);
            request.setValues(values);
            validation = validateMaintenance(instanceId, request, false);
            if (!validation.isValid()) {
                throw warning(submissionValidationMessage(validation));
            }
        }
        Long modelVersionId = model.getModelVersionId();
        Long recordId = parsePositiveId(request.getRecordId());
        Map<String, Object> current = recordId == null
                ? Collections.emptyMap() : dataService.getRecord(instanceId, recordId);
        String currentVersionNo = recordId == null ? null
                : submissionCurrentVersions(model.getModelId(), Collections.singletonList(recordId)).get(recordId);
        Map<String, String> before = recordId == null
                ? new LinkedHashMap<>() : submissionBusinessSnapshot(model, current);
        Map<String, String> proposed = submissionProposedSingle(model, request);
        String status = create ? "0" : submissionValue(current.get("STATUS"));
        String targetStatus = create ? "1" : status;
        String submissionRequestNo = submissionRequestNo();
        String requestName = submissionLimit(submissionSafe(model.getModelName()) + " · " + submissionSingleLabel(request), 128);
        String beforeData = submissionSerialize(create ? Collections.emptyMap() : before);
        String proposedData = submissionSerializePayload(proposed, request.getSubmodelChanges(), create, model, recordId);
        String applyReason = request.getApplyReason();

        // 等待模型锁后必须能读取上一提交者刚提交的申请，不能复用旧快照。
        return submissionTransaction().execute(transactionStatus -> {
            lockAndCheckPendingMaintenance(model.getModelId(),
                    create ? Collections.emptyList() : Collections.singletonList(recordId));
            MasterChangeRequestDO saved = submissionInsertRequest(instanceId, model, modelVersionId, mode,
                    applyReason, submissionRequestNo, requestName, applicantId, applicantName, 1, source, null);
            MasterChangeRequestItemDO item = new MasterChangeRequestItemDO();
            item.setRequestId(saved.getId());
            item.setItemNo(1);
            item.setMasterRecordId(create ? null : recordId);
            item.setChangeType(mode);
            item.setBeforeData(beforeData);
            item.setProposedData(proposedData);
            item.setBeforeStatus(status);
            item.setTargetStatus(targetStatus);
            item.setCurrentVersionNo(create ? null : currentVersionNo);
            item.setRemark("主数据维护申请");
            changeRequestItemService.initializeItem(item, applicantId, applicantName);
            if (changeRequestItemService.insertItem(item) != 1) {
                throw new ServiceException("建立申请明细失败");
            }
            if (submitForApproval) {
                // 单条维护直接提交时，在保存申请和明细的同一事务中启动审批。
                return submitMaintenanceDraft(saved.getId());
            }
            return MasterChangeApprovalService.DRAFT_STATUS.equals(saved.getStatus())
                    ? submissionResponse(saved, null) : enqueueDirectExecution(saved);
        });
    }

    /**
     * 复制现有事务模板并将本次提交设为读已提交，不影响其他调用方使用的共享模板。
     */
    private TransactionTemplate submissionTransaction() {
        TransactionTemplate template = new TransactionTemplate(transactionTemplate.getTransactionManager(), transactionTemplate);
        template.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
        return template;
    }

    /**
     * 在申请行锁内校验草稿并送审。重复提交已登记的申请时返回原流程实例，避免重复发起。
     */
    @Override
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public MasterChangeRequestSubmitRespVO submitMaintenanceDraft(Long requestId) {
        Long applicantId = myCurrentUserId();
        MasterChangeRequestDO request = requireOwnedRequest(requestId, applicantId, true);
        MasterChangeApprovalType type = MasterChangeApprovalType.forRequest(
                request.getChangeType(), request.getChangeSource());
        if (type == null || !type.usesDraft()) {
            throw warning("该申请不支持按草稿提交审批");
        }
        maintenanceValidator.validateApplicant(applicantId, type.getChangeType());
        String existingInstanceId = approvals.getProcessInstanceId(type, requestId);
        // 上次提交可能已成功但响应丢失。非草稿有流程登记时返回原回执，不重复发起审批。
        if (!MasterChangeApprovalService.DRAFT_STATUS.equals(request.getStatus())) {
            if (existingInstanceId != null) return submissionResponse(request, existingInstanceId);
            throw warning("只有待提交的申请草稿可以发起审批");
        }
        if (existingInstanceId != null) throw warning("申请已经关联审批流程，请刷新后重试");

        Date submittedAt = new Date();
        request.setSubmitTime(submittedAt);
        validateMaintenanceDraft(request, type);
        // 只有未执行的草稿才能转为审批中；条件更新未命中时不能继续启动流程。
        LambdaUpdateWrapper<MasterChangeRequestDO> update = new LambdaUpdateWrapper<MasterChangeRequestDO>()
                .eq(MasterChangeRequestDO::getId, requestId)
                .eq(MasterChangeRequestDO::getStatus, MasterChangeApprovalService.DRAFT_STATUS)
                .eq(MasterChangeRequestDO::getExecuteStatus, "0")
                .set(MasterChangeRequestDO::getStatus, "0")
                .set(MasterChangeRequestDO::getSubmitTime, submittedAt)
                .set(MasterChangeRequestDO::getUpdateTime, submittedAt)
                .set(MasterChangeRequestDO::getRemark, "已提交" + type.getBizName());
        if (changeRequestMapper.update(null, update) != 1) throw warning("申请状态已变化，请刷新后重试");
        request.setStatus("0");
        return submissionResponse(request, approvals.submit(type, request));
    }

    private void validateMaintenanceDraft(MasterChangeRequestDO request, MasterChangeApprovalType type) {
        MasterModelRespDTO model = metadataService.getModel(request.getInstanceId());
        if (!Objects.equals(model.getModelId(), request.getModelId())
                || !Objects.equals(model.getModelVersionId(), request.getModelVersionId())) {
            throw warning("主数据模型已变更，请从主数据工作区重新发起申请");
        }
        List<MasterChangeRequestItemDO> items = changeRequestItemService.getItemsForReapply(request.getId());
        if (items.size() != 1 || !type.getChangeType().equals(items.get(0).getChangeType())) {
            throw new ServiceException("单条申请明细无效");
        }
        MasterChangeRequestItemDO item = items.get(0);
        if (type == MasterChangeApprovalType.UPDATE) {
            Long recordId = item.getMasterRecordId();
            if (recordId == null || recordId <= 0) throw new ServiceException("修改申请缺少有效的主数据ID");
            lockAndCheckPendingMaintenance(model.getModelId(), Collections.singletonList(recordId));
            updateStrategy.validateDraft(request, item, model);
            return;
        }
        createStrategy.validateDraft(request, item, model);
    }

    /**
     * 同一事务内校验并建立批量申请及明细。
     *
     * @param instanceId 模型物化实例 ID
     * @param request 业务请求参数
     * @param applicantId 申请人 ID
     * @param applicantName 申请人姓名
     * @return 申请提交结果
     */
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    @Override
    public MasterChangeRequestSubmitRespVO submitBatch(Long instanceId,
                                                       MasterChangeRequestBatchSaveReqVO request, Long applicantId, String applicantName) {
        submissionPositiveId(instanceId, "模型实例ID无效");
        submissionPositiveId(applicantId, "请先登录再提交申请");
        if (request == null) throw new ServiceException("批量申请内容不能为空");
        if ("BATCH_STATUS".equals(request.getMode())) {
            return submitStatusChange(instanceId, request, false, applicantId, applicantName, null);
        }
        // 在提交事务内重新校验，申请快照只使用本次复核的原始记录。
        MasterModelRespDTO model = metadataService.getModel(instanceId);
        Map<Long, Map<String, Object>> originals = new LinkedHashMap<>();
        MasterChangeBatchValidateRespVO validation = validateBatch(model, request, applicantId, originals);
        if (!validation.isValid()) {
            throw warning(submissionValidationMessage(validation));
        }

        if ("BATCH_IMPORT".equals(request.getMode())
                && (request.getFileName() == null || request.getFileName().trim().isEmpty()
                || request.getFileName().length() > 256)) {
            throw warning("上传文件名不能为空且不能超过256字");
        }

        Long modelVersionId = model.getModelVersionId();
        List<SubmissionItem> items = submissionBatchItems(model, request, validation, originals);
        if ("BATCH_UPDATE".equals(request.getMode())) {
            maintenanceValidator.validateDataPermission(applicantId, model, "BATCH_UPDATE", request.getValues().keySet());
        }
        String submissionRequestNo = submissionRequestNo();
        String requestName = submissionLimit(submissionSafe(model.getModelName()) + " · " + submissionBatchLabel(request)
                + "（" + items.size() + "条）", 128);
        // 预校验到写入之间可能有其他申请提交，涉及已有记录时在模型锁内复查冲突。
        lockAndCheckPendingMaintenance(model.getModelId(), items.stream()
                .map(item -> item.recordId).filter(java.util.Objects::nonNull)
                .distinct().collect(java.util.stream.Collectors.toList()));
        MasterChangeRequestDO saved = submissionInsertRequest(instanceId, model, modelVersionId, request.getMode(),
                request.getApplyReason(), submissionRequestNo, requestName, applicantId, applicantName, items.size(),
                "MANUAL", null);
        long requestId = saved.getId();
        List<MasterChangeRequestItemDO> records = new ArrayList<>(items.size());
        // 跳过的导入行不生成明细，剩余行沿用文件行号，方便从审批记录定位原表。
        List<Integer> importRowNumbers = validation.getRows().stream()
                .filter(row -> !"SKIP".equals(row.getOperation()))
                .map(MasterChangeBatchValidateRespVO.RowResult::getRowNo)
                .collect(java.util.stream.Collectors.toList());
        for (int i = 0; i < items.size(); i++) {
            SubmissionItem item = items.get(i);
            MasterChangeRequestItemDO record = new MasterChangeRequestItemDO();
            record.setRequestId(requestId);
            record.setItemNo(i + 1);
            if ("BATCH_IMPORT".equals(request.getMode())) {
                record.setItemNo(importRowNumbers.get(i));
            }
            record.setMasterRecordId(item.recordId);
            record.setChangeType(item.changeType);
            record.setBeforeData(item.beforeData);
            record.setProposedData(item.proposedData);
            record.setBeforeStatus(item.beforeStatus);
            record.setTargetStatus(item.targetStatus);
            record.setCurrentVersionNo(item.currentVersionNo);
            record.setRemark("批量维护申请明细");
            changeRequestItemService.initializeItem(record, applicantId, applicantName);
            records.add(record);
        }
        if (records.isEmpty() || !changeRequestItemService.insertItems(records)) {
            throw new ServiceException("建立批量申请明细失败");
        }
        if ("BATCH_IMPORT".equals(request.getMode())) {
            MasterChangeImportDO record = new MasterChangeImportDO();
            record.setTemplateVersionNo(model.getVersionNo());
            record.setFileName(request.getFileName());
            record.setTotalCount(validation.getTotal());
            record.setImportMode(request.getImportMode());
            record.setMatchField(request.getMatchField());
            record.setCreateCount((int) validation.getRows().stream().filter(row -> "CREATE".equals(row.getOperation())).count());
            record.setUpdateCount((int) validation.getRows().stream().filter(row -> "UPDATE".equals(row.getOperation())).count());
            insertImportRecord(record, saved);
        }
        return submitOrEnqueue(saved, MasterChangeApprovalType.forRequest(saved.getChangeType(), saved.getChangeSource()));
    }

    /**
     * 先锁定模型并复核当前正式版本，再根据原记录状态生成变更明细并发起审批。
     *
     * @param instanceId 存放目标主数据的模型物化实例 ID
     * @param request 目标记录集合、生命周期操作及申请原因
     * @param single 是否为单条入口，影响错误提示和申请名称
     * @param applicantId 发起维护申请的用户 ID
     * @param applicantName 提交时记录的申请人姓名
     * @param source 重新申请时关联的原申请，首次提交时为空
     * @return 本次状态变更申请及新发起的流程实例信息
     */
    private MasterChangeRequestSubmitRespVO submitStatusChange(Long instanceId, MasterChangeRequestBatchSaveReqVO request,
                                                               boolean single, Long applicantId, String applicantName, MasterChangeRequestDO source) {
        submissionPositiveId(instanceId, "模型实例ID无效");
        submissionPositiveId(applicantId, "请先登录再提交申请");
        Long modelId = modelPublishedApi.getPublishedModelId(instanceId);
        lockMaintenanceModel(modelId);
        MasterModelRespDTO model = metadataService.getModel(instanceId, modelId);
        // 重新申请需确认原模型版本仍在使用，不能把旧申请直接套用到新发布的结构上。
        if (source != null && !Objects.equals(source.getModelVersionId(), model.getModelVersionId())) {
            throw warning("主数据模型已变更，请从主数据工作区重新发起申请");
        }
        StatusSelection selection = validateStatusSelection(model, request, applicantId);
        if (!selection.validation.isValid()) {
            throw warning(single ? submissionValidationMessage(singleStatusValidation(selection.validation))
                    : submissionValidationMessage(selection.validation));
        }

        String action = request.getAction();
        int itemCount = selection.validation.getTotal();
        String requestName = source != null ? source.getRequestName()
                : submissionLimit(submissionSafe(model.getModelName()) + " · " + MasterLifecycleRules.actionLabel(action)
                + (single ? "申请" : "申请（" + itemCount + "条）"), 128);
        Map<Long, String> versions = dataVersionService.getCurrentVersionNumbers(
                modelId, new ArrayList<>(selection.records.keySet()));
        MasterChangeRequestDO saved = submissionInsertRequest(instanceId, model, model.getModelVersionId(),
                MasterChangeApprovalType.STATUS_CHANGE.getChangeType(), request.getApplyReason(), submissionRequestNo(),
                requestName, applicantId, applicantName, itemCount, "MANUAL", source == null ? null : source.getId());
        List<MasterChangeRequestItemDO> items = new ArrayList<>(itemCount);
        for (MasterChangeBatchValidateRespVO.RowResult row : selection.validation.getRows()) {
            Long recordId = parsePositiveId(row.getRecordId());
            Map<String, Object> current = selection.records.get(recordId);
            String status = submissionValue(current.get("STATUS"));
            String snapshot = submissionSerialize(submissionBusinessSnapshot(model, current));
            MasterChangeRequestItemDO item = new MasterChangeRequestItemDO();
            item.setRequestId(saved.getId());
            item.setItemNo(row.getRowNo());
            item.setMasterRecordId(recordId);
            item.setChangeType(action);
            // 状态操作不改业务字段，所以前后快照相同；实际变化由原状态和目标状态表示。
            item.setBeforeData(snapshot);
            item.setProposedData(snapshot);
            item.setBeforeStatus(status);
            item.setTargetStatus(MasterLifecycleRules.target(action, status));
            item.setCurrentVersionNo(versions.get(recordId));
            item.setRemark("状态变更申请明细");
            changeRequestItemService.initializeItem(item, applicantId, applicantName);
            items.add(item);
        }
        if (!changeRequestItemService.insertItems(items)) throw new ServiceException("建立状态申请明细失败");

        Map<String, Object> variables = new HashMap<>();
        variables.put("modelId", toId(modelId));
        variables.put("modelName", model.getModelName());
        variables.put("action", action);
        variables.put("itemCount", itemCount);
        return submissionResponse(saved, approvals.submit(MasterChangeApprovalType.STATUS_CHANGE, saved, variables));
    }

    private void insertImportRecord(MasterChangeImportDO record, MasterChangeRequestDO request) {
        record.setRequestId(request.getId());
        record.setModelId(request.getModelId());
        record.setModelVersionId(request.getModelVersionId());
        record.setInstanceId(request.getInstanceId());
        record.setCreatorId(request.getApplicantId());
        record.setCreateBy(request.getApplicantName());
        record.setCreateTime(request.getSubmitTime());
        record.setUpdatorId(request.getApplicantId());
        record.setUpdateBy(request.getApplicantName());
        record.setUpdateTime(request.getSubmitTime());
        record.setValidFlag(true);
        record.setDelFlag(false);
        if (importMapper.insert(record) != 1) throw new ServiceException("保存上传记录失败");
    }

    /**
     * 项目库模型行作为跨实例的提交互斥点，只在申请落库的短事务中持有。
     * 同模型的不同记录可以各有申请；同一记录只能有一张未完成申请。
     */
    private void lockAndCheckPendingMaintenance(Long modelId, List<Long> recordIds) {
        if (recordIds.isEmpty()) return;
        lockMaintenanceModel(modelId);
        List<MasterChangeRequestItemQueryDTO> pending =
                changeRequestMapper.selectPendingRecordRequests(modelId, recordIds);
        if (pending != null && !pending.isEmpty()) {
            throw warning(pendingMaintenanceMessage(pending.get(0)));
        }
    }

    private void lockMaintenanceModel(Long modelId) {
        if (modelId == null || !Objects.equals(modelId, changeRequestMapper.lockModelForMaintenance(modelId))) {
            throw new ServiceException("主数据模型不存在，无法提交申请");
        }
    }

    private String pendingMaintenanceMessage(MasterChangeRequestItemQueryDTO conflict) {
        return "主数据ID " + conflict.getRecordId() + " 已存在未完成申请 "
                + conflict.getRequestNo() + "，请处理完成后再申请；本次申请未提交";
    }

    /**
     * 按提交顺序生成批量申请的写入快照。导入跳过无需处理的行，新增行生成自动编码后再次校验。
     *
     * @param model 当前发布实例的模型、业务字段和物理列映射
     * @param request 批量修改的统一赋值或原始导入行
     * @param validation 提交时重新校验得到的每行操作和目标 ID
     * @param records 本次批量修改或导入校验时读取的原记录，作为变更前快照
     * @return 要写入申请明细的快照列表，不包含按导入策略跳过的行
     */
    private List<SubmissionItem> submissionBatchItems(MasterModelRespDTO model,
                                                      MasterChangeRequestBatchSaveReqVO request, MasterChangeBatchValidateRespVO validation,
                                                      Map<Long, Map<String, Object>> records) {
        List<SubmissionItem> items = new ArrayList<>();
        List<Long> recordIds = new ArrayList<>();
        if ("BATCH_IMPORT".equals(request.getMode())) {
            for (MasterChangeBatchValidateRespVO.RowResult checked : validation.getRows()) {
                Long recordId = parsePositiveId(checked.getRecordId());
                if (recordId != null && !"SKIP".equals(checked.getOperation())) recordIds.add(recordId);
            }
        } else {
            for (String id : request.getRecordIds()) recordIds.add(parsePositiveId(id));
        }
        Map<Long, String> currentVersions = submissionCurrentVersions(model.getModelId(), recordIds);
        if ("BATCH_IMPORT".equals(request.getMode())) {
            List<MasterChangeRequestBatchSaveReqVO.ImportRow> rows = request.getRows();
            for (int i = 0; i < rows.size(); i++) {
                // 校验结果保留原始行序，包括跳过的行。按下标取回对应结果后再排除跳过项。
                MasterChangeBatchValidateRespVO.RowResult checked = validation.getRows().get(i);
                if ("SKIP".equals(checked.getOperation())) continue;
                Long recordId = parsePositiveId(checked.getRecordId());
                Map<String, Object> current = recordId == null ? Collections.emptyMap() : records.get(recordId);
                Map<String, String> before = recordId == null ? new LinkedHashMap<>()
                        : submissionBusinessSnapshot(model, current);
                Map<String, String> values = rows.get(i).getValues() == null
                        ? new LinkedHashMap<>() : new LinkedHashMap<>(rows.get(i).getValues());
                Map<String, String> proposed = "CREATE".equals(checked.getOperation())
                        ? maintenanceValidator.withDefaultsForCreate(model, values) : values;
                if ("CREATE".equals(checked.getOperation())) {
                    automaticEncodingGenerator.generate(model, proposed);
                    Map<String, String> generatedErrors = maintenanceValidator.validate(model, proposed, null, false);
                    if (!generatedErrors.isEmpty()) {
                        throw warning("第" + checked.getRowNo() + "行自动编码生成后校验失败："
                                + generatedErrors.values().iterator().next());
                    }
                }
                if (recordId == null || rows.get(i).getParentId() != null)
                    submissionAddParentValue(model, rows.get(i).getParentId(), proposed);
                String beforeStatus = submissionValue(current.get("STATUS"));
                if (recordId == null) beforeStatus = "0";
                items.add(new SubmissionItem(recordId, "UPDATE".equals(checked.getOperation())
                        ? "UPDATE" : "CREATE", submissionSerialize(before),
                        submissionSerializePayload(proposed, null, "CREATE".equals(checked.getOperation()), model, recordId),
                        beforeStatus, "UPDATE".equals(checked.getOperation())
                        ? beforeStatus : "1",
                        currentVersions.get(recordId)));
            }
            if (items.isEmpty()) throw warning("没有可处理的数据行，请检查导入方式和匹配键");
            return items;
        }

        for (String id : request.getRecordIds()) {
            Long recordId = parsePositiveId(id);
            Map<String, Object> current = records.get(recordId);
            Map<String, String> before = submissionBusinessSnapshot(model, current);
            String status = submissionValue(current.get("STATUS"));
            // 批量修改只保存勾选字段，不把校验时补齐的原值当作本次申请的修改内容。
            Map<String, String> proposed = new LinkedHashMap<>(request.getValues());
            items.add(new SubmissionItem(recordId, "UPDATE", submissionSerialize(before), submissionSerialize(proposed),
                    status, status, currentVersions.get(recordId)));
        }
        return items;
    }

    /**
     * 保留原详情查询的版本异常语义：重复当前版本报错，其他查询失败时版本号为空。
     */
    private Map<Long, String> submissionCurrentVersions(Long modelId, List<Long> recordIds) {
        if (recordIds.isEmpty()) return Collections.emptyMap();
        try {
            return dataVersionService.getCurrentVersionNumbers(modelId, recordIds);
        } catch (ServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            log.warn("维护申请当前版本信息暂不可用，modelId={}", modelId, ex);
            return Collections.emptyMap();
        }
    }

    private Map<String, String> submissionProposedSingle(MasterModelRespDTO model, MasterChangeRequestSaveReqVO request) {
        String mode = request.getMode();
        boolean create = "CREATE".equals(mode);
        Map<String, String> proposed = create ? maintenanceValidator.withDefaults(model, request.getValues())
                : new LinkedHashMap<>();
        if (request.getValues() != null) proposed.putAll(request.getValues());
        submissionAddParentValue(model, request.getParentId(), proposed);
        return proposed;
    }

    private void submissionAddParentValue(MasterModelRespDTO model, String parentId, Map<String, String> values) {
        if ("CATEGORY".equals(model.getModelType()) && parentId != null) {
            values.put("CATEGORY_ID", StringUtils.trimToEmpty(parentId));
        }
    }

    private Map<String, String> submissionMergedValues(Map<String, String> before, Map<String, String> changes) {
        Map<String, String> values = new LinkedHashMap<>(before);
        if (changes != null) values.putAll(changes);
        return values;
    }

    /**
     * 建立申请头，绑定模型发布实例、版本及可选的原申请 ID。生成主键后才能写入对应明细。
     */
    private MasterChangeRequestDO submissionInsertRequest(Long instanceId, MasterModelRespDTO model, Long modelVersionId, String mode,
                                                          String reason, String submissionRequestNo, String requestName, Long applicantId,
                                                          String applicantName, int itemCount, String changeSource, Long sourceRequestId) {
        MasterChangeRequestDO request = new MasterChangeRequestDO();
        request.setRequestNo(submissionRequestNo);
        request.setModelId(model.getModelId());
        request.setModelVersionId(modelVersionId);
        request.setInstanceId(instanceId);
        request.setSourceRequestId(sourceRequestId);
        request.setChangeType(mode);
        request.setChangeSource(changeSource);
        request.setRequestName(requestName);
        request.setApplyReason(StringUtils.trimToEmpty(reason));
        MasterChangeApprovalType approvalType = initializeRequest(request, applicantId, applicantName, itemCount);
        if (approvalType != null && approvalType.usesDraft()) {
            request.setRemark("主数据申请已保存，等待提交审批");
        } else if (approvalType == MasterChangeApprovalType.BATCH_IMPORT) {
            request.setRemark("已提交批量导入审批");
        } else if (approvalType == MasterChangeApprovalType.STATUS_CHANGE) {
            request.setRemark("已提交权威主数据状态变更审批");
        } else {
            request.setRemark("审核通过，等待执行器写入正式主数据");
        }
        if (changeRequestMapper.insert(request) != 1 || request.getId() == null) {
            throw new ServiceException("建立申请记录失败");
        }
        return request;
    }

    /**
     * 初始化执行标识、数量和审计信息。按操作及来源决定初始状态为草稿、审批中或直接通过。
     *
     * @return 需走流程的审批类型；无需审批时返回 null
     */
    private MasterChangeApprovalType initializeRequest(MasterChangeRequestDO request, Long applicantId,
                                                       String applicantName, int itemCount) {
        request.setExecutionId(UUID.randomUUID().toString().replace("-", ""));
        request.setApplicantId(applicantId);
        request.setApplicantName(submissionLimit(applicantName, 64));
        request.setExecuteStatus("0");
        request.setItemCount(itemCount);
        request.setSuccessItemCount(0);
        request.setFailItemCount(0);
        request.setValidFlag(true);
        request.setDelFlag(false);
        String operatorName = submissionLimit(applicantName, 32);
        request.setCreateBy(operatorName);
        request.setCreatorId(applicantId);
        request.setUpdateBy(operatorName);
        request.setUpdatorId(applicantId);

        MasterChangeApprovalType approvalType = MasterChangeApprovalType.forRequest(
                request.getChangeType(), request.getChangeSource());
        // 草稿正式送审时才记录提交时间；无需审批的申请直接标记通过，但执行状态仍为未执行。
        if (approvalType != null && approvalType.usesDraft()) {
            request.setStatus(MasterChangeApprovalService.DRAFT_STATUS);
        } else {
            request.setStatus(approvalType == null ? "1" : "0");
            request.setSubmitTime(new Date());
        }
        return approvalType;
    }

    /**
     * 按业务配置选择启动审批或直接创建执行任务，两个入口都不在此处写入正式主数据。
     */
    private MasterChangeRequestSubmitRespVO submitOrEnqueue(MasterChangeRequestDO request,
                                                            MasterChangeApprovalType approvalType) {
        return approvalType == null ? enqueueDirectExecution(request)
                : submissionResponse(request, approvals.submit(approvalType, request));
    }

    /**
     * 为无需审批的申请创建待执行任务，响应中不填充流程实例 ID。
     */
    private MasterChangeRequestSubmitRespVO enqueueDirectExecution(MasterChangeRequestDO request) {
        executeTaskService.createPendingTask(request.getId());
        return submissionResponse(request, null);
    }

    /**
     * 组装提交回执。有流程时展示流程实例 ID，否则沿用业务申请编号。
     */
    private MasterChangeRequestSubmitRespVO submissionResponse(MasterChangeRequestDO request, String processInstanceId) {
        MasterChangeRequestSubmitRespVO submissionResponse = new MasterChangeRequestSubmitRespVO();
        submissionResponse.setRequestId(toId(request.getId()));
        submissionResponse.setRequestNo(processInstanceId != null ? processInstanceId : request.getRequestNo());
        submissionResponse.setRequestName(request.getRequestName());
        submissionResponse.setApprovalStatus(request.getStatus());
        submissionResponse.setItemCount(request.getItemCount());
        submissionResponse.setFlowStarted(processInstanceId != null);
        submissionResponse.setProcessInstanceId(processInstanceId);
        return submissionResponse;
    }

    private Map<String, String> submissionBusinessSnapshot(MasterModelRespDTO model, Map<String, Object> row) {
        Map<String, String> values = new LinkedHashMap<>();
        for (MasterFieldRespDTO field : model.getFields()) {
            if ("SYSTEM".equalsIgnoreCase(field.getCategory()) || field.getCode() == null) continue;
            Object submissionValue = row.get(field.getCode());
            if (submissionValue == null) submissionValue = row.get(field.getCode().toUpperCase());
            values.put(field.getCode(), MaintenanceData.fieldText(submissionValue, field.getDataType()));
        }
        if ("CATEGORY".equals(model.getModelType()) && row.containsKey("CATEGORY_ID")) {
            values.put("CATEGORY_ID", submissionValue(row.get("CATEGORY_ID")));
        }
        return values;
    }

    /**
     * 仅修改主表时保留扁平字段快照；新增或包含子模型变更时使用分层结构，并冻结子模型变更内容。
     */
    private String submissionSerializePayload(Map<String, String> values,
                                              List<MasterChangeSubmodelSaveReqVO> submodelChanges, boolean create,
                                              MasterModelRespDTO model, Long recordId) {
        if (!create && CollectionUtils.isEmpty(submodelChanges)) return submissionSerialize(values);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("values", values);
        if (!CollectionUtils.isEmpty(submodelChanges)) {
            payload.put("submodelChanges", submodelService.freezeChanges(model, recordId, submodelChanges));
        }
        return submissionSerializeObject(payload);
    }

    private String submissionSerialize(Map<String, String> values) {
        return submissionSerializeObject(values == null ? Collections.emptyMap() : values);
    }

    private String submissionSerializeObject(Object submissionValue) {
        try {
            return JSON.writeValueAsString(submissionValue);
        } catch (JsonProcessingException ex) {
            throw new ServiceException("申请数据无法序列化");
        }
    }

    private String submissionValidationMessage(MasterChangeValidateRespVO validation) {
        if (!validation.getErrors().isEmpty()) {
            return "申请校验未通过：" + validation.getErrors().values().iterator().next();
        }
        return "申请校验未通过";
    }

    /**
     * User-correctable submission conditions use the project warning business code.
     */
    private ServiceException warning(String message) {
        return new ServiceException(message, HttpStatus.WARN);
    }

    private String submissionValidationMessage(MasterChangeBatchValidateRespVO validation) {
        if (!validation.getErrors().isEmpty()) {
            return "批量申请校验未通过：" + validation.getErrors().values().iterator().next();
        }
        for (MasterChangeBatchValidateRespVO.RowResult row : validation.getRows()) {
            if (!row.getErrors().isEmpty()) {
                String record = MasterLifecycleRules.isAction(row.getOperation()) && row.getRecordId() != null
                        ? "（主数据ID " + row.getRecordId() + "）" : "";
                return "批量申请第" + row.getRowNo() + "条" + record + "校验未通过："
                        + row.getErrors().values().iterator().next();
            }
        }
        return "批量申请校验未通过";
    }

    private String submissionRequestNo() {
        return "MCR-" + LocalDateTime.now().format(SUBMISSION_REQUEST_TIME) + "-"
                + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }

    private String submissionSingleLabel(MasterChangeRequestSaveReqVO request) {
        return ("CREATE".equals(request.getMode()) ? "新增"
                : "UPDATE".equals(request.getMode()) ? "修改" : request.getMode()) + "主数据申请";
    }

    private String submissionBatchLabel(MasterChangeRequestBatchSaveReqVO request) {
        return "BATCH_IMPORT".equals(request.getMode()) ? "批量导入申请" : "批量修改申请";
    }

    private void submissionPositiveId(Long submissionValue, String message) {
        if (submissionValue == null || submissionValue <= 0) throw new ServiceException(message);
    }

    private String submissionSafe(String submissionValue) {
        return submissionValue == null || submissionValue.trim().isEmpty() ? "主数据" : submissionValue.trim();
    }

    private String submissionLimit(String submissionValue, int max) {
        if (submissionValue == null) return null;
        return submissionValue.length() <= max ? submissionValue : submissionValue.substring(0, max);
    }

    private String submissionValue(Object input) {
        return input == null ? null : String.valueOf(input);
    }

    /**
     * 解析导入文件，不写入业务表。
     *
     * @param instanceId 模型物化实例 ID
     * @param file       待解析的 CSV 或 XLSX 文件
     * @return 解析后的表头、数据行及文件格式问题
     */
    @Override
    public MasterChangeImportParseRespVO parseImportFile(Long instanceId, MultipartFile file) {
        MasterModelRespDTO model = metadataService.getModel(instanceId);
        if (file == null || file.isEmpty() || file.getSize() > MAX_BYTES) {
            throw warning("导入文件不能为空且不能超过5 MiB");
        }
        String name = file.getOriginalFilename();
        String suffix = name == null || !name.contains(".") ? ""
                : name.substring(name.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        if (!"csv".equals(suffix) && !"xlsx".equals(suffix)) {
            throw warning("仅支持 CSV 或 XLSX 导入文件");
        }
        try (InputStream input = file.getInputStream()) {
            return "csv".equals(suffix) ? parseCsv(model, input) : parseXlsx(model, input);
        } catch (IOException | UncheckedIOException ex) {
            throw warning("导入文件无法解析，请检查编码、表头和文件格式");
        }
    }

    /**
     * 按当前模型字段生成导入模板。
     *
     * @param instanceId 模型物化实例 ID
     * @param response   用于写入导出文件的 HTTP 响应
     */
    @Override
    public void writeImportTemplate(Long instanceId, HttpServletResponse response) throws IOException {
        MasterModelRespDTO model = metadataService.getModel(instanceId);
        List<String> codes = templateHeaders(model);
        Map<String, ReferenceValues> choices = references.load(model, codes);
        try (Workbook book = new XSSFWorkbook()) {
            Sheet sheet = book.createSheet("导入数据");
            Row header = sheet.createRow(0);
            CellStyle textStyle = book.createCellStyle();
            textStyle.setDataFormat(book.createDataFormat().getFormat("@"));
            CellStyle dateStyle = book.createCellStyle();
            dateStyle.setDataFormat(book.createDataFormat().getFormat("yyyy-mm-dd"));
            CellStyle dateTimeStyle = book.createCellStyle();
            dateTimeStyle.setDataFormat(book.createDataFormat().getFormat("yyyy-mm-dd hh:mm:ss"));
            Map<String, MasterFieldRespDTO> fieldsByCode = importFieldsByCode(model);
            for (int i = 0; i < codes.size(); i++) {
                String code = codes.get(i);
                MasterFieldRespDTO field = fieldsByCode.get(code);
                header.createCell(i).setCellValue(code);
                sheet.setDefaultColumnStyle(i, templateDateStyle(field, textStyle, dateStyle, dateTimeStyle));
                sheet.setColumnWidth(i, 22 * 256);
            }
            List<MasterColumnRespVO> templateColumns = new ArrayList<>();
            for (String code : codes) {
                MasterColumnRespVO column = new MasterColumnRespVO();
                column.setProp(code);
                MasterFieldRespDTO field = fieldsByCode.get(code);
                if (field != null) column.setDataType(field.getDataType());
                templateColumns.add(column);
            }
            MasterEditableWorkbook.attach(book, sheet, model, templateColumns, choices, MAX_ROWS);
            Sheet guide = book.createSheet("字段填写说明");
            String[] guideHeaders = {"字段编码", "字段名称", "数据类型", "必填", "唯一", "长度", "精度", "默认值", "填写说明"};
            Row guideHeader = guide.createRow(0);
            for (int i = 0; i < guideHeaders.length; i++) {
                guideHeader.createCell(i).setCellValue(guideHeaders[i]);
                guide.setColumnWidth(i, i == 8 ? 48 * 256 : 18 * 256);
            }
            int guideRowNo = 1;
            for (MasterFieldRespDTO field : importableFields(model)) {
                Row row = guide.createRow(guideRowNo++);
                row.createCell(0).setCellValue(safeCellText(field.getCode()));
                row.createCell(1).setCellValue(safeCellText(field.getName()));
                row.createCell(2).setCellValue(safeCellText(field.getDataType()));
                row.createCell(3).setCellValue(Boolean.TRUE.equals(field.getRequired()) ? "是" : "否");
                row.createCell(4).setCellValue(Boolean.TRUE.equals(field.getUnique()) ? "是" : "否");
                row.createCell(5).setCellValue(field.getDataLength() == null ? "" : String.valueOf(field.getDataLength()));
                row.createCell(6).setCellValue(field.getDataScale() == null ? "" : String.valueOf(field.getDataScale()));
                row.createCell(7).setCellValue(safeCellText(field.getDefaultValue()));
                row.createCell(8).setCellValue(importFieldGuide(field)
                        + (choices.containsKey(field.getCode()) ? "；请从下拉列表选择名称，系统自动转换为编码/ID；请保留文件的隐藏绑定表" : ""));
            }
            if ("CATEGORY".equals(model.getModelType())) {
                Row row = guide.createRow(guideRowNo);
                row.createCell(0).setCellValue("CATEGORY_ID");
                row.createCell(1).setCellValue("上级类目ID");
                row.createCell(2).setCellValue("BIGINT");
                row.createCell(3).setCellValue("否");
                row.createCell(4).setCellValue("否");
                row.createCell(8).setCellValue("填写有效上级类目ID；留空表示根节点");
            }
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            response.setHeader("Content-Disposition", "attachment; filename=authority-import-template.xlsx");
            book.write(response.getOutputStream());
        }
    }

    /**
     * 为导入模板选择日期、日期时间或文本样式，忽略字段类型后附带的精度参数。
     */
    private CellStyle templateDateStyle(MasterFieldRespDTO field, CellStyle textStyle,
                                        CellStyle dateStyle, CellStyle dateTimeStyle) {
        if (field == null || field.getDataType() == null) return textStyle;
        String type = field.getDataType().trim().toUpperCase(Locale.ROOT).replaceAll("\\(.*\\)$", "");
        if ("DATE".equals(type)) return dateStyle;
        if ("DATETIME".equals(type) || "TIMESTAMP".equals(type)) return dateTimeStyle;
        return textStyle;
    }

    private String safeCellText(String value) {
        return value == null ? "" : value;
    }

    /**
     * 按唯一约束、数据类型和字段说明生成导入模板填写提示，说明空值与未提交列的区别。
     */
    private String importFieldGuide(MasterFieldRespDTO field) {
        List<String> rules = new ArrayList<>();
        if (Boolean.TRUE.equals(field.getUnique()))
            rules.add("唯一业务键，可选择用于匹配现有数据；选为匹配业务键时必填，非空值不可重复");
        String type = field.getDataType() == null ? "" : field.getDataType().toUpperCase(Locale.ROOT);
        if ("DATE".equals(type)) rules.add("格式：yyyy-MM-dd；支持年月日以 / 或 . 分隔，上传后自动转换");
        else if ("DATETIME".equals(type) || "TIMESTAMP".equals(type)) {
            rules.add("格式：yyyy-MM-dd HH:mm:ss；支持年月日以 / 或 . 分隔；只填日期时补为当天00:00:00，省略秒时补00秒");
        } else if ("BOOLEAN".equals(type)) rules.add("填写 true 或 false");
        else if (Arrays.asList("INTEGER", "INT", "BIGINT", "LONG").contains(type))
            rules.add("填写整数；超过15位时必须使用文本单元格");
        else if (Arrays.asList("DECIMAL", "NUMBER", "DOUBLE", "FLOAT").contains(type))
            rules.add("填写数字，不含千位分隔符");
        rules.add("表头字段为空表示清空；更新时未包含在表头的字段保持原值；禁止公式");
        if (field.getComment() != null && !field.getComment().isEmpty()) rules.add(field.getComment());
        return String.join("；", rules);
    }

    /**
     * 严格按 UTF-8 读取 CSV，无法解码的内容不使用替换字符继续导入。
     */
    private MasterChangeImportParseRespVO parseCsv(MasterModelRespDTO model, InputStream input)
            throws IOException {
        try (Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT));
             CSVParser parser = new CSVParser(reader, CSVFormat.DEFAULT.builder().setIgnoreEmptyLines(false).build())) {
            Iterator<CSVRecord> records = parser.iterator();
            if (!records.hasNext()) throw warning("导入文件缺少表头");
            CSVRecord header = records.next();
            List<String> names = new ArrayList<>();
            for (String value : header) names.add(value);
            validateHeaders(model, names);
            Map<String, ReferenceValues> choices = references.load(model, names);
            MasterChangeImportParseRespVO result = new MasterChangeImportParseRespVO();
            result.setHeaders(names);
            Map<String, MasterFieldRespDTO> fieldsByCode = importFieldsByCode(model);
            // hasNext 会预读整条记录，必须先记下起始行，才能正确定位包含换行的字段。
            for (int rowNo = (int) parser.getCurrentLineNumber() + 1; records.hasNext();
                 rowNo = (int) parser.getCurrentLineNumber() + 1) {
                CSVRecord record = records.next();
                if (record.size() == 1 && record.get(0).trim().isEmpty()) continue;
                if (record.size() != names.size()) {
                    throw warning("第" + rowNo + "行字段数与表头不一致");
                }
                List<String> values = new ArrayList<>();
                for (String value : record) values.add(value);
                appendRow(result, model, names, values, rowNo, choices, null, fieldsByCode);
            }
            result.setTotal(result.getRows().size());
            return result;
        }
    }

    private MasterChangeImportParseRespVO parseXlsx(MasterModelRespDTO model, InputStream input)
            throws IOException {
        Workbook workbook;
        try {
            workbook = WorkbookFactory.create(input);
        } catch (IllegalArgumentException | EncryptedDocumentException | POIXMLException ex) {
            throw warning("导入文件无法解析，请检查文件格式或是否加密");
        }
        try (Workbook book = workbook) {
            if (!(book instanceof XSSFWorkbook)) throw warning("仅支持 XLSX 工作簿");
            Sheet sheet = book.getNumberOfSheets() == 0 ? null : book.getSheetAt(0);
            if (sheet == null || sheet.getRow(0) == null) throw warning("导入文件缺少表头");
            Row header = sheet.getRow(0);
            int width = header.getLastCellNum();
            if (width <= 0) throw warning("导入文件缺少表头");
            DataFormatter formatter = new DataFormatter();
            List<String> names = new ArrayList<>();
            for (int i = 0; i < width; i++) names.add(cellText(header.getCell(i), formatter, 1));
            MasterEditableWorkbook.Binding binding = MasterEditableWorkbook.read(book, model);
            if (binding == null) validateHeaders(model, names);
            else {
                if (names.size() > MasterEditableWorkbook.MAX_COLUMNS) throw warning("导出表头数量无效");
                Set<String> seen = new HashSet<>();
                for (int i = 0; i < names.size(); i++) {
                    String code = binding.header(names.get(i));
                    if (!seen.add(code)) throw warning("导出表头重复：" + names.get(i));
                    names.set(i, code);
                }
            }
            Set<String> importable = new HashSet<>(templateHeaders(model));
            List<String> editableHeaders = names.stream().filter(importable::contains)
                    .collect(java.util.stream.Collectors.toList());
            if (editableHeaders.isEmpty()) throw warning("导入文件至少包含一个可维护业务字段");
            Map<String, ReferenceValues> choices = references.load(model, editableHeaders);
            MasterChangeImportParseRespVO result = new MasterChangeImportParseRespVO();
            result.setHeaders(editableHeaders);
            Map<String, MasterFieldRespDTO> fieldsByCode = importFieldsByCode(model);
            for (int index = 1; index <= sheet.getLastRowNum(); index++) {
                Row row = sheet.getRow(index);
                if (row == null) continue;
                List<String> values = new ArrayList<>();
                for (int i = 0; i < names.size(); i++) {
                    MasterFieldRespDTO field = fieldsByCode.get(names.get(i));
                    values.add(cellText(row.getCell(i), formatter, index + 1, field == null ? null : field.getDataType()));
                }
                for (int i = names.size(); i < row.getLastCellNum(); i++) {
                    if (!cellText(row.getCell(i), formatter, index + 1).trim().isEmpty()) {
                        throw warning("第" + (index + 1) + "行包含表头之外的数据列");
                    }
                }
                appendRow(result, model, names, values, index + 1, choices, binding, fieldsByCode);
            }
            result.setTotal(result.getRows().size());
            return result;
        }
    }

    private String cellText(Cell cell, DataFormatter formatter, int rowNo) {
        return cellText(cell, formatter, rowNo, null);
    }

    private String cellText(Cell cell, DataFormatter formatter, int rowNo, String dataType) {
        if (cell == null) return "";
        if (cell.getCellType() == CellType.FORMULA) {
            throw warning("第" + rowNo + "行包含公式，请改为文本值");
        }
        if (cell.getCellType() == CellType.NUMERIC && Math.abs(cell.getNumericCellValue()) >= 1e15) {
            throw warning("第" + rowNo + "行包含超过15位的数字，请将该列设置为文本以避免精度损失");
        }
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            if ("DATE".equalsIgnoreCase(dataType)) {
                return cell.getLocalDateTimeCellValue().toLocalDate().toString();
            }
            if ("DATETIME".equalsIgnoreCase(dataType) || "TIMESTAMP".equalsIgnoreCase(dataType)) {
                return cell.getLocalDateTimeCellValue().format(BATCH_DATE_TIME);
            }
        }
        return formatter.formatCellValue(cell);
    }

    private Map<String, MasterFieldRespDTO> importFieldsByCode(MasterModelRespDTO model) {
        Map<String, MasterFieldRespDTO> fields = new HashMap<>();
        for (MasterFieldRespDTO field : model.getFields()) {
            fields.put(field.getCode(), field);
        }
        return fields;
    }

    /**
     * 忽略整行空白数据，按表头映射业务字段并保留文件行号，供导入校验精确定位错误。
     */
    private void appendRow(MasterChangeImportParseRespVO result, MasterModelRespDTO model,
                           List<String> names, List<String> values, int rowNo, Map<String, ReferenceValues> choices,
                           MasterEditableWorkbook.Binding binding, Map<String, MasterFieldRespDTO> fieldsByCode) {
        if (values.stream().allMatch(value -> value == null || value.trim().isEmpty())) return;
        if (result.getRows().size() >= MAX_ROWS) throw warning("单批最多导入500行数据");
        MasterChangeRequestBatchSaveReqVO.ImportRow row = new MasterChangeRequestBatchSaveReqVO.ImportRow();
        row.setRowNo(rowNo);
        Map<String, String> fields = new LinkedHashMap<>();
        Set<String> editable = new HashSet<>(result.getHeaders());
        for (int i = 0; i < names.size(); i++) {
            String code = names.get(i);
            if (binding != null && "ID".equals(code)) {
                row.setRecordId(values.get(i).trim());
            } else if ("CATEGORY_ID".equals(code) && "CATEGORY".equals(model.getModelType())) {
                row.setParentId(values.get(i).trim());
            } else if (editable.contains(code)) {
                String value = values.get(i);
                MasterFieldRespDTO field = fieldsByCode.get(code);
                ReferenceValues fieldChoices = choices.get(code);
                try {
                    if (fieldChoices != null)
                        value = fieldChoices.resolve(value, binding == null ? null : binding.options(code));
                } catch (ServiceException ex) {
                    String fieldName = field != null && approvalHasText(field.getName()) ? field.getName() : code;
                    throw new ServiceException("第" + rowNo + "行「" + fieldName + "」：" + ex.getMessage(),
                            ex.getCode() == null ? HttpStatus.WARN : ex.getCode(), ex.getErrorData());
                }
                fields.put(code, MaintenanceData.normalizeImportDate(field == null ? null : field.getDataType(), value));
            }
        }
        row.setValues(fields);
        result.getRows().add(row);
    }

    private void validateHeaders(MasterModelRespDTO model, List<String> names) {
        if (names.isEmpty() || names.size() > 201) throw warning("导入表头数量无效");
        Set<String> allowed = new HashSet<>(templateHeaders(model));
        Map<String, List<String>> nameAliases = new LinkedHashMap<>();
        for (MasterFieldRespDTO field : importableFields(model)) {
            String fieldName = field.getName() == null ? "" : field.getName().trim();
            if (!fieldName.isEmpty()) {
                nameAliases.computeIfAbsent(fieldName, key -> new ArrayList<>()).add(field.getCode());
            }
        }
        Set<String> seen = new HashSet<>();
        boolean business = false;
        for (int i = 0; i < names.size(); i++) {
            String originalName = names.get(i).replace("\uFEFF", "").trim();
            String canonicalName = resolveHeader(model, allowed, nameAliases, originalName);
            names.set(i, canonicalName);
            if (!seen.add(canonicalName)) throw warning("导入表头重复：" + originalName);
            if (!"CATEGORY_ID".equals(canonicalName)) business = true;
        }
        if (!business) throw warning("导入文件至少包含一个业务字段");
    }

    /**
     * 优先按允许的字段编码识别表头，再匹配分类父级别名或唯一的字段名称。重名时拒绝推断。
     */
    private String resolveHeader(MasterModelRespDTO model, Set<String> allowed,
                                 Map<String, List<String>> nameAliases, String originalName) {
        if (allowed.contains(originalName)) return originalName;
        if ("CATEGORY".equals(model.getModelType())
                && ("上级类目ID".equalsIgnoreCase(originalName)
                || "上级分类ID".equalsIgnoreCase(originalName))) {
            return "CATEGORY_ID";
        }
        List<String> matches = nameAliases.get(originalName);
        if (matches == null || matches.isEmpty()) {
            throw warning("导入表头不是当前模型字段：" + originalName);
        }
        if (matches.size() > 1) {
            throw warning("导入表头对应多个模型字段：" + originalName + "，请改用字段编码");
        }
        return matches.get(0);
    }

    private List<String> templateHeaders(MasterModelRespDTO model) {
        List<String> codes = new ArrayList<>();
        for (MasterFieldRespDTO field : importableFields(model)) codes.add(field.getCode());
        if (codes.isEmpty() || codes.size() > 200) throw new ServiceException("当前模型没有可导入的业务字段");
        if ("CATEGORY".equals(model.getModelType())) codes.add("CATEGORY_ID");
        return codes;
    }

    /**
     * 按模型字段顺序选择允许导入的列，排除系统字段、保留编码及由系统生成的自动编码。
     */
    private List<MasterFieldRespDTO> importableFields(MasterModelRespDTO model) {
        List<MasterFieldRespDTO> fields = new ArrayList<>(model.getFields());
        fields.sort(Comparator.comparing((MasterFieldRespDTO field) ->
                        field.getSortOrder() == null ? 0 : field.getSortOrder())
                .thenComparing(field -> field.getId() == null ? Long.MAX_VALUE : field.getId()));
        List<MasterFieldRespDTO> importable = new ArrayList<>();
        Set<String> automaticFields = maintenanceValidator.automaticFieldCodes(model);
        for (MasterFieldRespDTO field : fields) {
            if (!"SYSTEM".equalsIgnoreCase(field.getCategory()) && batchSafeIdentifier(field.getCode())
                    && !reserved(field.getCode())
                    && !automaticFields.contains(field.getCode().toUpperCase(Locale.ROOT))) {
                importable.add(field);
            }
        }
        return importable;
    }

    private boolean reserved(String code) {
        return "ID".equalsIgnoreCase(code) || "STATUS".equalsIgnoreCase(code)
                || "CATEGORY_ID".equalsIgnoreCase(code)
                || "PARENT_ID".equalsIgnoreCase(code) || "LEVEL".equalsIgnoreCase(code)
                || "SORT_ORDER".equalsIgnoreCase(code) || "DATA_SOURCE".equalsIgnoreCase(code)
                || "CREATED_TIME".equalsIgnoreCase(code) || "UPDATED_TIME".equalsIgnoreCase(code)
                || "CREATE_TIME".equalsIgnoreCase(code) || "UPDATE_TIME".equalsIgnoreCase(code);
    }

    /**
     * 状态变更校验结果及对应的正式数据，避免生成审批明细时再次读取不同状态。
     */
    @RequiredArgsConstructor
    private static final class StatusSelection {
        /**
         * 批次及每条记录的校验结果。
         */
        private final MasterChangeBatchValidateRespVO validation;
        /**
         * 以主数据 ID 为键的原记录，提供变更前状态与字段值。
         */
        private final Map<Long, Map<String, Object>> records;
    }

    /**
     * 一条待保存的批量申请明细，区分主数据版本、业务字段快照和生命周期状态。
     */
    private static final class SubmissionItem {
        /**
         * 被修改的主数据 ID，新增行尚未分配时为空。
         */
        private final Long recordId;
        /**
         * 该行实际执行的操作，批量导入可拆为 CREATE 或 UPDATE。
         */
        private final String changeType;
        /**
         * 变更前的业务字段 JSON 快照。
         */
        private final String beforeData;
        /**
         * 本行拟写入的字段 JSON，批量修改时只包含选中的字段。
         */
        private final String proposedData;
        /**
         * 提交时的主数据状态，新增行使用初始状态。
         */
        private final String beforeStatus;
        /**
         * 申请生效后的目标状态，普通字段修改沿用原状态。
         */
        private final String targetStatus;
        /**
         * 提交时的主数据记录版本号，不是模型版本号。
         */
        private final String currentVersionNo;

        /**
         * 将同一条记录的字段快照、生命周期状态和校验时的版本号保存到一起，供后续写入申请明细。
         */
        private SubmissionItem(Long recordId, String changeType, String beforeData,
                               String proposedData, String beforeStatus, String targetStatus, String currentVersionNo) {
            this.recordId = recordId;
            this.changeType = changeType;
            this.beforeData = beforeData;
            this.proposedData = proposedData;
            this.beforeStatus = beforeStatus;
            this.targetStatus = targetStatus;
            this.currentVersionNo = currentVersionNo;
        }
    }

}
