package com.drstrong.ai.assistant.core.tools;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.ai.assistant.gateway.RecommendGateway;
import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * 处方工具
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:28 2025/7/5
 * @description ：处方工具
 */
@Component
public class PrescriptionTool implements Tool<PrescriptionTool.PrescriptionRequest, String> {

    @Resource
    private RecommendGateway recommendGateway;

    @Override
    public String apply(PrescriptionRequest prescriptionRequest) {
        Object recommendInfo = recommendGateway.getRecommendInfo(prescriptionRequest.getUcDoctorId(), prescriptionRequest.getUcPatientId());
        List<Map<String, Object>> reponse = convert(JSON.toJSONString(recommendInfo));
        return JSON.toJSONString(reponse);
    }

    private List<Map<String, Object>> convert(String date) {
        List<JSONObject> jsonObjects = JSON.parseArray(date, JSONObject.class);
        if (CollUtil.isEmpty(jsonObjects)) {
            return Collections.emptyList();
        }
        AtomicReference<Date> beforeDate = new AtomicReference<>(new Date(0));
        return jsonObjects.stream()
                .sorted(Comparator.comparing(jsonObject -> jsonObject.getDate("createTime")))
                //未购买，未过期，未作废处方
//                .filter(jsonObject -> "0".equals(Optional.ofNullable(jsonObject.get("status")).orElse("0").toString()))
                .filter(jsonObject -> Boolean.FALSE.equals(jsonObject.getBoolean("invalidFlag")))
                .filter(jsonObject -> Boolean.FALSE.equals(jsonObject.getBoolean("expireFlag")))
                .map(jsonObject -> {
                    Map<String, Object> response = new HashMap<>();
//                    response.put("复诊日期", Optional.ofNullable(jsonObject.get("revisitTime")).orElse("").toString());
                    String status = Optional.ofNullable(jsonObject.get("status")).orElse("").toString();
                    response.put("支付状态", "1".equals(status) ? "全部购买" : "0".equals(status) ? "未购买" : "部分购买");
                    boolean treatmentCycle = DateUtil.offsetDay(jsonObject.getDate("createTime"), -15).before(beforeDate.get());
                    response.put("治疗周期中", treatmentCycle ? "是" : "否");
                    if (!"0".equals(status)) {
                        beforeDate.set(jsonObject.getDate("createTime"));
                    }
                    response.put("开方日期", DateUtil.format(jsonObject.getDate("createTime"), "yyyy-MM-dd HH:mm:ss"));
                    JSONArray medicineDetailVOS = jsonObject.getJSONArray("medicineDetailVOS");
                    List<Map<String, String>> drugList = medicineDetailVOS.stream().map(item -> {
                        Map<String, String> drug = new HashMap<>();
                        JSONObject medicineDetail = (JSONObject) item;
                        drug.put("药品名称", medicineDetail.get("skuName").toString());
                        drug.put("用法用量", Optional.ofNullable(medicineDetail.get("usageStr")).orElse("").toString());
                        drug.put("剂型", Optional.ofNullable(medicineDetail.get("dosageTypeStr")).orElse("").toString());
                        return drug;
                    }).collect(Collectors.toList());
                    response.put("药品列表", drugList);
                    return response;
                }).toList();
    }


    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonClassDescription("prescription API request")
    @Data
    @AllArgsConstructor
    public static class PrescriptionRequest {

        private Long ucDoctorId;
        private Long ucPatientId;
    }

}
