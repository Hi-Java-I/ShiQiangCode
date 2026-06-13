package com.drstrong.health.assistant.feign;


import com.drstrong.health.assistant.model.dto.LatestPrescriptionDoctorDTO;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.SendWorkOrderRequest;
import com.drstrong.health.common.vo.TemplateMessageVO;
import com.drstrong.health.common.vo.fullcourseservices.FullCourseRecordResponse;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.user.dto.request.BindDoctorRequest;
import com.naiterui.ehp.bp.domain.pool.PatientPoolParam;
import com.naiterui.ehp.bp.domain.pool.PatientPoolVO;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;


@FeignClient(name = ServiceNameConstants.PATIENT)
public interface PatientFeign {


    /**
     * 获取最近绑定的医生
     * @param ucPatientId
     * @return
     */
    @GetMapping("inner/patient/doctor/latest")
    LatestPrescriptionDoctorDTO getLatestDoctor(@RequestParam("ucPatientId") Long ucPatientId);

    @GetMapping("inner/patient/doctor/getLatestDoctorBySource")
    LatestPrescriptionDoctorDTO getLatestDoctorBySource(@RequestParam("ucPatientId") Long ucPatientId,@RequestParam("sourceList") List<Integer> sourceList);

    @PostMapping("/inner/patient/pool/list")
    Result<PageResult<PatientPoolVO>> getPatientPoolList(@RequestBody @Valid PatientPoolParam patientPoolParam);

    @PostMapping("/inner/patient/pool/info/list")
    Result<PageResult<PatientPoolVO>> getPatientPoolInfoList(@RequestBody @Valid PatientPoolParam patientPoolParam);

    @PostMapping("/patient/fullCourseServicesList")
    Result<List<FullCourseRecordResponse>> getAllList();

    @PostMapping("/patient/fullCourseServices/getByFlag")
    Result<List<FullCourseRecordResponse>> getFullCourseServicesByFlag(@RequestParam("courseServicesFlag") Integer courseServicesFlag);

    @PostMapping("/patient/inner/selectByUcDoctorIdAndUcPatientId")
    ResponseVO<FullCourseRecordResponse> selectByUcDoctorIdAndUcPatientId(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId);

    @PostMapping("inner/pushNew")
    void sendGzhMsgNew(@RequestBody TemplateMessageVO messageVo);

    @PostMapping("/inner/patient/bindDoctorWithSource")
    Result<String> bindDoctorWithSource(@RequestBody BindDoctorRequest bindDoctorRequest);

    @PostMapping("/inner/patient/canSendSupplementMedicalRecordWorkOrderOrNot")
    @ApiOperation(value = "查询是否可以推送补充诊疗记录工单", httpMethod = "POST")
    Result<Map<String, Boolean>> canSendSupplementMedicalRecordWorkOrderOrNot(@RequestBody List<SendWorkOrderRequest> sendWorkOrderRequestList);

    @PostMapping("/inner/patient/getBusinessPatientProfileInfo")
    @ApiOperation(value = "查询业务关联就诊人", httpMethod = "POST")
    Result<PatientProfileCommonVO> getBusinessPatientProfileInfo(@RequestBody PatientProfileBusinessDTO dto);

    @PostMapping("/inner/patient/listPatientProfileInfo")
    @ApiOperation(value = "批量查询关联就诊人接口", httpMethod = "POST")
    public Result<List<PatientProfileCommonVO>> listPatientProfileInfo(@RequestBody List<Long> patientProfileIds);

}
