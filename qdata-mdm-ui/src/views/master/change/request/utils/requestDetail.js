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

import {MASTER_MAINTENANCE_DRAFT_STATUS} from '@/api/master/change/request'
import {fieldFormValue, isLongText} from '../../../data/utils/maintenanceField.js'

export const importModeLabels = {CREATE_ONLY: '仅新增', UPSERT: '新增＋更新', UPDATE_ONLY: '仅更新'}
export const approvalTableAppearance = {border: false, stripe: true, tooltipEffect: 'light'}

export {sortApprovalRowsByNumber} from '@/utils/approvalTable'

const requestChangeTypes = new Set(['CREATE', 'UPDATE', 'BATCH_UPDATE', 'BATCH_IMPORT', 'STATUS_CHANGE', 'VERSION_RESTORE'])

// 申请头只使用维护业务类型，冻结、解冻等明细操作不作为独立的申请类型。
export function requestChangeTypeOptions(dictionary) {
    return (dictionary || []).filter(item => requestChangeTypes.has(item.value))
}

const approvalStatusTagTypes = {
    0: 'primary',
    1: 'success',
    2: 'danger',
    3: 'info',
    4: 'info',
    [MASTER_MAINTENANCE_DRAFT_STATUS]: 'info'
}

// 维护申请使用自己的状态编码和标签颜色；旧字典缺少草稿时补齐该选项。
export function requestApprovalStatusOptions(dictionary, fallbackTagType = 'info') {
    const options = (dictionary || []).map(item => ({
        ...item,
        elTagType: approvalStatusTagTypes[item.value] || fallbackTagType,
        ...(String(item.value) === '3' ? {elTagClass: 'el-tag--off'} : {})
    }))
    if (!options.some(item => String(item.value) === MASTER_MAINTENANCE_DRAFT_STATUS)) {
        options.push({value: MASTER_MAINTENANCE_DRAFT_STATUS, label: '草稿', elTagType: 'info'})
    }
    return options
}

// 快照可能是 JSON 字符串或已解析的对象。无效数据按空对象处理，避免一条旧记录阻断整页展示。
export function parseSnapshot(value) {
    if (!value) return {}
    try {
        const parsed = typeof value === 'string' ? JSON.parse(value) : value
        return parsed && typeof parsed === 'object' && !Array.isArray(parsed) ? parsed : {}
    } catch {
        return {}
    }
}

// 兼容直接以字段编码存值的旧快照和将业务字段放在 values 下的新结构。
export function snapshotValues(value) {
    const snapshot = parseSnapshot(value)
    return snapshot.values && typeof snapshot.values === 'object' && !Array.isArray(snapshot.values)
        ? snapshot.values : snapshot
}

// 模型编码与快照键名的大小写可能不同；缺失返回 undefined，显式清空则保留原值 null 或空串。
function lookup(values, code) {
    const key = Object.keys(values).find(key => key.toUpperCase() === String(code).toUpperCase())
    return key === undefined ? undefined : values[key]
}

function fieldFor(fields, code) {
    return fields.find(field => field.code?.toUpperCase() === code.toUpperCase())
}

// 仅为空值显示占位符，数值 0 和布尔值 false 都是有效的业务数据。
export function displaySnapshotValue(value) {
    if (value === undefined || value === null || value === '') return '-'
    if (typeof value === 'object') return JSON.stringify(value)
    return String(value)
}

// 仅转换展示值，申请的分类关联值和前后快照保持不变。
export function displayRequestFieldValue(detail, code, value) {
    const labels = lookup(detail.fieldValueLabels || {}, code)
    return displaySnapshotValue(labels?.[String(value)] ?? value)
}

