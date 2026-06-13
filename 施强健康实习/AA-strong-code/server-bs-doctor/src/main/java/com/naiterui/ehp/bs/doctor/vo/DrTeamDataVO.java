package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DrTeamDataVO {

    /**
     * 医生名字
     */
    @ApiModelProperty(value = "医生名字")
    private String DoctorName;

    /**
     * 医生名字
     */
    @ApiModelProperty(value = "数量")
    private String count;

    /**
     * 医生名字
     */
    @ApiModelProperty(value = "金额")
    private BigDecimal sales;



}
