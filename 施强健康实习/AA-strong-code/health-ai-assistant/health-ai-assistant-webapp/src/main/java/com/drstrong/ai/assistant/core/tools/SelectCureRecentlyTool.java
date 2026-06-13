package com.drstrong.ai.assistant.core.tools;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.ai.assistant.gateway.CureGateway;
import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @Author: zsy
 * @Date: 2025/10/16 16:20
 */
@Component
public class SelectCureRecentlyTool implements Tool<SelectCureRecentlyTool.SelectCureRecentlyRequest, String> {

    @Resource
    private CureGateway cureGateway;

    @Override
    public String apply(SelectCureRecentlyRequest request) {
        Object cureRecently = cureGateway.selectCureRecently(request.getUcDoctorId(), request.getUcPatientId());
        if (Objects.isNull(cureRecently)) {
            return StrUtil.EMPTY;
        }
        Map<String,String> patientBaseInfoMap= convert(JSON.toJSONString(cureRecently));
        return JSON.toJSONString(patientBaseInfoMap);
    }

    private Map<String,String> convert(String data) {
        JSONObject jsonObject = JSON.parseObject(data);
        Map<String,String> response = new HashMap<>();
        response.put("预约复诊日期", DateUtil.format(jsonObject.getDate("reserveDate"), "yyyy-MM-dd"));
        response.put("复诊方式", jsonObject.getInteger("revisitType").equals(2) ? "门诊复诊" : "线上复诊");
        response.put("是否智能医助创建", Objects.equals(jsonObject.getInteger("sourceFlagAi"), 1) ? "是" : "不是");
        return response;
    }


    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonClassDescription("SelectCureRecently API request")
    @Data
    @AllArgsConstructor
    public static class SelectCureRecentlyRequest {
        private Long ucDoctorId;
        private Long ucPatientId;
    }

}
