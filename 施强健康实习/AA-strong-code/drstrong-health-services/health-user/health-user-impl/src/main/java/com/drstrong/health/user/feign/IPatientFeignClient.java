package com.drstrong.health.user.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.patient.*;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.patient.PatientProfileSaveOrUpdateMqMsg;
import com.drstrong.health.common.request.QueryDoctorRequest;
import com.drstrong.health.common.request.QueryPatientBacklogReq;
import com.drstrong.health.common.response.RecommendDoctorResponse;
import com.drstrong.health.common.response.doctorassistant.PatientBacklogVO;
import com.drstrong.health.common.vo.TemplateMessageVO;
import com.drstrong.health.common.vo.fullcourseservices.FullCourseRecordResponse;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.user.dto.request.BindDoctorRequest;
import com.drstrong.health.user.vo.patient.BindDoctorVO;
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

@FeignClient(name = ServiceNameConstants.PATIENT)
public interface IPatientFeignClient {
    @GetMapping("inner/patient/bind-cache")
    void addCache(@RequestParam("unionId") String unionId, @RequestParam("doctorId") Long doctorId, @RequestParam("source") Integer source);

    @PostMapping("inner/patient/record-bind-cache")
    void recordCash(@RequestBody BindDoctorVO bindDoctorVO);

    @GetMapping("inner/patient/record-effective-scan-cache")
    void recordEffectiveScanCash(@RequestParam("unionId") String unionId);

    @GetMapping("inner/patient/bind-source-cache")
    void addBindSourceCache(@RequestParam("ucUserId") Long ucUserId, @RequestParam("doctorId") Long doctorId, @RequestParam("source") Integer source);

    @PostMapping("inner/patient/record-bind-source-cache")
    void recordBindSourceCache(@RequestBody BindDoctorVO bindDoctorVO);

    @PostMapping("inner/patient/bind-doctor")
    void bindDoctor(@RequestBody BindDoctorVO bindDoctorVO);

    @PostMapping("/patient/fullCourseServices/getByUcPatientIdList")
    Result<List<FullCourseRecordResponse>> getByUcPatientIdList(@RequestBody List<Long> ucPatientIdList);

    @PostMapping("/inner/patient/bindDoctorWithSource")
    Result<String> bindDoctorWithSource(@RequestBody BindDoctorRequest BindDoctorRequest);

    @PostMapping(value = "/inner/pushNew")
    ResponseVO<Boolean> sendMessageNew(@RequestBody TemplateMessageVO messageVo);

    @PostMapping("inner/patient/menopause/doctor/page")
    @ApiOperation(value = "更年期项目推荐医生", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    Result<RecommendDoctorResponse> getMenopauseDoctorList(@RequestBody QueryDoctorRequest param);

    /**
     * 查询患者待办列表
     *
     * @param queryPatientBacklogReq
     * @return
     */
    @PostMapping("/inner/patient/backlog/queryPatientBacklogList")
    Result<List<PatientBacklogVO>> queryPatientBacklogList(@RequestBody QueryPatientBacklogReq queryPatientBacklogReq);

    @PostMapping("/inner/patient/initPatientProfile")
    @ApiOperation(value = "初始化本人就诊人", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    Result<Void> initPatientProfile(@RequestBody PatientProfileSaveOrUpdateMqMsg msg);

    @PostMapping("/inner/patient/patientProfile/synSelf")
    @ApiOperation(value = "患者信息变更同步到本人就诊人", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    Result<Void> synPatientToProfileSelf(@RequestBody PatientProfileCommonDTO dto);

    @PostMapping("/inner/patient/listPatientProfileInfoByUcPatientIds")
    @ApiOperation(value = "批量查询关系为本人的就诊人信息", httpMethod = "POST")
    Result<List<PatientProfileCommonVO>> listPatientProfileInfoByUcPatientIds(@RequestBody List<Long> ucPatientIds);

    @PostMapping("/inner/patient/listPatientProfileInfo")
    @ApiOperation(value = "批量查询关联就诊人接口", httpMethod = "POST")
    Result<List<PatientProfileCommonVO>> listPatientProfileInfo(@RequestBody List<Long> patientProfileIds);

    @PostMapping("/inner/patient/getBusinessPatientProfileInfo")
    @ApiOperation(value = "后端查询业务关联就诊人", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    Result<PatientProfileCommonVO> getBusinessPatientProfileInfo(@RequestBody PatientProfileBusinessDTO dto);

    @PostMapping("/patientProfile/listBusinessPatientProfile")
    @ApiOperation(value = "查询业务关联就诊人列表", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    Result<List<PatientProfileCommonVO>> listBusinessPatientProfile(@RequestBody PatientProfileBusinessListDTO dto);

    @PostMapping("/inner/patient/listPatientProfileCommon/batch")
    @ApiOperation(value = "批量查询就诊人列表公共方法", httpMethod = "POST")
    Result<List<PatientProfileCommonVO>> listPatientProfileCommonBatch(PatientProfileListCommonDTO dto);

    @PostMapping("/inner/patient/searchPatientProfileIds")
    @ApiOperation(value = "搜索就诊人：不区分禁用状态", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    Result<List<Long>> searchPatientProfileIds(@RequestBody PatientProfileSearchDTO dto);
}
