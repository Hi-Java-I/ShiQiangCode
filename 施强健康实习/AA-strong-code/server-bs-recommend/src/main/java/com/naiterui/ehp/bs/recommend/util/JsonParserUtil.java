package com.naiterui.ehp.bs.recommend.util;

import com.alibaba.fastjson.JSONObject;

import com.drstrong.health.common.model.Result;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonParserUtil {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static <T> Result<T> parseResult(JSONObject jsonObject, TypeReference<Result<T>> typeReference) {
        try {
            String jsonStr = jsonObject.toJSONString();
            return objectMapper.readValue(jsonStr, typeReference);
        } catch (Exception e) {
            throw new RuntimeException("JSON解析失败", e);
        }
    }
}
