package com.naiterui.ehp.bs.recommend.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.Date;


@Builder
@Data
public class RecomOrderVO {

    /**
     * 订单id
     */
    private Long orderId;

    /**
     * 订单编号
     */
    private String orderSn;

    /**
     * 订单状态
     */
    private Integer status;

    @ApiModelProperty("订单子状态")
    private Integer subStatus;

    /**
     * 订单前端展示状态
     */
    private Integer displayStatus;

    /**
     * 订单前端展示状态描述
     */
    private String displayStatusDesc;

    /**
     * 推荐ID
     */
    private Long recomId;

    /**
     * 订单创建时间
     */
    private Date createdAt;
}
