package com.naiterui.ehp.bs.cms.modules.doctorLabel.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/2/14
 */
@Data
public class DoctorConRateDTO {

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "转化率")
    private BigDecimal conRate;

}