// 按模型配置的顺序展示业务字段，不把系统字段混入申请明细。
export function requestBusinessFields(detail) {
    const fields = (detail.fields || []).filter(field => field.code && field.category?.toUpperCase() !== 'SYSTEM')
    if (detail.fields?.length) {
        return fields.sort((a, b) => (a.sortOrder ?? Number.MAX_SAFE_INTEGER) - (b.sortOrder ?? Number.MAX_SAFE_INTEGER))
    }
    // 历史模型配置不可用时仍展示申请保存的业务字段，以快照编码作为列名。
    const excluded = new Set(['ID', 'STATUS', 'CATEGORY_ID', 'VALID_FLAG', 'DEL_FLAG', 'TARGETRECORDID', 'SUBMODELCHANGES'])
    const codes = (detail.items || []).flatMap(item => [
        ...Object.keys(snapshotValues(item.beforeData)), ...Object.keys(snapshotValues(item.proposedData))
    ]).map(code => code.toUpperCase()).filter(code => !excluded.has(code))
    return [...new Set(codes)].map(code => ({code, name: code}))
}

// 普通维护用原快照补齐未提交字段，但不能覆盖显式清空的字段。导入预览只展示文件提交的值。
export function requestItemRows(detail, {proposedOnly = false} = {}) {
    const fields = detail.fields || []
    const businessFields = requestBusinessFields(detail)
    const nameField = fields.find(field => field.nameField)
    const codeField = fields.find(field => field.unique && !field.nameField && field.category !== 'SYSTEM')
    return (detail.items || []).map(item => {
        const before = proposedOnly ? {} : snapshotValues(item.beforeData)
        const proposed = snapshotValues(item.proposedData)
        const value = code => {
            const after = lookup(proposed, code)
            return after === undefined ? lookup(before, code) : after
        }
        return {
            ...item,
            requestNo: detail.requestNo,
            recordCode: codeField ? value(codeField.code) : undefined,
            recordName: nameField ? value(nameField.code) : undefined,
            recordId: item.masterRecordId || item.resultMasterRecordId,
            businessValues: Object.fromEntries(businessFields.map(field => [field.code, value(field.code)])),
            approvalStatus: detail.approvalStatus
        }
    })
}

const lifecycleActions = {
    FREEZE: '冻结', UNFREEZE: '解冻', INVALIDATE: '失效', RECOVER: '恢复', ARCHIVE: '归档'
}
const changeSources = {
    MANUAL: '权威主数据', REQUEST: '申请维护', MERGE: '多源融合', RESTORE: '版本恢复', SYSTEM: '系统'
}

// 按申请头类型选择内容布局。单条和批量修改都展示前后差异，状态变更单独展示。
export function requestContentKind(detail) {
    return {
        CREATE: 'create',
        UPDATE: 'update',
        BATCH_UPDATE: 'update',
        STATUS_CHANGE: 'status'
    }[detail.changeType] || 'changes'
}

// 新增申请展示创建方式；已有数据优先以编码和名称标识，缺失时回退到记录或明细 ID。
export function requestApplicationItems(detail) {
    const source = {label: '申请来源', key: 'changeSource', formatter: value => changeSources[value] || value || '-'}
    const reason = {label: '申请说明', key: 'applyReason'}
    const summary = {label: '申请摘要', key: 'requestName'}
    const items = detail.changeType === 'CREATE'
        ? [summary, reason, source, {
            label: '创建方式', value: {MANUAL: '手工新增', MERGE: '融合提交'}[detail.changeSource] || '-'
        }]
        : [summary, source, reason, {
            label: detail.changeType === 'UPDATE' ? '目标数据' : '目标范围',
            value: requestItemRows(detail).map(item => [item.recordCode, item.recordName].filter(Boolean).join(' ') ||
                item.recordId || `明细 ${item.itemId}`).join('、')
        }]
    if (detail.terminateReason) items.push({label: '结束原因', key: 'terminateReason', span: 2})
    return items
}

// 状态申请头只表示状态变更，具体的冻结、解冻等操作需要从各条明细去重汇总。
export function statusProcessingItems(detail) {
    if (detail.changeType !== 'STATUS_CHANGE') return []
    const actions = [...new Set((detail.items || []).map(item => lifecycleActions[item.changeType]).filter(Boolean))]
    return [
        {label: '生效方式', value: '审核通过后由执行器异步执行'},
        {label: '操作类型', value: actions.join('、') || '-'},
        {label: '变更范围', value: '仅变更生命周期状态，不涉及其他业务字段', span: 2}
    ]
}

