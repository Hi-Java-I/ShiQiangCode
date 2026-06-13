package com.drstrong.health.assistant.mq.service;


import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;

/**
 * @author qiaojie
 * @description 解析事件请求
 **/
public interface IDealEventStrategy {

    /**
     * 解析事件请求
     *
     * @param request
     * @return
     */
    JSONObject dealEventRequest(WorkOrderEventRequest request);

    /**
     * 幂等校验
     *
     * @param request
     * @return
     */
    Boolean preventRepeatCheck(WorkOrderEventRequest request);

    /**
     * 工单操作幂等实现:工单创建接口返回success表示工单创建成功
     * 备注:(redis缓存配置)
     * key: 工单时间名称 + 分隔符 + 工单业务ID
     * value: 工单业务ID
     *
     * @param request
     * @return
     */
    void preventRepeat(WorkOrderEventRequest request, JSONObject response);

}
