package com.naiterui.ehp.bs.recommend.remote;


import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.patient.PatientProfileSearchDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.fullcourseservices.FullCourseRecordResponse;
import com.drstrong.health.common.vo.fullcourseservices.JoinCourseServicesRequest;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.naiterui.ehp.bp.bo.patient.MsgPublishParamBO;
import com.naiterui.ehp.bp.bo.patient.RequireReplyTemplateMsgBO;
import com.naiterui.ehp.bp.bo.patient.RevisitDoctorBO;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.bo.PatientBO;
import io.swagger.annotations.ApiOperation;
import org.redisson.api.RList;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author gaoliangliang
 * @date 2019-06-24 14:57
 * @since 1.0.0
 */
//@FeignClient(name = "health-patient", url = "${ehp.domain.ap}", configuration = FeignConfiguration.class)
@FeignClient(name = ServiceNameConstants.PATIENT, configuration = FeignConfiguration.class)
public interface IPatientFeignClient {

    int PATIENT_PUSH_PLATFORMID = 2;
    int PATIENT_PUSH_TEMPLATED_DRUGREMIND = 1;
    int PATIENT_PUSH_TEMPLATED_REVISIT = 2;
    int PATIENT_PUSH_TEMPLATED_ALAEMCLOCK = 3;
    int PATIENT_PUSH_TEMPLATED_ALAEMCLOCK_CONFIG = 4;
    int PATIENT_PUSH_TEMPLATED_RECOM_INVALID = 7;
    int PATIENT_PUSH_TEMPLATED_RCOM_NO_BUY_REMIND = 8;


    @Async
    @RequestMapping("inner/push")
    ResponseVO<Boolean> patientPush(@RequestParam("platformId") Integer platformId,
                                    @RequestParam("templateId") Integer templateId,
                                    @RequestParam("paramData") String paramDate) throws BusinessException;


    @RequestMapping("inner/personal/doctor/revisit")
    RevisitDoctorBO revisitDoctorBO(@RequestParam("patientId") Long patientId,
                                    @RequestParam("doctorId") Long doctorId) throws BusinessException;


    @PostMapping("inner/patient/require/notice")
    void sendNotice(@RequestBody RequireReplyTemplateMsgBO msgBO) throws BusinessException;

    /**
     * 向患者推送处方消息
     * @param publishParamBO
     * @throws BusinessException
     */
    @PostMapping("inner/message/publish")
    void sendRecommend(@RequestBody MsgPublishParamBO publishParamBO) throws BusinessException;
    
    /**
     * 向患者推送
     * @param patientId
     * @throws BusinessException
     */
    @GetMapping("inner/audit/message/publish")
    void auditMessagePublish(@RequestParam("patientId") Long patientId) throws BusinessException;


    @GetMapping("inner/patient/base")
    ResponseVO<PatientBO> getBaseInfo(@RequestParam("patientId") Long patientId);

    @GetMapping("inner/patient/get-patient")
    Patient getPatient(@RequestParam("patientId") Long patientId);

    @PostMapping("/patient/inner/selectByUcDoctorIdAndUcPatientId")
    FullCourseRecordResponse selectByUcDoctorIdAndUcPatientId(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId);

    @PostMapping("/patient/inner/initCourseServices")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    void initCourseServices(@RequestBody JoinCourseServicesRequest joinCourseServicesRequest);


}
