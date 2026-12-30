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

function dataType(column) {
  return String(column.dataType || '').trim().toUpperCase().replace(/\(.*\)$/, '')
}

export function isAutomaticColumn(column) {
  return String(column.encodingMode || '').toUpperCase() === 'AUTOMATIC'
}

export function referenceDisplayValue(value, column) {
  if (value === null || value === undefined || value === '') return value
  const label = column.valueLabels?.[String(value)]
    ?? column.referenceOptions?.find(option => String(option.value) === String(value))?.label
  return label === null || label === undefined || label === '' ? value : label
}

// 控件优先级：字段类别 → 自动编码/参考数据 → 普通逻辑类型。
export function fieldControl(column) {
  const category = String(column.columnCategory || column.category || '').toUpperCase()
  if (category === 'SYSTEM' || column.businessField === false) return 'readonly'
  if (category === 'CLASS') return 'tree'
  if (category === 'RELATION') return 'relation'
  if (isAutomaticColumn(column)) return 'automatic'
  if (column.dictTypeId != null && column.dictTypeId !== '') return 'dictionary'
  if (isBooleanColumn(column)) return 'boolean'
  if (isDateColumn(column)) return 'date'
  if (isDateTimeColumn(column)) return 'datetime'
  if (/TEXT|CLOB/.test(dataType(column))) return 'textarea'
  if (isIntegerColumn(column)) return 'integer'
  if (isDecimalColumn(column)) return 'decimal'
  return 'text'
}

export function isLongText(column) { return fieldControl(column) === 'textarea' }
export function isBooleanColumn(column) { return /^(BOOL|BOOLEAN)$/.test(dataType(column)) }
export function isDateColumn(column) { return dataType(column) === 'DATE' }
export function isDateTimeColumn(column) { return /^(DATETIME|TIMESTAMP)$/.test(dataType(column)) }

function isIntegerColumn(column) { return /^(BIGINT|INTEGER|SMALLINT|INT|TINYINT)$/.test(dataType(column)) }
function isDecimalColumn(column) { return /^(DECIMAL|NUMBER|NUMERIC|FLOAT|DOUBLE|REAL)$/.test(dataType(column)) }

export function fieldInputMode(column) {
  if (isIntegerColumn(column)) return 'numeric'
  if (isDecimalColumn(column)) return 'decimal'
  return undefined
}

export function fieldFormValue(column, value) {
  const text = String(value ?? '')
  if (['dictionary', 'relation', 'tree'].includes(fieldControl(column))) return text
  if (isBooleanColumn(column)) {
    if (value === true || text === '1' || text.toLowerCase() === 'true') return 'true'
    if (value === false || text === '0' || text.toLowerCase() === 'false') return 'false'
  }
  if (isDateColumn(column) && /^\d{4}-\d{2}-\d{2}(?:$|[T ])/.test(text)) return text.slice(0, 10)
  if (isDateTimeColumn(column) && /^\d{4}-\d{2}-\d{2}[T ]\d{2}:\d{2}/.test(text)) {
    const dateTime = text.replace('T', ' ').slice(0, 19)
    return dateTime.length === 16 ? `${dateTime}:00` : dateTime
  }
  return text
}

function validDate(text, withTime) {
  const match = text.match(withTime
    ? /^(\d{4})-(\d{2})-(\d{2}) (\d{2}):(\d{2}):(\d{2})$/
    : /^(\d{4})-(\d{2})-(\d{2})$/)
  if (!match) return false
  const [, year, month, day, hour = 0, minute = 0, second = 0] = match.map(Number)
  const leap = year % 4 === 0 && (year % 100 !== 0 || year % 400 === 0)
  const days = [31, leap ? 29 : 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31]
  return year > 0 && month >= 1 && month <= 12 && day >= 1 && day <= days[month - 1] &&
    hour <= 23 && minute <= 59 && second <= 59
}

export function fieldError(column, value) {
  const raw = String(value ?? '')
  const text = raw.trim()
  if (['readonly', 'automatic'].includes(fieldControl(column))) return ''
  if (!text && (column.required || column.nameField)) return `${column.label}不能为空`
  if (fieldControl(column) === 'dictionary' && text && Array.isArray(column.referenceOptions) &&
      !column.referenceOptions.some(option => String(option.value) === raw)) {
    return `${column.label}请选择有效的参考数据`
  }
  if (/^(STRING|VARCHAR2?|N?CHAR|N?VARCHAR2?|TEXT|CLOB)$/.test(dataType(column)) &&
      Number(column.dataLength) > 0 && Array.from(raw).length > Number(column.dataLength)) {
    return `${column.label}不能超过 ${column.dataLength} 字`
  }
  if (!text) return ''
  if (isBooleanColumn(column) && !(fieldControl(column) === 'boolean' ? /^(true|false)$/ : /^(true|false|0|1)$/).test(text)) {
    return `${column.label}请选择是或否`
  }
  if (isIntegerColumn(column) && !/^-?\d+$/.test(text)) return `${column.label}须为整数`
  if (isIntegerColumn(column) && (BigInt(text) < BigInt('-9223372036854775808') || BigInt(text) > BigInt('9223372036854775807'))) {
    return `${column.label}超出整数范围`
  }
  if (isDecimalColumn(column) && !/^-?\d+(\.\d+)?$/.test(text)) return `${column.label}须为数字`
  if (/^(DECIMAL|NUMBER|NUMERIC)$/.test(dataType(column))) {
    const [integer, fraction = ''] = text.replace(/^-/, '').split('.')
    const integerDigits = integer.replace(/^0+/, '').length
    const precision = Number(column.dataLength)
    const hasScale = column.dataScale != null && column.dataScale !== ''
    const scale = column.dataScale == null || column.dataScale === '' ? 0 : Number(column.dataScale)
    if (((hasScale || precision > 0) && fraction.length > scale) ||
        (precision > 0 && (integerDigits + fraction.length > precision ||
          integerDigits > precision - scale))) {
      return `${column.label}超过模型配置的数字精度`
    }
  }
  if ((isDateColumn(column) || isDateTimeColumn(column)) && !validDate(text, isDateTimeColumn(column))) {
    return `${column.label}的日期格式不正确`
  }
  return ''
}

export function fieldRules(column) {
  return [{
    required: !['readonly', 'automatic'].includes(fieldControl(column)) && Boolean(column.required || column.nameField),
    validator: (_rule, value, callback) => validateField(column, value, callback),
    trigger: ['blur', 'change']
  }]
}

export function serializeFieldValues(columns, values) {
  return Object.fromEntries(columns.filter(column => fieldControl(column) !== 'readonly' &&
    !(isAutomaticColumn(column) && (values[column.prop] == null || values[column.prop] === '')))
    .map(column => [column.prop, values[column.prop] == null ? '' : String(values[column.prop])]))
}

export function serializeFieldChanges(columns, values, original) {
  const current = serializeFieldValues(columns, values)
  const before = serializeFieldValues(columns, original)
  return Object.fromEntries(columns.filter(column => Object.hasOwn(current, column.prop) &&
    fieldFormValue(column, current[column.prop]) !== fieldFormValue(column, before[column.prop]))
    .map(column => [column.prop, current[column.prop] === '' ? null : current[column.prop]]))
}

export function validateField(column, value, callback) {
  const error = fieldError(column, value)
  callback(error ? new Error(error) : undefined)
}
