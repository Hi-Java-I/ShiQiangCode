package com.drstrong.health.datasync.service.mall.order.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.dao.mybatis.mall.order.OrderPrescriptionMapper;
import com.drstrong.health.datasync.model.mall.order.entity.OrderPrescriptionDO;
import com.drstrong.health.datasync.service.mall.common.IncrementPrimaryKeyService;
import com.drstrong.health.datasync.service.mall.order.IOrderPrescriptionService;
import com.drstrong.health.datasync.utils.RedisKeyUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.klock.annotation.Dlock;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@DS(DsName.MALL_ORDER)
public class OrderPrescriptionServiceImpl extends ServiceImpl<OrderPrescriptionMapper, OrderPrescriptionDO> implements IOrderPrescriptionService {

    @Resource
    private DataSourceTransactionManager dataSourceTransactionManager;

    @Resource
    private TransactionDefinition transactionDefinition;

    @Resource
    private IncrementPrimaryKeyService incrementPrimaryKeyService;

    /**
     * 获取数据迁移表主键自增ID
     *
     * @return
     */
    @Override
    public Long getIncrementValue() {
        return incrementPrimaryKeyService.getNextIdByTableName("oms_order_prescription");
    }

    /**
     * 新增/保存订单处方数据
     *
     * @param saveOrderPrescriptionDO
     */
    @Override
    public void saveOrUpdateOrderPrescriptionDO(OrderPrescriptionDO saveOrderPrescriptionDO, String orderParentSn) {
        OrderPrescriptionDO orderPrescriptionDO = queryByOrderParentSnAndBusinessId(orderParentSn, saveOrderPrescriptionDO.getBusinessId());
        if (ObjectUtil.isNull(orderPrescriptionDO)) {
            saveOrderPrescriptionDO.setId(getIncrementValue());
            baseMapper.insert(saveOrderPrescriptionDO);
        } else {
            saveOrderPrescriptionDO.setId(orderPrescriptionDO.getId());
            baseMapper.updateById(saveOrderPrescriptionDO);
        }
    }

    @Override
    public OrderPrescriptionDO queryByOrderParentSnAndBusinessId(String orderParentSn, Long businessId) {
        if (StrUtil.isBlank(orderParentSn) || ObjectUtil.isNull(businessId)) {
            log.error("查询oms_order_prescription表参数为空!,param:{},{}", orderParentSn, businessId);
            return null;
        }
        LambdaQueryWrapper<OrderPrescriptionDO> queryWrapper = new LambdaQueryWrapper<OrderPrescriptionDO>()
                .eq(OrderPrescriptionDO::getOrderParentSn, orderParentSn)
                .eq(OrderPrescriptionDO::getBusinessId, businessId)
                .eq(OrderPrescriptionDO::getDelFlag, Boolean.FALSE);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public List<OrderPrescriptionDO> listByBusinessIds(Set<Long> businessIds, Integer businessType) {
        if (CollectionUtil.isEmpty(businessIds)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<OrderPrescriptionDO> queryWrapper = new LambdaQueryWrapper<OrderPrescriptionDO>()
                .eq(OrderPrescriptionDO::getBusinessType, businessType)
                .in(OrderPrescriptionDO::getBusinessId, businessIds)
                .eq(OrderPrescriptionDO::getDelFlag, Boolean.FALSE);
        return baseMapper.selectList(queryWrapper);
    }
}
