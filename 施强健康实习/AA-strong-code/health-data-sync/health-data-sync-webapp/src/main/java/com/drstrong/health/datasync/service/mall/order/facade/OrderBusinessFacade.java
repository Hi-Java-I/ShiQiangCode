package com.drstrong.health.datasync.service.mall.order.facade;

import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderShopCartItemDO;
import com.drstrong.health.datasync.model.mall.order.entity.OrderShopCartDO;

public interface OrderBusinessFacade {
    /**
     * 保存或者更新购物车信息
     *
     * @author liuqiuyi
     * @date 2024/2/6 11:13
     */
    void saveOrUpdateCartInfo(OrderShopCartDO orderShopCartDO, OmsOrderShopCartItemDO omsOrderShopCartItemDO);
}
