package com.drstrong.ai.assistant.service;

import com.drstrong.ai.assistant.domain.Chat;

public interface LlmJusticeService {
    String llmJusticeCall(Chat chat, String question);
}
