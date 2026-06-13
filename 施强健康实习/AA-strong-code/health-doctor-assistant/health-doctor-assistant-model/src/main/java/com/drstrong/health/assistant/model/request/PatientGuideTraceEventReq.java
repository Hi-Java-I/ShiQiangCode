package com.drstrong.health.assistant.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description PatientGuideTraceEventReq
 * @since 2024/12/10
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PatientGuideTraceEventReq implements Serializable {

    private Long ucPatientId;

    private String bussinessId;

    private String correlationId;

    private String bussinessType;

    private String eventType;

    private Integer bindSource;

    private Long ucDoctrorId;

    private String summaryId;

    /**
     * AI导诊推荐的医生
     */
    private String intentionMedicalDoctor;

    /**
     * AI导诊获取患者的居住地
     */
    private Long addressId;

    /**
     * AI导诊推荐就诊科室ID
     */
    private Long departmentId;

    /**
     * 推荐医生搜索参数:医生姓名
     */
    private String name;

    /**
     * 推荐医生搜索参数:医院名称
     */
    private String hospitalName;

    /**
     * 推荐医生搜索参数:医生科室ID
     */
    private Long departmentID;

    /**
     * 推荐医生搜索参数:区域ID
     */
    private Long cityId;

    /**
     * 推荐医生搜索是否使用AI
     */
    private Boolean useAIRecommendFlag;

    /**
     * 推荐绑定医生时间
     */
    private LocalDateTime localDateTimeNow;

    public Long getDepartmentId() {
        return departmentId;
    }

    public Long getDepartmentID() {
        return departmentID;
    }
}
