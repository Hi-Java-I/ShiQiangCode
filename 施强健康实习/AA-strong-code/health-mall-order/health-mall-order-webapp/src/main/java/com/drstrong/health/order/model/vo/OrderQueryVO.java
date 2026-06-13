package com.drstrong.health.order.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Set;


/**
 * 查询订单明入参
 * @author wuheng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderQueryVO implements Serializable {

    private static final long serialVersionUID = -8540755285091751371L;
    @ApiModelProperty("订单号")
    private Set<String> orderSnSet;

}
