package com.drstrong.ai.assistant.core.tools;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.ai.assistant.gateway.RecommendGateway;
import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author chuangyin
 * @date 2025/10/20 21:07
 * @description: 查询续方工具
 */

@Slf4j
@Component
public class PrescriptionRequireTool implements Tool<PrescriptionRequireTool.PrescriptionRequireRequest, String>{
   @Resource
   private RecommendGateway recommendGateway;

   @Override
    public String apply(PrescriptionRequireRequest prescriptionRequest) {
        try {
            Object recommendInfo = recommendGateway.getRecentPrescriptionRequireFlag(prescriptionRequest.getUcDoctorId(), prescriptionRequest.getUcPatientId());
            return convert(JSON.toJSONString(recommendInfo));
        } catch (Throwable t) {
            // 工具内部兜底：不要把异常抛给上层
            log.error("PrescriptionRequireTool查询最近一次处方是否购买异常，ucDoctorId:{},ucPatientId:{},error:{}", prescriptionRequest.getUcDoctorId(), prescriptionRequest.getUcPatientId(), t);
            return "{\"是否规则内\":\"不在规则内\"}";
        }
    }


    private String convert(String data) {
        JSONObject root = JSON.parseObject(data);
        JSONObject jsonObject = root.getJSONObject("data") != null ? root.getJSONObject("data") : root;
        Boolean hasRequire = jsonObject.getBoolean("hasRequire");
        log.info("查询最近一次处方是否购买hasRequire:{}",hasRequire);
        return Boolean.TRUE.equals(hasRequire) ? "true" : "";
    }
   @JsonInclude(JsonInclude.Include.NON_NULL)
   @JsonClassDescription("prescriptionRequire API request")
   @Data
   @AllArgsConstructor
   public static class PrescriptionRequireRequest {

     private Long ucDoctorId;
     private Long ucPatientId;
   }


}
