package com.drstrong.ai.assistant.model.enums;

import com.drstrong.ai.assistant.model.constants.ChatModelConstant;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 模型枚举类
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:00 2025/7/3
 * @description ：模型枚举类
 */
@Getter
@AllArgsConstructor
public enum ChatModelEnum {

    /**
     * 模型枚举类
     */
    STRONG_7B(ChatModelConstant.STRONG_7B_CHAT_MODEL, "strong-small","施强7B小模型，用于判断"),
    STRONG_RAG_CHAT(ChatModelConstant.STRONG_RAG_CHAT_MODEL, "strong-general-adb", "施强RAG+大模型，"),
    STRONG_CHUNK(ChatModelConstant.STRONG_CHUNK_MODEL, "strong-chunks", "施强RAG,用于文档召回"),
    STRONG_CHAT(ChatModelConstant.STRONG_CHAT_MODEL, "strong-large", "施强大模型，只有大模型"),
    STRONG_CHUNK_ADB(ChatModelConstant.STRONG_CHUNK_ADB_MODEL, "strong-chunks-adb", "施强RAG,用于文档召回,底层使用adb"),
    STRONG_CHUNK_MEDICINE(ChatModelConstant.STRONG_CHUNK_MEDICINE_MODEL, "strong-chunks-medicine", "施强药品RAG(不包含FAQ),用于文档召回"),
    STRONG_FOLLOW_UP_CHUNKS_ADB(ChatModelConstant.STRONG_FOLLOW_UP_CHUNKS_ADB_MODEL, "follow-up-visit-chunks", "施强RAG,用于文档召回,底层使用adb(复诊相关)"),
    ;

    private final String code;
    private final String modelName;
    private final String desc;

    public static ChatModelEnum getByCode(String code) {
        return Arrays.stream(ChatModelEnum.values())
                .filter(item -> item.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("未找到对应的模型"));
    }
}
