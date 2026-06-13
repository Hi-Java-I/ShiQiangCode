package com.naiterui.ehp.bs.doctor.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.IDoctorNotifyService;
import com.naiterui.ehp.bs.doctor.vo.PatientDrungVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

/**
 * 医生通知相关接口
 *
 * @author YongYang
 * @since 1.0.0
 */
@RequestMapping("doctorNotify")
@Controller
@Api(tags = "doctorNotifyApi")
public class DoctorNotifyController {

    private static final Logger LOGGER = LoggerFactory.getLogger(DoctorNotifyController.class);

    @Autowired
    private IDoctorNotifyService doctorNotifyService;

    @RequestMapping("patient/list")
    @ResponseBody
    @ApiOperation(value = "用药到期患者列表", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "notifyId", value = "通知id", required = true, dataType = "String", paramType = "query") })
    public ResponseVO<PageVO<PatientDrungVO>> getPatientList(Long doctorId, String notifyId, PageParamVO pageParamVO) throws BusinessException {
        LOGGER.info("medication boxpage param;doctorId={},page={},num={}", doctorId, pageParamVO.getPage(), pageParamVO.getNum());
        PageVO<PatientDrungVO> page = this.doctorNotifyService.getPatientDrung(doctorId, notifyId, pageParamVO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, page);
    }

}
