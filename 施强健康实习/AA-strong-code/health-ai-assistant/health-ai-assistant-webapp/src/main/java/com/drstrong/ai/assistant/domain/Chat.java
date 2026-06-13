package com.drstrong.ai.assistant.domain;

import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.ai.chat.messages.Message;

/**
 * 对话chat
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:57 2025/7/1
 * @description ：对话chat
 */
@Data
@Accessors(chain = true)
public class Chat {
    /**
     * 聊天唯一标识
     */
    private String chatId;

    /**
     * 患者ucUserId
     */
    private Long patientUcUserId;

    /**
     * 医生ucUserId
     */
    private Long doctorUcUserId;

    /**
     * 用户输入聊天内容
     */
    private String userContent;

    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 系统提示词
     */
    private Message systemContent;

    /**
     * 聊天是否记忆
     */
    private Boolean isMemory = false;
}
