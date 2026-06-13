package com.drstrong.health.im.service;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.mq.AddChatSummaryLogMqMsg;
import com.drstrong.health.im.domain.mongo.ChatSummary;
import com.drstrong.health.imapi.domain.vo.ChatSummaryLogVO;
import com.drstrong.health.imapi.domain.vo.ChatSummaryUpdateVO;

public interface IChatSummaryLogService {
    void sendChatSummaryLog(ChatSummary chatSummary);

    void sendChatSummaryLog(ChatSummaryUpdateVO chatSummary);

    void sendHealthSummarySaveLog(ChatSummary chatSummary);

    void sendHealthSummaryUpdateLog(ChatSummaryUpdateVO updateDTO, String groupId);

    void saveChatSummaryLog(AddChatSummaryLogMqMsg mqMsg);

    PageResult<ChatSummaryLogVO> getChatSummaryLog(String chatSummaryId,int pageSize, int currPage);
}
