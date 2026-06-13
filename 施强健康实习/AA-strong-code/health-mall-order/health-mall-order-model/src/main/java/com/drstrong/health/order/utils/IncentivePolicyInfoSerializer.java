package com.drstrong.health.order.utils;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.order.model.entity.OrderItemDO;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;
import java.util.List;

public class IncentivePolicyInfoSerializer extends JsonSerializer<List<OrderItemDO.SkuIncentivePolicyInfo>> {

    @Override
    public void serialize(List<OrderItemDO.SkuIncentivePolicyInfo> skuLabelInfoList, JsonGenerator jsonGenerator,
                          SerializerProvider serializerProvider) throws IOException {
        jsonGenerator.writeString(JSONObject.toJSONString(skuLabelInfoList));
    }
}