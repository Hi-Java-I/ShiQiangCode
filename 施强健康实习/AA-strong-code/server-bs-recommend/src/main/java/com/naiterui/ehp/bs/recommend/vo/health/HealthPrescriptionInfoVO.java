package com.naiterui.ehp.bs.recommend.vo.health;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Auther: zkp
 * @Date: 2021/7/10
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class HealthPrescriptionInfoVO {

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
