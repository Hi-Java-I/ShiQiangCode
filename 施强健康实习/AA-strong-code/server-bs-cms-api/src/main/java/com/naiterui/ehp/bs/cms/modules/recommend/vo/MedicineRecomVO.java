package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@ApiModel(value = "药品推荐列表VO")
@Data
public class MedicineRecomVO implements Serializable {

    private static final long serialVersionUID = 6031137801228959262L;
    @ApiModelProperty(value = "ID")
    private Long id;
    @ApiModelProperty(value = "互联网医院ID：0 桐庐与海南 1 海南 2桐庐")
    private Integer agencyId;
    @ApiModelProperty(value = "互联网医院名称")
    private String agencyName;
    @ApiModelProperty(value = "内部药品ID")
    private Long innerMedicineId;
    @ApiModelProperty(value = "内部药品SKU码")
    private String innerMedicineCode;
    @ApiModelProperty(value = "内部药品名称")
    private String innerMedicineName;
    @ApiModelProperty(value = "内部药品用法用量")
    private String innerUsageDosage;
    @ApiModelProperty(value = "关联药品列表")
    private List<String> relatedMedicines;

}
