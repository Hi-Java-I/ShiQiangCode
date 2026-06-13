package com.naiterui.ehp.bs.emr.dto;

import com.drstrong.health.assistant.constants.DataCompleteTypeConstant;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author zws
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel
public class HealthInfoDTO implements Serializable {
    private static final Long serialVersionUID = 1L;

    @ApiModelProperty("健康档案id")
    private Long id;

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("年龄")
    private Integer age;

    @ApiModelProperty("性别：0女，1男，2未知")
    private Integer gender;

    @ApiModelProperty("身高，单位cm")
    private Integer height;

    @ApiModelProperty("体重，单位kg")
    private BigDecimal weight;

    @ApiModelProperty("婚姻情况：0未婚，1已婚")
    private Integer marriage;

    @ApiModelProperty("孕育情况：1未怀孕，2备孕中，3怀孕中，4哺乳中")
    private Integer pregnant;

    @ApiModelProperty("城市id")
    private Long cityId;

    @ApiModelProperty("地区")
    private String region;

    @ApiModelProperty("疾病史，多个英文逗号分割")
    private String medicalHistory;

    @ApiModelProperty("过敏史，多个英文逗号分割")
    private String allergyHistory;

    @ApiModelProperty("家族病史，多个英文逗号分割")
    private String familyMedicalHistory;

    @ApiModelProperty("手术和外伤史，多个英文逗号分割")
    private String surgicalOperationHistory;

    @ApiModelProperty("自定义疾病史")
    private String medicalHistoryCustom;

    @ApiModelProperty("自定义家族病史")
    private String familyMedicalHistoryCustom;

    @ApiModelProperty("自定义手术和外伤史")
    private String surgicalOperationHistoryCustom;

    @ApiModelProperty("自定义过敏史")
    private String allergyHistoryCustom;

    @ApiModelProperty("来自患者IM页时携带此参数")
    private Long ucDoctorId;

    @ApiModelProperty("来自患者IM页时携带此参数")
    private Integer caseMessage;

    /**
     * 操作类型
     * @see com.drstrong.health.assistant.constants.DataCompleteTypeConstant
     */
    @ApiModelProperty
    private Integer type = DataCompleteTypeConstant.BASE_INFO_OR_CUSTOM_COMPLETE;
}
