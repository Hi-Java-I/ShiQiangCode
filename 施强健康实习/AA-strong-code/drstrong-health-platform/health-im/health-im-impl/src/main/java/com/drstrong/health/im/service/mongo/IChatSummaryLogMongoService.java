package com.drstrong.health.im.service.mongo;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.im.domain.mongo.ChatSummaryLog;

import java.util.List;

public interface IChatSummaryLogMongoService {
    void save(ChatSummaryLog chatSummaryLog);

    PageResult<ChatSummaryLog> pageByChatSummaryId(String chatSummaryId,int pageSize, int currPage);


}
