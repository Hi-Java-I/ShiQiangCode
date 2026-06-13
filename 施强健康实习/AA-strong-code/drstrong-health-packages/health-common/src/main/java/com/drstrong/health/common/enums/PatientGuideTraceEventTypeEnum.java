package com.drstrong.health.common.enums;

import com.alibaba.fastjson.annotation.JSONType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author huangpeng
 * @description PatientGuideTraceEventTypeEnum
 * @since 2024/12/10
 */
@AllArgsConstructor
@Getter
@JSONType(serializeEnumAsJavaBean = true)
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum PatientGuideTraceEventTypeEnum {

    /**
     * business_id : AI会话ID
     */
    START_AI_GUIDE("startAiGuide", "AI介入导诊"),

    /**
     * business_id: 工单ID
     * correlation_id: 小结ID
     */
    CREATE_AI_GUIDE_RESULT("createAiGuideResult", "AI生成导诊结果-生成导诊工单"),

    /**
     * business_id: 工单ID
     */
    MANUAL_SERVICE("manualService", "点击人工医助按钮-生成导诊工单"),

    /**
     * business_id: 工单ID
     */
    NO_REPLY("noReply", "未回复-生成导诊工单"),

    /**
     * business_id: 工单ID
     * correlation_id: 患者ucid
     */
    RECOMMEND_DOCTOR_SEARCH("recommendDoctorSearch", "推荐医生搜索"),

    /**
     * business_id: ucDoctrorId
     * correlation_id: daUcId
     */
    PUSH_RECOMMEND_DOCTOR("pushRecommendDoctor", "推送推荐医生"),

    /**
     * business_id: ucDoctrorId
     */
    BIND_DOCTOR("bindDoctor", "绑定医生");

    private final String value;

    private final String description;

    public static PatientGuideTraceEventTypeEnum getByValue(String value) {
        return Arrays.stream(PatientGuideTraceEventTypeEnum.values())
                .filter(eventTypeEnum -> Objects.equals(eventTypeEnum.getValue(), value))
                .findFirst()
                .orElse(null);
    }
}
