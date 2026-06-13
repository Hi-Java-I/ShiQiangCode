package com.drstrong.health.common.vo;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description PatientMedicalRecordVO
 * @since 2025/8/19
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("患者电子病例信息")
public class PatientMedicalRecordVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("治疗方案类型:1-线上病例,2-门诊病例")
    private Integer type;

    @ApiModelProperty("病例ID")
    private String id;

    @ApiModelProperty("医生ucid")
    private Long ucDoctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("就诊人姓名")
    private String patientName;

    /**
     *  就诊人详情
     */
    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

    @ApiModelProperty("就诊人性别:0-女,1-男")
    private Integer patientGender;

    @ApiModelProperty("就诊人年龄")
    private Integer patientAge;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createTime;
}
