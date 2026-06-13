package com.drstrong.health.assistant.feign;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.config.LeTaoWorkOrderFeignFallbackFactory;
import com.drstrong.health.assistant.config.LetaoClientConfiguration;
import com.drstrong.health.assistant.model.request.docking.event.WorkOrderBaseRequest;
import com.drstrong.health.assistant.model.request.docking.prviatechat.WorkOrderEventRequest;
import com.drstrong.health.assistant.model.request.docking.prviatechat.docking.prviatechat.BindDaRequest;
import com.drstrong.health.assistant.model.request.docking.prviatechat.docking.prviatechat.CreatePrivateChatWorkOrderRequest;
import com.drstrong.health.assistant.model.request.docking.prviatechat.docking.prviatechat.FinishPrivateChatWorkOrderRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "${letao.wo.feign.client.service-name}", url = "${letao.wo.feign.client.url}", fallbackFactory = LeTaoWorkOrderFeignFallbackFactory.class, configuration = LetaoClientConfiguration.class)
public interface ILeTaoWorkOrderFeignClient {
    /**
     * 调用茴茴健康的接口，创建私聊工单
     *
     * @param request
     */
    @PostMapping(value = "/private-chat/event")
    JSONObject sendCreateWorkOrder(@RequestBody CreatePrivateChatWorkOrderRequest request);

    /**
     * 调用茴茴健康的接口，完成私聊工单
     *
     * @param request
     */
    @PostMapping(value = "/private-chat/event")
    JSONObject sendCompleteWorkOrder(@RequestBody FinishPrivateChatWorkOrderRequest request);

    /**
     * 调用茴茴健康的接口，绑定私聊工单
     *
     * @param request
     * @return
     */
    @PostMapping(value = "/private-chat/event")
    JSONObject sendBindWorkOrder(@RequestBody BindDaRequest request);

}
