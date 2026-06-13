package com.drstrong.health.user.utils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;


public class JsonUtils {
    public static boolean jsonArrayContains(String jsonArrayStr, String value) {
        try {
            JSONArray array = JSONArray.parseArray(jsonArrayStr);
            return array.contains(value);
        } catch (Exception e) {
            return false;
        }
    }

    public static JSONObject parseJsonObject(String json) {
        try {
            return JSONObject.parseObject(json);
        } catch (Exception e) {
            return new JSONObject();
        }
    }
}
