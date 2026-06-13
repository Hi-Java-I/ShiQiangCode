/**
 * 
 */
package com.naiterui.ehp.bs.patient.controller;

import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.naiterui.ehp.bp.support.exception.PublicService;
import org.slf4j.LoggerFactory;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.service.IPatientService;
import com.naiterui.ehp.bs.patient.utils.exception.PatientBusinessException;
import com.naiterui.ehp.bs.patient.vo.DeviceVerifyVO;

import io.swagger.annotations.ApiOperation;

/**
 * 设备校验
 * @author guoyongxiang
 * @since 1.0.0
 */
@RequestMapping("device")
@Controller
public class DeviceVerifyController {

    private static final Logger LOGGER = LoggerFactory.getLogger(DeviceVerifyController.class);

    @Autowired
    private IPatientService patientService;

    @ResponseBody
    @RequestMapping("verify")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String verify(Long patientId, String deviceSN, @RequestHeader(required = false, name = "_model") String model) {
        LOGGER.info("into the method verify 请求参数：patientId = [{}], deviceSN = [{}], _model = [{}]", patientId, deviceSN, model);
        DeviceVerifyVO vo;
        try {
            vo = this.patientService.getVerifyInfo(patientId, deviceSN);
        } catch (PatientBusinessException e) {
            LOGGER.error("获取设备验证信息失败:{}", e.getMessage(),e);
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("获取设备验证信息异常", e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
        return PublicService.returnValue(ExceptionCodes.SUCCESS, vo);
    }
}
