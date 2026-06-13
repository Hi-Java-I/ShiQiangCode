package com.drstrong.health.datasync.service.mall.order.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.datasync.dao.mybatis.mall.order.OrderShopCartMapper;
import com.drstrong.health.datasync.model.mall.order.entity.OrderShopCartDO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/**
 * 购物车
 *
 * @author liuqiuyi
 * @date 2024/2/5 14:21
 */
@Service
@Slf4j
public class OrderShopCartServiceImpl extends ServiceImpl<OrderShopCartMapper, OrderShopCartDO> {

    @Transactional(rollbackFor = Exception.class)
    public Long saveOrUpdateOrderShopCart(OrderShopCartDO orderShopCartDO) {
        if (Objects.isNull(orderShopCartDO)) {
            throw new BusinessException("保存或者更新购物车信息时参数为空");
        }
        OrderShopCartDO shopCartDO = lambdaQuery()
                .eq(OrderShopCartDO::getBusinessId, orderShopCartDO.getBusinessId())
                .eq(OrderShopCartDO::getBusinessType, orderShopCartDO.getBusinessType())
                .eq(OrderShopCartDO::getDelFlag, 0)
                .one();
        if (Objects.isNull(shopCartDO)) {
            save(orderShopCartDO);
        } else {
            orderShopCartDO.setId(shopCartDO.getId());
            updateById(orderShopCartDO);
        }
        return orderShopCartDO.getId();
    }
}
