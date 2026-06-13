package com.drstrong.health.datasync.service.mall.order.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.dao.mongodb.OrderInfoMongoDAO;
import com.drstrong.health.datasync.dao.mybatis.ehp.LogisticsOrderMapper;
import com.drstrong.health.datasync.dao.mybatis.mall.order.LogisticsOrderDOMapper;
import com.drstrong.health.datasync.model.ehp.entity.LogisticsOrder;
import com.drstrong.health.datasync.model.mall.order.entity.LogisticsOrderDO;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderDO;
import com.drstrong.health.datasync.service.mall.common.IncrementPrimaryKeyService;
import com.drstrong.health.datasync.service.mall.order.IOmsOrderService;
import com.drstrong.health.datasync.service.mall.order.LogisticsOrderService;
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

/**
 * @author huangpeng
 * @description LogisticsOrderServiceImpl
 * @since 2024/2/4
 */
@Slf4j
@Service
@DS(DsName.MALL_ORDER)
public class LogisticsOrderServiceImpl extends ServiceImpl<LogisticsOrderDOMapper, LogisticsOrderDO> implements LogisticsOrderService {

    @Resource
    private DataSourceTransactionManager dataSourceTransactionManager;

    @Resource
    private TransactionDefinition transactionDefinition;

    @Resource
    private OrderInfoMongoDAO orderInfoMongoDAO;

    @Resource
    private LogisticsOrderMapper logisticsOrderMapper;

    @Resource
    private IOmsOrderService omsOrderService;

    @Resource
    private IncrementPrimaryKeyService incrementPrimaryKeyService;

    /**
     * 获取数据迁移表主键自增ID
     *
     * @return
     */
    @Override
    public Long getIncrementValue() {
        return incrementPrimaryKeyService.getNextIdByTableName("oms_logistics_order");
    }

    /**
     * 新增/保存订单物流数据
     *
     * @param logisticsOrderDO
     */
    @Override
    @Dlock(prefix = RedisKeyUtils.MALL_ORDER_LOCK_LOGISTICS, name = "#orderSn", waitTime = 2, leaseTime = 3)
    public void saveOrUpdateLogisticsOrderDO(LogisticsOrderDO logisticsOrderDO, String orderSn) {
        TransactionStatus transactionStatus = dataSourceTransactionManager.getTransaction(transactionDefinition);
        try {
            LogisticsOrderDO logisticsDO = getByOrderSn(logisticsOrderDO.getOrderSn());
            if (Objects.isNull(logisticsDO)) {
                logisticsOrderDO.setId(getIncrementValue());
                save(logisticsOrderDO);
            } else {
                logisticsOrderDO.setId(logisticsDO.getId());
                updateById(logisticsOrderDO);
            }
            //mongo记录
            orderInfoMongoDAO.saveOrUpdateLogisticsOrderMongoDO(logisticsOrderDO);
        } catch (Exception e) {
            dataSourceTransactionManager.rollback(transactionStatus);
            log.error("保存或更新oms_logistics_order数据失败,手动回滚事务!参数为:{},异常信息为:", JSONUtil.toJsonStr(logisticsOrderDO), e);
            return;
        }
        dataSourceTransactionManager.commit(transactionStatus);
    }

    /**
     * 同步订单物流数据
     *
     * @param id
     */
    @Override
    public void syncLogisticsOrderDOInfo(Long id) {
        //获取最新数据
        LogisticsOrder logisticsOrder = logisticsOrderMapper.selectById(id);
        if (ObjectUtil.isNull(logisticsOrder)) {
            log.error("保存oms_logistics_order数据失败,老数据库中未查到相关信息,id:{}", id);
            return;
        }
        OmsOrderDO omsOrderDO = omsOrderService.getOmsOrderDoByOrderSn(logisticsOrder.getOrderSn());
        if (Objects.isNull(omsOrderDO)) {
            log.error("同步订单物流信息时,未查询到订单主表信息,请检查数据,订单编号为:{}", logisticsOrder.getOrderSn());
            return;
        }
        LogisticsOrderDO logisticsOrderDO = buildDataInfo(logisticsOrder, omsOrderDO);
        saveOrUpdateLogisticsOrderDO(logisticsOrderDO, logisticsOrderDO.getOrderSn());
    }

    /**
     * 构建数据
     *
     * @param logisticsOrder
     * @return
     */
    private LogisticsOrderDO buildDataInfo(LogisticsOrder logisticsOrder, OmsOrderDO omsOrderDO) {
        LogisticsOrderDO logisticsOrderDO = new LogisticsOrderDO();
        logisticsOrderDO.setOrderId(omsOrderDO.getId());
        logisticsOrderDO.setOrderSn(logisticsOrder.getOrderSn());
        logisticsOrderDO.setLogisticsCompanyId(logisticsOrder.getLogisticsCompanyId());
        logisticsOrderDO.setDeliveryId(logisticsOrder.getDeliveryId());
        logisticsOrderDO.setRouteStatus(1);
        logisticsOrderDO.setLogisticsType(logisticsOrder.getType());
        logisticsOrderDO.setLogisticsStatus(logisticsOrder.getStatus());
        logisticsOrderDO.setRemark(logisticsOrder.getRemark());
        logisticsOrderDO.setCreatedAt(Optional.ofNullable(logisticsOrder.getCreatedAt()).map(DateUtils::dateToLocalDateTime).orElse(LocalDateTime.now()));
        logisticsOrderDO.setCreatedBy(logisticsOrder.getCreatedBy());
        logisticsOrderDO.setChangedAt(Optional.ofNullable(logisticsOrder.getCreatedAt()).map(DateUtils::dateToLocalDateTime).orElse(LocalDateTime.now()));
        logisticsOrderDO.setChangedBy(logisticsOrder.getCreatedBy());
        logisticsOrderDO.setDelFlag(logisticsOrder.getDelFlag());
        return logisticsOrderDO;
    }

    /**
     * 根据订单号查询订单物流信息
     *
     * @param orderSn
     * @return
     */
    @Override
    public LogisticsOrderDO getByOrderSn(String orderSn) {
        LambdaQueryWrapper<LogisticsOrderDO> queryWrapper = new LambdaQueryWrapper<LogisticsOrderDO>()
                .eq(LogisticsOrderDO::getOrderSn, orderSn)
                .eq(LogisticsOrderDO::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(LogisticsOrderDO::getId)
                .last("limit 1");
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public List<LogisticsOrderDO> getByOrderSnList(Set<String> orderSnList) {
        if (CollectionUtil.isEmpty(orderSnList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<LogisticsOrderDO> queryWrapper = new LambdaQueryWrapper<LogisticsOrderDO>()
                .in(LogisticsOrderDO::getOrderSn, orderSnList)
                .eq(LogisticsOrderDO::getDelFlag, DelFlagEnum.NO.getValue());
        return baseMapper.selectList(queryWrapper);
    }
}
