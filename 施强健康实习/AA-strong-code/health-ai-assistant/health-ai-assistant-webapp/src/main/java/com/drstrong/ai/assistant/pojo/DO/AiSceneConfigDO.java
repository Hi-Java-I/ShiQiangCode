package com.drstrong.ai.assistant.pojo.DO;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * ai场景配置DO
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:51 2025/7/3
 * @description ：ai场景配置DO
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("ai_scene_config")
public class AiSceneConfigDO extends BaseDO {

    /**
     * 场景编码
     */
    private String sceneCode;

    /**
     * 工作流编码
     */
    private String graphCode;

    /**
     * 场景描述
     */
    private String sceneDesc;

    /**
     * 场景有效期类型 1:按秒延时 2-特殊策略
     */
    private Integer sceneValidityType;

    /**
     * 场景有效期
     */
    private String sceneValidity;
}
