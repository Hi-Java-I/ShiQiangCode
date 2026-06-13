package com.drstrong.health.common.request.prescription;

import com.drstrong.health.common.dto.prescription.UsageDosageDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zhangzhenwu
 */
@Data
public class UnionDrugCommonReq {

    @ApiModelProperty("联合用药编码")
    private String unionDrugCode;

    @ApiModelProperty("联合用药数量")
    private Integer unionDrugNum;

    @ApiModelProperty("联合用药类型")
    private Integer unionDrugType;

    @ApiModelProperty("用法用量")
    private UsageDosageDTO usageDosage;

}
