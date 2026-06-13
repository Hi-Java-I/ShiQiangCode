package com.drstrong.health.third.party.esign.asign.remote;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.config.RouteFeignHeaderConfig;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.third.party.route.parse.annotation.Route;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/17 17:16
 */
@FeignClient(name = ServiceNameConstants.HEALTH_USER, url = "${feign.url.user}", configuration = RouteFeignHeaderConfig.class)
public interface UserRemoteApi {
    @ApiOperation("爱签签署结果回调通知")
    @PostMapping("/inner/user/contract/asign/receive/route")
    @Route(callbackType = RouteConstant.ASIGN_CONTRACT_RECEIVE)
    Result<String> asignContractReceive(@RequestBody RouteCallbackRequest routeCallbackRequest);
}
