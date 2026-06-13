package com.drstrong.health.third.party.remote.api.followup;

import cn.strong.common.base.Result;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.request.followup.FollowupOrgConfigRequest;
import com.drstrong.health.common.response.hospital.followup.FollowupOrgConfigResponse;
import com.drstrong.health.common.response.hospital.followup.PatientFollowupPlanDetailInfoResponse;
import com.drstrong.health.third.party.model.followup.request.*;
import com.drstrong.health.third.party.model.followup.response.AdminUserResponse;
import com.drstrong.health.third.party.model.followup.response.HospitalFollowupWorkOrderResponse;
import com.drstrong.health.third.party.model.followup.response.OrgConfigByValueResponse;
import io.swagger.annotations.Api;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;

/**
 * @ClassName HospitalFollowupApi
 * @Description
 * @Author xuchenkang
 * @Date 2025/6/24 20:51
 */
@Api(tags = "调用三方合作医院随访接口")
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/inner")
public interface HospitalFollowupPlanRemoteApi {

    @PostMapping("/followup/getPlanDetailListByPlannedExecutionTime")
    Result<List<HospitalFollowupWorkOrderResponse>> getPlanDetailListByPlannedExecutionTime(@RequestBody @Valid HospitalFollowupWorkOrderRequest request);

    @PostMapping("/followup/getPlanDetailByIdAndStatus")
    Result<HospitalFollowupWorkOrderResponse> getPlanDetailByIdAndStatus(@RequestBody HospitalFollowupStatusRequest request);

    @PostMapping("/followup/getOrgConfig")
    Result<List<FollowupOrgConfigResponse>> getOrgConfig(@RequestBody FollowupOrgConfigRequest request);

    @GetMapping("/followup/by-org")
    Result<AdminUserResponse> getAdminUserByOrg(@RequestParam("orgId") Long orgId);

    @PostMapping("/followup/getOrgConfigByValue")
    Result<OrgConfigByValueResponse> getOrgConfigByValue(OrgConfigRequest request);

    @GetMapping("/followup/getPlanDetailById")
    Result<HospitalFollowupWorkOrderResponse> getPlanDetailById(@RequestParam("id") Long id);

    @PostMapping("/followup/getPlanDetailListForPlanCard")
    Result<List<HospitalFollowupWorkOrderResponse>> getPlanDetailListForPlanCard(@RequestBody @Valid HospitalFollowupPlanCardRequest request);

    @PostMapping("/followup/multiCompletePlanDetailByPatientInpInfos")
    Result<Boolean> multiCompletePlanDetailByPatientInpInfos(@RequestBody @Valid HospitalFollowupPlanDetailCompleteRequest request);

    @GetMapping("/patient-followup-plan/getPatientPlanDetail")
    Result<PatientFollowupPlanDetailInfoResponse> getPatientPlanDetail(@RequestParam("patientfollowPlanDetailId") Long patientfollowPlanDetailId);
}
