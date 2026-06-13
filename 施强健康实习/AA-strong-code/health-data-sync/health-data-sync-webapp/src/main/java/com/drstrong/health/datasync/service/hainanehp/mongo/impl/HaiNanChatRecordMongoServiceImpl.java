package com.drstrong.health.datasync.service.hainanehp.mongo.impl;

import com.drstrong.health.datasync.constants.constant.HaiNanDataConstant;
import com.drstrong.health.datasync.model.ehp.mongo.ChatRecord;
import com.drstrong.health.datasync.model.hainanehp.mongo.HaiNanChatRecord;
import com.drstrong.health.datasync.service.hainanehp.mongo.HaiNanIChatRecordMongoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class HaiNanChatRecordMongoServiceImpl implements HaiNanIChatRecordMongoService {

    private static final String COLLECTION_IM_CHAT_RECORD = "im_chat_record";

    @Autowired
    @Qualifier(HaiNanDataConstant.MongoDBTemplateConstant.HAI_NAN_MONGO_IM_TEMPLATE)
    private MongoTemplate mongoTemplate;

    @Override
    public void saveOrUpdateChatRecord(List<ChatRecord> chatRecords) {
        for (ChatRecord chatRecord : chatRecords) {
            mongoTemplate.save(chatRecord, COLLECTION_IM_CHAT_RECORD);
        }
    }
}
