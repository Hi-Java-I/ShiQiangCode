package com.naiterui.ehp.bs.cms.modules.pharmacy.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 三方药店
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class PharmacySelectVO {

    @ApiModelProperty(value = "ID")
    private Long id;

    @ApiModelProperty(value = "三方药店名称")
    private String name;

}


