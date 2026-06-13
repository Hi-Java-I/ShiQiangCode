package com.drstrong.health.order.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @ClassName: HealthPrescriptionVO
 * @Author:fant
 * @Description: 健康辅助方相关的信息vo
 * @Date:Create in 14:15 2022/1/14
 * @version: v1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HealthPrescriptionInfoVO implements Serializable {

    private static final long serialVersionUID = -7159978020731325362L;
    @ApiModelProperty(value = "健康辅助方ID")
    private Long prescriptionId;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty("患者 id")
    private Long patientId;

    @ApiModelProperty(value = "健康辅助方编号")
    private String serialNumber;

    @ApiModelProperty(value = "互联网医院id  1-海南 2-桐庐")
    private Integer agencyId;
}
