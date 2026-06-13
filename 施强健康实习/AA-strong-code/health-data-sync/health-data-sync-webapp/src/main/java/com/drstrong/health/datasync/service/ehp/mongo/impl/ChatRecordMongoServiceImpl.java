package com.drstrong.health.datasync.service.ehp.mongo.impl;

import com.drstrong.health.datasync.constants.constant.HaiNanDataConstant;
import com.drstrong.health.datasync.model.ehp.mongo.ChatRecord;
import com.drstrong.health.datasync.service.ehp.mongo.IChatRecordMongoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class ChatRecordMongoServiceImpl implements IChatRecordMongoService {

    @Autowired
    @Qualifier(HaiNanDataConstant.MongoDBTemplateConstant.MONGO_IM_TEMPLATE)
    private MongoTemplate mongoTemplate;

    @Override
    public List<ChatRecord> listGroupMessagesWithTime(String groupId, Long startTime, Long endTime) {
        Query query = Query.query(Criteria.where("to").is(groupId).and("timestamp").gt(startTime).lt(endTime).and("msgStatus").is(0));
        List<ChatRecord> chatRecords = mongoTemplate.find(query, ChatRecord.class);
        log.info("listMessagesFromDoctorWithTime,groupId={}, from={}, startTime={},endTime={}", groupId, startTime,endTime);
        return chatRecords;
    }
}
