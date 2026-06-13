package com.drstrong.health.user.api;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/12/15 16:29
 */
@FeignClient(name = ServiceNameConstants.HEALTH_USER, path = "/user")
@Api(tags = "用户中心注销API")
public interface CancelFacade {
    @PostMapping("/cancel")
    @ApiOperation("注销账号")
    Result<Void> cancel(@RequestParam("ucUserId") Long ucUserId, @RequestParam("accountType") Integer accountType);

    @PostMapping("/recovery")
    @ApiOperation("恢复账号")
    Result<Void> recovery(@RequestParam("ucUserId") Long ucUserId, @RequestParam("accountType") Integer accountType);
}
