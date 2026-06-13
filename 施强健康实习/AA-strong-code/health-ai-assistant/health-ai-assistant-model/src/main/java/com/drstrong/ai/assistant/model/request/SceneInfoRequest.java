package com.drstrong.ai.assistant.model.request;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * AI服务场景扩展信息
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 10:09 2025/8/20
 * @description ：AI服务场景扩展信息
 */
@Data
@Accessors(chain = true)
public class SceneInfoRequest {
    /**
     * 业务场景id
     */
    private String businessId;
    /**
     * 业务类型
     */
    private Integer businessType;
    /**
     * 群组id
     */
    private String groupId;
}
