package com.drstrong.health.order.model.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @ClassName: OrderReviewVO
 * @Author:fant
 * @Description: 订单点评vo
 * @Date:Create in 13:55 2022/11/22
 * @version: v1.0
 */
@EqualsAndHashCode(callSuper = false)
@Data
@ApiModel("订单点评回调")
public class OrderReviewVO implements Serializable {
    private static final long serialVersionUID = 6342817352702056314L;

    @NotBlank
    @ApiModelProperty("订单编号")
    private String orderSn;

    @ApiModelProperty("点评内容")
    private String reviewContent;

    @ApiModelProperty("操作类型")
    @NotNull
    private Integer operateType;

    @NotNull
    @ApiModelProperty("药房ID")
    private Integer agencyId;

    @ApiModelProperty("药房名称")
    private String agencyName;


}
