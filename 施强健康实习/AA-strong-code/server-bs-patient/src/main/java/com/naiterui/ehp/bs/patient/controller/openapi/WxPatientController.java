package com.naiterui.ehp.bs.patient.controller.openapi;

import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.encypt.MD5;
import com.naiterui.ehp.bs.patient.constants.PatientJumperEnum;
import com.naiterui.ehp.bs.patient.dao.IPatientDao;
import com.naiterui.ehp.bs.patient.service.IPatientService;
import com.naiterui.ehp.bs.patient.utils.exception.PatientBusinessException;
import com.naiterui.ehp.bs.wechat.service.IWebAuthorizeApiService;
import com.naiterui.ehp.bs.wechat.utils.WeChatApiUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @author gaoliangliang
 * @date 2019-07-09 11:50
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("openapi/patient")
public class WxPatientController {

    private static final int DEFAULT_CODE_EXPIRE = 15;

    private IWebAuthorizeApiService webAuthorizeApiService;
    private IPatientService patientService;
    private IPatientDao patientDao;

    public WxPatientController(IWebAuthorizeApiService webAuthorizeApiService, IPatientService patientService,IPatientDao patientDao) {
        this.webAuthorizeApiService = webAuthorizeApiService;
        this.patientService = patientService;
        this.patientDao = patientDao;
    }

    /**
     * 公众号菜单配置URL
     */
    @RequestMapping
    public void wechatPatient(HttpServletResponse response, String code, String state, Integer agencyId) throws IOException {
        log.info("openapi/patient参数code:{}, state:{}, agencyId:{}", code, state, agencyId);
        String openId = webAuthorizeApiService.codeForOpenId(agencyId, code);
        log.info("openapi/patient参数openId:{}", openId);
        String[] params = state.split(WeChatApiUtil.WX_DEFAULT_PARAM_SPLIT);
        String scene = params.length > 0 ? params[0] : StringUtils.EMPTY;
        String param = params.length > 1 ? params[1] : null;
        if (openId != null) {
            String md5Code = MD5.md5(code);
            RedisUtil.valueOps().setEx(md5Code, openId, DEFAULT_CODE_EXPIRE);
            if(PatientJumperEnum.PATIENT_MEDICAL_RECORD_LIST.getScene().equals(scene)){
                //doctorId_patientId
                String doctorPatientId = patientService.getDoctorByOpenId(openId);
                if(doctorPatientId == null){
                    param = "0";
                }else {
                    param = doctorPatientId.split("_")[0];
                }
            }else if(PatientJumperEnum.PATIENT_HEALTH_STEWARD.getScene().equals(scene)){
                if(param == null || (param != null && !param.contains("_"))){
                    param = patientService.getDoctorByOpenId(openId);
                }
                if(param != null ){
                    //doctorId_patientId
                    String[] split = param.split("_");
                    String healthStewardUrl = PatientJumperEnum.getByScene(scene).encodeHealthStewardUrl(agencyId,split[1], split[0], md5Code);
                    response.sendRedirect(healthStewardUrl);
                }else{
                    String healthStewardUrl = PatientJumperEnum.getByScene(scene).encodeNoHealthStewardUrl(agencyId, md5Code);
                    log.info("healthStewardUrl:{}",healthStewardUrl);
                    response.sendRedirect(healthStewardUrl);
                }
                return;
            }
            String aimUrl = PatientJumperEnum.getByScene(scene).encodeCodeUrl(param, md5Code);
            response.sendRedirect(aimUrl);
        }

    }

    @GetMapping("code2token")
    public ResponseVO<String> code2token(String code) throws PatientBusinessException {
        String token = patientService.updateCode2token(code);
        return PublicService.returnResponseVO(token);
    }
  
}
