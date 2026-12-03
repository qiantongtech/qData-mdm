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

package tech.qiantong.qdata.mdm.ingest.service.source.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.mdm.common.constant.HttpStatus;
import tech.qiantong.qdata.mdm.common.core.page.PageResult;
import tech.qiantong.qdata.mdm.common.exception.ServiceException;
import tech.qiantong.qdata.mdm.common.utils.StringUtils;
import tech.qiantong.qdata.mdm.common.utils.object.BeanUtils;
import tech.qiantong.qdata.mdm.ingest.controller.admin.datasource.vo.IngestDatasourceSimpleVO;
import tech.qiantong.qdata.mdm.ingest.controller.admin.source.vo.IngestSourcePageReqVO;
import tech.qiantong.qdata.mdm.ingest.controller.admin.source.vo.IngestSourceModelRespVO;
import tech.qiantong.qdata.mdm.ingest.controller.admin.source.vo.IngestSourceRespVO;
import tech.qiantong.qdata.mdm.ingest.controller.admin.source.vo.IngestSourceSaveReqVO;
import tech.qiantong.qdata.mdm.ingest.controller.admin.source.vo.IngestSourceTaskRespVO;
import tech.qiantong.qdata.mdm.ingest.dal.dataobject.datasource.IngestDatasourceDO;
import tech.qiantong.qdata.mdm.ingest.dal.dataobject.source.IngestSourceDO;
import tech.qiantong.qdata.mdm.ingest.dal.dataobject.source.IngestSourceDatasourceRelDO;
import tech.qiantong.qdata.mdm.ingest.dal.dataobject.source.IngestSourceModelNameRow;
import tech.qiantong.qdata.mdm.ingest.dal.dataobject.source.IngestSourceResponsibleUserRow;
import tech.qiantong.qdata.mdm.ingest.dal.dataobject.source.IngestSourceTaskCountRow;
import tech.qiantong.qdata.mdm.ingest.dal.mapper.datasource.IngestDatasourceMapper;
import tech.qiantong.qdata.mdm.ingest.dal.mapper.source.IngestSourceDatasourceRelMapper;
import tech.qiantong.qdata.mdm.ingest.dal.mapper.source.IngestSourceMapper;
import tech.qiantong.qdata.mdm.ingest.service.source.IIngestSourceService;
import tech.qiantong.qdata.mdm.model.dal.dataobject.base.ModelBaseDO;
import tech.qiantong.qdata.mdm.model.service.base.IModelBaseService;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 来源系统管理服务，负责基础配置、连接关联和查询展示信息。
 *
 * <p>写操作在同一事务内处理主表与关联表；编码在创建时检查，修改时保持原编码。
 * 连接关联按差异更新，已经被接入任务引用的来源系统和连接受到删除保护。</p>
 *
 * @author chentangwen
 * @date 2026-09-15
 */
