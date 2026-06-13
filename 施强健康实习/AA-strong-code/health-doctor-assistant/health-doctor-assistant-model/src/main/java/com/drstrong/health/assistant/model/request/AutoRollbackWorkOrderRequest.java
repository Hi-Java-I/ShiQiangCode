package com.drstrong.health.assistant.model.request;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 自动回滚工单request
 *
 * @Author ：leonis wu
 * @Date ： Created in 14:33 2024/8/25
 * @Description： 自动回滚工单request
 * @Modified By：
 */
@Data
@Accessors(chain = true)
public class AutoRollbackWorkOrderRequest {

    /**
     * 待回滚工单id
     */
    private Long workOrderId;
}
