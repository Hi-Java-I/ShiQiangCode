package com.drstrong.ai.assistant.core.tools;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.ai.assistant.gateway.PatientGateway;
import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 患者标签工具
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:13 2025/7/3
 * @description ：患者标签工具
 */
@Component
public class PatientLabelTool implements Tool<PatientLabelTool.PatientLabelRequest, String> {

    @Resource
    private PatientGateway patientGateway;

    @Override
    public String apply(PatientLabelRequest patientLabelRequest) {
        Object patientBaseInfo = patientGateway.getPatientBaseInfo(patientLabelRequest.getUcDoctorId(), patientLabelRequest.getUcPatientId());
        if (Objects.isNull(patientBaseInfo)) {
            return StrUtil.EMPTY;
        }
        Map<String,String> patientBaseInfoMap= convert(JSON.toJSONString(patientBaseInfo));
        return JSON.toJSONString(patientBaseInfoMap);
    }

    private Map<String,String> convert(String data) {
        JSONObject jsonObject = JSON.parseObject(data);
        Map<String,String> response = new HashMap<>();
        response.put("患者姓名", Optional.ofNullable(jsonObject.get("patientName")).orElse("").toString());
        response.put("患者年龄", Optional.ofNullable(jsonObject.get("patientAge")).orElse("未知").toString());
        String patientSexCode = Optional.ofNullable(jsonObject.get("patientGender")).orElse("2").toString();
        response.put("患者性别", ("0".equals(patientSexCode) ? "女" : "1".equals(patientSexCode) ? "男" : "未知"));
        response.put("医生姓名", Optional.ofNullable(jsonObject.get("doctorName")).orElse("").toString());
        response.put("医生年龄", Optional.ofNullable(jsonObject.get("doctorAge")).orElse("未知").toString());
        String doctorSexCode = Optional.ofNullable(jsonObject.get("doctorGender")).orElse("2").toString();
        response.put("医生性别", "0".equals(doctorSexCode) ? "女" : "1".equals(doctorSexCode) ? "男" : "未知");
        String recentRecommendDiagnoses = Optional.ofNullable(jsonObject.get("recentRecommendDiagnoses")).orElse("[]").toString();
        List<JSONObject> recentRecommendDiagnosesList = JSON.parseArray(recentRecommendDiagnoses, JSONObject.class);
        if (CollUtil.isNotEmpty(recentRecommendDiagnosesList)) {
            String diagnosisName = recentRecommendDiagnosesList.get(0).get("diagnosisName").toString();
            response.put("最新诊断", diagnosisName);
        }
        response.put("复诊日期", Optional.ofNullable(jsonObject.getJSONObject("appointmentCardVO"))
                .map(item ->item.get("reserveDate"))
                .orElse("").toString());
        return response;
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonClassDescription("PatientLable API request")
    @Data
    @AllArgsConstructor
    public static class PatientLabelRequest {

        private Long ucDoctorId;
        private Long ucPatientId;
    }

}
