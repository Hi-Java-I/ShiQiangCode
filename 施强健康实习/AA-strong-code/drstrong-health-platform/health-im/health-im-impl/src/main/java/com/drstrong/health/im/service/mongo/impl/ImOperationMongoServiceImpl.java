package com.drstrong.health.im.service.mongo.impl;

import com.drstrong.health.im.domain.mongo.ImOperationRecord;
import com.drstrong.health.im.service.mongo.ImOperationMongoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @description: mongo相关操作实现类
 * @author: xushaohua
 * @date: 2021-9-8
 */
@Service
@Slf4j
public class ImOperationMongoServiceImpl implements ImOperationMongoService {

    private static final String COLLECTION_IM_OPERATION_RECORD = "im_operation_record";

    @Autowired
    private MongoTemplate mongoTemplate;


    @Override
    public void save(ImOperationRecord record) {
        mongoTemplate.save(record, COLLECTION_IM_OPERATION_RECORD);
    }

    @Override
    public void updateStatus(String uuid) {
        mongoTemplate.updateFirst(Query.query(Criteria.where("uuid").is(uuid))
                , new Update().set("status", 1).set("changeAt", new Date()), ImOperationRecord.class);
    }

    @Override
    public void insertRecord(ImOperationRecord record) {
        mongoTemplate.save(record, COLLECTION_IM_OPERATION_RECORD);
    }
}
