-- This file is part of qData-mdm.
--
-- Copyright (c) 2026-present Jiangsu Qiantong Technology Co., Ltd.
--
-- Use, reproduction, modification, and distribution of this file are
-- subject to the terms of the LICENSE file in the project root directory.
--
-- For both commercial and non-commercial use, you must comply with the
-- requirements in LICENSE to retain the qData-mdm logo, copyright notices,
-- license notices, and attribution information. Any removal, concealment,
-- obscuring, replacement, or modification of such marks or notices requires
-- a separate commercial license obtained in advance from
-- Jiangsu Qiantong Technology Co., Ltd.
--
-- When reproducing, modifying, or distributing this file or derivative
-- source code, you must retain this file header notice in its entirety.
--
-- This notice is a summary of the license terms. The LICENSE file governs
-- the specific rights and obligations.
--
-- Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html

-- v1.0.4 / v1.0.5 -> v1.1.0 数据升级脚本（达梦 DM8）
-- 说明：初始化 Flowable 版本属性、预置工作流站内消息模板，并同步专业版“流程管理”“我的任务”“消息模板”菜单与角色授权。
-- 执行顺序：先执行 v1.1.0-update.sql，再执行本脚本（v1.1.0-update-data.sql）。
-- 如目标模式名不是 QDATA_MDM，请先批量替换脚本中的 "QDATA_MDM"。

-- =============================================================================
-- 1. Flowable 6.8.0.0 引擎元数据（ACT_GE_PROPERTY）
-- =============================================================================
INSERT INTO "QDATA_MDM"."ACT_GE_PROPERTY" ("NAME_", "VALUE_", "REV_")
SELECT 'common.schema.version', '6.8.0.0', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."ACT_GE_PROPERTY" WHERE "NAME_" = 'common.schema.version');
INSERT INTO "QDATA_MDM"."ACT_GE_PROPERTY" ("NAME_", "VALUE_", "REV_")
SELECT 'next.dbid', '1', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."ACT_GE_PROPERTY" WHERE "NAME_" = 'next.dbid');
INSERT INTO "QDATA_MDM"."ACT_GE_PROPERTY" ("NAME_", "VALUE_", "REV_")
SELECT 'identitylink.schema.version', '6.8.0.0', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."ACT_GE_PROPERTY" WHERE "NAME_" = 'identitylink.schema.version');
INSERT INTO "QDATA_MDM"."ACT_GE_PROPERTY" ("NAME_", "VALUE_", "REV_")
SELECT 'entitylink.schema.version', '6.8.0.0', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."ACT_GE_PROPERTY" WHERE "NAME_" = 'entitylink.schema.version');
INSERT INTO "QDATA_MDM"."ACT_GE_PROPERTY" ("NAME_", "VALUE_", "REV_")
SELECT 'eventsubscription.schema.version', '6.8.0.0', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."ACT_GE_PROPERTY" WHERE "NAME_" = 'eventsubscription.schema.version');
INSERT INTO "QDATA_MDM"."ACT_GE_PROPERTY" ("NAME_", "VALUE_", "REV_")
SELECT 'task.schema.version', '6.8.0.0', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."ACT_GE_PROPERTY" WHERE "NAME_" = 'task.schema.version');
INSERT INTO "QDATA_MDM"."ACT_GE_PROPERTY" ("NAME_", "VALUE_", "REV_")
SELECT 'variable.schema.version', '6.8.0.0', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."ACT_GE_PROPERTY" WHERE "NAME_" = 'variable.schema.version');
INSERT INTO "QDATA_MDM"."ACT_GE_PROPERTY" ("NAME_", "VALUE_", "REV_")
SELECT 'job.schema.version', '6.8.0.0', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."ACT_GE_PROPERTY" WHERE "NAME_" = 'job.schema.version');
INSERT INTO "QDATA_MDM"."ACT_GE_PROPERTY" ("NAME_", "VALUE_", "REV_")
SELECT 'batch.schema.version', '6.8.0.0', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."ACT_GE_PROPERTY" WHERE "NAME_" = 'batch.schema.version');
INSERT INTO "QDATA_MDM"."ACT_GE_PROPERTY" ("NAME_", "VALUE_", "REV_")
SELECT 'schema.version', '6.8.0.0', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."ACT_GE_PROPERTY" WHERE "NAME_" = 'schema.version');
INSERT INTO "QDATA_MDM"."ACT_GE_PROPERTY" ("NAME_", "VALUE_", "REV_")
SELECT 'schema.history', 'create(6.8.0.0)', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."ACT_GE_PROPERTY" WHERE "NAME_" = 'schema.history');
INSERT INTO "QDATA_MDM"."ACT_GE_PROPERTY" ("NAME_", "VALUE_", "REV_")
SELECT 'cfg.execution-related-entities-count', 'true', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."ACT_GE_PROPERTY" WHERE "NAME_" = 'cfg.execution-related-entities-count');
INSERT INTO "QDATA_MDM"."ACT_GE_PROPERTY" ("NAME_", "VALUE_", "REV_")
SELECT 'cfg.task-related-entities-count', 'true', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."ACT_GE_PROPERTY" WHERE "NAME_" = 'cfg.task-related-entities-count');

