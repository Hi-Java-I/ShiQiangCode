package com.naiterui.ehp.bs.doctor.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.user.IDoctorRecordService;
import com.naiterui.ehp.bs.doctor.vo.DrRecordInfoVO;
import com.naiterui.ehp.bs.doctor.vo.RecordParamVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

/**
 * 医生备案相关接口
 */
@RestController
@RequestMapping("/record/")
@Api(value = "医生备案相关接口")
@Slf4j
public class RecordController {

    private static final Logger LOGGER = LoggerFactory.getLogger(RecordController.class);

    @Autowired
    private IDoctorRecordService doctorRecordService;

    /**
     * 查看医生备案信息
     */
    @RequestMapping("/detail")
    @ApiOperation(value = "查看医生备案信息", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query")})
    public ResponseVO<DrRecordInfoVO> getRecord(@RequestParam Long doctorId) throws BusinessException {
        LOGGER.info("查看医生备案信息 请求参数：doctorId = [{}]", doctorId);
        DrRecordInfoVO drRecordInfoVO = this.doctorRecordService.getRecord(doctorId, true);
        return PublicService.returnResponseVO(drRecordInfoVO);
    }


    /**
     * 医生提交备案
     */
    @RequestMapping("/apply")
    @ApiOperation(value = "医生申请备案", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({})
    public ResponseVO<Void> uploadRecord(RecordParamVO recordParam) throws BusinessException {
        recordParam.setOcr(Boolean.FALSE);
        LOGGER.info("医生互联网医院备案接口 请求参数：{}", recordParam);
        // 参数校验
        recordParam.validate(false, null);
        doctorRecordService.uploadRecord(recordParam);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }


    /**
     * 医生提交备案【新增OCR识别】
     */
    @RequestMapping("/ocr/apply")
    @ApiOperation(value = "医生申请备案【OCR】", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({})
    public Result uploadRecordNew(RecordParamVO recordParam) throws BusinessException {
        recordParam.setOcr(Boolean.TRUE);
        LOGGER.info("医生互联网医院备案接口 请求参数：{}", recordParam);
        // 参数校验
        recordParam.validateOcr(false, null);
        return doctorRecordService.uploadRecord(recordParam);
    }


    /**
     * 医生提交备案【新增OCR识别】
     */
    @RequestMapping("/getFace")
    public Result getFace(@RequestParam("name") String name, @RequestParam("idNo") String idNo) throws BusinessException {
        String v = RequestContextHolderUtil.getRequest().getHeader("_v");
        log.warn("当前版本号：{}", v);
        return doctorRecordService.getFaceResponse(name, idNo);
    }
}
