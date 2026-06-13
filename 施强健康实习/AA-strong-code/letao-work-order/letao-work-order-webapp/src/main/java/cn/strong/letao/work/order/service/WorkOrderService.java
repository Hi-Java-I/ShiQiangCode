package cn.strong.letao.work.order.service;

import cn.strong.model.auth.BaseUserInfo;
import com.alibaba.fastjson.JSONObject;

/**
 * 工单服务
 */
public interface WorkOrderService {
    /**
     * 工单事件处理--同步接口
     * @param request 请求参数
     * @return 返回值
     */
    Object eventHandler(JSONObject request);

    /**
     * 工单事件处理-异步接口
     * @param request 请求参数
     * @return 返回值
     */
    Object asyncEventHandler(JSONObject request);

    Object eventHandler(JSONObject request, BaseUserInfo userInfo);
}
