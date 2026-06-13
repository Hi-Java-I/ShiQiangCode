package com.naiterui.ehp.bs.recommend.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.Date;

/**
 * @author guoyongxiang
 * @date 2020/6/12 10:54
 * @since 1.0.0
 */
@ApiModel(value = "RecomOrderStatusVO", description = "处方订单VO")
@Builder
@Data
public class RecomOrderStatusVO {

    @ApiModelProperty(value = "订单id ")
    private Long orderId;

    @ApiModelProperty(value = "订单号 ")
    private String orderSn;

    @ApiModelProperty(value = "订单状态 ")
    private Integer status;

    @ApiModelProperty(value = "订单子状态")
    private Integer subStatus;

    @ApiModelProperty(value = "订单前端展示状态 ")
    private Integer displayStatus;

    @ApiModelProperty(value = "订单前端展示状态描述 ")
    private String displayStatusDesc;

    @ApiModelProperty(value = "推荐ID ")
    private Long recomId;

    @ApiModelProperty(value = "订单创建时间")
    private Date createdAt;

}
