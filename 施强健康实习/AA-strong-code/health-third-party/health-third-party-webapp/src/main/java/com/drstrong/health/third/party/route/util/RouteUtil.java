package com.drstrong.health.third.party.route.util;

import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import org.apache.commons.lang.text.StrSubstitutor;

import java.util.HashMap;
import java.util.Map;

/**
 * @Description 工具类
 * @Author qiaojie
 **/
public class RouteUtil {

    public static String getMappingKey(String callbackType, String businessId){
        Map map = new HashMap<>(4);
        map.put("callbackType", callbackType);
        map.put("businessId", businessId);
        return new StrSubstitutor(map).replace(RouteConstant.ROUTE_MAPPING_KEY);
    }

    public static void main(String[] args) {
        Map map = new HashMap<>(4);
        map.put("callbackType", "MiddlePlatformPay");
        map.put("businessId", "T0011306259");
        System.out.println(new StrSubstitutor(map).replace(RouteConstant.ROUTE_MAPPING_KEY));
    }
}
