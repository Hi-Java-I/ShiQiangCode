package com.drstrong.health.user.controller;


import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.UcUserAgreementResultFacade;
import com.drstrong.health.user.dto.request.AgreementResultStatusRequest;
import com.drstrong.health.user.service.agreement.IUcUserAgreementResultService;
import com.drstrong.health.user.vo.AgreementVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 用户协议结果 前端控制器
 * </p>
 *
 * @author lx
 * @since 2022-08-18
 */
@Api(tags = "用户协议结果")
@RestController
@RequestMapping("/user/agreement/result")
public class UcUserAgreementResultController implements UcUserAgreementResultFacade {

    @Autowired
    IUcUserAgreementResultService iUcUserAgreementResultService;


    /**
     * 获取用户协议结果
     * 如果用户还未收到该协议变更通知，插入一条数据；如果用户已经收到，直接返回
     *
     * @return {@link Result}<{@link Integer}>
     */
    @GetMapping("/get")
    public Result<Integer> getUserAgreementResult(){
        return iUcUserAgreementResultService.saveIfNotExist();
    }

    /**
     * 更新用户协议结果
     *
     * @param agreementResult 1同意， 2拒绝
     * @return {@link Result}<{@link Boolean}>
     */
    @PostMapping("/update")
    public Result<Boolean> updateUserAgreementResult(@RequestParam("agreementResult") Integer agreementResult){
        return iUcUserAgreementResultService.updateUserAgreementResult(agreementResult);
    }

    @Override
    public Result<Boolean> insertUserAgreementResultStatus(@RequestBody AgreementResultStatusRequest agreementResultStatusRequest) {
        return iUcUserAgreementResultService.insertUserAgreementResultStatus(agreementResultStatusRequest);
    }


    @Override
    public Result<List<AgreementVO>> getUserUnread(@RequestParam("ucUserId") Long ucUserId, @RequestParam("userType") Integer userType) {
        return iUcUserAgreementResultService.getUserUnread(ucUserId, userType);
    }
}
