package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(value = ServiceConstant.SERVICE_NAME, path = "/inner/user")
@Api(tags = "用户中心API(内部调用)")
public interface UcUserInnerFacade {

    @PostMapping("/taxDealThirdRegister")
    @ApiOperation("临税完成处理第三方注册")
    Result<Void> taxDealThirdRegister(@RequestBody List<Long> ucUserIds);
}
