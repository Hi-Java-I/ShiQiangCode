package com.drstrong.health.third.party.remote.api.esign.asign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.esign.asign.request.AddSignerRequest;
import com.drstrong.health.third.party.model.esign.asign.request.CeateEsignRequest;
import com.drstrong.health.third.party.model.esign.asign.request.CreateContractRequest;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/18
 */
@Api(tags = "爱签三方调用API")
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/esign/asign")
public interface AsignRemoteApi {

    @ApiOperation(value = "调用爱签-创建合同", notes = "调用爱签-创建合同", httpMethod = "POST")
    @PostMapping("/createContract")
    Result<Void> createContract(@RequestBody CreateContractRequest createContractRequest);

    @ApiOperation(value = "调用爱签-发起预签署", notes = "调用爱签-发起预签署", httpMethod = "POST")
    @PostMapping("/addSigner")
    Result<String> addSigner(@RequestBody AddSignerRequest addSignerRequest);

    @ApiOperation(value = "调用爱签-创建电子签章", notes = "调用爱签-创建电子签章", httpMethod = "POST")
    @PostMapping("/createEsign")
    Result<Void> createEsign(@RequestBody CeateEsignRequest ceateEsignRequest);

    @ApiOperation(value = "调用爱签-查询合同信息", notes = "调用爱签-查询合同信息", httpMethod = "POST")
    @PostMapping("/getContractPwdSignUrl")
    Result<String> getContractPwdSignUrl(@RequestParam("contractNo") String contractNo);
}
