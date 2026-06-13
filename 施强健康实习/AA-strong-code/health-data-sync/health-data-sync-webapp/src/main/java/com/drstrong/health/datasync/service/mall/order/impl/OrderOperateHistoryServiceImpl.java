package com.drstrong.health.datasync.service.mall.order.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.dao.mybatis.mall.order.OrderOperateHistoryMapper;
import com.drstrong.health.datasync.model.mall.order.entity.OrderOperateHistoryDO;
import com.drstrong.health.datasync.service.mall.common.IncrementPrimaryKeyService;
import com.drstrong.health.datasync.service.mall.order.IOrderOperateHistoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Slf4j
@Service
@DS(DsName.MALL_ORDER)
public class OrderOperateHistoryServiceImpl extends ServiceImpl<OrderOperateHistoryMapper, OrderOperateHistoryDO> implements IOrderOperateHistoryService {

    @Resource
    private IncrementPrimaryKeyService incrementPrimaryKeyService;

    /**
     * 获取数据迁移表主键自增ID
     *
     * @return
     */
    @Override
    public Long getIncrementValue() {
        return incrementPrimaryKeyService.getNextIdByTableName("oms_order_operate_history");
    }

    @Override
    public void saveOrderOperateHistory(OrderOperateHistoryDO orderOperateHistoryDO) {
        orderOperateHistoryDO.setId(getIncrementValue());
        baseMapper.insert(orderOperateHistoryDO);
    }

    @Override
    public Integer selectTotalByOrderSn(String orderSn) {
        if (StrUtil.isBlank(orderSn)) {
            return 0;
        }
        LambdaQueryWrapper<OrderOperateHistoryDO> queryWrapper = new LambdaQueryWrapper<OrderOperateHistoryDO>()
                .eq(OrderOperateHistoryDO::getOrderSn, orderSn)
                .eq(OrderOperateHistoryDO::getDelFlag, Boolean.FALSE);
        return baseMapper.selectCount(queryWrapper);
    }
}
