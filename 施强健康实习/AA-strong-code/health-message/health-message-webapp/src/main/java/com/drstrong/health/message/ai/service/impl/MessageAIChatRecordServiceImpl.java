package com.drstrong.health.message.ai.service.impl;

import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.message.ai.service.IMessageAIChatRecordService;
import com.drstrong.health.message.entity.mongo.MessageAIChatRecord;
import com.mongodb.client.result.UpdateResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;


/**
 * AI知识库消息内容实现类
 */
@Slf4j
@Service
public class MessageAIChatRecordServiceImpl implements IMessageAIChatRecordService {

    @Resource
    private MongoTemplate mongoTemplate;

    @Override
    public void updateMessageAIChatRecordById(String uuId, Long createdBy, String content, Integer aiStyle) {
        Criteria criteria = Criteria.where("uui").is(uuId)
                .and("createBy").is(createdBy);
        Update update = new Update();
        update.set("content", content);
        update.set("aiStyle", aiStyle);
        update.set("updateAt", DateUtil.getCurrentDate());
        UpdateResult updateResult = mongoTemplate.updateFirst(Query.query(criteria), update, MessageAIChatRecord.class);
        log.info("updateMessageAIChatRecordById result: uuId:{}, createdBy:{}, modifiedCount:{}", uuId, createdBy, updateResult.getModifiedCount());
    }
}
