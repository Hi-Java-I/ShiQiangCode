package com.drstrong.health.datasync.service.mall.order.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.datasync.dao.mybatis.mall.order.OrderShopCartItemMapper;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderShopCartItemDO;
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
public class OrderShopCartItemServiceImpl extends ServiceImpl<OrderShopCartItemMapper, OmsOrderShopCartItemDO> {

    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateOrderShopCart(OmsOrderShopCartItemDO omsOrderShopCartItemDO) {
        if (Objects.isNull(omsOrderShopCartItemDO)) {
            throw new BusinessException("保存或者更新购物车详情时参数为空");
        }
        OmsOrderShopCartItemDO shopCartDO = lambdaQuery()
                .eq(OmsOrderShopCartItemDO::getCartId, omsOrderShopCartItemDO.getCartId())
                .eq(OmsOrderShopCartItemDO::getDelFlag, 0)
                .one();
        if (Objects.isNull(shopCartDO)) {
            save(omsOrderShopCartItemDO);
        } else {
            omsOrderShopCartItemDO.setId(shopCartDO.getId());
            updateById(omsOrderShopCartItemDO);
        }
    }
}
