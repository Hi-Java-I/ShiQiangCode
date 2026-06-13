package com.drstrong.health.order.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @ClassName: CmsHealthOrderVO
 * @Author:fant
 * @Description: cms后台处方管理：健康辅助方详情中的商品订单列表子对象
 * @Date:Create in 14:03 2022/1/13
 * @version: v1.0
 */
@Data
@ApiModel("健康辅助方详情中的商品订单列表子对象")
public class ContainHealthOrderVO implements Serializable {

    private static final long serialVersionUID = -349402157267957752L;

    @ApiModelProperty("健康辅助方id")
    private Long healthId;

    @ApiModelProperty("订单号")
    private String orderSn;

    @ApiModelProperty("用户Id")
    private Long userId;

    @ApiModelProperty("收货人")
    private String receiverName;

    @ApiModelProperty("商品总价")
    private BigDecimal productTotalAmount;

    @ApiModelProperty("配送费")
    private BigDecimal deliveryAmount;

    @ApiModelProperty("实付")
    private BigDecimal payTotalAmount;

    @ApiModelProperty("订单父状态")
    private Integer orderStatus;

    @ApiModelProperty("订单子状态")
    private Integer orderSubStatus;

    @ApiModelProperty("创建时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
