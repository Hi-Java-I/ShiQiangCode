package com.drstrong.health.message.util;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.message.model.weChat.SubscribeMsg;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

/**
 * 微信工具类
 *
 * @author gujiadi@cnstrong.cn
 * @since 2021/12/24
 */
@Slf4j
public class WeChatApiUtil {

    /**
     * 小程序订阅消息发送地址
     */
    private static final String WECHAT_SUBSCRIBE_MESSAGE__URL = "https://api.weixin.qq.com/cgi-bin/message/subscribe/send?access_token=";

    /**
     * 获取不限制的小程序码
     */
    private static final String WECHAT_GET_UNLIMITED_QR_CODE = "https://api.weixin.qq.com/wxa/getwxacodeunlimit?access_token=";

    private static final String WECHAT_ERROR_CODE = "errcode";
    private static final String WECHAT_ACCESS_TOKEN_ERROR_CODE = "access_token is invalid or not latest";

    /**
     * 发送模板消息
     */
    public static void sendTemplateMsg(String accessToken, SubscribeMsg msg) {
        String url = WECHAT_SUBSCRIBE_MESSAGE__URL + accessToken;
        String result = postWeChat(url, msg);
        log.info("推送模板消息结果，{}", result);
    }

    /**
     * 生成小程序码
     */
    public static byte[] generateMiniQrCode(String accessToken, String param) {
        byte[] byteArray = null;
        String url = WECHAT_GET_UNLIMITED_QR_CODE + accessToken;

        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<byte[]> resultByte = restTemplate.postForEntity(url, param, byte[].class);
        String responseEntity = HttpUtil.post(url, param);
        byteArray = resultByte.getBody();
        if (byteArray != null && new String(byteArray).contains(WECHAT_ACCESS_TOKEN_ERROR_CODE)) {
            log.info("小程序二维码生成失败 进入重试,  responseEntity:{}", responseEntity);
            return null;
        } else if (byteArray != null && new String(byteArray).contains(WECHAT_ERROR_CODE)) {
            log.info("小程序二维码生成失败 responseEntity:{}", responseEntity);
            throw new BusinessException("小程序二维码生成失败");
        }
        return byteArray;
    }

    /**
     * post请求微信，发送客服消息、模板消息
     */
    private static String postWeChat(String url, SubscribeMsg msger) {
        String body = "";
        try {
            body = JacksonMapper.toJson(msger);
        } catch (Exception e) {
            log.error("Json转换异常：{}", e.getMessage());
            return "";
        }
        String responseEntity = HttpUtil.post(url, body);
        JSONObject jsonObject = JSON.parseObject(responseEntity);
        log.info("postWeChat" + JSON.parseObject(responseEntity));
        return jsonObject.toString();
    }
}
