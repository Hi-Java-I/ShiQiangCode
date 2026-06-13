package com.naiterui.ehp.bs.cms.modules.oms.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PrescriptionVO {

    @ApiModelProperty(value = "处方ID")
    private Long recomId;

    @ApiModelProperty(value = "处方编号")
    private String prescriptionSerialNumber;
}
