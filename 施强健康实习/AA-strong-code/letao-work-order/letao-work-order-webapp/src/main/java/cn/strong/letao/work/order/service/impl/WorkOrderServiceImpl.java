package cn.strong.letao.work.order.service.impl;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.config.MqProperties;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.service.WorkOrderService;
import cn.strong.model.auth.BaseUserInfo;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

@Service
@Slf4j
public class WorkOrderServiceImpl implements WorkOrderService {
    @Resource
    Map<String,WorkOrderEventHandler> workOrderEventHandlerMap;
    @Resource
    RocketMQTemplate rocketMQTemplate;
    @Resource
    GlobalCommonEventHandler globalCommonEventHandler;

    @Override
    public Object eventHandler(JSONObject request) {
        //同步处理
        String eventHandler=getEventHandler(request);
        WorkOrderEventHandler handler=workOrderEventHandlerMap.get(eventHandler);
        Asserts.notNull(handler,"事件处理器:"+eventHandler+" 不存在!");
        WorkOrderEvent event = WorkOrderEvent.create(handler.parseRequest(request.toString()));
        handler.handle(event);
        return event.response();
    }

    @Override
    public Object asyncEventHandler(JSONObject request) {
        String eventHandler=getEventHandler(request);
        WorkOrderEventHandler handler=workOrderEventHandlerMap.get(eventHandler);
        Asserts.notNull(handler,"事件名称不存在!");
        //投递到mq
        String destination= MqProperties.commonTopic +MqProperties.SEPARATOR+MqProperties.EVENT_TAG;
        rocketMQTemplate.syncSend(destination,request);
        return "success";
    }

    @Override
    public Object eventHandler(JSONObject request, BaseUserInfo userInfo) {
        //同步处理
        String eventHandler = getEventHandler(request);
        WorkOrderEventHandler handler = workOrderEventHandlerMap.get(eventHandler);
        Asserts.notNull(handler, "事件处理器:" + handler + " 不存在!");
        Asserts.notNull(userInfo, "获取不到当前用户信息");
        request.put("baseUserInfo", userInfo);
        WorkOrderEvent event = WorkOrderEvent.create(handler.parseRequest(request.toString()));
        handler.handle(event);
        return event.response();
    }

    private String getEventHandler(JSONObject request) {
        Asserts.notNull(request,"请求参数不能为空");
        log.info("事件请求参数="+JsonUtils.toJSONString(request));
        String eventName = request.getString("eventName");
        Asserts.notEmpty(eventName,"事件名称不能为空");
        return eventName+"Handler";
    }

}
