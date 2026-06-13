package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.cache.SignProtocolCacheManager;
import com.drstrong.health.user.dto.request.contract.AccountReSignRequest;
import com.drstrong.health.user.service.tax.ITaxService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/24
 */
@Api(tags = "财务相关")
@RestController
@RequestMapping("/tax")
public class TaxController {

    @Autowired
    private ITaxService taxService;

    @Resource
    private SignProtocolCacheManager signProtocolCacheManager;

    @GetMapping("/account/re-certify")
    @ApiOperation("重新认证")
    public Result<Void> reCertify(@RequestParam("operatorUserName") String operatorUserName, @RequestParam("taxId") Long taxId) {
        taxService.reCertify(operatorUserName, taxId);
        return Result.success();
    }

    @PostMapping("/account/re-sign")
    @ApiOperation("重新签署")
    public Result<Void> reSign(@RequestBody() AccountReSignRequest accountReSignRequest) {
        taxService.reSign(accountReSignRequest);
        return Result.success();
    }

    @GetMapping("/account/getErrorResult")
    @ApiOperation("获取错误bizAudit信息")
    public Result<List<Object>> getErrorResult(@RequestParam("date") String date) {
        return Result.success(signProtocolCacheManager.getBizAuditError(date));
    }

}
