package com.drstrong.health.order.model.old.order;

import com.drstrong.health.order.model.vo.OrderAddressVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.Optional;

/**
 * @author guoyongxiang
 * @date 2019-01-10 21:59
 * @since 1.0.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Builder
@ApiModel(value = "OrderReceiverVO", description = "收件人信息")
@AllArgsConstructor
@NoArgsConstructor
public class OrderReceiverVO {

    @ApiModelProperty(value = "收货人")
    private String receiver;

    @ApiModelProperty(value = "电话")
    private String phone;

    @ApiModelProperty(value = "省")
    private String province;

    @ApiModelProperty(value = "市")
    private String city;

    @ApiModelProperty(value = "区、县")
    private String county;

    @ApiModelProperty(value = "详细地址")
    private String addr;

    public static OrderAddressVO convertToOrderAddressVO(OrderReceiverVO receiverInfo) {
        OrderAddressVO orderAddressVO = new OrderAddressVO();
        orderAddressVO.setReceiverName(Optional.ofNullable(receiverInfo).map(OrderReceiverVO::getReceiver).orElse(StringUtils.EMPTY));
        orderAddressVO.setPhone(Optional.ofNullable(receiverInfo).map(OrderReceiverVO::getPhone).orElse(StringUtils.EMPTY));
        orderAddressVO.setProvince(Optional.ofNullable(receiverInfo).map(OrderReceiverVO::getProvince).orElse(StringUtils.EMPTY));
        orderAddressVO.setCity(Optional.ofNullable(receiverInfo).map(OrderReceiverVO::getCity).orElse(StringUtils.EMPTY));
        orderAddressVO.setCounty(Optional.ofNullable(receiverInfo).map(OrderReceiverVO::getCounty).orElse(StringUtils.EMPTY));
        orderAddressVO.setDetailAddress(Optional.ofNullable(receiverInfo).map(OrderReceiverVO::getAddr).orElse(StringUtils.EMPTY));
        return orderAddressVO;
    }

}
