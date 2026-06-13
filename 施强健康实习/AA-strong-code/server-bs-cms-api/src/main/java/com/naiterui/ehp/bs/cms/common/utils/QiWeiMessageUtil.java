package com.naiterui.ehp.bs.cms.common.utils;

import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.naiterui.ehp.bs.cms.common.enums.QyWeixinUserEnum;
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

    @Value("${abnormal.combination.warning.robot}")
    private String abnormalCombinationWarningRobot;

    @Value("${abnormal.combination.warning.env}")
    private String env;

    @Value("${abnormal.combination.warning.envStr}")
    private String envStr;

    /**
     * 异常推荐方预警模板
     * @param size
     * @param date
     * @return
     */
    public void sendAbnormalCombinationAlert(int size, String date) {
        String title = getAlertTitle();
        String exportUrl = env + "/cms/prescription/alert/abnormal/export";
        String template = "<font size = \"20\">**异常推荐方预警" + title + "</font>\n" +
                "      今日有<font size = \"30\">" + size + "</font>个推荐方异常，需要重点关注\n" +
                "      <font color=\"comment\">预警规则：推荐方中其中有一个中西药品、健康用品、协定方在下架/不使用/无库存 </font>\n\n\n" +
                "      [查看明细](" + exportUrl + "?date=" + date + ")" +
                "<font color=\"comment\">(有效期为一天)</font>";
        send(Collections.singletonList(QyWeixinUserEnum.ALL.getCode()), template, abnormalCombinationWarningRobot);
    }

    /**
     * 异常推荐方预警失败模板
     * @return
     */
    public void sendFailAbnormalCombinationAlert() {
        String title = getAlertTitle();
        String template = "<font size = \"20\">**异常推荐方预警" + title + "</font>\n\n\n" +
                "      定时任务失败,请联系技术人员\n" +
                "      <font color=\"comment\">预警规则：推荐方中其中有一个中西药品、健康用品、协定方在下架/不使用/无库存 </font>\n" +
                "<font color=\"info\"> </font>";
        send(Collections.singletonList(QyWeixinUserEnum.ALL.getCode()), template, abnormalCombinationWarningRobot);
    }

    private String getAlertTitle() {
        if (envStr.equals("product")) {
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
