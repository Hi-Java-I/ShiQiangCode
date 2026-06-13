package com.naiterui.ehp.bs.recommend.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SaveRecomAuditLogBO {

    @ApiModelProperty(value = "处方实例ID")
    private Long recomId;

    @ApiModelProperty(value = "处方实例编号")
    private String serialNumber;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "患者id")
    private Long patientId;

}
