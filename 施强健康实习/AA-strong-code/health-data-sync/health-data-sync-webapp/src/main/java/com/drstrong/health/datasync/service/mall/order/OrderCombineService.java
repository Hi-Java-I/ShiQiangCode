package com.drstrong.health.datasync.service.mall.order;

import com.drstrong.health.datasync.model.mall.order.entity.OrderCombineDO;

/**
 * @author huangpeng
 * @description OrderCombineService
 * @since 2024/1/18
 */

public interface OrderCombineService {

    OrderCombineDO getByB2COrderSn(String orderSn);

    OrderCombineDO getByMallOrderSn(String orderSn);
}
