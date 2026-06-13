package com.naiterui.ehp.bs.recommend.vo;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * @author huangpeng
 * @description UnitePrescriptionVO
 * @since 2024/9/10
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("联合处方详情")
public class UnitePrescriptionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("联合处方编号")
    private String parentSerialNumber;

    @ApiModelProperty("处方状态,和dr_medication_recom表的状态一致")
    private Integer recommendStatus;

    @ApiModelProperty("作废时间,和dr_medication_recom表的状态一致")
    private Date recommendExpireAt;

    @ApiModelProperty("失效状态，0：有效，1：失效")
    private Integer expireStatus;

    @ApiModelProperty("作废状态,,和dr_medication_recom表的状态一致")
    private Integer recommendInvalid;

    @ApiModelProperty("患者姓名 ")
    private String patientName;

    @ApiModelProperty("西医诊断")
    private List<String> westernDiagnosis;

    @ApiModelProperty("处方类型")
    private List<String> prescriptionTypeList;

    @ApiModelProperty("医生姓名 ")
    private String doctorName;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("开方时间")
    private LocalDateTime createTime;

    @ApiModelProperty("复诊时间")
    private String revisitTime;

    @ApiModelProperty("复诊方式类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty(value = "联合处方内部类型，1，治疗方案，2用药建议")
    private Integer unionPrescriptionInnerType;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;
}
