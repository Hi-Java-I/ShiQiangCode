package com.drstrong.health.third.party.followup.remote;

import cn.strong.common.base.Result;
import com.drstrong.health.common.request.followup.FollowupOrgConfigRequest;
import com.drstrong.health.common.response.hospital.followup.FollowupOrgConfigResponse;
import com.drstrong.health.third.party.model.followup.request.OrgConfigRequest;
import com.drstrong.health.third.party.model.followup.response.AdminUserResponse;
import com.drstrong.health.third.party.model.followup.response.OrgConfigByValueResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2025/7/1 16:26
 */
@FeignClient(name = "strong-hospital-infohub",path = "/inner/hospital", url = "${feign.url.hospital.infohub:}")
public interface HospitalInfohubRemoteApi {

    @PostMapping("/orgConfig/getOrgConfig")
    Result<List<FollowupOrgConfigResponse>> getOrgConfig(@RequestBody FollowupOrgConfigRequest request);
    @GetMapping("/orgConfig/by-org")
    Result<AdminUserResponse> getAdminUserByOrg(@RequestParam("orgId") Long orgId);
}
