package com.naiterui.ehp.bs.doctor.utils;

import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

/**
 * @author chengliangliang
 */
@Slf4j
public class HttpCommonUtil {

    /**
     * 封装json请求的对象
     */
    private final static String STR_CONTENT_TYPE = "application/json";

    /**
     * 封装get请求对象
     * @param reqUrl 请求路径
     * @return String 发送返回调用get请求之后的结果
     */
    public static String sendGetRequest(String reqUrl) {
        try
        {
            log.info("调用get请求，请求路径:{}，调用开始", reqUrl);
            HttpResponse httpResponse = HttpUtil.createGet(reqUrl).execute();
            String result = httpResponse.body();
            log.info("调用get请求，请求路径:{}，返回结果:{}，调用结束", reqUrl, result);
            return result;
        }catch (Exception ex){
            log.info("调用get请求失败,请求路径:{},失败原因:{}", reqUrl, ex.getMessage());
            return StringUtils.EMPTY;
        }
    }

    /**
     * 封装post请求对象
     * @param reqUrl 请求的路径
     * @param jsonData json数据
     * @return String 发送批量请求对象
     */
    public static String sendPostRequest(String reqUrl, String jsonData, String appId) {
        try{
            log.info("调用post请求，请求路径:{},请求参数:{}，调用开始", reqUrl, jsonData);
            HttpResponse httpResponse = HttpUtil.createPost(reqUrl)
                    .header("appId", appId)
                    .contentType(STR_CONTENT_TYPE)
                    .body(jsonData)
                    .execute();
            String result = httpResponse.body();
            log.info("调用post请求，请求路径:{},请求参数:{}，返回结果:{}，调用结束", reqUrl, jsonData ,result);
            return result;
        }catch (Exception ex) {
            log.info("调用post请求失败,请求路径:{},失败原因:{}", reqUrl, ex.getMessage());
            return StringUtils.EMPTY;
        }
    }
}