-- =============================================================================
-- 2. 工作流预置消息模板（MESSAGE_TEMPLATE，ID 101~104，与 FlowMessageNotifier 一致）
-- =============================================================================
SET IDENTITY_INSERT "QDATA_MDM"."MESSAGE_TEMPLATE" ON;
INSERT INTO "QDATA_MDM"."MESSAGE_TEMPLATE" ("ID", "TITLE", "CONTENT", "CATEGORY", "MSG_LEVEL", "VALID_FLAG", "DEL_FLAG", "CREATE_BY", "CREATOR_ID", "CREATE_TIME", "UPDATE_BY", "UPDATER_ID", "UPDATE_TIME", "REMARK")
SELECT 101, '[${starterName}]提交的“${flowName}”待您处理', '[${starterName}]提交的“${flowName}”需要您来处理，请及时查看。', 2, 1, 1, 0, '超级管理员', 1, TO_TIMESTAMP('2026-12-10 00:00:00', 'SYYYY-MM-DD HH24:MI:SS:FF9'), '超级管理员', 1, TO_TIMESTAMP('2026-12-10 00:00:00', 'SYYYY-MM-DD HH24:MI:SS:FF9'), '流程提醒：待办任务' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."MESSAGE_TEMPLATE" WHERE "ID" = 101);
INSERT INTO "QDATA_MDM"."MESSAGE_TEMPLATE" ("ID", "TITLE", "CONTENT", "CATEGORY", "MSG_LEVEL", "VALID_FLAG", "DEL_FLAG", "CREATE_BY", "CREATOR_ID", "CREATE_TIME", "UPDATE_BY", "UPDATER_ID", "UPDATE_TIME", "REMARK")
SELECT 102, '[${starterName}]提交的“${flowName}”抄送给您', '[${starterName}]提交的“${flowName}”抄送给您，请知悉。', 2, 1, 1, 0, '超级管理员', 1, TO_TIMESTAMP('2026-12-10 00:00:00', 'SYYYY-MM-DD HH24:MI:SS:FF9'), '超级管理员', 1, TO_TIMESTAMP('2026-12-10 00:00:00', 'SYYYY-MM-DD HH24:MI:SS:FF9'), '流程提醒：抄送' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."MESSAGE_TEMPLATE" WHERE "ID" = 102);
INSERT INTO "QDATA_MDM"."MESSAGE_TEMPLATE" ("ID", "TITLE", "CONTENT", "CATEGORY", "MSG_LEVEL", "VALID_FLAG", "DEL_FLAG", "CREATE_BY", "CREATOR_ID", "CREATE_TIME", "UPDATE_BY", "UPDATER_ID", "UPDATE_TIME", "REMARK")
SELECT 103, '您提交的“${flowName}”${result}', '您提交的“${flowName}”${result}，可在“我的发起”中查看详情。', 2, 1, 1, 0, '超级管理员', 1, TO_TIMESTAMP('2026-12-10 00:00:00', 'SYYYY-MM-DD HH24:MI:SS:FF9'), '超级管理员', 1, TO_TIMESTAMP('2026-12-10 00:00:00', 'SYYYY-MM-DD HH24:MI:SS:FF9'), '流程提醒：审批结果' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."MESSAGE_TEMPLATE" WHERE "ID" = 103);
INSERT INTO "QDATA_MDM"."MESSAGE_TEMPLATE" ("ID", "TITLE", "CONTENT", "CATEGORY", "MSG_LEVEL", "VALID_FLAG", "DEL_FLAG", "CREATE_BY", "CREATOR_ID", "CREATE_TIME", "UPDATE_BY", "UPDATER_ID", "UPDATE_TIME", "REMARK")
SELECT 104, '[${starterName}]提交的“${flowName}”已撤销', '[${starterName}]提交的“${flowName}”已撤销，无需再处理。', 2, 1, 1, 0, '超级管理员', 1, TO_TIMESTAMP('2026-12-10 00:00:00', 'SYYYY-MM-DD HH24:MI:SS:FF9'), '超级管理员', 1, TO_TIMESTAMP('2026-12-10 00:00:00', 'SYYYY-MM-DD HH24:MI:SS:FF9'), '流程提醒：流程撤销' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."MESSAGE_TEMPLATE" WHERE "ID" = 104);
SET IDENTITY_INSERT "QDATA_MDM"."MESSAGE_TEMPLATE" OFF;

