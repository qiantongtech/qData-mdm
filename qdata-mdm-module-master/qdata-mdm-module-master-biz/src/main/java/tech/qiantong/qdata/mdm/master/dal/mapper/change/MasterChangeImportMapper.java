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

package tech.qiantong.qdata.mdm.master.dal.mapper.change;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import tech.qiantong.qdata.mdm.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mdm.master.dal.dataobject.change.MasterChangeImportDO;

public interface MasterChangeImportMapper extends BaseMapperX<MasterChangeImportDO> {
    /** 申请与导入信息一对一；仅在校验本人申请归属后调用。 */
    @Select("SELECT REQUEST_ID, FILE_NAME, IMPORT_MODE, TEMPLATE_VERSION_NO, TOTAL_COUNT "
            + "FROM MASTER_CHANGE_IMPORT WHERE REQUEST_ID = #{requestId} "
            + "AND VALID_FLAG = '1' AND DEL_FLAG = '0'")
    @Results({
            @Result(column = "REQUEST_ID", property = "requestId"),
            @Result(column = "FILE_NAME", property = "fileName"),
            @Result(column = "IMPORT_MODE", property = "importMode"),
            @Result(column = "TEMPLATE_VERSION_NO", property = "templateVersionNo"),
            @Result(column = "TOTAL_COUNT", property = "totalCount")
    })
    MasterChangeImportDO selectByRequestId(@Param("requestId") Long requestId);
}
