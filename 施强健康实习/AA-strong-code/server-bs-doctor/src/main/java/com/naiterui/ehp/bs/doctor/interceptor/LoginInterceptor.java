package com.naiterui.ehp.bs.doctor.interceptor;

import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.support.security.DoctorLoginInterceptor;
import com.naiterui.ehp.bp.support.security.HeaderConstant;
import com.naiterui.ehp.bp.support.security.SettingConfig;
import com.naiterui.ehp.bp.utils.context.SpringContextHolder;
import com.naiterui.ehp.bp.utils.net.IPUtil;
import com.naiterui.ehp.bs.doctor.service.security.ISecurityService;
import org.apache.commons.lang3.StringUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class LoginInterceptor extends DoctorLoginInterceptor {

    @Override
    protected boolean verifyToken(HttpServletRequest request, HttpServletResponse response) {
        return true;
//        String doctorId = request.getParameter(SettingConfig.DOCTOR_ID);
//        String businessId = request.getParameter(SettingConfig.BUSINESS_ID);
//        String token = request.getParameter(SettingConfig.TOKEN);
//        String origin = request.getHeader(HeaderConstant.HEADER_ORIGIN);
//        if(StringUtils.isNumeric(origin)){
//            if(Integer.parseInt(origin) == HeaderConstant.HEADER_ORIGIN_ASSISTENT_APP){
//                return true;
//            }else{
//                ISecurityService securityService = SpringContextHolder.getBean("securityServiceImpl", ISecurityService.class);
//                return  securityService.saveCheckToken(doctorId, token, response);
//            }
//        }else{
//            ISecurityService securityService = SpringContextHolder.getBean("securityServiceImpl", ISecurityService.class);
//            return  securityService.saveCheckToken(doctorId, token, response);
//        }
    }

    private boolean checkAsToken(String businessId,String token){
        boolean result = false;
        if (!StringUtils.isNumeric(businessId) || StringUtils.isBlank(businessId)) {
            return result;
        }
        String objectToken = (String) RedisUtil.valueOps().getObject("ad:login:token:" + businessId);
        if(objectToken != null && objectToken.equals(token)){
            return true;
        }
        return result;
    }
}