package com.naiterui.ehp.bs.doctor.fegin;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.patient.PatientProfileListCommonDTO;
import com.drstrong.health.common.dto.patient.PatientProfileSearchDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.naiterui.ehp.bp.bo.patient.MsgPublishParamBO;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * @author gaoliangliang
 * @date 2019-06-24 14:57
 * @since 1.0.0
 */
//@FeignClient(name = "health-patient", url = "${ehp.domain.ap}", configuration = FeignConfiguration.class)
@FeignClient(name = ServiceNameConstants.PATIENT, configuration = FeignConfiguration.class)
public interface PatientFeignClient {

    int PATIENT_PUSH_PLATFORMID = 2;
    int PATIENT_PUSH_TEMPLATED_RECOMMEND_NOT_ORDER = 5;
    int PATIENT_PUSH_TEMPLATED_SESSION_FINISH = 6;
    int DOCTOR_DETAIL = 12;

    @Async
    @RequestMapping("inner/push")
    void patientPush(@RequestParam("platformId") Integer platformId,
                     @RequestParam("templateId") Integer templateId,
                     @RequestParam("paramData") String paramDate);

    @RequestMapping("inner/message/publish")
    void publishMessage(@RequestBody MsgPublishParamBO publishParamBO);

    @RequestMapping("inner/qrcode/getSaaS")
    String generateQrcodeSaas(@RequestParam("codeType") String codeType,
                              @RequestParam("scene") String scene,@RequestParam("agencyId") Integer agencyId, @RequestParam("source") Integer source);
    
    @GetMapping("inner/message/sendPatientSendCondition")
    String sendPatientSendCondition(@RequestParam("patientId")Long patientId,@RequestParam("doctorId") Long doctorId,@RequestParam("doctorName") String doctorName);

    /**
     * 邀请患者授权医助
     * @param doctorId
     * @param patientId
     * @return
     */
    @GetMapping("inner/personal/doctor/invitePatientAuthorizeAssistant")
    Boolean invitePatientAuthorizeAssistant(@RequestParam("doctorId") Long doctorId,@RequestParam("patientId")Long patientId);



    @RequestMapping("/inner/qrcode/get")
    String generateQrcode(@RequestParam String codeType, @RequestParam String scene);


    @RequestMapping("/inner/family/judgeOneself")
    Integer judgeOneself(@RequestParam Long patientId, @RequestParam String name, @RequestParam Integer gender, @RequestParam Integer age, @RequestParam String ageUnit) throws BusinessException;


    @PostMapping("/inner/patient/listPatientProfileInfoByUcPatientIds/responseVO")
    @ApiOperation(value = "批量查询关系为本人的就诊人信息", httpMethod = "POST")
    List<PatientProfileCommonVO> listPatientProfileInfoByUcPatientIdsResponseVO(@RequestBody List<Long> ucPatientIds);


    @PostMapping("/inner/patient/listPatientProfileInfo/responseVO")
    @ApiOperation(value = "批量查询关联就诊人接口(不过滤删除禁用状态)", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    List<PatientProfileCommonVO> listPatientProfileInfoResponseVO(@RequestBody List<Long> patientProfileIds);


    @PostMapping("/inner/patient/listPatientProfileCommon/batch/responseVO")
    @ApiOperation(value = "批量查询就诊人列表公共方法", httpMethod = "POST")
    List<PatientProfileCommonVO> listPatientProfileCommonBatchResponseVO(PatientProfileListCommonDTO dto);

    @PostMapping("/inner/patient/getBusinessPatientProfileInfo/responseVO")
    @ApiOperation(value = "后端查询业务关联就诊人", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    PatientProfileCommonVO getBusinessPatientProfileInfoResponseVO(PatientProfileBusinessDTO dto);


    @PostMapping("/inner/patient/searchPatientProfileIds/responseVO")
    @ApiOperation(value = "搜索就诊人：不区分禁用状态", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    List<Long> searchPatientProfileIdsResponseVO(PatientProfileSearchDTO dto);


}
