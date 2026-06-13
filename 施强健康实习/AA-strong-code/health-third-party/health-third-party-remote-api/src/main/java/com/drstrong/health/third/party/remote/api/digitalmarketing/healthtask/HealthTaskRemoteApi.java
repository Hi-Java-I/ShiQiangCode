package com.drstrong.health.third.party.remote.api.digitalmarketing.healthtask;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.request.BuildThirdPartyUrlRequest;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.response.BuildThirdPartyUrlResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @Author Zan
 * @Create 2025/4/7 19:43
 * @ClassName: HealthTaskRemoteApi
 * @Description : 健康三方内部接口
 */
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/inner/healthtask")
@Api("健康三方内部接口")
public interface HealthTaskRemoteApi {

    @PostMapping("/buildThirdPartyBacklogUrl")
    @ApiOperation(value = "拼接三方免登录URL")
    Result<BuildThirdPartyUrlResponse> buildThirdPartyUrl(@RequestBody BuildThirdPartyUrlRequest request) throws Exception;
}
