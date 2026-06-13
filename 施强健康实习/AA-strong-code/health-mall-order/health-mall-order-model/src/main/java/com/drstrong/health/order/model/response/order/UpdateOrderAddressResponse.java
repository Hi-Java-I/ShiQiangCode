package com.drstrong.health.order.model.response.order;

import com.drstrong.health.order.model.vo.OrderAddressVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bp.bo.b2c.ShippingInfoBO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/2/27 17:09
 * @ClassName: UpdateOrderAddressResponse
 * @Description : 修改订单收货地址Response
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("修改订单收货地址Response")
public class UpdateOrderAddressResponse {

    @ApiModelProperty("当前订单收货地址")
    private OrderAddressVO orderAddressVO;

    @ApiModelProperty("患者本身的收货地址")
    private List<ShippingInfoBO> shippingInfoBOList;
}
