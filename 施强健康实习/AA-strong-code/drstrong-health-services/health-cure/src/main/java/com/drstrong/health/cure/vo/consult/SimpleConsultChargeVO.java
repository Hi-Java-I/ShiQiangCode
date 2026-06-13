package com.drstrong.health.cure.vo.consult;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@ApiModel
@NoArgsConstructor
@AllArgsConstructor
public class SimpleConsultChargeVO {
    /**
     * 医生id
     */
    @ApiModelProperty("医生id")
    private Long doctorId;

    private Long oldDoctorId;

    /**
     * 患者id
     * 如果是0标识医生的全局诊费
     */
    @ApiModelProperty("患者id，如果是0表示医生的全局诊费")
    private Long patientId;

    /**
     * 收费金额（单位分）
     */
    @ApiModelProperty("收费金额（单位分）")
    private Integer charge;

    /**
     * 是否被拉黑
     */
    @ApiModelProperty("是否被拉黑")
    private boolean blockFlag;
}
