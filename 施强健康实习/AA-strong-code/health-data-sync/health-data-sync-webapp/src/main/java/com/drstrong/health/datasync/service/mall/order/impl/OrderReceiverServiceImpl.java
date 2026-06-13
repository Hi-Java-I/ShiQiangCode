package com.drstrong.health.datasync.service.mall.order.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.dao.mongodb.OrderInfoMongoDAO;
import com.drstrong.health.datasync.dao.mybatis.ehp.OrderMapper;
import com.drstrong.health.datasync.dao.mybatis.ehp.OrderUserMapper;
import com.drstrong.health.datasync.dao.mybatis.mall.order.OrderReceiverMapper;
import com.drstrong.health.datasync.model.ehp.entity.Order;
import com.drstrong.health.datasync.model.ehp.entity.OrderUserDO;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderDO;
import com.drstrong.health.datasync.model.mall.order.entity.OrderReceiverDO;
import com.drstrong.health.datasync.service.data.CanalDataOperationHandler;
import com.drstrong.health.datasync.service.mall.common.IncrementPrimaryKeyService;
import com.drstrong.health.datasync.service.mall.order.IOmsOrderService;
import com.drstrong.health.datasync.service.mall.order.IOrderReceiverService;
import com.drstrong.health.datasync.utils.RedisKeyUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.klock.annotation.Dlock;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Service
@DS(DsName.MALL_ORDER)
public class OrderReceiverServiceImpl extends ServiceImpl<OrderReceiverMapper, OrderReceiverDO> implements IOrderReceiverService {

    @Resource
    private DataSourceTransactionManager dataSourceTransactionManager;

    @Resource
    private IOrderReceiverService orderReceiverService;

    @Resource
    private TransactionDefinition transactionDefinition;

    @Resource
    private OrderUserMapper orderUserMapper;

    @Resource
    private IOmsOrderService omsOrderService;

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private OrderInfoMongoDAO orderInfoMongoDAO;

    @Resource
    private IncrementPrimaryKeyService incrementPrimaryKeyService;

    /**
     * 获取数据迁移表主键自增ID
     *
     * @return
     */
    @Override
    public Long getIncrementValue() {
        return incrementPrimaryKeyService.getNextIdByTableName("oms_order_receiver");
    }

    /**
     * 新增/修改订单收货信息
     *
     * @param orderReceiverDO
     * @param orderSn
     */
    @Override
    @Dlock(prefix = RedisKeyUtils.MALL_ORDER_LOCK_USER, name = "#orderParentSn", waitTime = 2, leaseTime = 3)
    public void saveOrUpdateOrderReceiver(OrderReceiverDO orderReceiverDO, String orderParentSn) {
        TransactionStatus transactionStatus = dataSourceTransactionManager.getTransaction(transactionDefinition);
        try {
            OrderReceiverDO receiverDO = queryByOrderSnAndOrderType(orderReceiverDO.getOrderSn(), orderReceiverDO.getOrderType());
            if (ObjectUtil.isNull(receiverDO)) {
                orderReceiverDO.setId(getIncrementValue());
                baseMapper.insert(orderReceiverDO);
            } else {
                orderReceiverDO.setId(receiverDO.getId());
                baseMapper.updateById(orderReceiverDO);
            }
            //mongo记录
            orderInfoMongoDAO.saveOrUpdateOrderReceiverMongoDO(orderReceiverDO);
        } catch (Exception e) {
            dataSourceTransactionManager.rollback(transactionStatus);
            log.error("保存或更新oms_order_receiver数据失败,手动回滚事务!参数为:{},异常信息为:", JSONUtil.toJsonStr(orderReceiverDO), e);
            return;
        }
        dataSourceTransactionManager.commit(transactionStatus);
    }

