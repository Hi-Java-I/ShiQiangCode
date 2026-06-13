package com.drstrong.health.consumer.mq.service;

import com.drstrong.health.consumer.domain.mongo.ChatRecord;

/**
 * 事件中心回调service层
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/8/2
 */
public interface ConsumerMqService {

    /**
     * 消息发送后回调
     */
    void afterSend(String message);

    /**
     * 处理图片视频文件的下载和上传七牛云
     */
    void imFile(String message);


    void sendMessageEfficacyTracking(ChatRecord record);
}
