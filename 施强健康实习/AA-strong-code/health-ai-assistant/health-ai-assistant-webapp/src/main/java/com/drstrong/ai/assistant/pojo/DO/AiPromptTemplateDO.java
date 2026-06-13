package com.drstrong.ai.assistant.pojo.DO;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * ai提示词模版
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:36 2025/7/3
 * @description ：ai提示词模版
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("ai_prompt_template")
public class AiPromptTemplateDO extends BaseDO {

    /**
     * 提示词模版unicode
     */
    private String promptTemplateUnicode;

    /**
     * 提示词模版上下文内容
     */
    private String promptTemplateContext;

}
