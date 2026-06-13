package com.drstrong.health.order.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @ClassName: OrderAfterSaleVO
 * @Author:fant
 * @Description: 订单售后对象
 * @Date:Create in 14:54 2021/12/3
 * @version: v1.0
 */
@Data
@ApiModel("订单售后对象")
public class CmsOrderAfterSaleVO implements Serializable {
    private static final long serialVersionUID = -7525379829831391257L;

    @ApiModelProperty("售后ID，老售后才有这个字段")
    private Long afterSaleId;

    @ApiModelProperty("售后单号")
    private String afterSaleSn;

    @ApiModelProperty("售后联系人id")
    private Long afterSaleUserId;

    @ApiModelProperty("售后联系人姓名")
    private String afterSaleUserName;

    @ApiModelProperty("售后类型")
    private Integer afterSaleType;

    @ApiModelProperty("创建时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @ApiModelProperty("退款总额")
    private BigDecimal refundTotalAmount;

    @ApiModelProperty("应退金额")
    private BigDecimal shouldRefundTotalAmount;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("退款时间")
    private LocalDateTime refundTime;

    @ApiModelProperty("售后状态")
    private Integer afterSaleStatus;
}
