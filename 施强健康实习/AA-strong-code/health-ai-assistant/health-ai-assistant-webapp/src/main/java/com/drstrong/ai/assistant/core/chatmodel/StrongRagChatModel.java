package com.drstrong.ai.assistant.core.chatmodel;

import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.cloud.ai.memory.jdbc.JdbcChatMemoryRepository;
import com.drstrong.ai.assistant.core.advisors.StrongLoggerAdvisor;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.model.constants.ChatModelConstant;
import com.drstrong.ai.assistant.model.enums.ChatModelEnum;
import com.google.common.base.Stopwatch;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import static org.springframework.ai.chat.client.advisor.vectorstore.VectorStoreChatMemoryAdvisor.TOP_K;
import static org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID;

/**
 * 施强集成RAG模型-用于文档召回
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:59 2025/7/1
 * @description ：施强集成RAG模型-用于文档召回
 */
@Component(value = ChatModelConstant.STRONG_RAG_CHAT_MODEL)
@Slf4j
public class StrongRagChatModel extends AbstractChatModel {

    public StrongRagChatModel(@Qualifier("openAiChatModel") ChatModel openAiChatModel,
            JdbcChatMemoryRepository chatMemoryRepository) {
        this.chatMemoryRepository = chatMemoryRepository;
        OpenAiChatOptions openAiChatOptions = OpenAiChatOptions.fromOptions((OpenAiChatOptions) openAiChatModel.getDefaultOptions());
        openAiChatOptions.setModel(ChatModelEnum.STRONG_RAG_CHAT.getModelName());
        this.chatClient = ChatClient.builder(openAiChatModel)
                .defaultOptions(openAiChatOptions)
                .defaultAdvisors(SpringUtil.getBean(StrongLoggerAdvisor.class))
                .build();
    }

    @Override
    public ChatResponse callChat(Chat chat) {
        ChatClient.ChatClientRequestSpec chatClientRequestSpec = chatClient.prompt(new Prompt(chat.getSystemContent()))
                .user(StrUtil.isEmpty(chat.getUserContent()) ? "无" : chat.getUserContent());
        chatClientRequestSpec.advisors(advisorSpec -> advisorSpec.param(ChatModelConstant.CHAT_BO, chat));
        if (chat.getIsMemory()) {
            chatClientRequestSpec.advisors(MessageChatMemoryAdvisor.builder(getChatMemory()).build())
                    .advisors(advisorSpec -> advisorSpec.param(CONVERSATION_ID, chat.getChatId()).param(TOP_K, 6));
        }
        ChatResponse chatResponse = chatClientRequestSpec.call()
                .chatResponse();
        return chatResponse;
    }

    @Override
    public Flux<ChatResponse> streamChat(Chat chat) {
        log.info("strong rag stream 调用，chat:{}", chat);
        Stopwatch stopwatch = Stopwatch.createStarted();
        ChatClient.ChatClientRequestSpec chatClientRequestSpec = chatClient.prompt(new Prompt(chat.getSystemContent()))
                .user(StrUtil.isEmpty(chat.getUserContent()) ? "无" : chat.getUserContent());
        chatClientRequestSpec.advisors(advisorSpec -> advisorSpec.param(ChatModelConstant.CHAT_BO, chat));
        if (chat.getIsMemory()) {
            chatClientRequestSpec.advisors(MessageChatMemoryAdvisor.builder(getChatMemory()).build())
                    .advisors(advisorSpec -> advisorSpec.param(CONVERSATION_ID, chat.getChatId()).param(TOP_K, 6));
        }
        Flux<ChatResponse> chatResponseFlux = chatClientRequestSpec.stream()
                .chatResponse();
        log.info("strong rag stream 调用结束，耗时：{}ms", stopwatch.elapsed().toMillis());
        return chatResponseFlux;
    }
}
