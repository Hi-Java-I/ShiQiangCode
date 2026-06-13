package com.drstrong.health.assistant.strategy.ai.workOrder;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.request.ai.workOrder.AiWorkOrderCreateReq;

import java.util.Set;

/**
 * @Author: xck
 * @Date: 2025/10/14 9:29
 */
public interface IAiWorkOrderStrategy {

    /**
     * 创建工单，返回创建成功的工单 id 集合
     */
    Set<Long> createWorkOrders(AiWorkOrderCreateReq req);
}
