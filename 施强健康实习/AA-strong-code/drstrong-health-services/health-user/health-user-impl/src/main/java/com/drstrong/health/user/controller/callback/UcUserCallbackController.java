package com.drstrong.health.user.controller.callback;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.user.dto.request.contract.AsignContractReceiveRequest;
import com.drstrong.health.user.service.contract.IUcUserContractService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/18 15:55
 */
@Api(tags = "用户合同相关")
@RestController
@RequestMapping("/inner/user")
public class UcUserCallbackController {
    @Autowired
    private IUcUserContractService ucUserContractService;
    @ApiOperation("爱签签署结果回调通知")
    @PostMapping("/contract/asign/receive/route")
    Result<String> asignContractReceive(@RequestBody RouteCallbackRequest routeCallbackRequest) {
        AsignContractReceiveRequest request = new ObjectMapper().convertValue(routeCallbackRequest.getRequest(), AsignContractReceiveRequest.class);
        return Result.success(ucUserContractService.asignContractReceive(request));
    }
}
