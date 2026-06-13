package com.drstrong.health.user.utils;

import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.user.enums.QyWeixinUserEnum;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

@Component
public class QiWeiMessageUtil {

    @Value("${digital.marketing.warning.robot}")
    private String digitalMarketingWarningRobot;

    @Value("${qiwei.robot.user.env:api.drstrong.cn/health-user}")
    private String env;

    @Value("${qiwei.robot.user.envStr:product}")
    private String envStr;

    /**
     * 数字营销医生注册失败报警
     *
     * @param doctorName
     * @param doctorId
     * @param bdName
     * @param warningReason
     */
    public void sendDigitalMarketingWarning(String thirdPartyName, String doctorName, Long doctorId, String bdName, String warningReason) {
        String title = getAlertTitle();
        String template = "<font size = \"20\">**" + thirdPartyName + "医生资料报警" + title + "</font>\n" +
                "      <font color=\"comment\">" + doctorName + "医生（医生ID：" + doctorId + "，绑定BD："+ bdName + "）资料审核不通过，错误详情为" + warningReason + "，请注意</font>\n\n\n";
        send(Collections.singletonList(QyWeixinUserEnum.ALL.getCode()), template, digitalMarketingWarningRobot);
    }

    private String getAlertTitle() {
        if ("product".equals(envStr)) {
            return "**";
        } else {
            return "->(" + envStr + ")环境**";
        }
    }

    public JSONObject send(List<String> listUser, String content, String url) throws JSONException {
        RestTemplate restTemplate = new RestTemplate();
        //编码格式转换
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
