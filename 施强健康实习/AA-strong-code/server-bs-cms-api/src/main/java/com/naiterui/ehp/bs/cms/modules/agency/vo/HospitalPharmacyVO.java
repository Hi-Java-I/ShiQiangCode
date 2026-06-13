package com.naiterui.ehp.bs.cms.modules.agency.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "互联网医院药店列表")
public class HospitalPharmacyVO implements Serializable {
    private static final long serialVersionUID = -5791407666934784654L;
    @ApiModelProperty(value = "药店ID")
    private Long pharmacyId;
    @ApiModelProperty(value = "药店名称")
    private String pharmacyName;
    @ApiModelProperty(value = "合作商品数")
    private Long onShelfNum;
    @ApiModelProperty(value = "屏蔽商品数")
    private Long offShelfNum;


}
