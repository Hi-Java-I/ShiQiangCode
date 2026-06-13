package com.drstrong.ai.assistant.service;

import com.drstrong.ai.assistant.domain.Chat;
import reactor.core.publisher.Flux;

/**
 * 聊天service
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 10:20 2025/7/4
 * @description ：聊天service
 */
public interface ChatService {
    String call(Chat chat);

    Flux<String> stream(Chat chat);

}
