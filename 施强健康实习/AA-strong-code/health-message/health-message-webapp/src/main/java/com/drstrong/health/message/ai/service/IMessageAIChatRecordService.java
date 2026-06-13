package com.drstrong.health.message.ai.service;

/**
 * @description: AI消息内容服务类
 * @author: zhangzhenwu
 * @date: 2024-12-25
 */
public interface IMessageAIChatRecordService {

    /**
     * 修改AI消息内容
     *
     * @param uui
     * @param createdBy
     * @param content
     */
    void updateMessageAIChatRecordById(String uui, Long createdBy, String content, Integer aiStyle);
}
