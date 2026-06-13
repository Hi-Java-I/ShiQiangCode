package com.drstrong.ai.assistant.controller;

import com.drstrong.ai.assistant.core.node.action.ChatAction;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.service.LlmJusticeService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * LLM法官
 *
 * @author ：liuweichen
 * @date ：2025/07/08
 * @description ：LLM法官
 */
@RestController
@RequestMapping("/chat")
public class LlmJusticeController {

    @Resource
    private LlmJusticeService llmJusticeService;
    @Autowired
    private ChatAction chat;

    @GetMapping("/justice")
    public String llmJusticeCall(@RequestParam(value = "chatId") String chatId,
            @RequestParam(value = "userContent") String userContent,
            @RequestParam(value = "bizType") String bizType,
            @RequestParam(value = "agentReply") String agentReply) {
        return llmJusticeService.llmJusticeCall(
                new Chat().setChatId(chatId).setUserContent(userContent).setBizType(bizType), agentReply);
    }
}
