package com.naiterui.ehp.bs.recommend.dto.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author xushaohua
 */
@ApiModel(value = "西药VO")
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class WesterMedicineSimpleInfo implements Serializable {

    private static final long serialVersionUID = 1;

    //    @NotNull(message = "药品ID不能为空")
//    @ApiModelProperty(value = "药品ID")
//    private Long newSkuInfoId;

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

    @NotBlank(message = "skuCode不能为空")
    @ApiModelProperty(value = "skuCode")
    private String medicineCode;

    @NotBlank(message = "medicineName不能为空")
    @ApiModelProperty(value = "medicineName")
    private String medicineName;

    @ApiModelProperty("用法用量json字符串")
    @NotEmpty(message = "用法用量 不能为空")
    private String usagesJson;

//    @NotNull(message = "新特药标识")
//    @ApiModelProperty(value = "新特药标识 0-非新特药  1-新特药")
//    private Integer newSpecialMedicineFlag;
//
//    @ApiModelProperty(value = "新特药标识图片")
//    private List<String> newSpecialMedicineImgUrl;

//    @ApiModelProperty(value = "药品价格  算上了数量的总价格")
//    private BigDecimal medicinePrice;



    public String getCombineMedicalInfo() {
        return String.format("%s-%s-%s-%s", medicineId, medicineNum, medicineCycle, medicineCycleUnit);
    }

}
