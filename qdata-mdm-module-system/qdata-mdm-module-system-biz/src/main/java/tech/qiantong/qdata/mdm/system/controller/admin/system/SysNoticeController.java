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

package tech.qiantong.qdata.mdm.system.controller.admin.system;

import java.util.Date;
import java.util.List;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import tech.qiantong.qdata.mdm.websocket.WebSocketMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qdata.mdm.common.annotation.Log;
import tech.qiantong.qdata.mdm.common.core.controller.BaseController;
import tech.qiantong.qdata.mdm.common.core.domain.AjaxResult;
import tech.qiantong.qdata.mdm.common.core.page.PageDomain;
import tech.qiantong.qdata.mdm.common.core.page.TableDataInfo;
import tech.qiantong.qdata.mdm.common.core.page.TableSupport;
import tech.qiantong.qdata.mdm.common.enums.BusinessType;
import tech.qiantong.qdata.mdm.common.utils.sql.SqlUtil;
import tech.qiantong.qdata.mdm.system.controller.admin.system.message.vo.MessagePageReqVO;
import tech.qiantong.qdata.mdm.system.controller.admin.system.message.websocket.WebSocketMessageServer;
import tech.qiantong.qdata.mdm.system.dal.dataobject.message.MessageDO;
import tech.qiantong.qdata.mdm.system.domain.SysNotice;
import tech.qiantong.qdata.mdm.system.service.ISysNoticeService;
import tech.qiantong.qdata.mdm.system.service.message.IMessageService;

import javax.annotation.Resource;

import static tech.qiantong.qdata.mdm.common.utils.SecurityUtils.getLoginUser;

/**
 * 公告 信息操作处理
 *
 * @author qdata
 */
@RestController
@RequestMapping("/system/notice")
public class SysNoticeController extends BaseController
{
    @Autowired
    private ISysNoticeService noticeService;
    @Resource
    private WebSocketMessageServer webSocketMessageServer;
    @Resource
    private IMessageService messageService;

    /**
     * 获取通知公告列表
     */
    @GetMapping("/list")
    public TableDataInfo list(SysNotice notice)
    {
        startPage();
        List<SysNotice> list = noticeService.selectNoticeList(notice);
        return getDataTable(list);
    }

    /**
     * 获取通知公告列表(排序后)
     */
//    @PreAuthorize("@ss.hasPermi('system:notice:list')")
    @GetMapping("/sortList")
    public TableDataInfo sortList(SysNotice notice)
    {
        PageDomain var0 = TableSupport.buildPageRequest();
        Integer var1 = var0.getPageNum();
        Integer var2 = var0.getPageSize();
        String var3 = SqlUtil.escapeOrderBySql("create_time desc, notice_id desc");
        Boolean var4 = var0.getReasonable();
        PageHelper.startPage(var1, var2, var3).setReasonable(var4);
        List<SysNotice> list = noticeService.selectNoticeList(notice);
        return getDataTable(list);
    }

    /**
     * 获取弹框公告
     * @return
     */
    @GetMapping("/alertNotice")
    public AjaxResult alertNotice()
    {
        SysNotice noticeQo = new SysNotice();
        noticeQo.setAlertFlag(1);
        noticeQo.setStatus("1");
        noticeQo.getParams().put("efftectTime", DateUtil.now());
        List<SysNotice> list = noticeService.selectNoticeList(noticeQo);
        if (list.size() > 0){
            return success(list.get(0));
        }
        return success();
    }

    /**
     * 根据通知公告编号获取详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:notice:query')")
    @GetMapping(value = "/one")
    public AjaxResult getInfo(@RequestParam Long noticeId)
    {
        return success(noticeService.selectNoticeById(noticeId));
    }

    /**
     * 当前用户已读的通知公告 id
     */
    @GetMapping("/readIds")
    public AjaxResult readIds()
    {
        return success(noticeService.selectReadNoticeIds(getUserId()));
    }

    /**
     * 当前用户把某条通知公告记为已读
     */
    @PostMapping("/read/{noticeId}")
    public AjaxResult read(@PathVariable Long noticeId)
    {
        noticeService.markNoticeRead(noticeId, getUserId());
        return success();
    }

    /**
     * 新增通知公告
     */
    @PreAuthorize("@ss.hasPermi('system:notice:add')")
    @Log(title = "通知公告", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysNotice notice)
    {
        notice.setCreateBy(getUsername());
        int rows = noticeService.insertNotice(notice);
        if (rows > 0)
        {
            // 新发布的通知公告：广播给在线用户，前端弹出提醒并刷新列表
            JSONObject event = new JSONObject();
            event.put("event", "notice");
            event.put("created", true);
            event.put("noticeId", notice.getNoticeId());
            event.put("noticeType", notice.getNoticeType());
            event.put("title", notice.getNoticeTitle());
            event.put("createBy", getUsername());
            WebSocketMessage.broadcast(event.toJSONString());
        }
        return toAjax(rows);
    }

    /**
     * 修改通知公告
     */
    @PreAuthorize("@ss.hasPermi('system:notice:edit')")
    @Log(title = "通知公告", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysNotice notice)
    {
        notice.setUpdateBy(getUsername());
        MessagePageReqVO messagePageReqVO = new MessagePageReqVO();
        messagePageReqVO.setContent(notice.getNoticeContent());
        messagePageReqVO.setTitle(notice.getNoticeTitle());
        messagePageReqVO.setEntityType(Integer.valueOf(notice.getNoticeType()));
        messagePageReqVO.setCreateTime(new Date());
        webSocketMessageServer.broadcastMessage(messagePageReqVO);

        MessageDO messageDO = new MessageDO();
        // 设置模版基本数据
        messageDO.setCategory(Integer.valueOf(0));
        messageDO.setMsgLevel(Integer.valueOf(0));
        messageDO.setTitle("测试");
        // 实际消息
        messageDO.setContent("测试内容");

//        messageDO.setCreatorId(getLoginUser().getUserId());
//        messageDO.setCreateBy(getLoginUser().getUser().getNickName());
        boolean save = messageService.save(messageDO);

        return toAjax(noticeService.updateNotice(notice));
    }

    /**
     * 删除通知公告
     */
    @PreAuthorize("@ss.hasPermi('system:notice:remove')")
    @Log(title = "通知公告", businessType = BusinessType.DELETE)
    @DeleteMapping("/{noticeIds}")
    public AjaxResult remove(@PathVariable Long[] noticeIds)
    {
        return toAjax(noticeService.deleteNoticeByIds(noticeIds));
    }
}
