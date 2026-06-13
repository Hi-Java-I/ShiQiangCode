package com.drstrong.health.order.model.dto;

import com.drstrong.health.order.model.entity.OmsOrderSkuIncentivePolicyDO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderItemDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BuildOrderContentResultMapDTO {

    @ApiModelProperty("orderDO")
    private OrderDO orderDO;

    @ApiModelProperty("isCompensation")
    private boolean isCompensation;

    @ApiModelProperty("orderItemList")
    private List<OrderItemDO> orderItemList;

    @ApiModelProperty("omsOrderSkuIncentivePolicyList")
    private List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyList;

}
