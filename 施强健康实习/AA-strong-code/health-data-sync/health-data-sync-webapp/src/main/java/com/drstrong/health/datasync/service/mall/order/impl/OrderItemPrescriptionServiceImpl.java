package com.drstrong.health.datasync.service.mall.order.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.dao.mongodb.OrderInfoMongoDAO;
import com.drstrong.health.datasync.dao.mybatis.mall.order.OrderItemPrescriptionMapper;
import com.drstrong.health.datasync.model.mall.order.entity.OrderItemPrescriptionDO;
import com.drstrong.health.datasync.service.mall.common.IncrementPrimaryKeyService;
import com.drstrong.health.datasync.service.mall.order.IOrderItemPrescriptionService;
import com.drstrong.health.product.model.enums.DelFlagEnum;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Slf4j
@Service
@DS(DsName.MALL_ORDER)
public class OrderItemPrescriptionServiceImpl extends ServiceImpl<OrderItemPrescriptionMapper, OrderItemPrescriptionDO> implements IOrderItemPrescriptionService {

    @Resource
    private IncrementPrimaryKeyService incrementPrimaryKeyService;

    @Resource
    private OrderInfoMongoDAO orderInfoMongoDAO;

    /**
     * 获取数据迁移表主键自增ID
     *
     * @return
     */
    @Override
    public Long getIncrementValue() {
        return incrementPrimaryKeyService.getNextIdByTableName("oms_order_item_prescription");
    }

    /**
     * 新增订单明细处方
     *
     * @param orderItemPrescriptionDO
     */
    @Override
    public void saveOrUpdateOrderItemPrescription(OrderItemPrescriptionDO orderItemPrescriptionDO) {
        OrderItemPrescriptionDO itemPrescriptionDO = queryByOrderSnAndSkuCodeAndBusinessId(orderItemPrescriptionDO.getOrderSn(), orderItemPrescriptionDO.getSkuCode(), orderItemPrescriptionDO.getBusinessId());
        if (Objects.isNull(itemPrescriptionDO)) {
            orderItemPrescriptionDO.setId(getIncrementValue());
            baseMapper.insert(orderItemPrescriptionDO);
        } else {
            orderItemPrescriptionDO.setId(itemPrescriptionDO.getId());
            baseMapper.updateById(orderItemPrescriptionDO);
        }
        //mongo记录
        //orderInfoMongoDAO.saveOrUpdateOmsOrderItemPrescriptionMongoDO(orderItemPrescriptionDO);
    }

    @Override
    public OrderItemPrescriptionDO queryByOrderSnAndSkuCodeAndBusinessId(String orderSn, String skuCode, Long recomId) {
        LambdaQueryWrapper<OrderItemPrescriptionDO> lambdaQueryWrapper = new LambdaQueryWrapper<OrderItemPrescriptionDO>()
                .eq(OrderItemPrescriptionDO::getOrderSn, orderSn)
                .eq(OrderItemPrescriptionDO::getSkuCode, skuCode)
                .eq(OrderItemPrescriptionDO::getBusinessId, recomId)
                .eq(OrderItemPrescriptionDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode());
        return baseMapper.selectOne(lambdaQueryWrapper);
    }

    @Override
    public List<OrderItemPrescriptionDO> getByOrderSnList(Set<String> orderSnList) {
        if (CollectionUtil.isEmpty(orderSnList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<OrderItemPrescriptionDO> queryWrapper = new LambdaQueryWrapper<OrderItemPrescriptionDO>()
                .in(OrderItemPrescriptionDO::getOrderSn, orderSnList)
                .eq(OrderItemPrescriptionDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode());
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public OrderItemPrescriptionDO getChineseOrderItemPrescription(String orderSn) {
        if (StrUtil.isBlank(orderSn)) {
            return null;
        }
        List<OrderItemPrescriptionDO> orderItemPrescriptionDOList = getByOrderSnList(Sets.newHashSet(orderSn));
        return CollectionUtil.isEmpty(orderItemPrescriptionDOList) ? null : orderItemPrescriptionDOList.get(0);
    }
}
