package com.naiterui.ehp.bs.patient.interceptor;

import com.naiterui.ehp.bp.support.security.PatientLoginInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class LoginInterceptor extends PatientLoginInterceptor {


    @Override
    protected boolean verifyToken(HttpServletRequest request, HttpServletResponse response) throws Exception {
        return true;
//        String patientId = request.getParameter(SettingConfig.PATIENT_ID);
//        String token = request.getParameter(SettingConfig.TOKEN);
//        if(request.getRequestURI().equals("/patient/doctor/assistant/authorize")){
//            return true;
//        }
//        ISecurityService securityService = SpringContextHolder.getBean("securityServiceImpl", ISecurityService.class);
//        return securityService.saveCheckToken(patientId, token, response);
    }

}