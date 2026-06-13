package com.drstrong.health.cure.vo.consult;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 医生的患者列表，显示的问诊次数和上次问诊时间
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel
public class DoctorPatientConsultInfoVO {
    /**
     * 医生id（非用户中id）
     */
    @ApiModelProperty("医生id（非用户中id）")
    private Long doctorId;

    /**
     * 患者id（非用户中id）
     */
    @ApiModelProperty("患者id（非用户中id）")
    private Long patientId;

    /**
     * 问诊咨询次数
     */
    @ApiModelProperty("问诊咨询次数")
    private Integer consultTimes;

    /**
     * 上次问诊咨询时间
     */
    @ApiModelProperty("上次问诊咨询时间")
    private Date lastConsultTime;
}
