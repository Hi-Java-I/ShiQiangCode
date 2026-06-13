package com.drstrong.health.user.api;


import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.request.ContractSceneRequest;
import com.drstrong.health.user.dto.request.contract.AsignContractReceiveRequest;
import com.drstrong.health.user.vo.contract.UcContractDetailVO;
import com.drstrong.health.user.dto.request.contract.ContractReceiveRequest;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Set;

@Validated
@Api(tags = "用户合同信息API")
@FeignClient(value = ServiceConstant.SERVICE_NAME, path = "/user/contract")
public interface UcUserContractFacade {

    @ApiOperation("合同是否生成")
    @GetMapping("/contract/exist")
    Result<Boolean> getContractExist(@RequestParam("ucUserId") Long ucUserId, @RequestParam("templateCode") String templateCode);

    @ApiOperation("合同是否生成")
    @GetMapping("/contract/existBySceneType")
    Result<Boolean> getContractExist(@RequestParam("ucUserId") Long ucUserId, @RequestParam("sceneType") Integer sceneType);

    @ApiOperation("爱签签署结果回调通知")
    @PostMapping("/asign/receive")
    Result<String> asignContractReceive(@RequestBody AsignContractReceiveRequest asignContractReceiveRequest);

    @PostMapping("/contract/receive")
    Result<Void> contractReceive(@RequestBody List<ContractReceiveRequest> contractReceiveRequestList);

    @ApiOperation("根据ucUserId与agencyId查询合同信息")
    @GetMapping("/selectByUserIdAndAgencyId")
    Result<List<UcContractDetailVO>> selectByUserIdAndAgencyId(@RequestParam("ucUserId") Long ucUserId, @RequestParam("agencyIds") Set<Integer> agencyIds);

    @ApiOperation("根据模板编号查询合同信息")
    @GetMapping("/selectByTemplateCode")
    Result<List<UcContractDetailVO>> selectByTemplateCode(@RequestParam("templateCode") String templateCode);

    @ApiOperation("合同作废")
    @GetMapping("/contract/repeal")
    Result<Void> repealContract(@RequestParam("ucUserId") Long ucUserId, @RequestParam("templateCode") String templateCode);


    @ApiOperation("合同作废")
    @GetMapping("/contract/repealByUcUserIds")
    Result<Void> repealByUcUserIds(@RequestParam("ucUserIds") List<Long> ucUserIds, @RequestParam("templateCode") String templateCode);


    @ApiOperation("根据templateCode与ucUserId查询合同信息")
    @GetMapping("/selectByTemplateCodeAndUserId")
    Result<List<UcContractDetailVO>> selectByTemplateCodeAndUserId(@RequestParam("templateCode") String templateCode, @RequestParam("ucUserId") Long ucUserId);

    @ApiOperation("根据sceneCode与ucUserId查询合同信息")
    @GetMapping("/selectLastContractBySceneCodeAndUserId")
    Result<UcContractDetailVO> selectLastContractBySceneCodeAndUserId(@RequestParam("sceneCode") Integer sceneCode, @RequestParam("ucUserId") Long ucUserId);

    @ApiOperation("根据sceneCode与ucUserId查询合同信息")
    @GetMapping("/selectContractBySceneCodeAndUserId")
    Result<List<UcContractDetailVO>> selectContractBySceneCodeAndUserId(@RequestParam("sceneCode") Integer sceneCode, @RequestParam("ucUserIds") List<Long> ucUserIds);

    @ApiOperation("根据sceneCode与ucUserId查询合同信息")
    @PostMapping("/selectContractBySceneCodeAndUserId/V2")
    Result<List<UcContractDetailVO>> selectContractBySceneCodeAndUserIdV2(@RequestBody ContractSceneRequest contractSceneRequest);
}

