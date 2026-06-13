package com.naiterui.ehp.bs.cms.modules.recommend.vo.sub;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel(value = "西药VO")
public class WesternMedicineVO implements Serializable {

    private static final long serialVersionUID = 9045973697677840230L;
    @NotNull(message = "药品ID不能为空")
    @ApiModelProperty(value = "药品ID")
    private Long medicineId;
    @NotNull(message = "药品数量不能为空")
    @ApiModelProperty(value = "药品数量")
    private Integer medicineNum;
    @NotNull(message = "用药周期不能为空")
    @ApiModelProperty(value = "用药周期")
    private Double medicineCycle;
    @NotBlank(message = "用药周期单位不能为空")
    @ApiModelProperty(value = "用药周期单位")
    private String medicineCycleUnit;

    @ApiModelProperty(value = "skuCode")
    private String medicineCode;

    public String getCombineMedicalInfo() {
        return String.format("%s-%s-%s-%s", medicineId, medicineNum, medicineCycle, medicineCycleUnit);
    }
}
