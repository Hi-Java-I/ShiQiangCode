package com.drstrong.ai.assistant.core.tools;

import cn.hutool.core.util.StrUtil;
import com.drstrong.ai.assistant.gateway.RemarkInfoGateway;
import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * 协同备注工具
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:14 2025/8/19
 * @description ：协同备注工具
 */
@Component
public class RemarkInfoTool implements Tool<RemarkInfoTool.RemarkInfoRequest, String> {

    @Resource
    private RemarkInfoGateway remarkInfoGateway;

    @Override
    public String apply(RemarkInfoRequest remarkInfoRequest) {
        Map<String, Object> remarkInfo = remarkInfoGateway.getRemarkInfo(remarkInfoRequest.getUcDoctorId(), remarkInfoRequest.getUcPatientId());
        Object value= Optional.ofNullable(remarkInfo).map(item -> item.get("beRemarkContent")).orElse("无");
        return StrUtil.isEmpty(value.toString()) ? "无" : value.toString();
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonClassDescription("remarkInfo API request")
    @Data
    @AllArgsConstructor
    public static class RemarkInfoRequest {

        private Long ucDoctorId;
        private Long ucPatientId;
    }
}
