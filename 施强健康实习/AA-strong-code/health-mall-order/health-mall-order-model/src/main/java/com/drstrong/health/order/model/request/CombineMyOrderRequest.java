package com.drstrong.health.order.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/8/6 14:19
 */
@Data
public class CombineMyOrderRequest extends PageRequestVO implements Serializable {
    private static final long serialVersionUID = 8490134479315080356L;

    @NotNull(message = "orderStatus不能为空")
    @ApiModelProperty("订单状态 0:全部，1：待付款；2：待发货；3：待收货；4：已完成；5:已取消")
    private Integer orderStatus;

    @NotNull(message = "orderType不能为空")
    @ApiModelProperty("订单类型 4：西药订单，5：中药订单")
    private Integer orderType;

}

