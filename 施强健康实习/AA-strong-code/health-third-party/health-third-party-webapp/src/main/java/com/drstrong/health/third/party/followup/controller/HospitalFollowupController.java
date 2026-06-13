package com.drstrong.health.third.party.followup.controller;

import cn.strong.common.base.Result;
import com.drstrong.health.common.request.followup.FollowupOrgConfigRequest;
import com.drstrong.health.common.response.hospital.followup.FollowupOrgConfigResponse;
import com.drstrong.health.common.response.hospital.followup.PatientFollowupPlanDetailInfoResponse;
import com.drstrong.health.third.party.followup.remote.HospitalFollowupRemoteApi;
import com.drstrong.health.third.party.followup.service.IHospitalFollowupService;
import com.drstrong.health.third.party.model.followup.request.*;
import com.drstrong.health.third.party.model.followup.response.AdminUserResponse;
import com.drstrong.health.third.party.model.followup.response.HospitalFollowupWorkOrderResponse;
import com.drstrong.health.third.party.model.followup.response.OrgConfigByValueResponse;
import com.drstrong.health.third.party.remote.api.followup.HospitalFollowupPlanRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @ClassName HospitalFollowupController
 * @Description
 * @Author xuchenkang
 * @Date 2025/6/24 20:20
 */
@RestController
@RequestMapping("/inner")
@Slf4j
public class HospitalFollowupController implements HospitalFollowupPlanRemoteApi {

    @Resource
    private IHospitalFollowupService hospitalFollowupService;

    @Override
    @PostMapping("/followup/getPlanDetailListByPlannedExecutionTime")
    public Result<List<HospitalFollowupWorkOrderResponse>> getPlanDetailListByPlannedExecutionTime(@RequestBody @Valid HospitalFollowupWorkOrderRequest request){
        return hospitalFollowupService.getPlanDetailListByPlannedExecutionTime(request);
    }

    @Override
    @PostMapping("/followup/getPlanDetailByIdAndStatus")
    public Result<HospitalFollowupWorkOrderResponse> getPlanDetailByIdAndStatus(HospitalFollowupStatusRequest request) {
        return hospitalFollowupService.getPlanDetailByIdAndStatus(request);
    }

    @Override
    public Result<List<FollowupOrgConfigResponse>> getOrgConfig(FollowupOrgConfigRequest request) {
        return hospitalFollowupService.getOrgConfig(request);
    }

    @Override
    public Result<OrgConfigByValueResponse> getOrgConfigByValue(OrgConfigRequest request) {
        return null;
    }

    @Override
    @GetMapping("/followup/by-org")
    public Result<AdminUserResponse> getAdminUserByOrg(@RequestParam("orgId") Long orgId) {
        return hospitalFollowupService.getAdminUserByOrg(orgId);
    }

    @Override
    @GetMapping("/followup/getPlanDetailById")
    public Result<HospitalFollowupWorkOrderResponse> getPlanDetailById(Long id) {
        return hospitalFollowupService.getPlanDetailById(id);
    }

    @Override
    @PostMapping("/followup/getPlanDetailListForPlanCard")
    public Result<List<HospitalFollowupWorkOrderResponse>> getPlanDetailListForPlanCard(HospitalFollowupPlanCardRequest request) {
        return hospitalFollowupService.getPlanDetailListForPlanCard(request);
    }

    @Override
    @PostMapping("/followup/multiCompletePlanDetailByPatientInpInfos")
    public Result<Boolean> multiCompletePlanDetailByPatientInpInfos(HospitalFollowupPlanDetailCompleteRequest request) {
        return hospitalFollowupService.multiCompletePlanDetailByPatientInpInfos(request);
    }

    @Override
    @GetMapping({"/patient-followup-plan/getPatientPlanDetail"})
    public Result<PatientFollowupPlanDetailInfoResponse> getPatientPlanDetail(Long patientfollowPlanDetailId) {
        return hospitalFollowupService.getPatientPlanDetail(patientfollowPlanDetailId);
    }
}
