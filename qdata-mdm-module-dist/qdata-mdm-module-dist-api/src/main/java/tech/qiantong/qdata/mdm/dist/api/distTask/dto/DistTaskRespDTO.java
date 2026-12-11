/*
 * Copyright (c) 2026 Jiangsu Qiantong Technology Co., Ltd.
 *  *
 * Software Name: qData Master Data Management Platform (Commercial Edition)
 * Software Copyright Registration No. 16069171
 *  *
 * [RIGHTS AND LICENSE STATEMENT]
 * This file contains non-public commercial source code of which Jiangsu Qiantong
 * Technology Co., Ltd. lawfully possesses complete intellectual property rights.
 *  *
 * Access and use are limited to entities or individuals who have signed a valid
 * commercial license agreement, within the scope stipulated in the agreement.
 * The "accessibility" of this source code is premised on lawful authorization
 * and does not constitute any form of transfer of intellectual property rights
 * or implied licensing.
 *  *
 * [PROHIBITIONS]
 * Unless explicitly agreed in the license agreement, the following acts in any
 * form are strictly prohibited:
 * 1. Copying, disseminating, disclosing, selling, renting, or redistributing
 * this source code;
 * 2. Providing the software's functionality to third parties via SaaS, PaaS,
 * cloud hosting, or other means;
 * 3. Using this software or its derivative versions to develop products that
 * compete with the Right Holder;
 * 4. Providing or displaying this source code or related technical information
 * to unauthorized third parties;
 * 5. Tampering with, circumventing, or destroying copyright notices, license
 * verifications, or other technical protection measures.
 *  *
 * [LEGAL LIABILITY]
 * Any unauthorized use constitutes an infringement of trade secrets and
 * intellectual property rights.
 *  *
 * The Right Holder will strictly pursue liability for breach of contract and
 * infringement in accordance with the commercial agreement and laws such as
 * the "Copyright Law of the People's Republic of China" and the "Anti-Unfair
 * Competition Law".
 *  *
 * ============================================================================
 *  *
 * Copyright (c) 2026 江苏千桐科技有限公司
 *  *
 * 软件名称：qData-mdm 主数据管理平台（专业版） | 软著登字第16069171号
 *  *
 * 【权利与授权声明】
 * 本文件属于江苏千桐科技有限公司依法享有完全知识产权的非公开商业源代码。
 * 仅限已签署有效商业授权合同的单位或个人在约定范围内查阅和使用。
 * 源代码的“可访问性”均以合法授权为前提，不构成任何形式的知识产权转让或默示授权。
 *  *
 * 【禁止事项】
 * 除授权合同明确约定外，严禁任何形式的：
 * 1. 复制、传播、披露、出售、出租或再分发本源代码；
 * 2. 通过 SaaS、PaaS、云托管等方式向第三方提供本软件功能；
 * 3. 将本软件或其衍生版本用于开发与权利人构成竞争的产品；
 * 4. 向未授权第三方提供或展示本源代码或相关技术信息；
 * 5. 篡改、规避或破坏版权标识、授权校验及其他技术保护措施。
 *  *
 * 【法律责任】
 * 任何未经授权的利用行为，均构成对商业秘密及知识产权的侵害。
 * 权利人将依据商业合同及《中华人民共和国著作权法》《反不正当竞争法》
 * 等法律法规，严厉追究违约与侵权责任。
 */

package tech.qiantong.qdata.mdm.dist.api.distTask.dto;

import java.util.Date;

import lombok.*;

/**
 * 分发任务 DTO 对象 DIST_TASK
 *
 * @author qdata
 * @date 2026-11-23
 */
@Data
public class DistTaskRespDTO {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 分发任务编码 */
    private String code;

    /** 分发任务名称 */
    private String name;

    /** 主数据模型ID */
    private Long modelId;

    /** 发布模型版本ID */
    private Long modelVersionId;

    /** 分发目标系统ID */
    private Long targetSystemId;

    /** 分发方式 */
    private String type;

    /** 分发数据模式：FULL全量、INCREMENTAL增量 */
    private String dataMode;

    /** 执行方式：MANUAL人工执行、SCHEDULED定时执行 */
    private String triggerType;

    /** 分发数据范围：ALL全部数据、CONDITION条件筛选 */
    private String dataScopeType;

    /** 目标系统API地址 */
    private String apiUrl;

    /** HTTP请求方法；本期固定为POST */
    private String httpMethod;

    /** API认证方式：NONE无认证、BEARER Token、API_KEY密钥 */
    private String authType;

    /** API认证配置JSON */
    private String authConfig;

    /** 固定请求头配置JSON */
    private String headerConfig;

    /** 请求体组织方式 */
    private String requestBodyMode;

    /** 业务成功判定条件JSON */
    private String successCondition;

    /** 任务状态：ENABLED启用、DISABLED停用 */
    private String status;

    /** 数据分发成功时间 */
    private Date lastSuccessTime;

    /** 是否有效；0：无效，1：有效 */
    private String validFlag;

    /** 逻辑删除标志：0未删除，1已删除 */
    private String delFlag;


}
