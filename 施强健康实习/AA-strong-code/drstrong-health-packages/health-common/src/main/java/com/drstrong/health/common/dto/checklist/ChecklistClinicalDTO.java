package com.drstrong.health.common.dto.checklist;

import com.drstrong.health.common.dto.FileDTO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChecklistClinicalDTO {

    /**
     * 处方Id
     */
    @NotNull
    private Long recommendId;

    /**
     * 处方类型 0 线上  1线下
     */
    @NotNull
    private Integer recommendType;
    /**
     * 处方戳
     */
    @NotNull
    private String serialNumber;

    /**
     * 上传时间
     */
    @NotNull
    private Date uploadTime;

    /**
     * 上传人类型 1 患者 医生
     */
    @NotNull
    private Integer uploadType;

    /**
     * 患者Id
     */
    @NotNull
    private Long patientId;

    /**
     * 患者名字
     */
    @NotNull
    private String patientName;

    /**
     * 用户中心的患者用户ID
     */
    @NotNull
    private Long ucPatientId;

    /**
     * 活动id
     */
    @NotNull
    private Long activityId;

    /**
     * 活动名称
     */
    @NotNull
    private String activityName;

    /**
     * 活动类型 1线上 2线下
     */
    @NotNull
    private Integer activityType;

    /**
     * 随访计划id
     */

    private Long daPlanId;

    /**
     * 检查单图片列表
     */
    private List<String> checklistUrls;

    /**
     * 本次的更新人类型
     */
    private Integer updateType;

    /**
     * 本次的更新人id
     */
    private Long updateId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 来源：1.医助推送 2.病历(处方)
     */
    private Integer source;

    /**
     * 病历id
     */
    private String caseId;

    /**
     * 检查单图片列表-new
     */
    private List<FileDTO> checklistUrlList;

    /**
     *  就诊人ID
     */
    private Long patientProfileId;
}