-- =============================================================================
-- 3. 菜单更新：同步专业版“流程管理”“我的任务”“消息模板”菜单及权限
--    说明：采用自增 MENU_ID + 路径/权限标识判重，避免与开源版已有菜单 ID（2401~2498）冲突，可重复执行。
-- =============================================================================

-- 3.1 清理旧版“流程管理”下的占位菜单（流程配置、流程实例）
DELETE FROM "QDATA_MDM"."SYSTEM_ROLE_MENU"
WHERE "MENU_ID" IN (
    SELECT c."MENU_ID"
    FROM "QDATA_MDM"."SYSTEM_MENU" c
    JOIN "QDATA_MDM"."SYSTEM_MENU" p ON c."PARENT_ID" = p."MENU_ID"
    WHERE p."PARENT_ID" = 0 AND p."PATH" = 'processes'
      AND c."PATH" IN ('flowConfig', 'flowInstance')
      AND c."COMPONENT" = 'sys/developing/index'
);

DELETE FROM "QDATA_MDM"."SYSTEM_MENU"
WHERE "MENU_ID" IN (
    SELECT c."MENU_ID"
    FROM "QDATA_MDM"."SYSTEM_MENU" c
    JOIN "QDATA_MDM"."SYSTEM_MENU" p ON c."PARENT_ID" = p."MENU_ID"
    WHERE p."PARENT_ID" = 0 AND p."PATH" = 'processes'
      AND c."PATH" IN ('flowConfig', 'flowInstance')
      AND c."COMPONENT" = 'sys/developing/index'
);

-- 3.2 调整“数据接入”排序号为 6，为“我的任务”（排序号 5）让位
UPDATE "QDATA_MDM"."SYSTEM_MENU"
SET "ORDER_NUM" = 6
WHERE "PARENT_ID" = 0 AND "PATH" = 'ingest' AND "ORDER_NUM" = 5;

-- 3.3 流程管理（目录及子菜单）
INSERT INTO "QDATA_MDM"."SYSTEM_MENU" ("MENU_NAME", "PARENT_ID", "ORDER_NUM", "PATH", "COMPONENT", "QUERY", "IS_FRAME", "IS_CACHE", "ROUTE_NAME", "MENU_TYPE", "VISIBLE", "STATUS", "PERMS", "ICON", "CREATE_BY", "CREATE_TIME", "UPDATE_BY", "UPDATE_TIME", "REMARK")
SELECT '流程管理', 0, 4, 'processes', NULL, NULL, 1, 0, NULL, 'M', '0', '0', '', 'lcgl', 'admin', CURRENT_TIMESTAMP, '', NULL, ''
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."SYSTEM_MENU" m WHERE m."PARENT_ID" = 0 AND m."PATH" = 'processes');

