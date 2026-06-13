package com.drstrong.health.im.util;

import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

/**
 * @author devjys
 */
@Component
public class QiWeiMessageUtil {

    private static String YT_INVENTORY_BOT_URL;

    @Value("${health.im.wechat.YT_INVENTORY_BOT_URL}")
    public  void setYtInventoryBotUrl(String ytInventoryBotUrl) {
        QiWeiMessageUtil.YT_INVENTORY_BOT_URL = ytInventoryBotUrl;
    }

    public static JSONObject send(List<String> listUser, String content) throws JSONException {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        JSONObject sendObj = new JSONObject();
        sendObj.put("msgtype", "text");
        JSONObject textObj = new JSONObject();
        textObj.put("content", content);
        textObj.put("mentioned_list", listUser);
        sendObj.put("text", textObj);
        HttpEntity<String> entity = new HttpEntity<>(sendObj.toString(), headers);
        ResponseEntity<JSONObject> response = restTemplate.postForEntity(YT_INVENTORY_BOT_URL, entity, JSONObject.class);
        return response.getBody();
    }
}
