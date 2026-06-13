package com.drstrong.health.order.model.vo;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author huangpeng
 * @description OrderTypeVO
 * @since 2024/3/22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("订单类型VO")
public class OrderTypeVO {

    private static final long serialVersionUID = 1L;

    private Integer code;

    private String name;
}
