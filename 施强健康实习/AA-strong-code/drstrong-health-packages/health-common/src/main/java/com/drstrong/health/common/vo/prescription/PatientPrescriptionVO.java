package com.drstrong.health.common.vo.prescription;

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
 * @description PatientPrescriptionVO
 * @since 2025/8/16
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("患者治疗方案信息")
public class PatientPrescriptionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("治疗方案编号")
    private String serialNumber;

    @ApiModelProperty("治疗方案类型:1-治疗方案,2-用药建议")
    private Integer type;

    @ApiModelProperty("状态:1-已作废,2-已失效,3-已购买,4-未购买")
    private Integer status;

    @ApiModelProperty("医生ucid")
    private Long ucDoctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("就诊人姓名")
    private String patientName;

    @ApiModelProperty("就诊人性别:0-女,1-男")
    private Integer patientGender;

    @ApiModelProperty("就诊人年龄")
    private Integer patientAge;

    @ApiModelProperty("处方创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createTime;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;
}
