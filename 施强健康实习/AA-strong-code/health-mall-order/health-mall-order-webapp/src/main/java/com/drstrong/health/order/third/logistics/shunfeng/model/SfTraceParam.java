package com.drstrong.health.order.third.logistics.shunfeng.model;

import lombok.Builder;
import lombok.Data;

/**
 * @author lsx
 * @projectName health-mall-order
 * @desc TODO
 * @createTime 2022/08/22 17:47
 * @since TODO
 */
@Data
@Builder
public class SfTraceParam {

    private String deliveryId;
    private String phone;
    private String REQUEST_URL;
    private String CODE;
    private String CHECK_WORD;
}
