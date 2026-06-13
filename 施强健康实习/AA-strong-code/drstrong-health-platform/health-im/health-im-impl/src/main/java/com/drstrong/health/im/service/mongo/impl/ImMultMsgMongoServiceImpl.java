package com.drstrong.health.im.service.mongo.impl;

import com.drstrong.health.im.domain.mongo.ImMultMsg;
import com.drstrong.health.im.service.mongo.ImMultMsgMongoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ImMultMsgMongoServiceImpl implements ImMultMsgMongoService {

    private static final String COLLECTION_NAME = "im_mult_msg";

    @Autowired
    private MongoTemplate mongoTemplate;


    @Override
    public void save(ImMultMsg multMsg) {
        mongoTemplate.save(multMsg, COLLECTION_NAME);
    }

    @Override
    public ImMultMsg get(String multMsgId) {
        return mongoTemplate.findById(multMsgId, ImMultMsg.class);
    }
}
