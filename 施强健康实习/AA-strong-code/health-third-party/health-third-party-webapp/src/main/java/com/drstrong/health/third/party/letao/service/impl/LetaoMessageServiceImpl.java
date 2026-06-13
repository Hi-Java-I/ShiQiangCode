package com.drstrong.health.third.party.letao.service.impl;

import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.third.party.letao.properties.LetaoProperties;
import com.drstrong.health.third.party.letao.remote.plus.MessageRemotePlusService;
import com.drstrong.health.third.party.letao.request.LeTaoResult;
import com.drstrong.health.third.party.letao.service.ILetaoMessageService;
import com.drstrong.health.third.party.model.letao.request.MessageReadRequest;
import com.drstrong.health.third.party.model.letao.request.MessageSendBatchRequest;
import com.drstrong.health.third.party.tax.linlong.dto.response.LinLongResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/14 10:14
 */
@Service
@Slf4j
public class LetaoMessageServiceImpl implements ILetaoMessageService {

    @Resource
    private MessageRemotePlusService messageRemotePlusService;

    @Resource
    private LetaoProperties letaoProperties;

    @Override
    public LeTaoResult<String> sendBatch(MessageSendBatchRequest messageSendBatchRequest) {

        Ensure.that(messageSendBatchRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return messageRemotePlusService.sendBatch(messageSendBatchRequest);
    }

    @Override
    public Boolean read(MessageReadRequest messageReadRequest) {
        return null;
    }
}
