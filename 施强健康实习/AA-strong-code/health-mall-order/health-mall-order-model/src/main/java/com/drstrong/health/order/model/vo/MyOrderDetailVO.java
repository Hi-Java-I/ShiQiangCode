package com.drstrong.health.order.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName: MyOrderDetailVO
 * @Author:fant
 * @Description: 我的订单详情接口
 * @Date:Create in 20:12 2021/12/2
 * @version: v1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class MyOrderDetailVO extends OrderBaseVO implements Serializable {
    private static final long serialVersionUID = 3229013014753089321L;

    @ApiModelProperty("我的订单号")
    private String orderSn;

    @ApiModelProperty("订单创建时间")
    private Date createTime;

}
