package com.naiterui.ehp.bs.cms.modules.doctorLabel.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 枪手医生信息
 * @author xushaohua
 * @since 2022/2/17
 */
@Data
public class DoctorGunnerDTO {

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "客单价")
    private BigDecimal unitPrice;
}
