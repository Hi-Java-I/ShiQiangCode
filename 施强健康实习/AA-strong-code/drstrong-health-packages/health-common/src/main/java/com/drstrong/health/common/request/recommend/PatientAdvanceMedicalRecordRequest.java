package com.drstrong.health.common.request.recommend;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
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
 * @date 2025/11/26 16:42
 */
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("患者申请预病历 入参")
public class PatientAdvanceMedicalRecordRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    @ApiModelProperty("医生ID，没有医生传0或null")
    private Long doctorId;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("患者UcId")
    private Long ucPatientId;

    @ApiModelProperty("患者年龄")
    private Integer patientAge;

    @ApiModelProperty("患者年龄单位，默认：岁")
    @Builder.Default
    private String patientAgeUnit = "岁";

    @ApiModelProperty("患者名称")
    private String patientName;

    @ApiModelProperty("患者性别, 0女，1男，2未知")
    private Integer patientGender;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("患者申请预病历药品集合")
    private List<DrugInfoRequest> drugInfoList;

    @AllArgsConstructor
    @NoArgsConstructor
    @Accessors(chain = true)
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("患者申请预病历药品 入参")
    public static class DrugInfoRequest implements Serializable {
        private static final long serialVersionUID = 1L;

        @ApiModelProperty("药品类型")
        private Integer businessType;
        @ApiModelProperty("药品Code")
        private String businessCode;
        @ApiModelProperty("药品购买数量")
        private Integer businessNum = 1;
    }
}