    /**
     * 同步订单收货数据
     *
     * @param id
     */
    @Override
    public void syncOmsOrderReceiverInfo(Long id) {
        OrderUserDO orderUserDO = orderUserMapper.selectById(id);
        if (ObjectUtil.isNull(orderUserDO)) {
            log.error("保存e_order_user数据失败,老数据库中未查到相关信息,id:{}", id);
            return;
        }
        // 这里找的是父订单
        OmsOrderDO omsOrderDO = omsOrderService.getParentOmsOrderDoByEorderId(orderUserDO.getOrderId());
        if (ObjectUtil.isNull(omsOrderDO)) {
            // 如果这里为null，可能是依赖的数据还没有插入导致，触发同步，然后在查询
            omsOrderService.syncOmsOrderInfo(orderUserDO.getOrderId());
            omsOrderDO = omsOrderService.getParentOmsOrderDoByEorderId(orderUserDO.getOrderId());
            if (ObjectUtil.isNull(omsOrderDO)) {
                log.error("根据老的订单id未获取到父订单，请确认，老的订单id为：{}", orderUserDO.getOrderId());
                return;
            }
        }
        OrderReceiverDO orderReceiverDO = buildDataInfo(omsOrderDO, orderUserDO);
        orderReceiverService.saveOrUpdateOrderReceiver(orderReceiverDO, orderReceiverDO.getOrderSn());
    }

    /**
     * 构建数据
     *
     * @return
     */
    private OrderReceiverDO buildDataInfo(OmsOrderDO omsOrderDO, OrderUserDO orderUserDO) {
        OrderReceiverDO orderReceiverDO = new OrderReceiverDO();
        Order order = orderMapper.selectById(orderUserDO.getOrderId());
        // 这里是父订单
        orderReceiverDO.setOrderSn(omsOrderDO.getOrderSn());
        orderReceiverDO.setShippingInfoId(Objects.nonNull(order) ? order.getShippingId() : 0L);
        orderReceiverDO.setOrderType(orderUserDO.getType());
        orderReceiverDO.setReceiverName(orderUserDO.getReceiver());
        orderReceiverDO.setPhone(orderUserDO.getPhone());
        orderReceiverDO.setPostCode(orderUserDO.getZipcode());
        orderReceiverDO.setProvince(orderUserDO.getProvice());
        orderReceiverDO.setCityId(orderUserDO.getCityId());
        orderReceiverDO.setCity(orderUserDO.getCity());
        orderReceiverDO.setCounty(orderUserDO.getCountry());
        orderReceiverDO.setDetailAddress(orderUserDO.getAddress());
        orderReceiverDO.setCreatedAt(Optional.ofNullable(orderUserDO.getCreatedAt()).map(DateUtils::dateToLocalDateTime).orElse(LocalDateTime.now()));
        orderReceiverDO.setCreatedBy(omsOrderDO.getCreatedBy());
        orderReceiverDO.setChangedAt(Optional.ofNullable(orderUserDO.getChangedAt()).map(DateUtils::dateToLocalDateTime).orElse(LocalDateTime.now()));
        orderReceiverDO.setChangedBy(omsOrderDO.getChangedBy());
        orderReceiverDO.setDelFlag(Boolean.FALSE);
        return orderReceiverDO;
    }

    @Override
    public OrderReceiverDO queryByOrderSnAndOrderType(String orderSn, Integer orderType) {
        LambdaQueryWrapper<OrderReceiverDO> queryWrapper = new LambdaQueryWrapper<OrderReceiverDO>()
                .eq(OrderReceiverDO::getOrderSn, orderSn)
                .eq(OrderReceiverDO::getOrderType, orderType)
                .eq(OrderReceiverDO::getDelFlag, Boolean.FALSE);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public List<OrderReceiverDO> queryByOrderSnList(Set<String> orderSnList) {
        if (CollectionUtil.isEmpty(orderSnList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<OrderReceiverDO> queryWrapper = new LambdaQueryWrapper<OrderReceiverDO>()
                .in(OrderReceiverDO::getOrderSn, orderSnList)
                .eq(OrderReceiverDO::getDelFlag, Boolean.FALSE);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public OrderReceiverDO queryByOrderSn(String parentOrderSn) {
        if (StrUtil.isBlank(parentOrderSn)) {
            return null;
        }
        LambdaQueryWrapper<OrderReceiverDO> queryWrapper = new LambdaQueryWrapper<OrderReceiverDO>()
                .eq(OrderReceiverDO::getOrderSn, parentOrderSn)
                .eq(OrderReceiverDO::getDelFlag, Boolean.FALSE);
        return baseMapper.selectOne(queryWrapper);
    }
}
