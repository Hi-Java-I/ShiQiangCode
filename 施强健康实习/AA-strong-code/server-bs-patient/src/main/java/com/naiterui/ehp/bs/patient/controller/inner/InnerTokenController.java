package com.naiterui.ehp.bs.patient.controller.inner;

import java.io.IOException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.service.security.ISecurityService;
import com.naiterui.ehp.bs.patient.utils.exception.PatientBusinessException;

/**
 * 登录校验Controller
 * @author mudou
 * @since 2.8.0
 */
@Controller
@RequestMapping(value = "inner/token")
public class InnerTokenController {

    @Autowired
    private ISecurityService securityService;

    /**
     * 校验Token
     * TokenController.checkToken()
     * @Author mudou
     * @Date 2017年7月10日
     * @since 2.8.0
     * @param patientId
     * @param token
     * @return
     * @throws PatientBusinessException
     * @throws IOException
     */
    @ResponseBody
    @RequestMapping("check")
    public ResponseVO<Boolean> checkToken(Long patientId, String token) throws PatientBusinessException, IOException {

        if (null == patientId || StringUtils.isBlank(token)) {
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }

        boolean result = this.securityService.saveCheckToken(patientId, token);

        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, result);
    }
}
