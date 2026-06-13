package com.drstrong.ai.assistant.service.impl;

import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.service.ChatJusticeService;
import com.drstrong.ai.assistant.service.ChatService;
import com.drstrong.ai.assistant.service.LlmJusticeService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * 带大法官评判的聊天服务实现
 * 
 * @author ：liuweichen
 * @date ：2025/07/08
 * @description ：带大法官评判的聊天服务实现
 */
@Slf4j
@Service
public class ChatJusticeServiceImpl implements ChatJusticeService {

    @Resource
    private ChatService chatService;

    @Resource
    private LlmJusticeService llmJusticeService;

    @Resource(name = "llmJusticeExecutor")
    private ThreadPoolExecutor llmJusticeExecutor;

    @Override
    public String callWithJustice(Chat chat) {
        // 先获取聊天响应
        String response = chatService.call(chat);

        // 异步调用大法官评判
        asyncJudge(chat, response);

        return response;
    }

    @Override
    public Flux<String> streamWithJustice(Chat chat) {
        // 获取流式响应
        Flux<String> responseFlux = chatService.stream(chat);

        // 使用 cache() 来确保多个订阅者可以共享同一个流
        Flux<String> cachedFlux = responseFlux.cache();

        // 创建一个用于收集完整响应的订阅
        cachedFlux.collectList()
                .subscribe(chunks -> {
                    String fullResponse = String.join("", chunks);
                    asyncJudge(chat, fullResponse);
                });

        // 返回缓存的流给客户端
        return cachedFlux;
    }

    /**
     * 异步执行大法官评判
     * 
     * @param originalChat 原始聊天参数
     * @param response     聊天响应
     */
    private void asyncJudge(Chat originalChat, String response) {
        llmJusticeExecutor.execute(() -> {
            try {
                Chat justiceChat = new Chat()
                        .setChatId(originalChat.getChatId())
                        .setUserContent(originalChat.getUserContent())
                        .setBizType("llmJustice");
                llmJusticeService.llmJusticeCall(justiceChat, response);
            } catch (Exception e) {
                log.error("大法官评判异常, chatId: {}, error: ", originalChat.getChatId(), e);
            }
        });
    }
}