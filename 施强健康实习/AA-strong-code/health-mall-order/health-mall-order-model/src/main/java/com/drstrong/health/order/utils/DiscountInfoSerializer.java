package com.drstrong.health.order.utils;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.order.model.entity.OrderItemDO;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

public class DiscountInfoSerializer extends JsonSerializer<OrderItemDO.OrderDiscountInfo> {

    @Override
    public void serialize(OrderItemDO.OrderDiscountInfo discountInfo, JsonGenerator jsonGenerator,
                          SerializerProvider serializerProvider) throws IOException {
        jsonGenerator.writeString(JSONObject.toJSONString(discountInfo));
    }
}