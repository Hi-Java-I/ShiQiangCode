package com.drstrong.health.order.model.dto;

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
 * @author huangpeng
 * @description PostSaleInfoDTO
 * @since 2025/1/20
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("订单结算VO")
public class PostSaleInfoDTO implements Serializable {

    private static final long serialVersionUID = 4214100247298337339L;

    @ApiModelProperty("新药费")
    private BigDecimal medicineFee;

    @ApiModelProperty("政策费用")
    private BigDecimal policyFee;

    @ApiModelProperty("服务取整费用")
    private BigDecimal serviceRoundOffFee;

    @ApiModelProperty("医生自设费用")
    private BigDecimal doctorSelfSetFee;

    @ApiModelProperty("产权费")
    private BigDecimal propertyFee;

    @ApiModelProperty("政策优惠费用")
    private BigDecimal policyPreferentialFee;

    @ApiModelProperty("平摊比例 * 数量")
    private BigDecimal recommendPackageQuantity;

}
