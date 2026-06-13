package com.drstrong.health.cure.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.doctor.DrOutpatientInfoListDTO;
import com.drstrong.health.common.dto.survey.BatchSurveySendDTO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.DoctorHospitalMappingRequest;
import com.drstrong.health.common.request.DoctorRequest;
import com.drstrong.health.common.vo.DrOutpatientInfoVO;
import com.drstrong.health.common.vo.doctor.*;
import com.drstrong.health.cure.vo.old.PatientRemarkNameVO;
import com.drstrong.health.message.mq.request.NoticePushMqRequest;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;

@FeignClient(name = ServiceNameConstants.DOCTOR)
public interface DoctorFeign {
    /**
     * 根据用户中心id获取医生的患者的备注名
     *
     * @param ucDoctorId
     * @param ucPatientIds
     * @return
     */
    @PostMapping("/inner/doctor/patient/remark/info")
    CommonResponse<List<PatientRemarkNameVO>> getDoctorPatientRemarkInfo(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestBody List<Long> ucPatientIds);


    @ApiOperation(value = "批量发送随访量表", httpMethod = "POST")
    @PostMapping("/inner/survey//batch/send")
    Result<BatchSurveySendDTO> batchSendSurvey(@RequestBody  BatchSurveySendDTO batchSurveySendDTO);

    @ApiOperation(value = "获取医生设置的量表", httpMethod = "GET")
    @GetMapping("/inner/survey/getDoctorSurveyListByDoctorIdV2")
    Result<List<DoctorSurveyVO>> getDoctorSurveyListByDoctorIdV2(@RequestParam("doctorId") Long doctorId
            , @RequestParam(value = "defaultType",required = false,defaultValue = "0") Integer defaultType
            , @RequestParam(value = "defaultValue",required = false) Integer defaultValue
            , @RequestParam(value = "onlyFirstCure",required = false) Integer onlyFirstCure) ;

    @PostMapping(value = "/inner/notify/doctor/system/batchSend")
    Result<Void> batchSendDoctorNotice(@RequestBody List<NoticePushMqRequest> noticePushMqRequest);

    @GetMapping("/user/isOpenReserve")
    Result<Boolean> isOpenReserve(@RequestParam("doctorId") Long doctorId);


//    @GetMapping("/inner/doctor/getDoctorHospitalSetting")
//    Result<DoctorHospitalNumberSourceVO> queryHospitalNumberSourceSetting(@RequestParam(value = "ucDoctorId",required = false) Long ucDoctorId, @RequestParam(value = "doctorId",required = false) Long doctorId);

    @GetMapping("/inner/doctor/getDoctorHospitalSettingByHospitalId")
    Result<DoctorHospitalNumberSourceVO> queryHospitalNumberSourceSettingByHospitalId(@RequestParam(value = "hospitalId") Long hospitalId);

    @GetMapping("/inner/doctor/getCooperationDepartment")
    @ApiOperation("根据医院ID和医生ID 获取合作医院科室信息")
    Result<CooperationHospitalVO> queryCooperationHospitalDepartment(@RequestParam(value = "hospitalId") Long hospitalId, @RequestParam(value = "doctorId") Long doctorId);

//    @GetMapping("/inner/doctor/getCooperationDoctor")
//    @ApiOperation("根据医生ID获取医院的医生ID")
//    Result<String> queryHospitalDoctorId(@RequestParam(value = "ucDoctorId",required = false) Long ucDoctorId, @RequestParam(value = "doctorId",required = false) Long doctorId);

    @GetMapping("/inner/doctor/getCooperationDoctor/hospitalId")
    @ApiOperation("根据医生ID获取医院的医生ID")
    Result<String> queryHospitalDoctorIdByHospitalId(@RequestParam(value = "ucDoctorId",required = false) Long ucDoctorId, @RequestParam(value = "doctorId",required = false) Long doctorId, @RequestParam(value = "hospitalId",required = false) Long hospitalId);

    @GetMapping("/inner/doctor/getCooperationDepartmentList")
    @ApiOperation("根据医院ID获取合作医院科室信息")
    Result<List<CooperationHospitalVO>> queryCooperationDepartmentList(@RequestParam(value = "hospitalId") Long hospitalId);

    @GetMapping("/inner/doctor/getCooperationDoctorList")
    @ApiOperation("根据医院ID和科室id获取合作医院医生信息")
    Result<List<CooperationDoctorlVO>> queryCooperationDoctorList(@RequestParam(value = "hospitalId") Long hospitalId, @RequestParam(value = "departmentId") Long departmentId);

    @PostMapping("/inner/doctor/page")
    @ApiOperation(value = "查询医生信息")
    Result<PageResult<DoctorCommonVO>> queryDoctorPage(@RequestBody @Valid DoctorRequest doctorRequest);

    @PostMapping("/inner/doctor/hospitalMapping")
    @ApiOperation(value = "查询金华医院映射信息")
    Result<List<DoctorHospitalMappingVO>> queryDoctorHospitalMapping(@RequestBody DoctorHospitalMappingRequest doctorRequest);

    @GetMapping("/inner/doctor/getHospitalName")
    @ApiOperation("根据医院ID获取医院名字,NAME")
    Result<String> getHospitalNameById(@RequestParam("hospitalId") Long hospitalId);

    @GetMapping("/inner/doctor/getDoctorHospitalSettingByBranchId")
    Result<DoctorHospitalNumberSourceVO> queryHospitalInfoByBranchHospId(@RequestParam(value = "branchHospitalId") String branchHospitalId);

    @PostMapping("/inner/doctor/drOutpatient/list")
    Result<List<DrOutpatientInfoVO>> commonListOutpatientInfo(@RequestBody DrOutpatientInfoListDTO dto);

    @GetMapping("/inner/doctor/queryDoctorConsultGuideContent")
    @ApiOperation("查询医生图文咨询文案内容")
    Result<String> queryDoctorConsultGuideContent(@RequestParam(value = "doctorId", required = false) Long doctorId,
                                                  @RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId);

    @GetMapping("/inner/doctor/queryDoctorPhoneConsultGuideContent")
    @ApiOperation("查询医生电话咨询文案内容")
    Result<String> queryDoctorPhoneConsultGuideContent(@RequestParam(value = "doctorId", required = false) Long doctorId,
                                                       @RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId);

    @GetMapping("/inner/doctor/queryDoctorVideoConsultGuideContent")
    @ApiOperation("查询医生视频咨询文案内容")
    Result<String> queryDoctorVideoConsultGuideContent(@RequestParam(value = "doctorId", required = false) Long doctorId,
                                                       @RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId);
}
