package com.drstrong.ai.assistant.core.tools;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.ai.assistant.gateway.UserGateway;
import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 绑定医生标签
 *
 * @author ：xck
 * @version ：1.0.0
 * @date ：Created in 11:13 2025/10/30
 * @description ：绑定医生标签
 */
@Component
public class BindDoctorTodayTool implements Tool<BindDoctorTodayTool.BindDoctorTodayRequest, String> {

    @Resource
    private UserGateway userGateway;

    @Override
    public String apply(BindDoctorTodayRequest scan) {
        Object bindInfo = userGateway.selectDoctorPatientBinding(scan.getUcDoctorId(), scan.getUcPatientId());
        if (Objects.isNull(bindInfo)) {
            return StrUtil.EMPTY;
        }
        Map<String,String> bindInfoMap= convert(JSON.toJSONString(bindInfo));
        return JSON.toJSONString(bindInfoMap);
    }

    private Map<String,String> convert(String data) {
        JSONObject jsonObject = JSON.parseObject(data);
        Map<String,String> response = new HashMap<>();
        Date createAt = jsonObject.getDate("createAt");
        String bindDateStr = DateUtil.format(createAt, "yyyy-MM-dd HH:mm:ss");
        String doctorSexCode = Optional.ofNullable(jsonObject.get("relationFlag"))
                .orElse("2").toString();

        // 新老患者判断：关系正常 && 绑定日期是今天
        boolean isToday = DateUtil.isSameDay(createAt, new Date());
        String isNewPatient = ("0".equals(doctorSexCode) && isToday) ? "是" : "否";
        response.put("是否新患者", isNewPatient);
        return response;
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonClassDescription("BindDoctorToday API request")
    @Data
    @AllArgsConstructor
    public static class BindDoctorTodayRequest {

        private Long ucDoctorId;
        private Long ucPatientId;
    }

}
