package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class DealShareCaseVo implements Serializable {

    private static final long serialVersionUID = -5937824456510937674L;

    @ApiModelProperty(value = "代办主键ID")
    private Long backlogId;

    @ApiModelProperty("业务id")
    private Long businessId;

    @ApiModelProperty("指导意见")
    private String guidanceAdvice;
}
