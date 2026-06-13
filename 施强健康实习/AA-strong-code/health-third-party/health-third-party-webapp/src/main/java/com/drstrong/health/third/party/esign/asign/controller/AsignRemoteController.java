package com.drstrong.health.third.party.esign.asign.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.esign.asign.service.IAsignService;
import com.drstrong.health.third.party.model.esign.asign.request.AddSignerRequest;
import com.drstrong.health.third.party.model.esign.asign.request.CeateEsignRequest;
import com.drstrong.health.third.party.model.esign.asign.request.CreateContractRequest;
import com.drstrong.health.third.party.remote.api.esign.asign.AsignRemoteApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/18
 */
@RestController
@RequestMapping("/esign/asign")
public class AsignRemoteController implements AsignRemoteApi {

    @Autowired
    private IAsignService asignService;


    @Override
    public Result<Void> createContract(@RequestBody CreateContractRequest createContractRequest) {
        asignService.createContract(createContractRequest);
        return Result.success();
    }

    @Override
    public Result<String> addSigner(@RequestBody AddSignerRequest addSignerRequest) {
        return Result.success(asignService.addSigner(addSignerRequest),"成功");
    }

    @Override
    public Result<Void> createEsign(@RequestBody CeateEsignRequest ceateEsignRequest) {
        asignService.createEsign(ceateEsignRequest);
        return Result.success();
    }

    @Override
    public Result<String> getContractPwdSignUrl(@RequestParam("contractNo") String contractNo) {
        return Result.success(asignService.getContractPwdSignUrl(contractNo),"成功");
    }
}
