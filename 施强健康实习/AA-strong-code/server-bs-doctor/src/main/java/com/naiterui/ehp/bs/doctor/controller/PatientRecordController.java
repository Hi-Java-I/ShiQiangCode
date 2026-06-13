package com.naiterui.ehp.bs.doctor.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.biz.NameUtils;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.IPatientRecordService;
import com.naiterui.ehp.bs.doctor.utils.LimitValueConfig;
import com.naiterui.ehp.bs.doctor.utils.PropertyValueConstants;
import com.naiterui.ehp.bs.doctor.vo.LimitConfigVO;
import com.naiterui.ehp.bs.doctor.vo.PatientRecordVo;
import com.naiterui.ehp.bs.doctor.vo.param.RecordParams;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

/**
 * 患者病历控制类
 *
 * @version 2015年6月21日 下午6:03:39 by chenlin
 * @Description 概述
 */
@Controller
@RequestMapping("patientRecord")
@Api(tags = "patientRecord")
public class PatientRecordController extends BaseController {

    private static final Logger LOGGER = LoggerFactory.getLogger(PatientRecordController.class);
    @Autowired
    private IPatientRecordService patientRecordService;


    /**
     * 提醒患者发送病历
     * PatientRecordController.remindPatientSendRecord()
     *
     * @param patientId
     *
     * @return
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年6月1日
     * @since 1.0.0
     */
    @ApiOperation(value = "提醒患者发送病历", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query"), })
    @RequestMapping("remindPatient")
    @ResponseBody
    public ResponseVO<Void> remindPatientSendRecord(Long patientId, Long doctorId) throws BusinessException {
        LOGGER.info("提醒患者发送病历,请求参数,doctorId:{},patientId:{}", doctorId, patientId);
        boolean verify = PublicService.paramsHasNull(doctorId, patientId);
        if (verify) {
            LOGGER.error("提醒患者发送病历,请求参数为空,doctorId:{},patientId:{}", doctorId, patientId);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        this.patientRecordService.remindPatientSendRecord(doctorId, patientId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }
}