@Service
public class IngestSourceServiceImpl extends ServiceImpl<IngestSourceMapper, IngestSourceDO>
        implements IIngestSourceService {

    /** 控制批量 IN 条件长度，避免大量编号超出数据库限制。 */
    private static final int QUERY_BATCH_SIZE = 500;

    @Resource
    private IngestSourceMapper ingestSourceMapper;

    @Resource
    private IngestDatasourceMapper ingestDatasourceMapper;

    @Resource
    private IngestSourceDatasourceRelMapper ingestSourceDatasourceRelMapper;

    @Resource
    private IModelBaseService modelBaseService;

    /**
     * 获得来源系统分页列表，并补充任务、模型、责任人和数据源信息。
     *
     * @param pageReqVO 分页及筛选条件
     * @return 来源系统分页列表
     */
    @Override
    public PageResult<IngestSourceRespVO> getIngestSourcePage(IngestSourcePageReqVO pageReqVO) {
        if (ObjectUtil.isNull(pageReqVO)) {
            throw new ServiceException("来源系统查询条件不能为空");
        }
        // 责任人按姓名、账号或手机号筛选时，先解析为用户 ID，再交给来源系统分页条件查询。
        if (StringUtils.isNotBlank(pageReqVO.getResponsiblePerson())) {
            pageReqVO.setResponsibleUserIds(ingestSourceMapper.selectResponsibleUserIdsByKeyword(
                    "%" + pageReqVO.getResponsiblePerson().trim() + "%"));
        }
        // 只有筛选“已引用/未引用”时才查询引用集合，避免普通列表额外访问接入任务表。
        List<Long> referencedSourceIds = null;
        if ("used".equals(pageReqVO.getRefFilter()) || "free".equals(pageReqVO.getRefFilter())) {
            referencedSourceIds = ingestSourceMapper.selectReferencedSourceIds();
        }
        PageResult<IngestSourceDO> page = ingestSourceMapper.selectPage(pageReqVO, referencedSourceIds);
        List<IngestSourceRespVO> rows = BeanUtils.toBean(page.getRows(), IngestSourceRespVO.class);
        List<Long> sourceIds = rows.stream().map(IngestSourceRespVO::getId).filter(Objects::nonNull)
                .collect(Collectors.toList());
        // 数据库直接分组统计，只返回每个来源的数量，避免载入全部任务 ID。
        Map<Long, Long> finalTaskCountMap = loadTaskCounts(sourceIds);
        rows.forEach(row -> row.setTaskCount(finalTaskCountMap.getOrDefault(row.getId(), 0L)));
        fillUsers(rows);
        fillModels(rows);
        fillDatasource(rows);
        return new PageResult<>(rows, page.getTotal());
    }

    /**
     * 获得来源系统详情。
     *
     * @param id 来源系统编号
     * @return 来源系统详情
     */
    @Override
    public IngestSourceRespVO getIngestSource(Long id) {
        if (ObjectUtil.isNull(id)) {
            throw new ServiceException("来源系统ID不能为空", HttpStatus.WARN);
        }
        IngestSourceDO source = ingestSourceMapper.selectById(id);
        if (ObjectUtil.isNull(source)) {
            throw new ServiceException("来源系统不存在", HttpStatus.WARN);
        }
        IngestSourceRespVO respVO = BeanUtils.toBean(source, IngestSourceRespVO.class);
        fillUsers(Collections.singletonList(respVO));
        Long taskCount = ingestSourceMapper.countTaskBySourceId(id);
        respVO.setTaskCount(ObjectUtil.isNull(taskCount) ? 0L : taskCount);
        fillDatasource(Collections.singletonList(respVO));
        List<Long> usedDatasourceIds = ingestSourceDatasourceRelMapper.selectUsedDatasourceIds(id);
        respVO.setUsedDatasourceIds(ObjectUtil.isNull(usedDatasourceIds) ? Collections.emptyList() : usedDatasourceIds);
        List<IngestSourceTaskRespVO> taskList = ingestSourceMapper.selectTaskListBySourceId(id);
        if (CollectionUtils.isNotEmpty(taskList)) {
            List<Long> modelIds = taskList.stream().map(IngestSourceTaskRespVO::getModelId)
                    .filter(Objects::nonNull).distinct().collect(Collectors.toList());
            Map<Long, String> modelNames = CollectionUtils.isEmpty(modelIds) ? Collections.emptyMap()
                    : modelBaseService.getModelBaseListByIds(modelIds).stream()
                        .collect(Collectors.toMap(ModelBaseDO::getId, ModelBaseDO::getName));
            taskList.forEach(task -> task.setModelName(modelNames.get(task.getModelId())));
        }
        respVO.setTaskList(ObjectUtil.isNull(taskList) ? Collections.emptyList() : taskList);
        fillModels(Collections.singletonList(respVO));
        return respVO;
    }

    /**
     * 批量补充关联模型和按模型统计的任务数量。
     *
     * @param rows 来源系统列表
     */
    private void fillModels(List<IngestSourceRespVO> rows) {
        if (CollectionUtils.isEmpty(rows)) {
            return;
        }
        List<Long> ids = rows.stream().map(IngestSourceRespVO::getId).collect(Collectors.toList());
        Map<Long, List<IngestSourceModelNameRow>> models = ingestSourceMapper.selectModelNamesBySourceIds(ids).stream()
                .collect(Collectors.groupingBy(IngestSourceModelNameRow::getSourceId));
        rows.forEach(row -> {
            List<IngestSourceModelNameRow> list = models.getOrDefault(row.getId(), Collections.emptyList());
            row.setModelList(BeanUtils.toBean(list, IngestSourceModelRespVO.class));
            row.setModelNames(list.stream().map(IngestSourceModelNameRow::getModelName).collect(Collectors.toList()));
            row.setDuplicateTaskCount(list.stream().mapToLong(item -> ObjectUtil.isNull(item.getDuplicateTaskCount())
                    ? 0 : item.getDuplicateTaskCount()).sum());
            row.setQualityTaskCount(list.stream().mapToLong(item -> ObjectUtil.isNull(item.getQualityTaskCount())
                    ? 0 : item.getQualityTaskCount()).sum());
        });
    }

    /**
     * 合并责任人和创建人 ID，一次分批查询后回填姓名及联系电话。
     *
     * @param rows 来源系统列表
     */
    private void fillUsers(List<IngestSourceRespVO> rows) {
        if (CollectionUtils.isEmpty(rows)) {
            return;
        }
        Set<Long> userIds = new LinkedHashSet<>();
        rows.forEach(row -> {
            if (ObjectUtil.isNotNull(row.getResponsibleUserId())) {
                userIds.add(row.getResponsibleUserId());
            }
            if (ObjectUtil.isNotNull(row.getCreatorId())) {
                userIds.add(row.getCreatorId());
            }
        });
        List<Long> ids = new ArrayList<>(userIds);
        Map<Long, IngestSourceResponsibleUserRow> usersById = new HashMap<>();
        for (int start = 0; start < ids.size(); start += QUERY_BATCH_SIZE) {
            ingestSourceMapper.selectResponsibleUsersByIds(
                    ids.subList(start, Math.min(start + QUERY_BATCH_SIZE, ids.size())))
                    .forEach(user -> usersById.putIfAbsent(user.getUserId(), user));
        }
        rows.forEach(row -> {
            IngestSourceResponsibleUserRow responsible = usersById.get(row.getResponsibleUserId());
            if (ObjectUtil.isNotNull(responsible)) {
                row.setResponsiblePersonName(responsible.getName());
                row.setResponsiblePersonPhone(responsible.getPhone());
            }
            IngestSourceResponsibleUserRow creator = usersById.get(row.getCreatorId());
            if (ObjectUtil.isNotNull(creator)) {
                row.setCreatorPhone(creator.getPhone());
            }
        });
    }

    /**
     * 分批统计接入任务引用数量，未返回分组的来源按零条处理。
     *
     * @param sourceIds 已去重的来源系统 ID
     * @return 来源系统 ID 到任务数的映射
     */
    private Map<Long, Long> loadTaskCounts(List<Long> sourceIds) {
        Map<Long, Long> counts = new HashMap<>();
        for (int start = 0; start < sourceIds.size(); start += QUERY_BATCH_SIZE) {
            for (IngestSourceTaskCountRow row : ingestSourceMapper.selectTaskCountsBySourceIds(
                    sourceIds.subList(start, Math.min(start + QUERY_BATCH_SIZE, sourceIds.size())))) {
                counts.put(row.getSourceId(), row.getTaskCount());
            }
        }
        return counts;
    }

    /**
     * 创建来源系统并保存其数据源关联关系。
     *
     * @param createReqVO 来源系统信息
     * @return 来源系统编号
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createIngestSource(IngestSourceSaveReqVO createReqVO) {
        if (ObjectUtil.isNull(createReqVO)) {
            throw new ServiceException("来源系统配置不能为空");
        }
        // 编码先规范化再查重；跨请求的唯一性仍需数据库约束保证。
        String code = StringUtils.isEmpty(createReqVO.getCode()) ? createReqVO.getCode() : createReqVO.getCode().trim();
        if (StringUtils.isEmpty(code)) {
            throw new ServiceException("来源系统编码不能为空", HttpStatus.WARN);
        }
        Long codeCount = ingestSourceMapper.countByCode(code);
        if (ObjectUtil.isNotNull(codeCount) && codeCount > 0) {
            throw new ServiceException("来源系统编码已存在", HttpStatus.WARN);
        }
        IngestSourceDO source = BeanUtils.toBean(createReqVO, IngestSourceDO.class);
        source.setId(null);
        source.setCode(code);
        source.setTrustScore(normalizeTrustScore(createReqVO.getTrustScore()));
        source.setUpdaterId(createReqVO.getUpdatorId());
        source.setValidFlag(ObjectUtil.isNull(createReqVO.getValidFlag())
                ? IngestSourceDO.VALID_FLAG_YES : createReqVO.getValidFlag());
        ingestSourceMapper.insert(source);
        saveDatasourceRels(source.getId(), createReqVO.getDatasourceIds(), createReqVO.getCreateBy());
        return source.getId();
    }

    /**
     * 更新来源系统及其数据源关联关系。
     *
     * @param updateReqVO 来源系统信息
     * @return 更新行数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateIngestSource(IngestSourceSaveReqVO updateReqVO) {
        if (ObjectUtil.isNull(updateReqVO)) {
            throw new ServiceException("来源系统配置不能为空");
        }
        if (ObjectUtil.isNull(updateReqVO.getId())) {
            throw new ServiceException("来源系统ID不能为空", HttpStatus.WARN);
        }
        IngestSourceDO dbSource = ingestSourceMapper.selectById(updateReqVO.getId());
        if (ObjectUtil.isNull(dbSource)) {
            throw new ServiceException("来源系统不存在", HttpStatus.WARN);
        }
        // 接入任务已经使用的连接不能被删除
        List<Long> usedDatasourceIds = ingestSourceDatasourceRelMapper.selectUsedDatasourceIds(updateReqVO.getId());
        if (CollectionUtils.isNotEmpty(usedDatasourceIds)) {
            Set<Long> selectedIds = new LinkedHashSet<>(normalizeDatasourceIds(updateReqVO.getDatasourceIds()));
            for (Long usedDatasourceId : usedDatasourceIds) {
                if (!selectedIds.contains(usedDatasourceId)) {
                    throw new ServiceException("存在接入任务正在使用的数据库连接，不能取消关联", HttpStatus.WARN);
                }
            }
        }
        IngestSourceDO source = BeanUtils.toBean(updateReqVO, IngestSourceDO.class);
        source.setCode(dbSource.getCode());
        source.setTrustScore(normalizeTrustScore(updateReqVO.getTrustScore()));
        source.setUpdaterId(updateReqVO.getUpdatorId());
        source.setValidFlag(updateReqVO.getValidFlag());
        int rows = ingestSourceMapper.updateById(source);
        saveDatasourceRels(updateReqVO.getId(), updateReqVO.getDatasourceIds(), updateReqVO.getUpdateBy());
        return rows;
    }

    /**
     * 删除已停用且未被接入任务引用的来源系统。
     *
     * @param idList 来源系统编号集合
     * @return 删除行数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int removeIngestSource(Collection<Long> idList) {
        if (CollectionUtils.isEmpty(idList)) {
            return 0;
        }
        List<Long> ids = new ArrayList<>(new TreeSet<>(idList));
        Map<Long, Long> taskCounts = loadTaskCounts(ids);
        for (Long id : ids) {
            IngestSourceDO source = ingestSourceMapper.selectOne(Wrappers.lambdaQuery(IngestSourceDO.class)
                    .select(IngestSourceDO::getId, IngestSourceDO::getValidFlag)
                    .eq(IngestSourceDO::getId, id)
                    .last("FOR UPDATE"));
            if (source == null) {
                throw new ServiceException("来源系统不存在", HttpStatus.WARN);
            }
            if (!IngestSourceDO.VALID_FLAG_NO.equals(source.getValidFlag())) {
                throw new ServiceException("来源系统已启用，请先停用后再删除", HttpStatus.WARN);
            }
            Long taskCount = taskCounts.getOrDefault(id, 0L);
            if (taskCount != null && taskCount > 0) {
                throw new ServiceException("该来源系统当前存在 " + taskCount + " 个接入任务引用，请先解除业务引用后再删除", HttpStatus.WARN);
            }
        }
        int removed = 0;
        for (int start = 0; start < ids.size(); start += QUERY_BATCH_SIZE) {
            List<Long> batch = ids.subList(start, Math.min(start + QUERY_BATCH_SIZE, ids.size()));
            ingestSourceDatasourceRelMapper.deleteBySourceIds(batch);
            removed += ingestSourceMapper.deleteBatchIds(batch);
        }
        return removed;
    }

    /**
     * 校验连接存在性并按差异保存关联，保留未变化关联的主键和创建信息。
     *
     * @param sourceId      来源系统编号
     * @param datasourceIds 数据源编号集合
     * @param operator      操作人
     */
    private void saveDatasourceRels(Long sourceId, List<Long> datasourceIds, String operator) {
        List<Long> ids = normalizeDatasourceIds(datasourceIds);
        for (int start = 0; start < ids.size(); start += QUERY_BATCH_SIZE) {
            List<Long> batch = ids.subList(start, Math.min(start + QUERY_BATCH_SIZE, ids.size()));
            List<IngestDatasourceDO> datasourceList = ingestDatasourceMapper.selectByIds(batch);
            if (datasourceList == null || datasourceList.size() != batch.size()) {
                throw new ServiceException("数据库连接不存在或已删除", HttpStatus.WARN);
            }
        }
        Set<Long> selected = new LinkedHashSet<>(ids);
        Set<Long> retained = new LinkedHashSet<>();
        List<Long> removedIds = new ArrayList<>();
        for (IngestSourceDatasourceRelDO rel : ingestSourceDatasourceRelMapper
                .selectBySourceIds(Collections.singletonList(sourceId))) {
            // 保留每个连接的首条有效关联，其余移除或失效的关联沿用物理删除方式清理。
            if (selected.contains(rel.getDatasourceId())
                    && IngestSourceDatasourceRelDO.VALID_FLAG_YES.equals(rel.getValidFlag())
                    && retained.add(rel.getDatasourceId())) {
                continue;
            }
            removedIds.add(rel.getId());
        }
        for (int start = 0; start < removedIds.size(); start += QUERY_BATCH_SIZE) {
            ingestSourceDatasourceRelMapper.deleteRelationsByIds(
                    removedIds.subList(start, Math.min(start + QUERY_BATCH_SIZE, removedIds.size())));
        }
        Date now = new Date();
        List<IngestSourceDatasourceRelDO> additions = new ArrayList<>();
        for (Long datasourceId : ids) {
            if (retained.contains(datasourceId)) {
                continue;
            }
            IngestSourceDatasourceRelDO rel = new IngestSourceDatasourceRelDO();
            rel.setSourceId(sourceId);
            rel.setDatasourceId(datasourceId);
            rel.setValidFlag(IngestSourceDatasourceRelDO.VALID_FLAG_YES);
            rel.setCreateBy(operator);
            rel.setCreateTime(now);
            rel.setDelFlag("0");
            additions.add(rel);
        }
        if (CollectionUtils.isNotEmpty(additions)
                && !Boolean.TRUE.equals(ingestSourceDatasourceRelMapper.insertBatch(additions, QUERY_BATCH_SIZE))) {
            throw new ServiceException("保存数据库连接关联失败");
        }
    }

    /**
     * 批量补充来源系统关联的数据源信息。
     *
     * @param rows 来源系统列表
     */
    private void fillDatasource(List<IngestSourceRespVO> rows) {
        if (CollectionUtils.isEmpty(rows)) {
            return;
        }
        List<Long> sourceIds = rows.stream().map(IngestSourceRespVO::getId)
                .filter(Objects::nonNull).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(sourceIds)) {
            rows.forEach(row -> {
                row.setDatasourceIds(Collections.emptyList());
                row.setDatasourceList(Collections.emptyList());
            });
            return;
        }
        List<IngestSourceDatasourceRelDO> relList = ingestSourceDatasourceRelMapper.selectBySourceIds(sourceIds);
        Map<Long, List<Long>> sourceDatasourceMap = relList.stream()
                .filter(rel -> ObjectUtil.isNotNull(rel.getDatasourceId()))
                .collect(Collectors.groupingBy(IngestSourceDatasourceRelDO::getSourceId,
                        Collectors.mapping(IngestSourceDatasourceRelDO::getDatasourceId, Collectors.toList())));
        Set<Long> datasourceIds = sourceDatasourceMap.values().stream()
                .flatMap(List::stream).collect(Collectors.toSet());
        Map<Long, IngestDatasourceSimpleVO> datasourceMap = Collections.emptyMap();
        if (CollectionUtils.isNotEmpty(datasourceIds)) {
            datasourceMap = BeanUtils.toBean(ingestDatasourceMapper.selectByIds(datasourceIds),
                    IngestDatasourceSimpleVO.class).stream()
                    .collect(Collectors.toMap(IngestDatasourceSimpleVO::getId, Function.identity(), (a, b) -> a));
        }
        Map<Long, IngestDatasourceSimpleVO> finalDatasourceMap = datasourceMap;
        rows.forEach(row -> {
            List<Long> ids = sourceDatasourceMap.getOrDefault(row.getId(), Collections.emptyList());
            List<IngestDatasourceSimpleVO> datasourceList = new ArrayList<>();
            for (Long datasourceId : ids) {
                IngestDatasourceSimpleVO vo = finalDatasourceMap.get(datasourceId);
                if (ObjectUtil.isNotNull(vo)) {
                    datasourceList.add(vo);
                }
            }
            row.setDatasourceIds(datasourceList.stream().map(IngestDatasourceSimpleVO::getId)
                    .collect(Collectors.toList()));
            row.setDatasourceList(datasourceList);
        });
    }

    /**
     * 清理数据源编号中的空值并去重，同时保持原有顺序。
     *
     * @param datasourceIds 数据源编号集合
     * @return 清理后的数据源编号
     */
    private List<Long> normalizeDatasourceIds(List<Long> datasourceIds) {
        if (CollUtil.isEmpty(datasourceIds)) {
            return Collections.emptyList();
        }
        return datasourceIds.stream().filter(Objects::nonNull).collect(Collectors.collectingAndThen(
                Collectors.toCollection(LinkedHashSet::new), ArrayList::new));
    }

    /**
     * 校验来源可信度，未传值时使用默认值。
     *
     * @param trustScore 来源可信度
     * @return 校验后的可信度
     */
    private Integer normalizeTrustScore(Integer trustScore) {
        if (trustScore == null) {
            return IngestSourceDO.TRUST_SCORE_DEFAULT;
        }
        if (trustScore < IngestSourceDO.TRUST_SCORE_MIN || trustScore > IngestSourceDO.TRUST_SCORE_MAX) {
            throw new ServiceException("来源可信度必须是 0～100 的整数", HttpStatus.WARN);
        }
        return trustScore;
    }
}
