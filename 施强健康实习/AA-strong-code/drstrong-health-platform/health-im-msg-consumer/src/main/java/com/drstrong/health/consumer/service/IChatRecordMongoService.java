package com.drstrong.health.consumer.service;

import com.drstrong.health.consumer.domain.UrlTrans;
import com.drstrong.health.consumer.domain.mongo.ChatRecord;
import com.mongodb.client.result.UpdateResult;

import java.util.List;

/**
 * @description: 所有mongo相关操作
 * @author: xushaohua
 * @date: 2021-8-16
 */
public interface IChatRecordMongoService {

    /**
     * 保存群聊聊天记录
     * 服务端发送系统消息也可通用
     * @param record
     * @return 需要下载并上传到七牛云的urls
     */
    void saveChatRecord(ChatRecord record);

    /**
     * 保存群聊聊天记录
     * @param recallId
     * @return
     */
    UpdateResult updateRecallMsgId(String recallId);

    /**
     * 更新mongo中的url
     * @param urlTrans
     */
    void updateUrls(List<UrlTrans> urlTrans);

}
