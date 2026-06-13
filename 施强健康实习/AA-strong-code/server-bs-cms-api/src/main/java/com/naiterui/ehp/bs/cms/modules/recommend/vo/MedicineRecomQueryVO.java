package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@ApiModel(value = "药品推荐查询VO")
@Data
public class MedicineRecomQueryVO implements Serializable {

    private static final long serialVersionUID = -8310450622543030892L;
    @ApiModelProperty(value = "内部药品名称")
    private String innerMedicineName;
    @ApiModelProperty(value = "内部药品SKU码")
    private String innerMedicineCode;
    @ApiModelProperty(value = "推荐药品名称")
    private String relatedMedicineName;


}
