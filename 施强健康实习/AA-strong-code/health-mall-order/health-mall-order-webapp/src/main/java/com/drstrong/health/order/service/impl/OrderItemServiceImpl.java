package com.drstrong.health.order.service.impl;

import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.drstrong.health.order.constants.enums.DelFlagEnum;
import com.drstrong.health.order.dao.mybatis.OrderItemMapper;
import com.drstrong.health.order.model.dto.OrderItemDTO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderItemDO;
import com.drstrong.health.order.service.IOrderItemService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 订单中的单个商品明细表，保存下单商品快照信息 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
@Service
public class OrderItemServiceImpl extends CustomServiceImpl<OrderItemMapper, OrderItemDO> implements IOrderItemService {

    @Override
    public List<OrderItemDO> findItemsByOrderSn(String orderSn) {
        List<OrderItemDO> resultList = Lists.newArrayList();
        if (StringUtils.isBlank(orderSn)) {
            return resultList;
        }
        QueryWrapper<OrderItemDO> qw = new QueryWrapper<>();
        qw.lambda().eq(OrderItemDO::getOrderSn, orderSn).eq(OrderItemDO::getDelFlag, false);
        return baseMapper.selectList(qw);
    }

    @Override
    public List<OrderItemDO> findItemsByOrderSns(List<String> subOrderSns) {
        List<OrderItemDO> resultList = Lists.newArrayList();
        if (CollectionUtils.isEmpty(subOrderSns)) {
            return resultList;
        }
        QueryWrapper<OrderItemDO> qw = new QueryWrapper<>();
        qw.lambda().in(OrderItemDO::getOrderSn, subOrderSns).eq(OrderItemDO::getDelFlag, false);
        return baseMapper.selectList(qw);
    }

    @Override
    public Map<String, List<OrderItemDO>> getOrderSnAndOrderItemListMap(List<OrderDO> subOrderList) {
        if (CollectionUtils.isEmpty(subOrderList)) {
            return Maps.newHashMap();
        }
        List<String> subOrderSns = subOrderList.stream().map(OrderDO::getOrderSn).collect(Collectors.toList());
        List<OrderItemDO> orderItemDOList = this.findItemsByOrderSns(subOrderSns);
        return orderItemDOList.stream().collect(Collectors.groupingBy(OrderItemDO::getOrderSn));
    }

    @Override
    public List<OrderItemDTO> findOrderItemDTOByOrderSn(String orderSn) {
        if (StringUtils.isBlank(orderSn)) {
            return new ArrayList<>();
        }
        return this.baseMapper.findOrderItemDTOByOrderSn(orderSn);
    }

    @Override
    public List<OrderItemDO> findItemsByBusinessIds(Set<Long> businessIds) {
        if (CollectionUtils.isEmpty(businessIds)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<OrderItemDO> queryWrapper = new LambdaQueryWrapper<OrderItemDO>()
                .in(OrderItemDO::getBusinessId, businessIds)
                .eq(OrderItemDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode());
        return baseMapper.selectList(queryWrapper);
    }
}
