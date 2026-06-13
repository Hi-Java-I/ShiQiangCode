package com.drstrong.health.order.model.old.order;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/12/24
 * @Description:
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@ApiModel(value = "SpliteOrderDetailVO", description = "西药订单商品列表")
public class SpliteOrderDetailVO {
    @ApiModelProperty(value = "订单备注")
    private String remark;
    @ApiModelProperty(value = "药店名称")
    private String wpName = "";
    @ApiModelProperty(value = "药店Code")
    private String wpCode = "";
    @ApiModelProperty(value = "商品列表")
    private List<OrderItemVO> items;
}