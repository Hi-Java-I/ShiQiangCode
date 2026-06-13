package com.drstrong.health.consumer.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.consumer.domain.UrlTrans;
import com.drstrong.health.consumer.domain.mongo.ChatRecord;
import com.drstrong.health.consumer.domain.mongo.PayLoad;
import com.drstrong.health.consumer.service.IChatRecordMongoService;
import com.mongodb.client.result.UpdateResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;

/**
 * @description: mongo相关操作实现类
 * @author: xushaohua
 * @date: 2021-8-16
 */
@Service
@Slf4j
public class ChatRecordMongoServiceImpl implements IChatRecordMongoService {

    private static final String COLLECTION_IM_CHAT_RECORD = "im_chat_record";

    @Value("${file.pre.fix}")
    private String filePrefix;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Override
    public void saveChatRecord(ChatRecord record) {
        mongoTemplate.save(record, COLLECTION_IM_CHAT_RECORD);
    }

    @Override
    public UpdateResult updateRecallMsgId(String recallId) {
        // 更新消息为已撤回
        log.info("update recall message status to -1, recallId={}", recallId);
        Query query = new Query().addCriteria(Criteria.where("msg_id").is(Long.valueOf(recallId)));
        Update update = new Update().set("msgStatus", -1).set("recallTimestamp", System.currentTimeMillis());
        return mongoTemplate.updateFirst(query, update, ChatRecord.class);
    }

    @Override
    public void updateUrls(List<UrlTrans> urlTrans) {
        if (CollectionUtils.isEmpty(urlTrans)) {
            return;
        }
        for (UrlTrans url : urlTrans) {
            Query query = Query.query(Criteria.where("msg_id").is(Long.valueOf(url.getMsgId())));
            ChatRecord record = mongoTemplate.findOne(query, ChatRecord.class);
            if (record == null) {
                log.error("未查询到更新图片的消息记录，param:{}", url.toString());
                continue;
            }
            PayLoad payload = record.getPayload();
            Map<String, Object> body = payload.getBodies().get(0);
            if (url.getFlag() == 1) {
                body.put("url", filePrefix + url.getUploadUrl());
            }
            if (url.getFlag() == 2) {
                body.put("thumb", filePrefix + url.getUploadUrl());
            }
            mongoTemplate.updateFirst(query, new Update().set("payload", payload), ChatRecord.class);
        }
    }

}
