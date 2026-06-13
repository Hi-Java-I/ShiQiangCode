package com.naiterui.ehp.bs.cms.modules.recommend.vo.sub;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@ApiModel(value = "西药详情")
@JsonIgnoreProperties(ignoreUnknown = true)
public class WesternMedicineDetail implements Serializable {

    private static final long serialVersionUID = 5544046810788251484L;
    @ApiModelProperty(value = "药品ID")
    private Long medicineId;
    @ApiModelProperty(value = "药品SKU码")
    private String medicineCode;
    @ApiModelProperty(value = "药品名称")
    private String medicineName;
    @ApiModelProperty(value = "用法用量")
    private String  usageDosage;
    @ApiModelProperty(value = "药品数量")
    private Integer medicineNum;
    @ApiModelProperty(value = "药品单位")
    private String medicineUnit;
    @ApiModelProperty(value = "用药周期")
    private Double medicineCycle;
    @ApiModelProperty(value = "用药周期单位")
    private String medicineCycleUnit;
    @ApiModelProperty(value = "有效状态：0 无效 1 有效")
    private Integer effective;

    @ApiModelProperty(value = "药品规格编码")
    private String specCode;

    @ApiModelProperty(value = "单品成本价(分)")
    private Long costPrice;
}
