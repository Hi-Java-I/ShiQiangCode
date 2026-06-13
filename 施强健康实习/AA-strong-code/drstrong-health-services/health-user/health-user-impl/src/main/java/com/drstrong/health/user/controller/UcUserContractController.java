package com.drstrong.health.user.controller;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.UcUserContractFacade;
import com.drstrong.health.user.dto.request.ContractSceneRequest;
import com.drstrong.health.user.dto.request.contract.AsignContractReceiveRequest;
import com.drstrong.health.user.dto.request.contract.ContractReceiveRequest;
import com.drstrong.health.user.dto.request.contract.PushFaceBacklogRequest;
import com.drstrong.health.user.service.contract.IUcUserContractService;
import com.drstrong.health.user.vo.ContractAgreeVO;
import com.drstrong.health.user.vo.contract.UcContractDetailVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

/**
 * 用户合同相关
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/14
 */
@Api(tags = "用户合同相关")
@RestController
@RequestMapping("/user/contract")
public class UcUserContractController implements UcUserContractFacade {

    @Autowired
    private IUcUserContractService ucUserContractService;

    @ApiOperation("同意授权协议")
    @GetMapping("/agree")
    public Result<ContractAgreeVO> agree(@RequestParam(value = "templateCode",required = false) String templateCode, @RequestParam(value = "sceneType",required = false) Integer sceneType) {
        return Result.success(ucUserContractService.agree(templateCode, sceneType), "成功");
    }

    @ApiOperation("协议前置检验")
    @GetMapping("/pre/check")
    public Result<Integer> contractPreCheck(@RequestParam("businessType") Integer businessType) {
        return Result.success(ucUserContractService.contractPreCheck(businessType));
    }

    @ApiOperation("初始化人脸识别代办")
    @PostMapping("/pushFaceBacklog")
    public Result<Void> pushFaceBacklog(@RequestBody PushFaceBacklogRequest pushFaceBacklogRequest) {
        ucUserContractService.pushFaceBacklog(pushFaceBacklogRequest);
        return Result.success();
    }

    @ApiOperation("获取人脸识别链接")
    @GetMapping("/queryUserThirdAuthUrl")
    public Result<String> queryUserThirdAuthUrl() {
        return Result.success(ucUserContractService.queryUserThirdAuthUrl(), "ok");
    }

    @ApiOperation("完成人脸识别")
    @GetMapping("/completeFacialRecognition")
    public Result<Void> completeFacialRecognition() {
        ucUserContractService.completeFacialRecognition(null, null);
        return Result.success();
    }

    @Override
    public Result<Boolean> getContractExist(@RequestParam("ucUserId") Long ucUserId, @RequestParam("templateCode") String templateCode) {
        return Result.success(ucUserContractService.getContractExist(ucUserId, templateCode));
    }

    @Override
    public Result<Boolean> getContractExist(@RequestParam("ucUserId") Long ucUserId, @RequestParam("sceneType") Integer sceneType) {
        return Result.success(ucUserContractService.getContractExist(ucUserId, sceneType));
    }

    @Override
    public Result<String> asignContractReceive(@RequestBody AsignContractReceiveRequest asignContractReceiveRequest) {
        return Result.success(ucUserContractService.asignContractReceive(asignContractReceiveRequest));
    }

    @Override
    public Result<List<UcContractDetailVO>> selectByUserIdAndAgencyId(Long ucUserId, Set<Integer> agencyIds) {
        return Result.success(ucUserContractService.selectByUserIdAndAgencyId(ucUserId, agencyIds));
    }

    @Override
    public Result<List<UcContractDetailVO>> selectByTemplateCode(String templateCode) {
        return Result.success(ucUserContractService.selectByTemplateCode(templateCode));
    }

    @Override
    public Result<Void> repealContract(Long ucUserId, String templateCode) {
        ucUserContractService.repealContract(ucUserId, templateCode);
        return Result.success();
    }

    @Override
    public Result<Void> repealByUcUserIds(List<Long> ucUserIds, String templateCode) {
        ucUserContractService.repealContract(ucUserIds, templateCode);
        return Result.success();
    }

    @Override
    public Result<List<UcContractDetailVO>> selectByTemplateCodeAndUserId(String templateCode, Long ucUserId) {
        return Result.success(ucUserContractService.selectByTemplateCodeAndUserId(templateCode, ucUserId));
    }

    @Override
    public Result<UcContractDetailVO> selectLastContractBySceneCodeAndUserId(Integer sceneCode, Long ucUserId) {
        return Result.success(ucUserContractService.selectLastContractBySceneCodeAndUserId(sceneCode, ucUserId));
    }

    @Override
    public Result<List<UcContractDetailVO>> selectContractBySceneCodeAndUserId(Integer sceneCode, List<Long> ucUserIds) {
        return Result.success(ucUserContractService.selectContractBySceneCodeAndUserId(sceneCode, ucUserIds));
    }

    @Override
    public Result<List<UcContractDetailVO>> selectContractBySceneCodeAndUserIdV2(@RequestBody ContractSceneRequest contractSceneRequest) {
        return Result.success(ucUserContractService.selectContractBySceneCodeAndUserId(contractSceneRequest.getSceneCode(), contractSceneRequest.getUcUserIds()));
    }

    @Override
    public Result<Void> contractReceive(List<ContractReceiveRequest> contractReceiveRequestList) {
        if (CollUtil.isEmpty(contractReceiveRequestList)) {
            return Result.success();
        }
        ucUserContractService.contractReceive(contractReceiveRequestList);
        return Result.success();
    }
}
