package com.drstrong.health.assistant.config;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.feign.ILeTaoWorkOrderFeignClient;
import com.drstrong.health.assistant.model.request.docking.event.WorkOrderBaseRequest;
import com.drstrong.health.assistant.model.request.docking.prviatechat.docking.prviatechat.BindDaRequest;
import com.drstrong.health.assistant.model.request.docking.prviatechat.docking.prviatechat.CreatePrivateChatWorkOrderRequest;
import com.drstrong.health.assistant.model.request.docking.prviatechat.docking.prviatechat.FinishPrivateChatWorkOrderRequest;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class LeTaoWorkOrderFeignFallbackFactory implements FallbackFactory<ILeTaoWorkOrderFeignClient> {
    @Override
    public ILeTaoWorkOrderFeignClient create(Throwable cause) {
        return new ILeTaoWorkOrderFeignClient() {
            @Override
            public JSONObject sendCreateWorkOrder(CreatePrivateChatWorkOrderRequest request) {
                return returnJSONObject(cause);
            }

            @Override
            public JSONObject sendCompleteWorkOrder(FinishPrivateChatWorkOrderRequest request) {
                return returnJSONObject(cause);
            }

            @Override
            public JSONObject sendBindWorkOrder(BindDaRequest request) {
                return returnJSONObject(cause);
            }
        };
    }

    private JSONObject returnJSONObject(Throwable cause){
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("code","200");
        jsonObject.put("message",cause.getMessage());
        jsonObject.put("success",false);
        return jsonObject;
    }
}
