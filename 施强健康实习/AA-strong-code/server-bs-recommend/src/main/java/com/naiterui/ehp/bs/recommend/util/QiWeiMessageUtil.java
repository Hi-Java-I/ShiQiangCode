package com.naiterui.ehp.bs.recommend.util;

import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * @author zzw
 */
@Component
public class QiWeiMessageUtil {

    public static final String ASIGN_REMIND_BOT_URL = "https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=dfd2f517-a4fc-42e2-9773-7ba8884230ed";

    public static JSONObject send(List<String> listUser, String content) throws JSONException {
        RestTemplate restTemplate = new RestTemplate();
        // 解决中文乱码
        restTemplate.getMessageConverters().set(1, new StringHttpMessageConverter(StandardCharsets.UTF_8));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        JSONObject sendObj = new JSONObject();
        sendObj.put("msgtype", "text");
        JSONObject textObj = new JSONObject();
        textObj.put("content", content);
        textObj.put("mentioned_list", listUser);
        sendObj.put("text", textObj);
        HttpEntity<String> entity = new HttpEntity<>(sendObj.toString(), headers);
        ResponseEntity<JSONObject> response = restTemplate.postForEntity(ASIGN_REMIND_BOT_URL, entity, JSONObject.class);
        return response.getBody();
    }

    public static JSONObject sendWithUrl(List<String> listUser, String content, String url) throws JSONException {
        RestTemplate restTemplate = new RestTemplate();
        // 解决中文乱码
        restTemplate.getMessageConverters().set(1, new StringHttpMessageConverter(StandardCharsets.UTF_8));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        JSONObject sendObj = new JSONObject();
        sendObj.put("msgtype", "text");
        JSONObject textObj = new JSONObject();
        textObj.put("content", content);
        textObj.put("mentioned_list", listUser);
        sendObj.put("text", textObj);
        HttpEntity<String> entity = new HttpEntity<>(sendObj.toString(), headers);
        ResponseEntity<JSONObject> response = restTemplate.postForEntity(url, entity, JSONObject.class);
        return response.getBody();
    }

    public static JSONObject sendWithUrlMarkDown(List<String> listUser, String content, String url) throws JSONException {
        RestTemplate restTemplate = new RestTemplate();
        // 解决中文乱码
        restTemplate.getMessageConverters().set(1, new StringHttpMessageConverter(StandardCharsets.UTF_8));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        JSONObject sendObj = new JSONObject();
        sendObj.put("msgtype", "markdown");
        JSONObject textObj = new JSONObject();
        textObj.put("content", content);
        textObj.put("mentioned_mobile_list", listUser);
        sendObj.put("markdown", textObj);
        HttpEntity<String> entity = new HttpEntity<>(sendObj.toString(), headers);
        ResponseEntity<JSONObject> response = restTemplate.postForEntity(url, entity, JSONObject.class);
        return response.getBody();
    }
}
