package com.drstrong.health.third.party.letao.service;

import com.drstrong.health.third.party.letao.request.LeTaoResult;
import com.drstrong.health.third.party.model.letao.request.MessageReadRequest;
import com.drstrong.health.third.party.model.letao.request.MessageSendBatchRequest;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/14 10:14
 */
public interface ILetaoMessageService {
    LeTaoResult<String> sendBatch(MessageSendBatchRequest messageSendBatchRequest);

    Boolean read(MessageReadRequest messageReadRequest);
}
