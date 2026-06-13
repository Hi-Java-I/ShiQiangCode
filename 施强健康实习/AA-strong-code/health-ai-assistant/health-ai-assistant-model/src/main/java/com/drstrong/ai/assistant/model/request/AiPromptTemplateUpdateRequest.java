package com.drstrong.ai.assistant.model.request;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * ai提示词模版更新request
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:05 2025/7/7
 * @description ：ai提示词模版更新request
 */
@Data
@Accessors(chain = true)
public class AiPromptTemplateUpdateRequest {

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