// 导入数量和通过数量来自送审前的文件校验，不代表审批后实际写入的条数。
export function requestImportItems(detail) {
    if (detail.changeType !== 'BATCH_IMPORT') return []
    const info = detail.importInfo || {}
    return [
        {label: '文件名称', value: info.fileName},
        {label: '导入模式', value: info.importMode, formatter: value => importModeLabels[value] || value || '-'},
        {label: '模板版本', value: info.templateVersionNo},
        {label: '导入总数', value: info.totalCount},
        {label: '校验通过', value: info.passedCount, span: 2}
    ]
}

// 将快照值转换为详情展示项，关联字段有可读名称时优先展示名称。
export function snapshotBusinessItems(fields, values, fieldValueLabels = {}) {
    const items = fields.map(field => ({
        fieldCode: field.code,
        label: field.name || field.code,
        longText: isLongText(field),
        // 使用 value 而非 key，兼容业务字段编码中含有点号的历史快照。
        value: displayRequestFieldValue({fieldValueLabels}, field.code, lookup(values, field.code)),
        formatter: displaySnapshotValue
    }))
    // 弹窗内分类信息置顶，多行文本放到末尾，同组字段保持模型定义顺序。
    const priority = item => item.longText ? 2 : item.label === '所属产品分类' ? 0 : 1
    return items.sort((left, right) => priority(left) - priority(right))
}

// 状态变更只对比生命周期状态；普通变更排除系统字段，只有单条修改展示上级分类的变化。
export function requestChangeRows(detail, item) {
    if (!item || requestContentKind(detail) === 'create') return []
    if (requestContentKind(detail) === 'status') {
        if (item.beforeStatus == null && item.targetStatus == null) return []
        return [{
            number: 1, fieldCode: 'STATUS', fieldName: '数据状态', status: true,
            beforeValue: item.beforeStatus, afterValue: item.targetStatus
        }]
    }
    const fields = detail.fields || []
    return fieldChangeRows(item, fields)
        .filter(row => {
            const code = row.fieldCode.toUpperCase()
            if (code === 'CATEGORY_ID') return detail.changeType === 'UPDATE'
            return !['ID', 'VALID_FLAG', 'DEL_FLAG'].includes(code) &&
                fieldFor(fields, row.fieldCode)?.category?.toUpperCase() !== 'SYSTEM'
        })
        .map((row, index) => ({
            ...row,
            fieldName: row.fieldCode.toUpperCase() === 'CATEGORY_ID' ? '上级分类 ID' : row.fieldName,
            number: index + 1
        }))
}

// 只读取随申请冻结的子模型数据，不能用当前正式子记录替代历史申请。
export function requestSubmodelGroups(item) {
    const changes = parseSnapshot(item?.proposedData).submodelChanges
    if (!Array.isArray(changes)) return []
    const groups = new Map()
    changes.forEach((change, index) => {
        if (!change || typeof change !== 'object' || !change.submodelId) return
        const id = String(change.submodelId)
        if (!groups.has(id)) groups.set(id, {id, name: change.submodelName || `子模型 ${id}`, fields: [], rows: []})
        const group = groups.get(id)
        const configured = Array.isArray(change.fields) ? change.fields.filter(field => field?.code &&
            field.category?.toUpperCase() !== 'SYSTEM') : []
        const before = snapshotValues(change.beforeData)
        const values = snapshotValues(change.values)
        const fields = configured.length ? configured : requestBusinessFields({
            items: [{
                beforeData: before,
                proposedData: values
            }]
        })
        fields.forEach(field => {
            const existing = group.fields.find(saved => saved.code.toUpperCase() === field.code.toUpperCase())
            if (!existing) group.fields.push({...field})
            else if (configured.length && field.name) Object.assign(existing, field)
        })
        const merged = {
            ...Object.fromEntries(Object.entries(before).map(([code, value]) => [code.toUpperCase(), value])),
            ...Object.fromEntries(Object.entries(values).map(([code, value]) => [code.toUpperCase(), value]))
        }
        group.rows.push({
            snapshotKey: String(index), number: group.rows.length + 1, operation: change.operation,
            operationName: {
                CREATE: '新增',
                UPDATE: '修改',
                DELETE: '删除'
            }[change.operation] || change.operation || '-',
            businessValues: merged, beforeData: before, proposedData: values
        })
    })
    return [...groups.values()]
}

