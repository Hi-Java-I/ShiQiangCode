package com.drstrong.health.order.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.order.constants.enums.DelFlagEnum;
import com.drstrong.health.order.constants.enums.LogisticsStatusEnum;
import com.drstrong.health.order.dao.mybatis.LogisticsOrderMapper;
import com.drstrong.health.order.model.entity.LogisticsOrderDO;
import com.drstrong.health.order.service.ILogisticsOrderService;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
@Service
public class LogisticsOrderServiceImpl extends CustomServiceImpl<LogisticsOrderMapper, LogisticsOrderDO> implements ILogisticsOrderService {

    @Override
    public void saveOrUpdateLogisticsOrder(LogisticsOrderDO logisticsOrder, Boolean buildDefault) {
        if (ObjectUtil.isNull(logisticsOrder) || ObjectUtil.isNull(logisticsOrder.getOrderSn())) {
            throw new BusinessException("更新参数为空");
        }
        LogisticsOrderDO dbOrderDo = this.getLogisticsOrderByOrderSn(logisticsOrder.getOrderSn());
        if (ObjectUtil.isNotNull(dbOrderDo)) {
            logisticsOrder.setId(dbOrderDo.getId());
        }
        if (buildDefault) {
            logisticsOrder.setLogisticsType(0)
                    .setRemark(org.apache.commons.lang3.StringUtils.EMPTY)
                    .setRouteStatus(LogisticsStatusEnum.ON_WAY.getCode());
        }
        saveOrUpdate(logisticsOrder);
    }

    @Override
    public LogisticsOrderDO getLogisticsOrderByOrderSn(String orderSn) {
        return this.getOne(Wrappers.<LogisticsOrderDO>lambdaQuery().eq(LogisticsOrderDO::getOrderSn, orderSn)
                .eq(LogisticsOrderDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .orderByDesc(LogisticsOrderDO::getId).last("limit 1"));
    }

    @Override
    public List<LogisticsOrderDO> getLogisticsOrderByOrderSnList(List<String> orderSnList) {
        if(CollectionUtil.isEmpty(orderSnList)){
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<LogisticsOrderDO> queryWrapper = new LambdaQueryWrapper<LogisticsOrderDO>().eq(LogisticsOrderDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .in(LogisticsOrderDO::getOrderSn, orderSnList);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<LogisticsOrderDO> getLogisticsOrderListByOrderIds(List<Long> orderIds) {
        return this.list(Wrappers.<LogisticsOrderDO>lambdaQuery().in(LogisticsOrderDO::getOrderId, orderIds));
    }
}
