package com.drstrong.health.common.response.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author zhangzhenwu
 * @date 2025/01/08
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("治疗方案价格")
public class TreatmentPlanPriceResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("药费")
    private BigDecimal drugFee;

    @ApiModelProperty("诊后病程服务费")
    private BigDecimal courseDiseaseServiceFee;

    @ApiModelProperty("问诊费")
    private BigDecimal consultationFee;

/*    @ApiModelProperty("合计总费用")
    private BigDecimal totalFee;*/

    @ApiModelProperty("服务包编码")
    private String servicePackageCode;

    @ApiModelProperty("总政策费用")
    private BigDecimal policyFee;

    @ApiModelProperty("政策优惠费用")
    private BigDecimal policyPreferentialFee;

}
