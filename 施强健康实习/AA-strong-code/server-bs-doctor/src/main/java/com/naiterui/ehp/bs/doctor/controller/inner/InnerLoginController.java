package com.naiterui.ehp.bs.doctor.controller.inner;

import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.utils.PropertyValueConstants;
import com.naiterui.ehp.bs.doctor.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/inner/login")
@Slf4j
public class InnerLoginController {

    @PostMapping(value = "/logout")
    public String logout(@RequestParam("doctorId") Long doctorId) {
        String cacheKey = PropertyValueConstants.DOCTOR_LOGIN_TOKEN_KEY + doctorId;
        RedisUtils.delete(cacheKey);
        return PublicService.returnValue(ExceptionCodes.SUCCESS);
    }
}
