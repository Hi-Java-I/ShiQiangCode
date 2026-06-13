package com.drstrong.health.order.utils;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.order.model.entity.OrderItemDO;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;
import java.util.List;

public class LabelDetailSerializer extends JsonSerializer<List<OrderItemDO.SkuLabelInfo>> {

    @Override
    public void serialize(List<OrderItemDO.SkuLabelInfo> skuLabelInfoList, JsonGenerator jsonGenerator,
                          SerializerProvider serializerProvider) throws IOException {
        jsonGenerator.writeString(JSONObject.toJSONString(skuLabelInfoList));
    }
}