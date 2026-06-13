package com.drstrong.health.im.service.mongo;

import com.drstrong.health.im.domain.em.CallbacksStorageRetryResponse;
import com.drstrong.health.im.domain.mongo.CallbacksStorageRetry;
import com.mongodb.client.result.UpdateResult;

import java.util.List;

/**
 * @description: 重试环信丢消息
 * @author: xushaohua
 * @date: 2022-9-26
 */
public interface ICallbacksStorageRetryMongoService {

    void batchSaveRetries(List<CallbacksStorageRetry> retries);

    UpdateResult updateStatusAndResponseBySerialNum(String serialNum, Integer retryStatus, CallbacksStorageRetryResponse result, String failResult);
}
