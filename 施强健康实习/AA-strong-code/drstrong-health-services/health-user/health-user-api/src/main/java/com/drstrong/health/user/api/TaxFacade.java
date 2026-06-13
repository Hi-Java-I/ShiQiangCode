package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/24
 */
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/tax")
public interface TaxFacade {

    @GetMapping("/account/re-certify")
    @ApiOperation("重新认证")
    Result<Void> reCertify(@RequestParam("operatorUserName") String operatorUserName, @RequestParam("taxId") Long taxId);
}
