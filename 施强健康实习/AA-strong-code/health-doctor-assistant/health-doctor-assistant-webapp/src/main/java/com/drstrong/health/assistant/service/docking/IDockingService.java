package com.drstrong.health.assistant.service.docking;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.request.docking.event.ChatEventRequest;
import com.drstrong.health.assistant.model.request.docking.event.DetailDockingEvent;
import com.drstrong.health.common.model.Result;

public interface IDockingService {
    /**
     * 处理接收到乐桃工单平台请求
     * @param request
     * @return
     */
    Result<Void> receive(JSONObject jsonObject);

    /**
     * 组装事件
     * @param request
     * @return
     */
    Result<DetailDockingEvent> buildEvent(ChatEventRequest request);

    Result<Void> send(DetailDockingEvent request);

}
