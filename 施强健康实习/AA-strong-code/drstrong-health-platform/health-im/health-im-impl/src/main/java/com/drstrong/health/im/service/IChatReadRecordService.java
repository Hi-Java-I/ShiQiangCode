package com.drstrong.health.im.service;

import com.drstrong.health.common.request.im.ImMsgInspectionRequest;
import com.drstrong.health.common.vo.im.ImMsgRecordVO;
import com.drstrong.health.im.domain.mongo.ChatReadRecord;
import com.drstrong.health.im.domain.vo.ChatRecordVO;

import java.util.List;

/**
 * @author: zhangzhenwu
 * @date: 2024-06-26
 */
public interface IChatReadRecordService {

    Boolean getImReadUnreadSwitch();

    /**
     * 修改消息已读人
     *
     * @param msgId
     * @param from
     */
    void updateMsgReader(Long msgId, String from);

    void batchUpdateMsgReader(List<Long> msgIdList);

    /**
     * 批量处理im消息列表(填充接受人和已读人)
     *
     * @param chatRecordVOList
     */
    void fillMsgReaderInfo(List<ChatRecordVO> chatRecordVOList);


    /**
     * 批量处理im消息列表所有消息
     *
     * @param chatRecordVOList
     */
    void fillMsgAllReaderInfo(List<ChatRecordVO> chatRecordVOList);

    Boolean checkMsgReadByGroupIdUcUser(Long groupId);

    /**
     * 批量处理im消息列表所有消息(需要进行筛选)
     *
     * @param imMsgRecordVOList
     */
    void fillMsgAllReaderInfo(List<ImMsgRecordVO> imMsgRecordVOList, ImMsgInspectionRequest request);

    /**
     * 初始化消息已读记录
     *
     * @param msgId
     * @param groupId
     * @return
     */
    ChatReadRecord initChatReadRecord(Long msgId, String groupId);

    Boolean checkMsgRead(Long msgId, Long ucUserId, Integer identityType);



    Boolean checkMsgReadUcUser(Long msgId);

    void handleCacheMsgReadRecord(Long msgId);

    Boolean checkMsgReadByGroupId(Long groupId);
}
