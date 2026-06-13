package com.drstrong.health.datasync.service.mall.order.facade.impl;

import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderShopCartItemDO;
import com.drstrong.health.datasync.model.mall.order.entity.OrderShopCartDO;
import com.drstrong.health.datasync.service.mall.order.facade.OrderBusinessFacade;
import com.drstrong.health.datasync.service.mall.order.impl.OrderShopCartItemServiceImpl;
import com.drstrong.health.datasync.service.mall.order.impl.OrderShopCartServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * @author liuqiuyi
 * @date 2024/2/6 11:13
 */
@Slf4j
@Service
public class OrderBusinessFacadeImpl implements OrderBusinessFacade {

    @Resource
    OrderShopCartServiceImpl orderShopCartService;

    @Resource
    OrderShopCartItemServiceImpl orderShopCartItemService;

    /**
     * 保存或者更新购物车信息
     *
     * @param orderShopCartDO
     * @param omsOrderShopCartItemDO
     * @author liuqiuyi
     * @date 2024/2/6 11:13
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateCartInfo(OrderShopCartDO orderShopCartDO, OmsOrderShopCartItemDO omsOrderShopCartItemDO) {
        Long orderShopCartId = orderShopCartService.saveOrUpdateOrderShopCart(orderShopCartDO);
        omsOrderShopCartItemDO.setCartId(orderShopCartId);
        orderShopCartItemService.saveOrUpdateOrderShopCart(omsOrderShopCartItemDO);
    }
}
