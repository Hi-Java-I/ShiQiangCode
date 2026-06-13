package com.drstrong.health.im.service.mongo;

import com.drstrong.health.im.domain.mongo.ChatReadRecord;
import com.drstrong.health.im.domain.mongo.ChatRecord;
import com.drstrong.health.im.domain.mongo.ReadMsgMember;

import java.util.List;

/**
 * @description: 所有mongo相关操作
 * @author: zhangzhenwu
 * @date: 2024-06-25
 */
public interface IChatReadRecordMongoService {

    /**
     * 保存消息已读记录
     *
     * @param chatReadRecord
     * @return
     */
    void insertChatReadRecord(ChatReadRecord chatReadRecord);

    /**
     * 通过消息ID查询消息已读记录
     *
     * @param msgId
     * @return
     */
    ChatReadRecord getChatReadRecordByMsgId(Long msgId);

    /**
     * 批量查询查询消息已读记录
     *
     * @param msgIdList
     * @return
     */
    List<ChatReadRecord> getChatReadRecordByMsgIdList(List<Long> msgIdList);

    /**
     * 批量查询消息是否被用户已读
     *
     * @param msgIdList
     * @return
     */
    List<Long> checkWhetherReadMsg(List<Long> msgIdList, Long ucUserId);

    /**
     * 更新消息已读人员列表
     *
     * @param msgId
     * @param reader
     */
    void updateMsgReaderByMsgId(Long msgId, List<ReadMsgMember> reader, Boolean isSnapshotUser);

    /**
     * 根据群组ID获取群组第一条消息记录
     * @param groupId
     * @return
     */
    ChatRecord getFirstChatReadRecordByTo(Long groupId);

    ChatRecord getLatestChatReadRecordByTo(Long groupId);


}
