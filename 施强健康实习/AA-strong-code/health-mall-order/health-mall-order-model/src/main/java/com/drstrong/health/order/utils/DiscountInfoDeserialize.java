package com.drstrong.health.order.utils;

import com.drstrong.health.order.model.entity.OrderItemDO;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;

public class DiscountInfoDeserialize extends JsonDeserializer<OrderItemDO.OrderDiscountInfo> {

    @Override
    public OrderItemDO.OrderDiscountInfo deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String json = p.getText();
        OrderItemDO.OrderDiscountInfo discountInfo = new ObjectMapper().readValue(json, OrderItemDO.OrderDiscountInfo.class);
        return discountInfo;
    }
}