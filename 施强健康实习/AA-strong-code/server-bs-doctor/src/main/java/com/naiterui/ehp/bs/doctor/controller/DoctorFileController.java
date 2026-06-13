package com.naiterui.ehp.bs.doctor.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.user.IDoctorAuthService;
import com.naiterui.ehp.bs.doctor.vo.LicenseParam;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

@RestController
@RequestMapping(value = "/doctorLicence")
@Api(value = "医生文件相关")
public class DoctorFileController {

    private static final Logger LOGGER = LoggerFactory.getLogger(DoctorFileController.class);

    @Autowired
    private IDoctorAuthService doctorAuthService;

    @ApiOperation(value = "APP端医生资质文件上传", httpMethod = "POST")
    @ApiImplicitParams({})
    @RequestMapping(value = "/upload")
    public ResponseVO<Void> uploads(LicenseParam licenseParam) throws BusinessException {
        LOGGER.info("APP端医生资质文件上传licenseParam:{}", licenseParam);
        // 基本参数校验
        licenseParam.validate();
        doctorAuthService.updateAuth(licenseParam);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

}
