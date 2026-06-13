package com.naiterui.ehp.bs.recommend.interceptor;

import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.security.HeaderConstant;
import com.naiterui.ehp.bp.support.security.RecommendLoginInterceptor;
import com.naiterui.ehp.bp.support.security.SettingConfig;
import com.naiterui.ehp.bp.utils.context.SpringContextHolder;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.remote.IDoctorFeignClient;
import com.naiterui.ehp.bs.recommend.remote.IRemoter;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 用户登录校验器
 *
 * @since 2.9.0
 */
@Component
public class LoginInterceptor extends RecommendLoginInterceptor {

    @Autowired
    IDoctorFeignClient doctorFeignClient;

    private static final Logger LOGGER = LoggerFactory.getLogger(LoginInterceptor.class);

    @Override
    protected boolean verifyToken(HttpServletRequest request, HttpServletResponse response) throws Exception {
          return true;
//        boolean result = false;
//
//        String origin = request.getHeader(HeaderConstant.HEADER_ORIGIN);
//
//        String doctorId = request.getParameter(SettingConfig.DOCTOR_ID);
//        String patientId = request.getParameter(SettingConfig.PATIENT_ID);
//        String businessId = request.getParameter(SettingConfig.BUSINESS_ID);
//        String token = request.getParameter(SettingConfig.TOKEN);
//
//        if (StringUtils.isNumeric(origin)) {
//            switch (Integer.parseInt(origin)) {
//                case HeaderConstant.HEADER_ORIGIN_PATIENT_APP:
//                case HeaderConstant.HEADER_ORIGIN_PATIENT_WX:
//                    result = this.checkPtToken(patientId, token);
//                    break;
//
//                case HeaderConstant.HEADER_ORIGIN_DOCTOR_APP:
//                    result = this.checkDrToken(doctorId, token);
//                    break;
//
//                case HeaderConstant.HEADER_ORIGIN_ASSISTENT_APP:
//                    result = true;
//                    break;
//
//                default:
//                    result = false;
//                    break;
//            }
//        }else if(StringUtils.isNotBlank(doctorId) && StringUtils.isNotBlank(token)) { //客户端有些时候不传_o,但是客户端未排查出原因，所以后端处理
//            result = this.checkDrToken(doctorId, token);
//        }
//
//        if (!result) {
//            response.getWriter().println(PublicService.returnValue(ExceptionCodes.TOLOGIN));
//        }
//
//        return result;
    }

    private boolean checkPtToken(String patientId, String token) {

        boolean result = false;
        // if (StringUtils.isNumeric(patientId) || StringUtils.isBlank(token)) {
        // result = false;
        // }
        // result = remoter.checkPtToken(patientId, token);

        // 兼容患者APP目前不完全推送patientId、token
        result = true;
        return result;
    }

    private boolean checkDrToken(String doctorId, String token) throws BusinessException {

        boolean result = false;
        if (StringUtils.isNumeric(doctorId) || StringUtils.isBlank(token)) {
            result = false;
        }
//        IRemoter remoter = SpringContextHolder.getBean("remoter", IRemoter.class);
//        result = remoter.checkDrToken(doctorId, token);
        result = doctorFeignClient.checkToken(Long.valueOf(doctorId), token);
        return result;
    }

    private boolean checkAsToken(String userId, String token) {

        boolean result = false;
        if (!StringUtils.isNumeric(userId) || StringUtils.isBlank(userId)) {
            return result;
        }
        String objectToken = (String) RedisUtil.valueOps().getObject("ad:login:token:" + userId);
        if(objectToken != null && objectToken.equals(token)){
            return true;
        }
        return result;
    }
}
