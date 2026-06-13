package com.naiterui.ehp.bs.recommend.controller.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CheckPrescriptionVO {

    @ApiModelProperty(value = "关联业务ID")
    private Long businessId;

    @ApiModelProperty(value = "关联业务类型")
    private Integer businessType;

    @ApiModelProperty(value = "提示词")
    private String prompt;

}
