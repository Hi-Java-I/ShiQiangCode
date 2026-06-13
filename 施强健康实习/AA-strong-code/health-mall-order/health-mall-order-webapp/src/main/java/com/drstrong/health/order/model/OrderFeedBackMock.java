package com.drstrong.health.order.model;

import lombok.Data;

/**
 * @author lsx
 * @projectName health-mall-order
 * @desc TODO
 * @createTime 2022/09/08 16:43
 * @since TODO
 */
@Data
public class OrderFeedBackMock {

    private String orderSn;
    private Integer status;
    private String deliveryId;
    private Integer returned;
    private Long expressUnit;
}
