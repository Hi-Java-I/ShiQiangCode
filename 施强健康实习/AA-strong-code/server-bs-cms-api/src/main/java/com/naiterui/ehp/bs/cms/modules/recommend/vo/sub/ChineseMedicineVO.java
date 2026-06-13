package com.naiterui.ehp.bs.cms.modules.recommend.vo.sub;

import com.naiterui.ehp.bs.cms.common.json.DecimalConvert;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@ApiModel(value = "中药材VO")
public class ChineseMedicineVO implements Serializable {
    private static final long serialVersionUID = -4601629962791084555L;

    @NotNull(message = "药品ID不能为空")
    @ApiModelProperty(value = "药品ID")
    private Long medicineId;
    @NotNull(message = "药材克数不能为空")
    @DecimalMin("0.01")
    @DecimalConvert
    @ApiModelProperty(value = "药材克数")
    private BigDecimal medicineGrams;

}
