package com.drstrong.health.third.party.letao.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.letao.request.LeTaoResult;
import com.drstrong.health.third.party.letao.service.ILetaoUserCenterService;
import com.drstrong.health.third.party.model.letao.response.LetaoUserInfoResponse;
import com.drstrong.health.third.party.remote.api.letao.LetaoUserCenterRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/19 15:30
 */
@RestController
@RequestMapping("/inner/letao/api/usercenter")
@Slf4j
public class LetaoUserCenterController implements LetaoUserCenterRemoteApi {

    @Resource
    private ILetaoUserCenterService letaoUserCenterService;


    @Override
    public Result<LetaoUserInfoResponse> getUserIdByToken(String token) {
        return convertToResult(letaoUserCenterService.getUserIdByToken(token));
    }

    public <T> Result<T> convertToResult(LeTaoResult<T> leTaoResult) {
        if (null == leTaoResult) {
            return Result.failed("未获取到结果");
        }
        return Result.success(leTaoResult.getData(), leTaoResult.getMessage());
    }
}
