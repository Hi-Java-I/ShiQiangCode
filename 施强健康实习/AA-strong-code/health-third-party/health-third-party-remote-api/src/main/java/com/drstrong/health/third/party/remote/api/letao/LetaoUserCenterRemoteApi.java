package com.drstrong.health.third.party.remote.api.letao;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.letao.response.LetaoUserInfoResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/19 14:43
 */
@Api(tags = "乐桃API")
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/inner/letao/api/usercenter")
public interface LetaoUserCenterRemoteApi {

    @ApiOperation(value = "根据token获取用户id", notes = "根据token获取用户id", httpMethod = "GET")
    @GetMapping("/inner/free/login/getUserIdByToken")
    Result<LetaoUserInfoResponse> getUserIdByToken(@RequestParam("token") String token);

}
