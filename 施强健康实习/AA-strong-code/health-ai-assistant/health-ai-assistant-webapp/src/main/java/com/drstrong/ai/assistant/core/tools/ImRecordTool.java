package com.drstrong.ai.assistant.core.tools;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.ai.assistant.gateway.ImGateway;
import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Im聊天记录工具
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 10:46 2025/7/11
 * @description ：Im聊天记录工具
 */
@Component
@Slf4j
public class ImRecordTool  implements Tool<ImRecordTool.ImRecordRequest, String>  {

    @Resource
    private ImGateway imGateway;


    @Override
    public String apply(ImRecordRequest imRecordRequest) {
        Object recentGroupChatRecord = imGateway.getRecentGroupChatRecord(imRecordRequest.getUcDoctorId(), imRecordRequest.getUcPatientId());
        List<Map<String, Object>> imRecordResponse = convert(JSON.toJSONString(recentGroupChatRecord));
        return JSON.toJSONString(CollUtil.reverse(imRecordResponse).subList(0, Math.min(3, imRecordResponse.size())));
    }

    private List<Map<String, Object>> convert(String data) {
        List<JSONObject> jsonObjects = JSON.parseArray(data, JSONObject.class);
        return jsonObjects.stream()
                .sorted(Comparator.comparingLong(jsonObject -> jsonObject.getLong("timestamp")))
                .map(jsonObject -> {
                    Long timestamp = jsonObject.getLong("timestamp");
                    Date date = DateUtil.date(timestamp).toJdkDate();
                    if (date.after(DateUtil.offsetDay(new Date(), -1))) {
                        Map<String, Object> response = new HashMap<>();
                        String sendTime = DateUtil.format(date, "yyyy-MM-dd HH:mm:ss");
                        String message = jsonObject.getJSONObject("bodies").getString("msg");
                        String sendUser = jsonObject.getString("from");
                        response.put("发送时间", sendTime);
                        response.put("消息内容", message);
                        response.put("发送人", StrUtil.startWith(sendUser, "p") ? "患者" : "医生");
                        return response;
                    }
                    return null;
                })
                .filter(MapUtil::isNotEmpty)
                .collect(Collectors.toList());
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonClassDescription("im record API request")
    @Data
    @AllArgsConstructor
    public static class ImRecordRequest {

        private Long ucDoctorId;
        private Long ucPatientId;
    }

}
