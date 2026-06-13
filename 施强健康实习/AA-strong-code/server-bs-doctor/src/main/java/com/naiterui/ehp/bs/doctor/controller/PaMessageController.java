package com.naiterui.ehp.bs.doctor.controller;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.IPAService;
import com.naiterui.ehp.bs.doctor.vo.PAMessageVo;

import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

/**
 * 私人消息推送处理控制类
 *
 * @version 2015年7月18日 下午7:53:17 by chenlin
 * @Description 概述
 */
@RequestMapping("paMessage")
@RestController
public class PaMessageController extends BaseController {

    @Autowired
    private IPAService paService;

    /**
     * @param doctorId
     * @param pageParamVO
     * @param date
     *
     * @return String <返回值描述>
     *
     * @Throws 异常信息
     * @History 2015年7月18日 下午7:55:28 by chenlin
     */
    @ApiOperation(tags = "V2.0 诊后随访相关", value = "用户系统消息(账户动态)列表", notes = "用户系统消息(账户动态)列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "doctorId", value = "医生Id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "date", value = "时间毫秒值", required = false, dataType = "long", paramType = "query") })
    @PostMapping("findPaList")
    public String findPaList(Long doctorId, PageParamVO pageParamVO, Long date) throws BusinessException {
        if (date == null) {
            date = System.currentTimeMillis();
        }
        PageVO<PAMessageVo> page = paService.findPagePaList(doctorId, pageParamVO.getPage(), pageParamVO.getNum(), new Date(date));
        return PublicService.returnValue(ExceptionCodes.SUCCESS, page);
    }

    /**
     * 诊后随访结果消息列表
     *
     * @param doctorId
     * @param pageParamVO
     * @param date
     *
     * @return
     *
     * @throws BusinessException
     */
    @ApiOperation(tags = "V2.0 诊后随访相关", value = "诊后随访结果消息列表", notes = "诊后随访结果消息列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "doctorId", value = "医生Id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "date", value = "时间毫秒值", required = false, dataType = "long", paramType = "query") })
    @PostMapping("followUpList")
    public String followUpList(Long doctorId, PageParamVO pageParamVO, Long date) throws BusinessException {
        if (date == null) {
            date = System.currentTimeMillis();
        }
        PageVO<PAMessageVo> page = paService.findPageFollowList(doctorId, pageParamVO.getPage(), pageParamVO.getNum(), new Date(date));
        return PublicService.returnValue(ExceptionCodes.SUCCESS, page);
    }

}
