package com.drstrong.health.order.utils;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.order.model.entity.OrderItemDO;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;
import java.util.List;

public class LabelDetailDeserialize extends JsonDeserializer<List<OrderItemDO.SkuLabelInfo>> {

    @Override
    public List<OrderItemDO.SkuLabelInfo> deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String json = p.getText();
        List<OrderItemDO.SkuLabelInfo> skuLabelInfoList = JSONObject.parseArray(json, OrderItemDO.SkuLabelInfo.class);
        return skuLabelInfoList;
    }
}