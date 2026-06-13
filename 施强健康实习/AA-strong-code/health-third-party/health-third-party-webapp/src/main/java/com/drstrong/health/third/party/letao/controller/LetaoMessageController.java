package com.drstrong.health.third.party.letao.controller;

import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.letao.properties.LetaoProperties;
import com.drstrong.health.third.party.letao.request.LeTaoResult;
import com.drstrong.health.third.party.letao.service.ILetaoMessageService;
import com.drstrong.health.third.party.model.letao.request.MessageReadRequest;
import com.drstrong.health.third.party.model.letao.request.MessageSendBatchRequest;
import com.drstrong.health.third.party.remote.api.letao.LetaoMessageRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/14 10:11
 */
@RestController
@RequestMapping("/inner/letao/api/message")
@Slf4j
public class LetaoMessageController implements LetaoMessageRemoteApi {
    @Resource
    private ILetaoMessageService letaoMessageService;

    @Resource
    private LetaoProperties letaoProperties;

    @Override
    public Result<String> sendBatch(MessageSendBatchRequest messageSendBatchRequest) {
        if (YesNoEnum.isYes(letaoProperties.getCloseSwitch())) {
            return Result.success();
        }

        return convertToResult(letaoMessageService.sendBatch(messageSendBatchRequest));
    }

    public <T> Result<T> convertToResult(LeTaoResult<T> leTaoResult) {
        if (null == leTaoResult) {
            return Result.failed("LeTao未获取到结果");
        }
        return Result.success(leTaoResult.getData(), leTaoResult.getMessage());
    }

    @Override
    public Result<Boolean> read(MessageReadRequest messageReadRequest) {
        return null;
    }
}
