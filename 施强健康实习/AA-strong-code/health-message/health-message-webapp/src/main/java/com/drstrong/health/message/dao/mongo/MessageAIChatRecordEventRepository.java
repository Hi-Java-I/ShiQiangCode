package com.drstrong.health.message.dao.mongo;

import com.drstrong.health.message.entity.mongo.MessageAIChatRecordEvent;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2024/12/26
 */
@Repository
public interface MessageAIChatRecordEventRepository extends MongoRepository<MessageAIChatRecordEvent, String> {

    /**
     * 通过消息id和消息来源查询埋点
     *
     * @param msgId
     * @param msgSourceType
     * @return
     */
    MessageAIChatRecordEvent findByMsgIdAndMsgSourceType(String msgId, Integer msgSourceType);
}
