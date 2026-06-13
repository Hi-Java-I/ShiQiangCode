/**
 *
 */
package com.naiterui.ehp.bs.doctor.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.ILoginService;
import com.naiterui.ehp.bs.doctor.vo.DeviceVerifyVO;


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
    private ILoginService loginService;

    @RequestMapping("verify")
    @ResponseBody
    public String verify(Long doctorId, String deviceSN, @RequestHeader(required = false) String _model) {
        LOGGER.info("into the method verify. doctorId=" + doctorId + ",deviceSN=" + deviceSN + ",model=" + _model);
        long start = System.currentTimeMillis();
        DeviceVerifyVO vo = null;
        try {
            vo = this.loginService.getVerifyInfo(doctorId, deviceSN);
        } catch (BusinessException e) {
            LOGGER.error("获取设备验证信息失败:" + e.getMessage());
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("获取设备验证信息异常", e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
        LOGGER.info("end the method verify doctorId=" + doctorId + ",deviceSN=" + deviceSN + ".cost: " + (System.currentTimeMillis() - start)
                + "ms.");
        return PublicService.returnValue(ExceptionCodes.SUCCESS, vo);
    }
}
