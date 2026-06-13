package com.drstrong.health.common.vo;

import com.drstrong.health.common.vo.cure.AppointmentCardVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2025/7/8 17:09
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class PatientLabelBaseInfoVo implements Serializable {
    private static final long serialVersionUID = 1L;
    @ApiModelProperty(value = "医生ucId")
    private Long ucDoctorId;
    @ApiModelProperty(value = "姓名(医生)")
    private String doctorName;
    @ApiModelProperty(value = "性别(医生)")
    private Integer doctorGender;
    @ApiModelProperty(value = "年龄(医生)")
    private Integer doctorAge;

    @ApiModelProperty(value = "患者ucId")
    private Long ucPatientId;
    @ApiModelProperty(value = "姓名(患者)")
    private String patientName;
    @ApiModelProperty(value = "性别(患者)")
    private Integer patientGender;
    @ApiModelProperty(value = "年龄(患者)")
    private Integer patientAge;

    @ApiModelProperty(value = "复诊次数")
    private Integer revisitCount;

    @ApiModelProperty(value = "历史诊断(医生-患者)")
    private List<DiagnosisInfoVo> historyDiagnoses;
    @ApiModelProperty(value = "近3月内高频诊断(医生-患者)")
    private List<DiagnosisInfoVo> recentHighFreqDiagnoses;
    @ApiModelProperty(value = "最近一次处方诊断(医生-患者)")
    private List<DiagnosisInfoVo> recentRecommendDiagnoses;
    @ApiModelProperty(value = "医患最近一次复诊预约")
    private AppointmentCardVO appointmentCardVO;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @Accessors(chain = true)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DiagnosisInfoVo implements Serializable {
        private static final long serialVersionUID = 1L;
        @ApiModelProperty(value = "诊断类型")
        private Integer diagnosisType;
        @ApiModelProperty(value = "诊断id")
        private Long diagnosisId;
        @ApiModelProperty(value = "诊断名称")
        private String diagnosisName;
        @ApiModelProperty(value = "诊断次数")
        private Integer count;
    }
}
