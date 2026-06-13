package com.drstrong.ai.assistant.core.tools;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.ai.assistant.gateway.ImGateway;
import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * @author chuangyin
 * @date 2025/10/23 11:38
 * @description 生成三方小结工具
 */
@Component
public class ReminderSummaryTool implements Tool<ReminderSummaryTool.ReminderSummaryRequest, String>{

    @Resource
    private ImGateway imGateway;

    @Override
    public String apply(ReminderSummaryTool.ReminderSummaryRequest prescriptionRequest) {
        boolean success;
        try {
            imGateway.pushAiGuideConsultChatSummary(prescriptionRequest);
            success = true;
        } catch (Exception e) {
            success = false;
        }

        Map<String, String> resp = new HashMap<>();
        resp.put("是否成功", success ? "成功" : "失败");
        return JSON.toJSONString(resp);
    }



    private Map<String,String> convert(String data) {
        JSONObject root = JSON.parseObject(data);
        JSONObject jsonObject = root.getJSONObject("data") != null ? root.getJSONObject("data") : root;
        Map<String,String> response = new HashMap<>();
        Boolean hasRequire = jsonObject.getBoolean("success");
        response.put("是否成功", Boolean.TRUE.equals(hasRequire) ? "成功" : "失败");
        return response;
    }


    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonClassDescription("reminderSummary API request")
    @Data
    @AllArgsConstructor
    public static class ReminderSummaryRequest {
        private Long ucDoctorId;
        private Long ucPatientId;
        private String contents;
        private Integer type;
    }

}