INSERT INTO "QDATA_MDM"."SYSTEM_MENU" ("MENU_NAME", "PARENT_ID", "ORDER_NUM", "PATH", "COMPONENT", "QUERY", "IS_FRAME", "IS_CACHE", "ROUTE_NAME", "MENU_TYPE", "VISIBLE", "STATUS", "PERMS", "ICON", "CREATE_BY", "CREATE_TIME", "UPDATE_BY", "UPDATE_TIME", "REMARK")
SELECT '流程组', p."MENU_ID", 1, 'flowGroup', 'flyflow/flow/group', NULL, 1, 0, 'FlyflowFlowGroup', 'C', '0', '0', 'flyflow:flow:group', '#', 'admin', CURRENT_TIMESTAMP, '', NULL, ''
FROM "QDATA_MDM"."SYSTEM_MENU" p
WHERE p."PARENT_ID" = 0 AND p."PATH" = 'processes'
  AND NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."SYSTEM_MENU" m WHERE m."PARENT_ID" = p."MENU_ID" AND m."PATH" = 'flowGroup');

INSERT INTO "QDATA_MDM"."SYSTEM_MENU" ("MENU_NAME", "PARENT_ID", "ORDER_NUM", "PATH", "COMPONENT", "QUERY", "IS_FRAME", "IS_CACHE", "ROUTE_NAME", "MENU_TYPE", "VISIBLE", "STATUS", "PERMS", "ICON", "CREATE_BY", "CREATE_TIME", "UPDATE_BY", "UPDATE_TIME", "REMARK")
SELECT '创建流程', p."MENU_ID", 2, 'flowCreate', 'flyflow/flow/create', NULL, 1, 1, 'FlyflowFlowCreate', 'C', '1', '0', 'flyflow:flow:create', '#', 'admin', CURRENT_TIMESTAMP, '', NULL, ''
FROM "QDATA_MDM"."SYSTEM_MENU" p
WHERE p."PARENT_ID" = 0 AND p."PATH" = 'processes'
  AND NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."SYSTEM_MENU" m WHERE m."PARENT_ID" = p."MENU_ID" AND m."PATH" = 'flowCreate');

INSERT INTO "QDATA_MDM"."SYSTEM_MENU" ("MENU_NAME", "PARENT_ID", "ORDER_NUM", "PATH", "COMPONENT", "QUERY", "IS_FRAME", "IS_CACHE", "ROUTE_NAME", "MENU_TYPE", "VISIBLE", "STATUS", "PERMS", "ICON", "CREATE_BY", "CREATE_TIME", "UPDATE_BY", "UPDATE_TIME", "REMARK")
SELECT '流程列表', p."MENU_ID", 3, 'flowList', 'flyflow/flow/list', NULL, 1, 0, 'FlyflowFlowList', 'C', '0', '0', 'flyflow:flow:list', '#', 'admin', CURRENT_TIMESTAMP, '', NULL, ''
FROM "QDATA_MDM"."SYSTEM_MENU" p
WHERE p."PARENT_ID" = 0 AND p."PATH" = 'processes'
  AND NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."SYSTEM_MENU" m WHERE m."PARENT_ID" = p."MENU_ID" AND m."PATH" = 'flowList');

INSERT INTO "QDATA_MDM"."SYSTEM_MENU" ("MENU_NAME", "PARENT_ID", "ORDER_NUM", "PATH", "COMPONENT", "QUERY", "IS_FRAME", "IS_CACHE", "ROUTE_NAME", "MENU_TYPE", "VISIBLE", "STATUS", "PERMS", "ICON", "CREATE_BY", "CREATE_TIME", "UPDATE_BY", "UPDATE_TIME", "REMARK")
SELECT '审批配置', p."MENU_ID", 10, 'approvalConfig', 'flow/approval/config/index', NULL, 1, 0, 'ApprovalConfig', 'C', '0', '0', 'flow:approval:config:list', '#', 'admin', CURRENT_TIMESTAMP, '', NULL, ''
FROM "QDATA_MDM"."SYSTEM_MENU" p
WHERE p."PARENT_ID" = 0 AND p."PATH" = 'processes'
  AND NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."SYSTEM_MENU" m WHERE m."PARENT_ID" = p."MENU_ID" AND m."PATH" = 'approvalConfig');

