package com.naiterui.ehp.bs.doctor.controller;

import java.util.List;

import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.naiterui.ehp.bp.domain.QuickReply;
import com.naiterui.ehp.bp.support.exception.PublicService;
import org.slf4j.LoggerFactory;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.IQuickReplyService;
import com.naiterui.ehp.bs.doctor.utils.LimitValueConfig;

/**
 * 快捷回复控制类
 * @Description 概述

 * @version 2015年6月21日 下午6:03:39 by chenlin
 */
@Controller
@RequestMapping("quickReply")
public class QuickReplyController extends BaseController {

    private static final Logger LOGGER = LoggerFactory.getLogger(QuickReplyController.class);

    @Autowired
    private IQuickReplyService quickReplyService;

    /**
     * <获取快捷回复>
     * @param doctorId
     * @return String <分组列表>
     * @Throws 异常信息
     * @History 2015-6-20 上午11:59:15 by guoyongxiang
     */
    @RequestMapping("list")
    @ResponseBody
    public String list(Long doctorId) {

        List<QuickReply> replyList = null;
        try {
            replyList = this.quickReplyService.findQuickReplyByDoctorId(doctorId);
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("获取医生快捷回复异常,doctorId=" + doctorId);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
        return PublicService.returnValue(ExceptionCodes.SUCCESS, replyList);
    }

    /**
     * <新增医生快捷回复>
     * <详细描述>
     * @param doctorId
     * @param content
     * @return String <返回值描述>
     * @Throws 异常信息
     * @History 2015年6月21日 下午7:38:46 by chenlin change by linhf 2016-07-01 V2.5.0 添加校验参数长度
     */
    @RequestMapping("add")
    @ResponseBody
    public String addQuickReply(Long doctorId, String content) {

        try {

            if (content == null || content.equals("")) {
                return PublicService.returnValue(ExceptionCodes.QUCIK_REPLY_NULL);
            }

            // V2.5.0 统一校验长度
            if (!LimitValueConfig.validateLimit(LimitValueConfig.LIMIT_QUICKREPLY, content)) {
                return PublicService.returnValue(ExceptionCodes.INVALID_CONTENT_LENGTH);
            }

            this.quickReplyService.saveQuickReply(doctorId, content);
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("获取医生快捷回复异常,doctorId=" + doctorId);
            return PublicService.returnValue(ExceptionCodes.PATIENT_RECORD_EXPRESSION);
        }
        return PublicService.returnValue(ExceptionCodes.SUCCESS);
    }


    /**
     * <删除医生患者快捷回复>
     * <详细描述>
     * @param doctorId
     * @param ids
     * @return String <返回值描述>
     * @Throws 异常信息
     * @History 2015年6月29日 下午4:04:40 by chenlin
     */
    @RequestMapping("remove")
    @ResponseBody
    public String removeGroup(Long doctorId, String ids) {

        try {

            this.quickReplyService.deleteQuickReplyByIds(ids);

        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("获取医生快捷回复异常,doctorId=" + doctorId);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
        return PublicService.returnValue(ExceptionCodes.SUCCESS);
    }

}
