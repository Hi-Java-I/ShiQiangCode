package com.drstrong.health.datasync.service.mall.order.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.dao.mybatis.mall.order.OrderCombineMapper;
import com.drstrong.health.datasync.model.mall.order.entity.OrderCombineDO;
import com.drstrong.health.datasync.service.mall.order.OrderCombineService;
import com.drstrong.health.product.model.enums.DelFlagEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author huangpeng
 * @description OrderCombineServiceImpl
 * @since 2024/1/18
 */
@Slf4j
@Service
@DS(DsName.MALL_ORDER)
public class OrderCombineServiceImpl extends ServiceImpl<OrderCombineMapper, OrderCombineDO> implements OrderCombineService {

    @Override
    public OrderCombineDO getByB2COrderSn(String orderSn) {
        LambdaQueryWrapper<OrderCombineDO> queryWrapper = new LambdaQueryWrapper<OrderCombineDO>()
                .eq(OrderCombineDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .eq(OrderCombineDO::getB2cOrderSn, orderSn);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public OrderCombineDO getByMallOrderSn(String orderSn) {
        LambdaQueryWrapper<OrderCombineDO> queryWrapper = new LambdaQueryWrapper<OrderCombineDO>()
                .eq(OrderCombineDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .eq(OrderCombineDO::getMallOrderSn, orderSn);
        return baseMapper.selectOne(queryWrapper);
    }
}