INSERT INTO "QDATA_MDM"."SYSTEM_MENU" ("MENU_NAME", "PARENT_ID", "ORDER_NUM", "PATH", "COMPONENT", "QUERY", "IS_FRAME", "IS_CACHE", "ROUTE_NAME", "MENU_TYPE", "VISIBLE", "STATUS", "PERMS", "ICON", "CREATE_BY", "CREATE_TIME", "UPDATE_BY", "UPDATE_TIME", "REMARK")
SELECT '新增', c."MENU_ID", 1, '#', NULL, NULL, 1, 0, NULL, 'F', '0', '0', 'flow:approval:config:add', '#', 'admin', CURRENT_TIMESTAMP, '', NULL, ''
FROM "QDATA_MDM"."SYSTEM_MENU" c
JOIN "QDATA_MDM"."SYSTEM_MENU" p ON c."PARENT_ID" = p."MENU_ID"
WHERE p."PARENT_ID" = 0 AND p."PATH" = 'processes' AND c."PATH" = 'approvalConfig'
  AND NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."SYSTEM_MENU" b WHERE b."PERMS" = 'flow:approval:config:add');

INSERT INTO "QDATA_MDM"."SYSTEM_MENU" ("MENU_NAME", "PARENT_ID", "ORDER_NUM", "PATH", "COMPONENT", "QUERY", "IS_FRAME", "IS_CACHE", "ROUTE_NAME", "MENU_TYPE", "VISIBLE", "STATUS", "PERMS", "ICON", "CREATE_BY", "CREATE_TIME", "UPDATE_BY", "UPDATE_TIME", "REMARK")
SELECT '修改', c."MENU_ID", 2, '#', NULL, NULL, 1, 0, NULL, 'F', '0', '0', 'flow:approval:config:edit', '#', 'admin', CURRENT_TIMESTAMP, '', NULL, ''
FROM "QDATA_MDM"."SYSTEM_MENU" c
JOIN "QDATA_MDM"."SYSTEM_MENU" p ON c."PARENT_ID" = p."MENU_ID"
WHERE p."PARENT_ID" = 0 AND p."PATH" = 'processes' AND c."PATH" = 'approvalConfig'
  AND NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."SYSTEM_MENU" b WHERE b."PERMS" = 'flow:approval:config:edit');

INSERT INTO "QDATA_MDM"."SYSTEM_MENU" ("MENU_NAME", "PARENT_ID", "ORDER_NUM", "PATH", "COMPONENT", "QUERY", "IS_FRAME", "IS_CACHE", "ROUTE_NAME", "MENU_TYPE", "VISIBLE", "STATUS", "PERMS", "ICON", "CREATE_BY", "CREATE_TIME", "UPDATE_BY", "UPDATE_TIME", "REMARK")
SELECT '删除', c."MENU_ID", 3, '#', NULL, NULL, 1, 0, NULL, 'F', '0', '0', 'flow:approval:config:remove', '#', 'admin', CURRENT_TIMESTAMP, '', NULL, ''
FROM "QDATA_MDM"."SYSTEM_MENU" c
JOIN "QDATA_MDM"."SYSTEM_MENU" p ON c."PARENT_ID" = p."MENU_ID"
WHERE p."PARENT_ID" = 0 AND p."PATH" = 'processes' AND c."PATH" = 'approvalConfig'
  AND NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."SYSTEM_MENU" b WHERE b."PERMS" = 'flow:approval:config:remove');

-- 3.4 我的任务（一级页面菜单及隐藏页签路由）
INSERT INTO "QDATA_MDM"."SYSTEM_MENU" ("MENU_NAME", "PARENT_ID", "ORDER_NUM", "PATH", "COMPONENT", "QUERY", "IS_FRAME", "IS_CACHE", "ROUTE_NAME", "MENU_TYPE", "VISIBLE", "STATUS", "PERMS", "ICON", "CREATE_BY", "CREATE_TIME", "UPDATE_BY", "UPDATE_TIME", "REMARK")
SELECT '我的任务', 0, 5, 'flowTask', 'flyflow/task/index', NULL, 1, 0, 'FlyflowTask', 'C', '0', '0', '', 'rwgl', 'admin', CURRENT_TIMESTAMP, '', NULL, ''
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."SYSTEM_MENU" m WHERE m."PARENT_ID" = 0 AND m."PATH" = 'flowTask');

