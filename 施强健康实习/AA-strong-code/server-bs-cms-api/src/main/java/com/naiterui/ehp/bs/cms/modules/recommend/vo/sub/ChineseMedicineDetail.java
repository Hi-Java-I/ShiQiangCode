package com.naiterui.ehp.bs.cms.modules.recommend.vo.sub;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@ApiModel(value = "中药材详情")
public class ChineseMedicineDetail implements Serializable {

    private static final long serialVersionUID = -3449079192536239082L;
    @ApiModelProperty(value = "药品ID")
    private Long medicineId;
    @ApiModelProperty(value = "药品CODE")
    private String medicineCode;
    @ApiModelProperty(value = "药品名称")
    private String medicineName;
    @ApiModelProperty(value = "药材克数")
    private BigDecimal medicineGrams;
    @ApiModelProperty(value = "有效状态：0 无效 1 有效")
    private Integer effective;

}
