package com.drstrong.ai.assistant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.ai.assistant.pojo.DO.AiPromptTemplateDO;

/**
 * ai提示词模版mapper
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:41 2025/7/3
 * @description ：ai提示词模版mapper
 */
public interface AiPromptTemplateMapper extends BaseMapper<AiPromptTemplateDO> {
    default AiPromptTemplateDO getByUnicode(String unicode) {
        return selectOne(Wrappers.lambdaQuery(AiPromptTemplateDO.class)
                .eq(AiPromptTemplateDO::getPromptTemplateUnicode, unicode));
    }
}