INSERT INTO "QDATA_MDM"."SYSTEM_MENU" ("MENU_NAME", "PARENT_ID", "ORDER_NUM", "PATH", "COMPONENT", "QUERY", "IS_FRAME", "IS_CACHE", "ROUTE_NAME", "MENU_TYPE", "VISIBLE", "STATUS", "PERMS", "ICON", "CREATE_BY", "CREATE_TIME", "UPDATE_BY", "UPDATE_TIME", "REMARK")
SELECT '待办任务', p."MENU_ID", 1, 'pending', 'flyflow/task/pending', NULL, 1, 0, 'FlyflowTaskPending', 'C', '1', '0', '', '#', 'admin', CURRENT_TIMESTAMP, '', NULL, ''
FROM "QDATA_MDM"."SYSTEM_MENU" p
WHERE p."PARENT_ID" = 0 AND p."PATH" = 'flowTask'
  AND NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."SYSTEM_MENU" m WHERE m."PARENT_ID" = p."MENU_ID" AND m."PATH" = 'pending');

INSERT INTO "QDATA_MDM"."SYSTEM_MENU" ("MENU_NAME", "PARENT_ID", "ORDER_NUM", "PATH", "COMPONENT", "QUERY", "IS_FRAME", "IS_CACHE", "ROUTE_NAME", "MENU_TYPE", "VISIBLE", "STATUS", "PERMS", "ICON", "CREATE_BY", "CREATE_TIME", "UPDATE_BY", "UPDATE_TIME", "REMARK")
SELECT '我的发起', p."MENU_ID", 2, 'started', 'flyflow/task/started', NULL, 1, 0, 'FlyflowTaskStarted', 'C', '1', '0', '', '#', 'admin', CURRENT_TIMESTAMP, '', NULL, ''
FROM "QDATA_MDM"."SYSTEM_MENU" p
WHERE p."PARENT_ID" = 0 AND p."PATH" = 'flowTask'
  AND NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."SYSTEM_MENU" m WHERE m."PARENT_ID" = p."MENU_ID" AND m."PATH" = 'started');

INSERT INTO "QDATA_MDM"."SYSTEM_MENU" ("MENU_NAME", "PARENT_ID", "ORDER_NUM", "PATH", "COMPONENT", "QUERY", "IS_FRAME", "IS_CACHE", "ROUTE_NAME", "MENU_TYPE", "VISIBLE", "STATUS", "PERMS", "ICON", "CREATE_BY", "CREATE_TIME", "UPDATE_BY", "UPDATE_TIME", "REMARK")
SELECT '抄送给我', p."MENU_ID", 3, 'cc', 'flyflow/task/cc', NULL, 1, 0, 'FlyflowTaskCc', 'C', '1', '0', '', '#', 'admin', CURRENT_TIMESTAMP, '', NULL, ''
FROM "QDATA_MDM"."SYSTEM_MENU" p
WHERE p."PARENT_ID" = 0 AND p."PATH" = 'flowTask'
  AND NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."SYSTEM_MENU" m WHERE m."PARENT_ID" = p."MENU_ID" AND m."PATH" = 'cc');

INSERT INTO "QDATA_MDM"."SYSTEM_MENU" ("MENU_NAME", "PARENT_ID", "ORDER_NUM", "PATH", "COMPONENT", "QUERY", "IS_FRAME", "IS_CACHE", "ROUTE_NAME", "MENU_TYPE", "VISIBLE", "STATUS", "PERMS", "ICON", "CREATE_BY", "CREATE_TIME", "UPDATE_BY", "UPDATE_TIME", "REMARK")
SELECT '我的已办', p."MENU_ID", 4, 'completed', 'flyflow/task/completed', NULL, 1, 0, 'FlyflowTaskCompleted', 'C', '1', '0', '', '#', 'admin', CURRENT_TIMESTAMP, '', NULL, ''
FROM "QDATA_MDM"."SYSTEM_MENU" p
WHERE p."PARENT_ID" = 0 AND p."PATH" = 'flowTask'
  AND NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."SYSTEM_MENU" m WHERE m."PARENT_ID" = p."MENU_ID" AND m."PATH" = 'completed');

