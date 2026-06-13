package com.naiterui.ehp.bs.cms.modules.recommend.vo.sub;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@ApiModel(value = "药品列表")
public class MedicineVO implements Serializable {

    private static final long serialVersionUID = 9045973697677840230L;
    @NotNull(message = "药品ID不能为空")
    @ApiModelProperty(value = "药品ID")
    private Long medicineId;
    @NotBlank(message = "药品SKU码不能为空")
    @ApiModelProperty(value = "药品SKU码")
    private String medicineCode;
    @NotBlank(message = "药品名称不能为空")
    @ApiModelProperty(value = "药品名称")
    private String medicineName;
    @ApiModelProperty(value = "药材克数")
    private BigDecimal medicineGrams;
    @ApiModelProperty(value = "用法用量")
    private String usageDosage;
    @ApiModelProperty(value = "药品单位:盒、瓶")
    private String quantityUnit;
    @ApiModelProperty(value = "有效状态：0 无效 1 有效")
    private Integer effective;

    @ApiModelProperty(value = "药品规格编码")
    private String specCode;

    @ApiModelProperty("剂型")
    private Integer dosageForm;

    @ApiModelProperty("sku编码,具体到某个互联网医院的")
    private String skuCode;

    @ApiModelProperty("药品数量")
    private Integer medicineNum;
}
