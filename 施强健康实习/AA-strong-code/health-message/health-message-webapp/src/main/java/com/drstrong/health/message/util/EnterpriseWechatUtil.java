package com.drstrong.health.message.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Slf4j
public class EnterpriseWechatUtil {
    private EnterpriseWechatUtil() {

    }

    public static void sendMarkdownMsg(String message, String webhook) {
        sendMarkdownMsg(message, webhook, false, null);
    }

    public static void sendMarkdownMsg(String message, String webhook, boolean atAll, Set<String> mobiles) {
        if (CharSequenceUtil.isEmpty(webhook)) {
            return;
        }
        Map<String, Object> data = new HashMap<>(2);
        String contextType = "markdown";

        Map<String, Object> sub = new HashMap<>(2);
        List<String> ats = new ArrayList<>();
        if (CollUtil.isNotEmpty(mobiles) || atAll) {
            if (mobiles != null) {
                ats.addAll(mobiles);
            }
            if (atAll) {
                ats.add("@all");
            }
        }

        data.put("msgtype", contextType);
        sub.put("content", message);
        data.put(contextType, sub);

        String post = HttpUtil.post(webhook, JSON.toJSONString(data));
        log.info("发送数据：{}", JSON.toJSONString(data));
        if (log.isDebugEnabled()) {
            log.debug("response:{}", post);
        }
        if (CollUtil.isNotEmpty(ats)) {
            String atsPost = HttpUtil.post(webhook, JSON.toJSONString(buildAtMsg(ats, message)));
            if (log.isDebugEnabled()) {
                log.info("response:{}", atsPost);
            }
        }
    }

    private static Map<String, Object> buildAtMsg(List<String> ats, String message) {
        Map<String, Object> data = new HashMap<>(2);
        Map<String, Object> sub = new HashMap<>(2);
        sub.put("content",message);
        sub.put("mentioned_mobile_list", ats);
        data.put("msgtype", "text");
        data.put("text", sub);
        return data;
    }

    public static void sendTextMsg(List<String> listUser, String content, String url) throws JSONException {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        JSONObject sendObj = new JSONObject();
        sendObj.put("msgtype", "text");
        JSONObject textObj = new JSONObject();
        textObj.put("content", content);
        textObj.put("mentioned_mobile_list", listUser);
        sendObj.put("text", textObj);
        HttpEntity<String> entity = new HttpEntity<>(sendObj.toString(), headers);
        ResponseEntity<JSONObject> body = restTemplate.postForEntity(url, entity, JSONObject.class);
        log.info("推送企微机器人的结果为:{}", JSONUtil.toJsonStr(body));
    }
}