-- 3.5 系统管理 -> 消息模板（菜单及按钮权限）
INSERT INTO "QDATA_MDM"."SYSTEM_MENU" ("MENU_NAME", "PARENT_ID", "ORDER_NUM", "PATH", "COMPONENT", "QUERY", "IS_FRAME", "IS_CACHE", "ROUTE_NAME", "MENU_TYPE", "VISIBLE", "STATUS", "PERMS", "ICON", "CREATE_BY", "CREATE_TIME", "UPDATE_BY", "UPDATE_TIME", "REMARK")
SELECT '消息模板', p."MENU_ID", 14, 'messageTemplate', 'sys/system/messageTemplate/index', NULL, 1, 0, NULL, 'C', '0', '0', 'system:message:messageTemplate:list', 'email', 'admin', CURRENT_TIMESTAMP, '', NULL, ''
FROM "QDATA_MDM"."SYSTEM_MENU" p
WHERE p."PARENT_ID" = 0 AND p."PATH" = 'system'
  AND NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."SYSTEM_MENU" m WHERE m."PARENT_ID" = p."MENU_ID" AND m."PATH" = 'messageTemplate');

INSERT INTO "QDATA_MDM"."SYSTEM_MENU" ("MENU_NAME", "PARENT_ID", "ORDER_NUM", "PATH", "COMPONENT", "QUERY", "IS_FRAME", "IS_CACHE", "ROUTE_NAME", "MENU_TYPE", "VISIBLE", "STATUS", "PERMS", "ICON", "CREATE_BY", "CREATE_TIME", "UPDATE_BY", "UPDATE_TIME", "REMARK")
SELECT '消息模板查询', c."MENU_ID", 1, '#', NULL, NULL, 1, 0, NULL, 'F', '0', '0', 'system:message:messageTemplate:query', '#', 'admin', CURRENT_TIMESTAMP, '', NULL, ''
FROM "QDATA_MDM"."SYSTEM_MENU" c
JOIN "QDATA_MDM"."SYSTEM_MENU" p ON c."PARENT_ID" = p."MENU_ID"
WHERE p."PARENT_ID" = 0 AND p."PATH" = 'system' AND c."PATH" = 'messageTemplate'
  AND NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."SYSTEM_MENU" b WHERE b."PERMS" = 'system:message:messageTemplate:query');

INSERT INTO "QDATA_MDM"."SYSTEM_MENU" ("MENU_NAME", "PARENT_ID", "ORDER_NUM", "PATH", "COMPONENT", "QUERY", "IS_FRAME", "IS_CACHE", "ROUTE_NAME", "MENU_TYPE", "VISIBLE", "STATUS", "PERMS", "ICON", "CREATE_BY", "CREATE_TIME", "UPDATE_BY", "UPDATE_TIME", "REMARK")
SELECT '消息模板新增', c."MENU_ID", 2, '#', NULL, NULL, 1, 0, NULL, 'F', '0', '0', 'system:message:messageTemplate:add', '#', 'admin', CURRENT_TIMESTAMP, '', NULL, ''
FROM "QDATA_MDM"."SYSTEM_MENU" c
JOIN "QDATA_MDM"."SYSTEM_MENU" p ON c."PARENT_ID" = p."MENU_ID"
WHERE p."PARENT_ID" = 0 AND p."PATH" = 'system' AND c."PATH" = 'messageTemplate'
  AND NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."SYSTEM_MENU" b WHERE b."PERMS" = 'system:message:messageTemplate:add');

INSERT INTO "QDATA_MDM"."SYSTEM_MENU" ("MENU_NAME", "PARENT_ID", "ORDER_NUM", "PATH", "COMPONENT", "QUERY", "IS_FRAME", "IS_CACHE", "ROUTE_NAME", "MENU_TYPE", "VISIBLE", "STATUS", "PERMS", "ICON", "CREATE_BY", "CREATE_TIME", "UPDATE_BY", "UPDATE_TIME", "REMARK")
SELECT '消息模板修改', c."MENU_ID", 3, '#', NULL, NULL, 1, 0, NULL, 'F', '0', '0', 'system:message:messageTemplate:edit', '#', 'admin', CURRENT_TIMESTAMP, '', NULL, ''
FROM "QDATA_MDM"."SYSTEM_MENU" c
JOIN "QDATA_MDM"."SYSTEM_MENU" p ON c."PARENT_ID" = p."MENU_ID"
WHERE p."PARENT_ID" = 0 AND p."PATH" = 'system' AND c."PATH" = 'messageTemplate'
  AND NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."SYSTEM_MENU" b WHERE b."PERMS" = 'system:message:messageTemplate:edit');

