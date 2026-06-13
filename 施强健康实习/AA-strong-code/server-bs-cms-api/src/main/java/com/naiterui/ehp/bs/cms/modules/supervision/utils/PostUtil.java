package com.naiterui.ehp.bs.cms.modules.supervision.utils;

import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import lombok.extern.slf4j.Slf4j;


import java.util.ArrayList;
import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/6/16
 * @Description:
 */
@Slf4j
public class PostUtil {
    static String apiUrl = "https://openapi.zjjgpt.com/openapi/gateway";
    static String appKey = "ngari5ef021c1e6fe3a29";
    static String appSecret = "e6fe3a298e776a6f";
    static String encodingAesKey = "5ef021c19cd0501b";
    static String serviceId = "his.provinceDataUploadService";

    public PostUtil() {
    }

    public static ResponseEntity<HisResponseTO> post(String method, Object param) {
        HisResponseTO hisResponse = new HisResponseTO();
        Client client = new Client(apiUrl, appKey, appSecret, encodingAesKey);
        List bodyList = new ArrayList();
        bodyList.add(param);
        Request request = new Request(serviceId, method, bodyList);
        Response response = null;

        try {
            response = client.execute(request);
        } catch (Exception var9) {
            log.error("请求发生异常",var9);
        }
        log.info("请求method body:{},{},{}",method,param,JSONUtils.toString(response));
        if (response.isSuccess()) {
            JSONResponseBean result = response.getJsonResponseBean();
            Object body = result.getBody();
            if (body != null) {
                hisResponse = (HisResponseTO)JSONUtils.parse(JSONUtils.toString(body), HisResponseTO.class);
            }
            return ResposeUtil.responseEntity(hisResponse);
        } else {
            hisResponse.setMsgCode("error");
            hisResponse.setMsg(response.getCaErrorMsg() == null ? response.getErrorMessage() : "");
            return ResposeUtil.responseEntity(hisResponse);
        }
    }

    public static String getApiUrl() {
        return apiUrl;
    }

    public static void setApiUrl(String apiUrl) {
        apiUrl = apiUrl;
    }

    public static String getAppKey() {
        return appKey;
    }

    public static void setAppKey(String appKey) {
        appKey = appKey;
    }

    public static String getAppSecret() {
        return appSecret;
    }

    public static void setAppSecret(String appSecret) {
        appSecret = appSecret;
    }

    public static String getEncodingAesKey() {
        return encodingAesKey;
    }

    public static void setEncodingAesKey(String encodingAesKey) {
        encodingAesKey = encodingAesKey;
    }
}