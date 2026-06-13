package com.drstrong.health.im.service.mongo;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.im.domain.mongo.ChatSummary;
import com.drstrong.health.imapi.domain.model.GuideResultChatSummary;
import com.drstrong.health.imapi.domain.vo.ChatSummaryUpdateVO;

import java.util.List;

public interface IChatSummaryMongoService {
    void save(ChatSummary chatSummary);

    ChatSummary getById(String id);

    void updateContents(ChatSummaryUpdateVO updateDTO, String groupId);

    List<ChatSummary> listByGroupId(String groupId);

    PageResult<ChatSummary> page(int pageSize, int currPage);


    /**
     * 分页获取一个私聊群的所有小结信息
     *
     * @param pageSize 页面大小
     * @param currPage 当前页
     * @param groupIds  群组ids
     * @return {@link PageResult}<{@link ChatSummary}>
     */
    PageResult<ChatSummary> page(int pageSize, int currPage, List<String> groupIds);

    void updatePushStatus(String chatSummaryId, Integer pushStatus, List<String> pushGroupId);

    List<ChatSummary> getChatSummaryByWorkOrderId(Long workOrderId);

    void updateChatSummaryImage(ChatSummary chatSummary, List<String> imageList);

    void updateWorkOrderIds(String chatSummaryId, List<Long> workOrderIds);
}