INSERT INTO "QDATA_MDM"."SYSTEM_MENU" ("MENU_NAME", "PARENT_ID", "ORDER_NUM", "PATH", "COMPONENT", "QUERY", "IS_FRAME", "IS_CACHE", "ROUTE_NAME", "MENU_TYPE", "VISIBLE", "STATUS", "PERMS", "ICON", "CREATE_BY", "CREATE_TIME", "UPDATE_BY", "UPDATE_TIME", "REMARK")
SELECT '消息模板删除', c."MENU_ID", 4, '#', NULL, NULL, 1, 0, NULL, 'F', '0', '0', 'system:message:messageTemplate:remove', '#', 'admin', CURRENT_TIMESTAMP, '', NULL, ''
FROM "QDATA_MDM"."SYSTEM_MENU" c
JOIN "QDATA_MDM"."SYSTEM_MENU" p ON c."PARENT_ID" = p."MENU_ID"
WHERE p."PARENT_ID" = 0 AND p."PATH" = 'system' AND c."PATH" = 'messageTemplate'
  AND NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."SYSTEM_MENU" b WHERE b."PERMS" = 'system:message:messageTemplate:remove');

INSERT INTO "QDATA_MDM"."SYSTEM_MENU" ("MENU_NAME", "PARENT_ID", "ORDER_NUM", "PATH", "COMPONENT", "QUERY", "IS_FRAME", "IS_CACHE", "ROUTE_NAME", "MENU_TYPE", "VISIBLE", "STATUS", "PERMS", "ICON", "CREATE_BY", "CREATE_TIME", "UPDATE_BY", "UPDATE_TIME", "REMARK")
SELECT '消息模板导出', c."MENU_ID", 5, '#', NULL, NULL, 1, 0, NULL, 'F', '0', '0', 'system:message:messageTemplate:export', '#', 'admin', CURRENT_TIMESTAMP, '', NULL, ''
FROM "QDATA_MDM"."SYSTEM_MENU" c
JOIN "QDATA_MDM"."SYSTEM_MENU" p ON c."PARENT_ID" = p."MENU_ID"
WHERE p."PARENT_ID" = 0 AND p."PATH" = 'system' AND c."PATH" = 'messageTemplate'
  AND NOT EXISTS (SELECT 1 FROM "QDATA_MDM"."SYSTEM_MENU" b WHERE b."PERMS" = 'system:message:messageTemplate:export');

-- 3.6 为默认内置角色（角色 2：研发人员、角色 3：默认角色）授予上述新增菜单权限
INSERT INTO "QDATA_MDM"."SYSTEM_ROLE_MENU" ("ROLE_ID", "MENU_ID", "PROJECT_ID")
SELECT r."ROLE_ID", m."MENU_ID", 0
FROM "QDATA_MDM"."SYSTEM_ROLE" r
JOIN "QDATA_MDM"."SYSTEM_MENU" m ON (
    (m."PARENT_ID" = 0 AND m."PATH" IN ('processes', 'flowTask'))
    OR m."PARENT_ID" IN (
        SELECT p."MENU_ID" FROM "QDATA_MDM"."SYSTEM_MENU" p
        WHERE p."PARENT_ID" = 0 AND p."PATH" IN ('processes', 'flowTask')
    )
    OR m."PERMS" IN (
        'flow:approval:config:add',
        'flow:approval:config:edit',
        'flow:approval:config:remove',
        'system:message:messageTemplate:list',
        'system:message:messageTemplate:query',
        'system:message:messageTemplate:add',
        'system:message:messageTemplate:edit',
        'system:message:messageTemplate:remove',
        'system:message:messageTemplate:export'
    )
)
WHERE r."ROLE_ID" IN (2, 3)
  AND NOT EXISTS (
      SELECT 1 FROM "QDATA_MDM"."SYSTEM_ROLE_MENU" rm
      WHERE rm."ROLE_ID" = r."ROLE_ID" AND rm."MENU_ID" = m."MENU_ID" AND rm."PROJECT_ID" = 0
  );

COMMIT;
