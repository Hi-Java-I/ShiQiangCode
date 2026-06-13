package com.drstrong.ai.assistant.convert;

import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.factory.Mappers;

/**
 * ai场景配置convert
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:11 2025/7/3
 * @description ：ai场景配置convert
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface AiSceneConfigConvert {
    AiSceneConfigConvert INSTANCE = Mappers.getMapper(AiSceneConfigConvert.class);
}
