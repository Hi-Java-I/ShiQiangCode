package com.drstrong.ai.assistant.pojo.DO;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * ai回答过程日志DO
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:18 2025/8/20
 * @description ：ai回答过程日志DO
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("ai_answer_log")
public class AiAnswerLogDO extends BaseDO {

    /**
     * 聊天id，一般是群组id
     */
    private String chatId;

    /**
     * 工作流traceid
     */
    private String traceId;

    /**
     * 问题内容
     */
    private String question;


    /**
     * 用户内容 (JSON格式)
     */
    private String userContext;

    /**
     * 回答内容 (JSON格式)
     */
    private String answerContext;
}