// 按维护表单的值类型比较，避免字符串与数值的表示差异产生虚假变更；状态和恢复版本另行比较。
export function fieldChangeRows(item, fields = []) {
    if (!item) return []
    const before = snapshotValues(item.beforeData)
    const proposed = snapshotValues(item.proposedData)
    // 提交快照可能只包含所选字段，未提交的字段保持原值，不能视为清空。
    const rows = Object.entries(proposed).flatMap(([code, afterValue]) => {
        if (['submodelChanges', 'targetRecordId'].includes(code)) return []
        const field = fieldFor(fields, code)
        const beforeValue = lookup(before, code)
        if (fieldFormValue(field || {}, beforeValue) === fieldFormValue(field || {}, afterValue)) return []
        return [{fieldCode: code, fieldName: field?.name || code, beforeValue, afterValue}]
    })
    if (item.beforeStatus !== item.targetStatus && item.targetStatus != null) {
        rows.push({
            fieldCode: 'STATUS', fieldName: '数据状态', beforeValue: item.beforeStatus,
            afterValue: item.targetStatus, status: true
        })
    }
    if (item.changeType === 'VERSION_RESTORE' && item.currentVersionNo !== item.targetVersionNo) {
        rows.push({
            fieldCode: '_version', fieldName: '数据版本', beforeValue: item.currentVersionNo,
            afterValue: item.targetVersionNo
        })
    }
    return rows.map((row, index) => ({...row, number: index + 1}))
}

export function batchRuleRows(detail) {
    if (detail.changeType !== 'BATCH_UPDATE' || !detail.items?.length) return []
    const snapshots = detail.items.map(item => snapshotValues(item.proposedData))
    // 批量修改提交时只保存统一选中的字段；只展示所有明细均包含且赋值一致的字段。
    return Object.entries(snapshots[0]).filter(([code, value]) =>
        snapshots.every(snapshot => Object.keys(snapshot).some(key => key.toUpperCase() === code.toUpperCase()) &&
            JSON.stringify(lookup(snapshot, code)) === JSON.stringify(value))
    ).map(([code, value], index) => ({
        number: index + 1,
        fieldCode: code,
        fieldName: fieldFor(detail.fields || [], code)?.name || code,
        method: '统一赋值',
        value: displaySnapshotValue(value)
    }))
}

// 我的申请详情只展示本次已提交的申请，批量明细共用同一审批流程。
export function requestApprovalRows(detail, {requestNo, changeType, approvalStatus} = {}) {
    if (!detail.requestId || !detail.submitTime || String(detail.approvalStatus) === MASTER_MAINTENANCE_DRAFT_STATUS) return []
    const keyword = requestNo?.trim().toLowerCase()
    if (keyword && !detail.processInstanceId?.toLowerCase().includes(keyword)) return []
    if (changeType && changeType !== detail.changeType) return []
    if (approvalStatus != null && approvalStatus !== '' && String(approvalStatus) !== String(detail.approvalStatus)) return []
    const {requestId, applicantName, applicantPhone, submitTime, finishTime, currentNode} = detail
    return [{
        index: 1,
        requestId,
        requestNo: detail.processInstanceId,
        changeType: detail.changeType,
        applicantName,
        applicantPhone,
        submitTime,
        finishTime,
        currentNode,
        approvalStatus: detail.approvalStatus
    }]
}
