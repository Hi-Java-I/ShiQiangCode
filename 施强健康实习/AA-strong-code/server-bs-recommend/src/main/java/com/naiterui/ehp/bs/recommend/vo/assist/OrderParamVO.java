package com.naiterui.ehp.bs.recommend.vo.assist;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.Data;

/**
 * @author gaoliangliang
 * @date 2019-06-20 14:56
 * @since 1.0.0
 */
@Data
public class OrderParamVO {

    @NotNull(message = "订单ID不可为空")
    private Long orderId;
    @NotBlank(message = "订单号不可为空")
    private String orderSN;
    @NotBlank(message = "处方ID串不可为空")
    private String recomIds;
}
