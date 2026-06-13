package com.drstrong.health.uaa.api;

import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.uaa.constants.ServiceConstant;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@ApiModel("会话API")
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "uaa/session")
public interface SessionFacade {

    /**
     * 支付feign请求头丢失，临时解决方案，后续删除
     * @param accountType
     * @param sessionKey
     * @param token
     * @return
     */
    @PostMapping(value = "/get-session-value")
    @ApiOperation(value = "根据Key获取会话的value", notes = "根据Key获取会话的value", httpMethod = "POST")
    Result<String> getSessionValue(@RequestParam("accountType") Integer accountType,
                                   @RequestParam("sessionKey") String sessionKey,
                                   @RequestHeader(value = GlobalConstant.TOKEN_HEADER) String token);

    @PostMapping(value = "/get-session-value-by-id")
    @ApiOperation(value = "根据用户中心Id和Key获取会话的value", notes = "根据Key获取会话的value", httpMethod = "POST")
    Result<String> getSessionValueById(@RequestParam("accountType") Integer accountType,
                                   @RequestParam("sessionKey") String sessionKey,
                                   @RequestParam("uc_user_id") Long ucUserId);

    @PostMapping(value = "/get-session")
    @ApiOperation(value = "根据Key获取会话的value", notes = "根据Key获取会话的value", httpMethod = "POST")
    Result<String> getSessionValue(@RequestParam("accountType") Integer accountType,
                                   @RequestParam("sessionKey") String sessionKey);

    @PostMapping(value = "/get-token-by-id")
    @ApiOperation(value = "根据用户中心ID获取token", notes = "根据用户中心ID获取token", httpMethod = "POST")
    Result<String> getTokenById(@RequestParam("accountType") Integer accountType,
                                   @RequestParam("ucUserId") Long ucUserId);

    @PostMapping("/check-token")
    @ApiOperation(value = "校验token", notes = "校验token", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "accountType", value = "账号类型 1 患者 2 医生 3医助", required = true, dataType = "Integer", paramType = "query") })
    Result<Void> checkToken(@RequestParam("accountType") Integer accountType);


    @PostMapping("/check-Login")
    @ApiOperation(value = "校验token", notes = "校验token", httpMethod = "POST")
    Result<Void> checkLogin(@RequestHeader(value = "token",required = false) String token);

    @GetMapping("/getUserId")
    @ApiOperation(value = "获取用户ID", notes = "获取用户ID", httpMethod = "POST")
    Result<Long> getUserId();
}
