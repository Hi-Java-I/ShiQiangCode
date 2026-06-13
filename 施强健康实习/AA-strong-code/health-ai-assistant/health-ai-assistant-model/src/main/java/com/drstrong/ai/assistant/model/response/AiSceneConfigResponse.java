package com.drstrong.ai.assistant.model.response;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * ai场景配置response
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:11 2025/7/7
 * @description ：ai场景配置response
 */
@Data
@Accessors(chain = true)
public class AiSceneConfigResponse {
    /**
     * 主键id
     */
    private Long id;

    /**
     * 场景码
     */
    private String sceneCode;

    /**
     * 场景描述
     */
    private String sceneDesc;

    /**
     * 场景有效期，单位秒（s）
     */
    private Integer sceneValidity;
}
