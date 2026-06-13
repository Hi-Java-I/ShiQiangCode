package com.drstrong.health.user.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.cooperationhospital.CooperationHospitalInfoDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.SendAppNoticeReq;
import com.drstrong.health.user.vo.ProjectInfoVO;
import com.drstrong.health.common.response.doctor.DoctorTeamDetailResponse;
import com.drstrong.health.user.vo.ProjectInfoVO;
import com.drstrong.health.user.vo.ResponseVO;
import com.drstrong.health.user.vo.survery.SurveyCommonVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = ServiceNameConstants.DOCTOR)
public interface IDoctorFeignClient {
    @PostMapping("/inner/login/logout")
    String logout(@RequestParam("doctorId") Long doctorId);

    @RequestMapping("inner/doctor/ifAuthorizeSign")
    ResponseVO<Boolean> ifAuthorizeSign(@RequestParam("doctorId") Long doctorId);

    @RequestMapping("inner/doctor/isBindBankCard")
    ResponseVO<Boolean> isBindBankCard(@RequestParam("doctorId") Long doctorId);

    /**
     * 随访量表
     */
    @GetMapping("/inner/survey/card")
    ResponseVO<SurveyCommonVO> surveyCard(@RequestParam("id") Long id);

    /**
     * 发送医生加入项目通知
     *
     * @param sendAppNoticeReq
     * @return
     */
    @PostMapping("/app/noticeBoard/saveProjectNotice")
    Result<Void> saveProjectNotice(@RequestBody SendAppNoticeReq sendAppNoticeReq);

    /**
     * 根据医院ID获取合作医院信息
     * @param hospitalId 合作医院ID
     * @return  合作医院信息
     */
    @GetMapping("/inner/cooperation/hospital/getCooperationHospital")
    Result<CooperationHospitalInfoDTO> getCooperationHospitalByHospitalId(@RequestParam("hospitalId") Long hospitalId);

    @GetMapping("/inner/cooperation/hospital/getCooperationDepartment")
    Result<CooperationHospitalInfoDTO> getCooperationDepartmentByHospitalIdAndDepartId(@RequestParam("hospitalId") Long hospitalId, @RequestParam("departmentId") Long departmentId);

    @PostMapping("/inner/team/listTeamInfos")
    Result<List<DoctorTeamDetailResponse>> listTeamInfos(@RequestBody List<Long> teamIds);

    @PostMapping("inner/doctor/getProjectInfo")
    Result<List<ProjectInfoVO>> getProjectInfo(@RequestParam("ucUserId") Long ucUserId, @RequestParam("role") Integer role);

    /**
     * 查询所有的量表关联的科室ID
     */
    @GetMapping("/inner/survey/findAllSurveyDepartmentIds")
    Result<List<Integer>> findAllSurveyDepartmentIds();
}
