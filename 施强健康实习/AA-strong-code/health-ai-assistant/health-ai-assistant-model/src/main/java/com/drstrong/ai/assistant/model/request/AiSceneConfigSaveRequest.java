package com.drstrong.ai.assistant.model.request;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 场景配置保存request
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:31 2025/7/7
 * @description ：场景配置保存request
 */
@Data
@Accessors(chain = true)
public class AiSceneConfigSaveRequest {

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
