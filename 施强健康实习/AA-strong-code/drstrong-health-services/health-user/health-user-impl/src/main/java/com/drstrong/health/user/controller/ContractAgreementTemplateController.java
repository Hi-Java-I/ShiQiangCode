package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.dto.request.ContractAgreementTemplateRequest;
import com.drstrong.health.user.service.agreement.IContractAgreementTemplateService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 合同协议模板相关
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/14
 */
@Api(tags = "合同协议模板相关")
@RestController
@RequestMapping("/contract/agreement")
public class ContractAgreementTemplateController {

    @Autowired
    IContractAgreementTemplateService contractAgreementTemplateService;

    @ApiOperation("新增模板")
    @PostMapping("/insert")
    public Result<Void> insertTemplate(@RequestBody ContractAgreementTemplateRequest contractAgreementTemplateRequest) {
        contractAgreementTemplateService.insertTemplate(contractAgreementTemplateRequest);
        return Result.success();
    }

    @ApiOperation("获取地址")
    @GetMapping("/getAddress")
    public Result<String> getAddress(@RequestParam("templateCode") String templateCode) {
        return Result.success(contractAgreementTemplateService.getAddress(templateCode));
    }
}
