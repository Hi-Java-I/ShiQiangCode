package com.drstrong.health.third.party.followup.service;

import cn.strong.common.base.Result;
import com.drstrong.health.common.request.followup.FollowupOrgConfigRequest;
import com.drstrong.health.common.response.hospital.followup.FollowupOrgConfigResponse;
import com.drstrong.health.common.response.hospital.followup.PatientFollowupPlanDetailInfoResponse;
import com.drstrong.health.third.party.model.followup.request.*;
import com.drstrong.health.third.party.model.followup.response.AdminUserResponse;
import com.drstrong.health.third.party.model.followup.response.HospitalFollowupWorkOrderResponse;
import com.drstrong.health.third.party.model.followup.response.OrgConfigByValueResponse;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @ClassName IHospitalFollowupService
 * @Description
 * @Author xuchenkang
 * @Date 2025/6/24 20:30
 */
public interface IHospitalFollowupService {

    Result<List<HospitalFollowupWorkOrderResponse>> getPlanDetailListByPlannedExecutionTime(HospitalFollowupWorkOrderRequest request);

    Result<HospitalFollowupWorkOrderResponse> getPlanDetailByIdAndStatus(HospitalFollowupStatusRequest request);

    Result<List<FollowupOrgConfigResponse>> getOrgConfig(FollowupOrgConfigRequest request);

    Result<AdminUserResponse> getAdminUserByOrg(@RequestParam("orgId") Long orgId);


    Result<HospitalFollowupWorkOrderResponse> getPlanDetailById(Long id);

    Result<List<HospitalFollowupWorkOrderResponse>> getPlanDetailListForPlanCard(HospitalFollowupPlanCardRequest request);

    Result<Boolean> multiCompletePlanDetailByPatientInpInfos(HospitalFollowupPlanDetailCompleteRequest request);

    Result<PatientFollowupPlanDetailInfoResponse> getPatientPlanDetail(Long patientfollowPlanDetailId);
}
