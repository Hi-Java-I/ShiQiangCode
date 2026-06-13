package com.drstrong.health.user.api;


import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.request.AgreementResultStatusRequest;
import com.drstrong.health.user.vo.AgreementVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Validated
@Api(tags = "用户协议结果API")
@FeignClient(value = ServiceConstant.SERVICE_NAME, path = "/user/agreement/result")
public interface UcUserAgreementResultFacade {

    @ApiOperation("获取用户未读协议")
    @GetMapping("/unread")
    Result<List<AgreementVO>> getUserUnread(@RequestParam("ucUserId") Long ucUserId, @RequestParam("userType") Integer userType);


    @ApiOperation("根据协议编号，新增用户协议结果状态")
    @PostMapping("/insert/status")
    Result<Boolean> insertUserAgreementResultStatus(@RequestBody AgreementResultStatusRequest agreementResultStatusRequest);
}

