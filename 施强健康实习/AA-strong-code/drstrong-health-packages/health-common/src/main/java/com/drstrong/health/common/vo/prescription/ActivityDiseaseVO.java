package com.drstrong.health.common.vo.prescription;

import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.common.utils.JsonUtils;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author huangpeng
 * @description UploadActivityDiseaseReq
 * @since 2024/8/7
 */
@Data
public class ActivityDiseaseVO {

    private Long patientUcId;

    private String patientName;

    private Long activityTemplateId;

    private String activityTemplateName;

    private Integer patientAge;

    private Integer patientGender;

    private List<String> diagnosisList;

    private List<diagnosisInfoVO> diagnosisInfoVOList;

    private String medicineName;

    private Integer medicineCycle;

    @JsonDeserialize(using = JsonUtils.LocalDateTimeDeserializer.class)
    @JsonFormat(pattern = DateUtils.YYYY_MM_DD, timezone = "GMT+8")
    private LocalDateTime medicineBeginTime;

    @JsonDeserialize(using = JsonUtils.LocalDateTimeDeserializer.class)
    @JsonFormat(pattern = DateUtils.YYYY_MM_DD, timezone = "GMT+8")
    private LocalDateTime medicineEndTime;

    private String illnessDescription;

    @JsonDeserialize(using = JsonUtils.LocalDateTimeDeserializer.class)
    @JsonFormat(pattern = DateUtils.YY_MM_DD_HH_MM_SS, timezone = "GMT+8")
    private LocalDateTime uploadTime;

    private Integer uploaderType;

    private Long uploaderUcId;

    private String uploader;

    private List<String> caseImageInfo;

    private List<String> checkListImageInfo;

    @Data
    public static class diagnosisInfoVO {

        private Integer id;

        private String name;
    }
}
