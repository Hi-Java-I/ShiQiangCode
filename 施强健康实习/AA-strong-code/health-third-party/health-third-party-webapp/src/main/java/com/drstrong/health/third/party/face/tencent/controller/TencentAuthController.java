package com.drstrong.health.third.party.face.tencent.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.face.tencent.domain.TicketCache;
import com.drstrong.health.third.party.face.tencent.service.IFaceAuthService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/10/31 11:28
 */
@RestController
@RequestMapping("/inner/timedTask/auth/tencent")
@Slf4j
public class TencentAuthController {
    @Resource(name = "tencentAuthServiceImpl")
    private IFaceAuthService tencentAuthService;

    @PostMapping("/getTicket")
    @ApiOperation(value = "获取token", httpMethod = "POST")
    Result<TicketCache> getTicket() {
        return Result.success(tencentAuthService.getAccessToken());
    }

    @PostMapping("/refreshTicket")
    @ApiOperation(value = "刷新token", httpMethod = "POST")
    Result<TicketCache> refreshTicket() {
        return Result.success(tencentAuthService.refreshToken());
    }

}
