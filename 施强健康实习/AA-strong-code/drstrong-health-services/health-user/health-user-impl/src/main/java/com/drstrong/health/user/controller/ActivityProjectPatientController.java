package com.drstrong.health.user.controller;

import com.drstrong.health.common.dto.ClimactericDoctorJoin;
import com.drstrong.health.common.dto.ProjectPatientInfoDTO;
import com.drstrong.health.common.dto.activity.ActivityProjectPatientDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.activityGroup.ActivityProjectDoctorInfoVO;
import com.drstrong.health.user.api.ActivityProjectPatientFacade;
import com.drstrong.health.user.dto.request.DoctorJoinRequest;
import com.drstrong.health.user.dto.request.activity.ActivityJoinRequest;
import com.drstrong.health.user.dto.request.activity.SearchProjectPatientListReq;
import com.drstrong.health.user.dto.response.DoctorJoinProjectInfoDTO;
import com.drstrong.health.user.dto.response.DoctorProjectPatientVO;
import com.drstrong.health.user.dto.response.ObservationDoctorJoinResponse;
import com.drstrong.health.user.dto.response.activity.ActivityJoinResponse;
import com.drstrong.health.user.service.activity.IActivityProjectPatientService;
import com.drstrong.health.user.service.doctor.IProjectPatientInfoService;
import com.drstrong.health.user.vo.UserJoinProjectInfoVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/activityProject")
public class ActivityProjectPatientController implements ActivityProjectPatientFacade {

    @Resource
    private IActivityProjectPatientService activityProjectPatientService;
    @Resource
    private IProjectPatientInfoService projectPatientInfoService;

    /**
     * 查询医生是否入组临观
     */
    @GetMapping("/observation/doctorJoin")
    public Result<ObservationDoctorJoinResponse> getObservationDoctorJoin(@RequestParam("ucDoctorId") Long ucDoctorId) {

        return Result.success(activityProjectPatientService.getObservationDoctorJoin(ucDoctorId));
    }
    /**
     * 查询医生是否入组更年期
     */
    @GetMapping("/climacteric/doctorJoin")
    public Result<ClimactericDoctorJoin> getClimactericDoctorJoin(@RequestParam("ucDoctorId") Long ucDoctorId) {
        return Result.success(activityProjectPatientService.getClimactericDoctorJoin(ucDoctorId));
    }

    /**
     * 查询医生是否入组临观
     */
    @GetMapping("/getCurrentTimestamp")
    public Result<Long> getCurrentTimestamp() {

        return Result.success(System.currentTimeMillis());
    }

    /**
     * 获取医生绑定患者中加入该项目的患者列表
     *
     * @param searchProjectPatientListReq
     * @return
     */
    @PostMapping("/searchPatientList")
    public Result<PageResult<DoctorProjectPatientVO>> searchProjectPatientList(@RequestBody @Validated SearchProjectPatientListReq searchProjectPatientListReq) {
        return Result.success(activityProjectPatientService.searchProjectPatientList(searchProjectPatientListReq));
    }

    /**
     * 获取医生或者患者加入项目列表
     *
     * @param activityJoinRequest
     * @return
     */
    @Override
    @PostMapping("/joinProjectDoctorAndPatient")
    public Result<List<ActivityJoinResponse>> joinProjectDoctorAndPatient(@RequestBody ActivityJoinRequest activityJoinRequest) {
        return activityProjectPatientService.joinProjectDoctorAndPatientInfo(activityJoinRequest);
    }
    @Override
    @PostMapping("/PatientPoolAndShareCase")
    public Result<ProjectPatientInfoDTO> PatientPoolAndShareCase(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucpatientId) {
        return Result.success(projectPatientInfoService.getPatientPool(ucDoctorId,ucpatientId));
    }

    @Override
    public Result<List<ProjectPatientInfoDTO>> patientPoolInfo(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId,
                                                         @RequestParam("projectId") Long projectId, @RequestParam("bindStatus") Integer bindStatus) {
        return Result.success(projectPatientInfoService.patientPoolInfo(ucDoctorId, ucPatientId, projectId, bindStatus));
    }

    @Override
    @PostMapping("/doctor/projectInfo")
    public Result<DoctorJoinProjectInfoDTO> queryDoctorJoinProjectInfo(DoctorJoinRequest doctorJoinRequest) {
        return Result.success(activityProjectPatientService.queryDoctorJoinProjectInfo(doctorJoinRequest));
    }

    @Override
    @PostMapping("/mindBodyBindDoctor")
    public Result<Void> mindBodyBindDoctor(@RequestBody ActivityJoinRequest activityJoinRequest) {
        return activityProjectPatientService.mindBodyBindDoctor(activityJoinRequest);
    }

    @Override
    @PostMapping("/doctorInfos")
    public Result<ActivityProjectDoctorInfoVO> projectDoctorInfos(ActivityProjectPatientDTO request) {
        return Result.success(activityProjectPatientService.projectDoctorInfos(request));
    }

    /**
     * 获取医患项目标签信息
     *
     * @param ucIdList
     * @return
     */
    @Override
    @PostMapping("/getDoctorPatientProjectLabelInfo")
    public Result<Map<Long, Map<Long, UserJoinProjectInfoVO>>> getDoctorPatientProjectLabelInfo(@RequestBody Map<Long, List<Long>> ucIdList) {
        return Result.success(activityProjectPatientService.getDoctorPatientProjectLabelInfo(ucIdList));
    }

    @Override
    @GetMapping("/getProjectIdByUcDoctorId")
    public Result<List<Long>> getProjectIdByUcDoctorId(Long ucDoctorId) {
        return Result.success(activityProjectPatientService.getProjectIdByUcDoctorId(ucDoctorId));
    }
}
