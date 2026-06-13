package com.drstrong.ai.assistant.core.tools;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.ai.assistant.gateway.ScaleCenterGateway;
import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.collect.Maps;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author Zan
 * @Create 2025/11/22 11:36
 * @ClassName: ScaleCenterTool
 * @Description : 量表中心工具
 */
@Component
public class ScaleCenterTool implements Tool<ScaleCenterTool.ScaleCenterRequest, String> {

    @Resource
    private ScaleCenterGateway scaleCenterGateway;

    @Override
    public String apply(ScaleCenterRequest scaleCenterRequest) {
        Object scaleCenterFillInfo = scaleCenterGateway.getScaleCenterFillInfo(scaleCenterRequest.getUcDoctorId(), scaleCenterRequest.getUcPatientId());
        if (ObjectUtil.isNull(scaleCenterFillInfo)) {
            return StrUtil.EMPTY;
        }
        Map<String, Object> response = convert(JSON.toJSONString(scaleCenterFillInfo));
        return JSON.toJSONString(response);
    }

    private Map<String, Object> convert(String data) {
        cn.hutool.json.JSONObject jsonObject = JSONUtil.parseObj(data);
        if (ObjectUtil.isNull(jsonObject)) {
            return Maps.newHashMap();
        }

        Map<String, Object> response = new HashMap<>();
        response.put("量表名称", jsonObject.getStr("scaleName", ""));

        // 处理量表基本介绍
        cn.hutool.json.JSONArray introduceInfo = jsonObject.getJSONArray("scaleIntroduceInfoVOList");
        if (ObjectUtil.isNotNull(introduceInfo)) {
            String introText = introduceInfo.stream()
                    .map(item -> {
                        cn.hutool.json.JSONObject introObj = (cn.hutool.json.JSONObject) item;
                        String title = introObj.getStr("title", "");
                        String content = introObj.getStr("content", "");
                        return title + "：" + content;
                    })
                    .collect(Collectors.joining("；"));
            response.put("量表基本介绍", introText);
        } else {
            response.put("量表基本介绍", "");
        }

        // 处理量表评分标准
        String scaleScoreInfo = jsonObject.getStr("scaleScoreInfo", "");
        response.put("量表评分标准", scaleScoreInfo);

        // 处理量表测评结果
        cn.hutool.json.JSONObject fillResult = jsonObject.getJSONObject("scaleFillResultVO");
        if (ObjectUtil.isNotNull(fillResult)) {
            StringBuilder resultText = new StringBuilder();

            // 总分
            String totalScore = fillResult.getStr("totalScore", "");
            resultText.append("总分：").append(totalScore);

            // 测评结果
            cn.hutool.json.JSONArray evaluationResults = fillResult.getJSONArray("evaluationResults");
            if (ObjectUtil.isNotNull(evaluationResults)) {
                if (!evaluationResults.isEmpty()) {
                    resultText.append("；");
                    String evalText = evaluationResults.stream()
                            .map(item -> {
                                cn.hutool.json.JSONObject evalObj = (cn.hutool.json.JSONObject) item;
                                String label = evalObj.getStr("label", "");
                                String value = evalObj.getStr("value", "");
                                String tips = evalObj.getStr("tips", "");
                                // 按照要求格式：label + '评测：' + value + '分，' + tips
                                return label + "评测：" + value + "分，" + tips;
                            })
                            .collect(Collectors.joining("；"));
                    resultText.append(evalText);
                }
            }
            response.put("量表测评结果", resultText.toString());
        } else {
            response.put("量表测评结果", "");
        }

        // 处理是否推荐药品
        response.put("是否推荐药品", jsonObject.getBool("recommendDrug", false).toString());

        // 处理推荐药品信息
        cn.hutool.json.JSONArray drugInfo = jsonObject.getJSONArray("scaleCenterDrugSettingVOList");
        if (ObjectUtil.isNotNull(drugInfo)) {
            String drugText = drugInfo.stream()
                    .map(item -> {
                        cn.hutool.json.JSONObject drugObj = (cn.hutool.json.JSONObject) item;
                        String drugCode = drugObj.getStr("businessCode", "");
                        String drugName = drugObj.getStr("businessName", "");
                        String usageDosage = drugObj.getStr("businessDesc", "");
                        // 根据需求，只需要药品名称和描述
                        return drugCode + ":" + drugName + (StrUtil.isNotBlank(usageDosage) ? "（" + usageDosage + "）" : "");
                    })
                    .filter(StrUtil::isNotBlank) // 过滤空值
                    .collect(Collectors.joining("；"));
            response.put("推荐药品信息", drugText);
        } else {
            response.put("推荐药品信息", "");
        }

        return response;
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonClassDescription("scaleCenter API request")
    @Data
    @AllArgsConstructor
    public static class ScaleCenterRequest {

        private Long ucDoctorId;
        private Long ucPatientId;
    }
}
