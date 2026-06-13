package com.drstrong.ai.assistant.core.chatmodel;

import com.alibaba.ttl.TransmittableThreadLocal;
import com.drstrong.ai.assistant.domain.Chat;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import reactor.core.publisher.Flux;

/**
 * AI模型抽象类
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:55 2025/7/1
 * @description ：AI模型抽象类
 */
public abstract class AbstractChatModel {

    /**
     * 链路追踪ID
     */
    protected static final ThreadLocal<String> TRACE_ID = new TransmittableThreadLocal<>();

    protected ChatClient chatClient;
    protected ChatMemoryRepository chatMemoryRepository;

    /**
     * 聊天-阻塞式
     * @param chat 聊天对象
     * @return ChatResponse
     */
    public abstract ChatResponse callChat(Chat chat);

    /**
     * 聊天-流式
     * @param chat 聊天对象
     * @return ChatResponse
     */
    public abstract Flux<ChatResponse> streamChat(Chat chat);


    public ChatMemory getChatMemory() {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(chatMemoryRepository)
                .maxMessages(10000)
                .build();
    }

    public static String getTraceId() {
        return TRACE_ID.get();
    }

    public static void setTraceId(String traceId) {
        TRACE_ID.set(traceId);
    }
}
