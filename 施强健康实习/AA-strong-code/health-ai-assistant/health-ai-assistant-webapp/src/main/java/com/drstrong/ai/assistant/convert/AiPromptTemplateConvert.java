package com.drstrong.ai.assistant.convert;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * ai提示词模版转换器
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:47 2025/7/3
 * @description ：ai提示词模版转换器
 */
@Mapper(nullValueCheckStrategy = org.mapstruct.NullValueCheckStrategy.ALWAYS)
public interface AiPromptTemplateConvert {

    AiPromptTemplateConvert INSTANCE = Mappers.getMapper(AiPromptTemplateConvert.class);
}
