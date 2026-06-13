package com.drstrong.ai.assistant.service;

import com.drstrong.ai.assistant.domain.Chat;
import reactor.core.publisher.Flux;

/**
 * 带大法官评判的聊天服务
 * 
 * @author ：liuweichen
 * @date ：2025/07/08
 * @description ：带大法官评判的聊天服务
 */
public interface ChatJusticeService {

    /**
     * 同步聊天并异步评判
     * 
     * @param chat 聊天参数
     * @return 聊天响应
     */
    String callWithJustice(Chat chat);

    /**
     * 流式聊天并异步评判
     * 
     * @param chat 聊天参数
     * @return 聊天响应流
     */
    Flux<String> streamWithJustice(Chat chat);
}