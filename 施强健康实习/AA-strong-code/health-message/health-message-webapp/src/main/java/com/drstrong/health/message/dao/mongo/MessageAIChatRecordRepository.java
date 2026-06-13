package com.drstrong.health.message.dao.mongo;

import com.drstrong.health.message.entity.mongo.MessageAIChatRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/9/7 16:17
 */
@Repository
public interface MessageAIChatRecordRepository extends MongoRepository<MessageAIChatRecord, String> {

    MessageAIChatRecord getMessageAIChatRecordByUuiAndCreateBy(String uui, Long createBy);
}
