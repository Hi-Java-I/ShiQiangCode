package com.drstrong.ai.assistant.model.request;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 聊天 request
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 20:56 2025/7/3
 * @description ：聊天 request
 */
@Data
@Accessors(chain = true)
public class ChatRequest {

    /**
     * 聊天唯一id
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
     * 用户输入内容
     */
    private String userContent;

    /**
     * 业务类型
     */
    private String bizType;
}
