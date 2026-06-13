package com.drstrong.health.message.dao.mongo;

import com.drstrong.health.message.entity.mongo.MessageAIRequestLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/9/7 16:24
 */
@Repository
public interface MessageAIRequestLogRepository extends MongoRepository<MessageAIRequestLog, String> {

}
