package com.drstrong.health.third.party.followup.remote;

import cn.strong.common.base.Result;
import com.drstrong.health.common.response.hospital.followup.PatientFollowupPlanDetailInfoResponse;
import com.drstrong.health.third.party.config.RouteFeignHeaderConfig;
import com.drstrong.health.third.party.model.followup.request.HospitalFollowupPlanCardRequest;
import com.drstrong.health.third.party.model.followup.request.HospitalFollowupPlanDetailCompleteRequest;
import com.drstrong.health.third.party.model.followup.request.HospitalFollowupStatusRequest;
import com.drstrong.health.third.party.model.followup.request.HospitalFollowupWorkOrderRequest;
import com.drstrong.health.third.party.model.followup.response.HospitalFollowupWorkOrderResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;

/**
 * 随访项目API
 *
 * @author ：xck
 * @version ：1.0.0
 * @date ：Created in 16:42 2025/06/24
 * @description ：随访项目API
 */
@FeignClient(name = "strong-hospital-followup",path = "/inner", url = "${feign.url.hospital.followup:}", configuration = RouteFeignHeaderConfig.class)
public interface HospitalFollowupRemoteApi {

    @PostMapping("/patient-followup-plan/getPlanDetailListByPlannedExecutionTime")
    Result<List<HospitalFollowupWorkOrderResponse>> getPlanDetailListByPlannedExecutionTime(@RequestBody @Valid HospitalFollowupWorkOrderRequest request);

    @PostMapping("/patient-followup-plan/getPlanDetailByIdAndStatus")
    Result<HospitalFollowupWorkOrderResponse> getPlanDetailByIdAndStatus(@RequestBody HospitalFollowupStatusRequest request);

    @GetMapping("/patient-followup-plan/getPlanDetailById")
    Result<HospitalFollowupWorkOrderResponse> getPlanDetailById(@RequestParam("id") Long id);

    @PostMapping("/patient-followup-plan/getPlanDetailListForPlanCard")
    Result<List<HospitalFollowupWorkOrderResponse>> getPlanDetailListForPlanCard(@RequestBody @Valid HospitalFollowupPlanCardRequest request);

    @PostMapping("/patient-followup-plan/multiCompletePlanDetailByPatientInpInfos")
    Result<Boolean> multiCompletePlanDetailByPatientInpInfos(@RequestBody @Valid HospitalFollowupPlanDetailCompleteRequest request);

    @GetMapping("/patient-followup-plan/getPatientPlanDetail")
    Result<PatientFollowupPlanDetailInfoResponse> getPatientPlanDetail(@RequestParam("patientfollowPlanDetailId") Long patientfollowPlanDetailId);
}
