package com.drstrong.health.third.party.remote.api.letao;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.letao.request.SubmitChangeApprovalRequest;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author liuqiuyi
 * @date 2025/10/16 16:47
 */
@Api(tags = "乐桃 OA API")
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/inner/letao/oa")
public interface LeTaoOaRemoteApi {

    @ApiOperation(value = "提交合作周期变更申请", notes = "提交合作周期变更申请", httpMethod = "POST")
    @PostMapping("/submit-change-approval")
    Result<String> submitChangeApproval(@RequestBody SubmitChangeApprovalRequest submitChangeApprovalRequest);
}
