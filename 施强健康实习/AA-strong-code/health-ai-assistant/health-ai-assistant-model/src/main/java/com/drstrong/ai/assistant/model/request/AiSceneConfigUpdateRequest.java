package com.drstrong.ai.assistant.model.request;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * ai场景配置更新request
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:35 2025/7/7
 * @description ：ai场景配置更新request
 */
@Data
@Accessors(chain = true)
public class AiSceneConfigUpdateRequest {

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
     * 场景有效期
     */
    private Integer sceneValidity;
}
