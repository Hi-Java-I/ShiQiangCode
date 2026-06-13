package com.drstrong.ai.assistant.model.response;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * ai提示词模版response
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 14:43 2025/7/7
 * @description ：ai提示词模版response
 */
@Data
@Accessors(chain = true)
public class AiPromptTemplateResponse {
    /**
     * 主键id
     */
    private Long id;

    /**
     * 提示词模版唯一码
     */
    private String promptTemplateUnicode;

    /**
     * 提示词模版内容
     */
    private String promptTemplateContext;

}
