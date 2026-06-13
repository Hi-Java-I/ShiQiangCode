package com.drstrong.health.im.service.mongo.impl;

import cn.hutool.core.date.DateUtil;
import com.drstrong.health.im.domain.em.CallbacksStorageRetryResponse;
import com.drstrong.health.im.domain.mongo.CallbacksStorageRetry;
import com.drstrong.health.im.service.mongo.ICallbacksStorageRetryMongoService;
import com.mongodb.client.result.UpdateResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @description: mongo相关操作实现类
 * @author: xushaohua
 * @date: 2022-9-26
 */
@Service
@Slf4j
public class CallbacksStorageRetryMongoServiceImpl implements ICallbacksStorageRetryMongoService {

    /**
     * mongo实体类： CallbacksStorageRetry
     */
    private static final String COLLECTION_CALLBACKS_STORAGE_RETRY = "im_callbacks_storage_retry";

    @Autowired
    private MongoTemplate mongoTemplate;


    @Override
    public void batchSaveRetries(List<CallbacksStorageRetry> retries) {
        mongoTemplate.insert(retries, COLLECTION_CALLBACKS_STORAGE_RETRY);
    }

    @Override
    public UpdateResult updateStatusAndResponseBySerialNum(String serialNum, Integer retryStatus, CallbacksStorageRetryResponse response, String failResult) {
        // 根据serialNum更新 retryStatus changeAt retryResponse  failResult
        String changeAt = DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss");
        Query query = Query.query(Criteria.where("serialNum").is(serialNum));
        Update update = new Update().set("retryStatus", retryStatus).set("changeAt", changeAt);
        if (response != null) {
            update.set("retryResponse", response);
        }
        if (StringUtils.isNotEmpty(failResult)) {
            update.set("failResult", failResult);
        }
        UpdateResult result = mongoTemplate.updateFirst(query, update, COLLECTION_CALLBACKS_STORAGE_RETRY);
        return result;
    }
}
