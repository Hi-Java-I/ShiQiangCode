package com.drstrong.health.order.model.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName: CmsOrderProductVO
 * @Author:fant
 * @Description: cms订单详情的商品信息对象
 * @Date:Create in 10:51 2021/12/29
 * @version: v1.0
 */
@Data
@ApiModel("cms商品订单VO对象")
@JsonInclude(JsonInclude.Include.ALWAYS)
public class CmsOrderProductVO implements Serializable {
    private static final long serialVersionUID = -7130546754319475379L;

    @ApiModelProperty("订单编号")
    private String orderSn;

    /**
     *
     * {@link com.drstrong.health.order.constants.enums.BuyWayEnum}
     */
    @ApiModelProperty("0：医生推荐；1处方购买；2：自主购买")
    private Integer buyWay;

    @ApiModelProperty("处方id")
    private Long recommendId;

    @ApiModelProperty("处方编号")
    private String prescriptionSn;

    @ApiModelProperty("健康辅助方id")
    private Long healthId;

    /**
     * 0商品，1药品；2中药
     * sku类型
     */
    @ApiModelProperty("sku类型")
    private Integer skuType;

    @ApiModelProperty("sku编号")
    private String skuCode;

    @ApiModelProperty("sku名称")
    private String skuName;

    @ApiModelProperty("规格")
    private String packValue;

    @ApiModelProperty("商品单价")
    private BigDecimal productAmount;

    @ApiModelProperty("实付单价")
    private BigDecimal payAmount;

    @ApiModelProperty("购买数量")
    private BigDecimal quantity;

    @ApiModelProperty("商品总价")
    private BigDecimal productTotalAmount;

    @ApiModelProperty("实付总金额")
    private BigDecimal payTotalAmount;
}
