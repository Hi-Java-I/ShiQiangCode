package com.drstrong.health.datasync.service.ehp.mongo;

import com.drstrong.health.datasync.model.ehp.mongo.ChatRecord;

import java.util.List;

public interface IChatRecordMongoService {

    /**
     * 某个时间段发送消息列表
     *
     * @param groupId
     * @param startTime
     * @param endTime
     */
    List<ChatRecord> listGroupMessagesWithTime(String groupId, Long startTime, Long endTime);
}
