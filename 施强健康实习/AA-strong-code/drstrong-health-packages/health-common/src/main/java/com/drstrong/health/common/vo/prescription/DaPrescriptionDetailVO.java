package com.drstrong.health.common.vo.prescription;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "协定方信息(医生助手端)")
public class DaPrescriptionDetailVO {

    @ApiModelProperty("协定方数量")
    private Integer prescriptionNumber;

}
