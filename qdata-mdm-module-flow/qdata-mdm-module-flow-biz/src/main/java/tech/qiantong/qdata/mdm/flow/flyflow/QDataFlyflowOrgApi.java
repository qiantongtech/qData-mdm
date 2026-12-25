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

package tech.qiantong.qdata.mdm.flow.flyflow;

import cc.flyflow.biz.api.ApiStrategy;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.dto.third.MessageDto;
import cc.flyflow.common.dto.third.RoleDto;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.dto.third.UserQueryDto;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;
import tech.qiantong.qdata.mdm.common.core.domain.entity.SysDept;
import tech.qiantong.qdata.mdm.common.core.domain.entity.SysRole;
import tech.qiantong.qdata.mdm.common.core.domain.entity.SysUser;
import tech.qiantong.qdata.mdm.system.mapper.SysDeptMapper;
import tech.qiantong.qdata.mdm.system.mapper.SysRoleMapper;
import tech.qiantong.qdata.mdm.system.mapper.SysUserMapper;
import tech.qiantong.qdata.mdm.system.service.ISysDeptService;
import tech.qiantong.qdata.mdm.system.service.ISysUserService;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 工作流（flyflow）的组织架构数据源：在进程内直接读取 qData 的用户、部门、角色。
 * <p>
 * 取代原先 flyflow 独立部署时通过 HTTP 回调的 /user/flyflow/* 接口。
 * 通过配置 {@code flyflow.api.ori=qdata} 启用。
 *
 * @author qdata
 */
@Component
public class QDataFlyflowOrgApi implements ApiStrategy, InitializingBean {

    public static final String KEY = "qdata";

    @Resource
    private ISysUserService sysUserService;
    @Resource
    private FlowMessageNotifier flowMessageNotifier;

    /**
     * 工作流消息（待办、抄送、审批结果、撤销）转为站内消息并实时提醒
     */
    @Override
    public void sendMsg(MessageDto messageDto) {
        flowMessageNotifier.notify(messageDto);
    }

    @Resource
    private SysUserMapper sysUserMapper;
    @Resource
    private SysRoleMapper sysRoleMapper;
    @Resource
    private ISysDeptService sysDeptService;
    @Resource
    private SysDeptMapper sysDeptMapper;

    @Override
    public void afterPropertiesSet() {
        afterPropertiesSet(KEY);
    }

    @Override
    public UserDto getUser(String userId) {
        SysUser sysUser = sysUserService.selectUserById(Long.parseLong(userId));
        return sysUser == null ? null : toUserDto(sysUser);
    }

    @Override
    public List<String> queryUserIdListByRoleIdListAndDeptIdList(UserQueryDto userQueryDto) {
        return sysUserMapper.queryUserIdListByRoleIdListAndDeptIdList(userQueryDto.getDeptIdList(),
                        userQueryDto.getRoleIdList())
                .stream().map(String::valueOf).collect(Collectors.toList());
    }

    @Override
    public List<String> loadRoleIdListByUserId(String userId) {
        SysUser sysUser = sysUserService.selectUserById(Long.parseLong(userId));
        if (sysUser == null || sysUser.getRoleIds() == null) {
            return new ArrayList<>();
        }
        List<String> roleIds = new ArrayList<>();
        for (Long roleId : sysUser.getRoleIds()) {
            roleIds.add(String.valueOf(roleId));
        }
        return roleIds;
    }

    @Override
    public List<RoleDto> loadAllRole() {
        List<RoleDto> roleDtoList = new ArrayList<>();
        for (SysRole sysRole : sysRoleMapper.selectRoleAllByProjectId(0L)) {
            RoleDto roleDto = new RoleDto();
            roleDto.setId(String.valueOf(sysRole.getRoleId()));
            roleDto.setName(sysRole.getRoleName());
            roleDto.setStatus(toFlyflowStatus(sysRole.getStatus()));
            roleDtoList.add(roleDto);
        }
        return roleDtoList;
    }

    @Override
    public List<DeptDto> loadAllDept(String parentDeptId) {
        SysDept dept = new SysDept();
        dept.setParentId(Convert.toLong(parentDeptId));
        return sysDeptMapper.selectDeptListByParentId(dept).stream()
                .map(QDataFlyflowOrgApi::toDeptDto).collect(Collectors.toList());
    }

    @Override
    public List<UserDto> loadUserByDept(String deptId) {
        SysUser param = new SysUser();
        param.setDeptId(Convert.toLong(deptId));
        return sysUserMapper.selectUserListByDeptId(param).stream()
                .map(QDataFlyflowOrgApi::toUserDto).collect(Collectors.toList());
    }

    @Override
    public List<DeptDto> getDeptList(List<String> deptIdList) {
        if (CollUtil.isEmpty(deptIdList)) {
            return Collections.emptyList();
        }
        return deptIdList.stream()
                .map(id -> sysDeptService.selectDeptById(Long.parseLong(id)))
                .filter(Objects::nonNull)
                .map(QDataFlyflowOrgApi::toDeptDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserDto> searchUser(String name) {
        SysUser param = new SysUser();
        param.setNickName(name);
        return sysUserMapper.selectUserList(param).stream()
                .map(QDataFlyflowOrgApi::toUserDto).collect(Collectors.toList());
    }

    private static UserDto toUserDto(SysUser sysUser) {
        UserDto userDto = new UserDto();
        userDto.setId(String.valueOf(sysUser.getUserId()));
        userDto.setName(sysUser.getNickName());
        userDto.setAvatarUrl(sysUser.getAvatar());
        userDto.setDeptIdList(sysUser.getDeptId() == null ? new ArrayList<>()
                : CollUtil.newArrayList(String.valueOf(sysUser.getDeptId())));
        userDto.setStatus(toFlyflowStatus(sysUser.getStatus()));
        userDto.setPhone(sysUser.getPhonenumber());
        userDto.setDeptName(sysUser.getDept() == null ? null : sysUser.getDept().getDeptName());
        return userDto;
    }

    private static DeptDto toDeptDto(SysDept sysDept) {
        DeptDto deptDto = new DeptDto();
        deptDto.setId(String.valueOf(sysDept.getDeptId()));
        deptDto.setName(sysDept.getDeptName());
        deptDto.setParentId(Convert.toStr(sysDept.getParentId()));
        deptDto.setLeaderUserIdList(new ArrayList<>());
        deptDto.setStatus(toFlyflowStatus(sysDept.getStatus()));
        return deptDto;
    }

    /**
     * qData 状态 0=正常 1=停用；flyflow 状态 1=启用 0=禁用
     */
    private static Integer toFlyflowStatus(String qdataStatus) {
        return StrUtil.equals(qdataStatus, "1") ? 0 : 1;
    }
}
