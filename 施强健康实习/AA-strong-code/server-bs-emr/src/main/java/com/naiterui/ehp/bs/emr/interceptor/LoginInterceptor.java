package com.naiterui.ehp.bs.emr.interceptor;

import com.drstrong.health.common.utils.SpringContextHolder;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.security.EmrLoginInterceptor;
import com.naiterui.ehp.bp.support.security.HeaderConstant;
import com.naiterui.ehp.bp.support.security.SettingConfig;
import com.naiterui.ehp.bs.emr.exception.ExceptionCodes;
import com.naiterui.ehp.bs.emr.remote.IRemoter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 用户登录校验器
 *
 * @author mudou
 * @since 2.8.0
 */
@Component
public class LoginInterceptor extends EmrLoginInterceptor {

//    private IRemoter remoter;
//
//    public LoginInterceptor(IRemoter remoter) {
//        Assert.notNull(remoter, "remoter not null");
//        this.remoter = remoter;
//    }

    @Override
    protected boolean verifyToken(HttpServletRequest request, HttpServletResponse response) throws Exception {
        return true;
//            boolean result = false;
//
//            String origin = request.getHeader(HeaderConstant.HEADER_ORIGIN);
//
//            String doctorId = request.getParameter(SettingConfig.DOCTOR_ID);
//            String patientId = request.getParameter(SettingConfig.PATIENT_ID);
//            String businessId = request.getParameter(SettingConfig.BUSINESS_ID);
//            String token = request.getParameter(SettingConfig.TOKEN);
//
//            if (StringUtils.isNumeric(origin)) {
//                switch (Integer.parseInt(origin)) {
//
//                    case HeaderConstant.HEADER_ORIGIN_DOCTOR_APP:
//                        result = this.checkDrToken(doctorId, token);
//                        break;
//                    case HeaderConstant.HEADER_ORIGIN_PATIENT_WX:
//                        result = this.checkPtToken(patientId, token);
//                        break;
//                    case HeaderConstant.HEADER_ORIGIN_ASSISTENT_APP:
//                        result = true;
//                        break;
//                    default:
//                        result = false;
//                        break;
//                }
//            }
//
//            if (!result) {
//                response.getWriter().println(PublicService.returnValue(ExceptionCodes.TOLOGIN));
//            }
//            return result;
    }

    private boolean checkPtToken(String patientId, String token) {
        return StringUtils.isNoneEmpty(patientId, token);
    }
    
    private boolean checkAsToken(String businessId, String token) {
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

    private boolean checkDrToken(String doctorId, String token) throws Exception {

        if (!StringUtils.isNumeric(doctorId) || StringUtils.isBlank(token)) {
            return false;
        }
        IRemoter remoter = SpringContextHolder.getBean("remoter", IRemoter.class);
//        result = remoter.checkDrToken(doctorId, token);
        return remoter.checkDrToken(doctorId, token);
    }

}
