package com.naiterui.ehp.bs.patient.feign;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.request.cooperation.DoctorCooperationInfoRequest;
import com.drstrong.health.common.response.cooperation.DoctorCooperationInfoResponse;
import com.drstrong.health.common.request.cooperation.DoctorCooperationInfoRequest;
import com.drstrong.health.common.response.cooperation.CooperationHospitalDoctorInfoResponse;
import com.drstrong.health.common.response.cooperation.DoctorCooperationInfoResponse;
import com.drstrong.health.common.response.doctor.DoctorTeamDetailResponse;
import com.drstrong.health.common.response.doctor.DoctorTeamMemberResponse;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.patient.vo.scale.DoctorSurveyVO;
import com.naiterui.ehp.bs.patient.vo.team.DrTeamVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import com.naiterui.ehp.bs.patient.vo.scale.SurveyResultVO;
import com.naiterui.ehp.bs.patient.vo.scale.SurveySendVO;
import com.naiterui.ehp.bs.patient.vo.survey.SurveyDetailVO;
import com.naiterui.ehp.bs.patient.vo.survey.SurveySendDetailVO;

import java.util.List;
import java.util.Map;

/**
 * @author gaoliangliang
 * @date 2019-06-24 14:57
 * @since 1.0.0
 */
//@FeignClient(name = "health-doctor", url = "${ehp.domain.ad}", configuration = FeignConfiguration.class)
@FeignClient(name = "health-doctor", configuration = FeignConfiguration.class)
public interface DoctorFeignClient {

    @PostMapping("inner/survey/result")
    SurveyResultVO surveyResult(@RequestParam(name = "recordId") Long recordId);

    @PostMapping("inner/survey/info")
    SurveySendVO surveyInfo(@RequestParam(name = "recordId") Long recordId);
    
    @GetMapping("inner/survey/detail")
    SurveyDetailVO surveyDetail(@RequestParam(name = "surveyId") Long surveyId);
    
    @GetMapping("inner/survey/sendDetail")
    SurveySendDetailVO surveySendDetail(@RequestParam(name = "surveySendId") Long surveySendId);
    
    @PostMapping("inner/survey/followUpNotice")
    void surveyFollowUpNotice(@RequestParam(name = "surveySendId") Long surveySendId);

    @GetMapping("inner/survey/getDoctorSurveyListByDoctorId")
    List<DoctorSurveyVO> getDoctorSurveyListByDoctorId(@RequestParam(name = "doctorId") Long doctorId);

    /**
     * 医生锦旗开关和评价模块开关： key: pennant  evaluation
     *
     * @param ucDoctorId
     * @return
     */
    @GetMapping("/inner/doctor/switch/evaluation/status")
    ResponseVO<Map<String, Integer>> getEvaluationAndPennantSwitchStatus(@RequestParam("ucDoctorId") Long ucDoctorId);

    @GetMapping("inner/team/patientExistDoctorTeam")
    Boolean existDoctorTeam(@RequestParam(name = "ucPatientId") Long ucPatientId);

    @GetMapping("inner/team/getTeamName/by-id")
    String getTeamNameById(@RequestParam(name = "teamId") Long teamId);

    @PostMapping("inner/team/patientJoinDoctorTeam")
    void patientJoinDoctorTeam(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("teamId") Long teamId);

    @GetMapping("inner/team/getTeamSpreadCode")
    String getTeamSpreadCode(@RequestParam("teamId") Long teamId, @RequestParam("doctorId") Long doctorId);

    @ApiOperation(value = "查询医生是否配置量表", httpMethod = "GET")
    @GetMapping("/inner/survey/checkDoctorSurveyByDoctorId")
    Boolean checkDoctorSurveyByDoctorId(@RequestParam("doctorId") Long doctorId);

    @PostMapping("inner/cooperation/hospital/getCooperationInfoByDoctorIds")
    Map<Long, List<DoctorCooperationInfoResponse>> getCooperationInfoByDoctorIds(@RequestBody DoctorCooperationInfoRequest doctorCooperationInfoRequest);

    @ApiOperation(value = "查询医生是否合作医院医生", httpMethod = "POST")
    @PostMapping("/inner/cooperation/hospital/getCooperationHospitalDoctorInfoByDoctorIds")
    List<CooperationHospitalDoctorInfoResponse> getCooperationHospitalDoctorInfoByDoctorIds(@RequestBody DoctorCooperationInfoRequest doctorCooperationInfoRequest);

    @GetMapping("im/delete")
    void deletePatient(@RequestParam("doctorId") Long doctorId, @RequestParam("patientId") Long patientId);

    @GetMapping("im/recover")
    ResponseVO<Void> recoverPatient(@RequestParam("doctorId") Long doctorId, @RequestParam("patientIds") String patientIds);

    @GetMapping("/inner/team/listTeamMemberByTeamId")
    List<DoctorTeamMemberResponse> listTeamMemberByTeamId(@RequestParam("teamId") Long teamId);

    @GetMapping("/inner/team/getTeamByTeamId")
    DoctorTeamDetailResponse getTeamByTeamId(@RequestParam("teamId") Long teamId);

    @GetMapping("/inner/doctor/queryDoctorConsultGuideContent-to-list")
    @ApiOperation("查询医生图文咨询文案内容")
    List<String> queryDoctorConsultGuideContent(@RequestParam(value = "doctorId", required = false) Long doctorId,
                                                  @RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId);
}
