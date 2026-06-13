package com.drstrong.health.datasync.service.mall.order.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.dao.mybatis.ehp.OrderDeptMapper;
import com.drstrong.health.datasync.dao.mybatis.mall.order.OmsOrderDeptMapper;
import com.drstrong.health.datasync.model.ehp.entity.OrderDeptDO;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderDO;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderDeptDO;
import com.drstrong.health.datasync.service.mall.common.IncrementPrimaryKeyService;
import com.drstrong.health.datasync.service.mall.order.IOmsOrderService;
import com.drstrong.health.datasync.service.mall.order.IOrderDeptService;
import com.drstrong.health.datasync.utils.RedisKeyUtils;
import com.drstrong.health.product.model.enums.DelFlagEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.klock.annotation.Dlock;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;

import javax.annotation.Resource;


@Slf4j
@Service
@DS(DsName.MALL_ORDER)
public class OrderDeptServiceImpl extends ServiceImpl<OmsOrderDeptMapper, OmsOrderDeptDO> implements IOrderDeptService {

    @Resource
    private DataSourceTransactionManager dataSourceTransactionManager;

    @Resource
    private IOrderDeptService orderDeptService;

    @Resource
    private TransactionDefinition transactionDefinition;

    @Resource
    private IOmsOrderService omsOrderService;

    @Resource
    private OrderDeptMapper orderDeptMapper;

    @Resource
    private IncrementPrimaryKeyService incrementPrimaryKeyService;

    /**
     * 获取数据迁移表主键自增ID
     *
     * @return
     */
    @Override
    public Long getIncrementValue() {
        return incrementPrimaryKeyService.getNextIdByTableName("oms_order_dept");
    }

    /**
     * 新增/修改订单维表数据
     *
     * @param omsOrderDeptDO
     * @param orderSnAndDeptId
     */
    @Override
    @Dlock(prefix = RedisKeyUtils.MALL_ORDER_LOCK_ORDER_DEPT, name = "#orderSnAndDeptId", waitTime = 2, leaseTime = 3)
    public void saveOrUpdateOrderDeptDO(OmsOrderDeptDO omsOrderDeptDO, String orderSnAndDeptId) {
        TransactionStatus transactionStatus = dataSourceTransactionManager.getTransaction(transactionDefinition);
        try {
            OmsOrderDeptDO deptDO = queryByOldOrderDeptId(omsOrderDeptDO.getBsOrderDeptId());
            if (ObjectUtil.isNull(deptDO)) {
                omsOrderDeptDO.setId(getIncrementValue());
                baseMapper.insert(omsOrderDeptDO);
            } else {
                omsOrderDeptDO.setId(deptDO.getId());
                baseMapper.updateById(omsOrderDeptDO);
            }
        } catch (Exception e) {
            dataSourceTransactionManager.rollback(transactionStatus);
            log.error("保存或更新oms_order_dept数据失败,手动回滚事务!参数为:{},异常信息为:", JSONUtil.toJsonStr(omsOrderDeptDO), e);
            return;
        }
        dataSourceTransactionManager.commit(transactionStatus);
    }

    /**
     * 同步订单维表数据
     *
     * @param id
     */
    @Override
    public void syncOmsOrderDeptInfo(Long id) {
        //获取最新数据
        OrderDeptDO orderDeptDO = orderDeptMapper.selectById(id);
        if (ObjectUtil.isNull(orderDeptDO)) {
            log.error("保存bs_order_dept数据失败,老数据库中未查到相关信息,id:{}", id);
            return;
        }
        OmsOrderDeptDO omsOrderDeptDO = buildDataInfo(orderDeptDO);
        if (ObjectUtil.isNull(omsOrderDeptDO)) {
            return;
        }
        orderDeptService.saveOrUpdateOrderDeptDO(omsOrderDeptDO, omsOrderDeptDO.getBsOrderDeptId().toString());
    }

    /**
     * 构建数据
     *
     * @return
     */
    private OmsOrderDeptDO buildDataInfo(OrderDeptDO orderDeptDO) {
        OmsOrderDeptDO omsOrderDeptDO = new OmsOrderDeptDO();
        OmsOrderDO omsOrderDO = omsOrderService.getOmsOrderDoByEorderId(orderDeptDO.getOrderId());
        if (ObjectUtil.isNull(omsOrderDO)) {
            // 如果这里为null，可能是依赖的数据还没有插入导致，触发同步，然后在查询
            omsOrderService.syncOmsOrderInfo(orderDeptDO.getOrderId());
            omsOrderDO = omsOrderService.getOmsOrderDoByEorderId(orderDeptDO.getOrderId());
            if (ObjectUtil.isNull(omsOrderDO)) {
                log.warn("根据eOrderId未获取到订单信息,eOrderId为：{}", orderDeptDO.getOrderId());
                return null;
            }
        }
        omsOrderDeptDO.setOrderSn(orderDeptDO.getOrderSn());
        omsOrderDeptDO.setBusinessId(orderDeptDO.getBusinessId());
        omsOrderDeptDO.setBusinessName(orderDeptDO.getBusinessName());
        omsOrderDeptDO.setDoctorId(orderDeptDO.getDoctorId());
        omsOrderDeptDO.setDoctorName(orderDeptDO.getDoctorName());
        omsOrderDeptDO.setDeptId(orderDeptDO.getDeptId());
        omsOrderDeptDO.setDeptName(orderDeptDO.getDeptName());
        omsOrderDeptDO.setLeaderId(orderDeptDO.getLeaderId());
        omsOrderDeptDO.setLeaderName(orderDeptDO.getLeaderName());
        omsOrderDeptDO.setBdDepart(orderDeptDO.getBdDepart());
        omsOrderDeptDO.setJobType(orderDeptDO.getJobType());
        omsOrderDeptDO.setOrderId(omsOrderDO.getId());
        omsOrderDeptDO.setContent(orderDeptDO.getContent());
        omsOrderDeptDO.setDoctorType(0);
        omsOrderDeptDO.setCreatedAt(orderDeptDO.getCreatedAt());
        omsOrderDeptDO.setCreatedBy(orderDeptDO.getCreatedBy());
        omsOrderDeptDO.setChangedBy(orderDeptDO.getChangedBy());
        omsOrderDeptDO.setChangedAt(orderDeptDO.getChangedAt());
        omsOrderDeptDO.setVersion(orderDeptDO.getVersion());
        omsOrderDeptDO.setDelFlag(orderDeptDO.getDelFlag());
        omsOrderDeptDO.setBsOrderDeptId(orderDeptDO.getId());
        return omsOrderDeptDO;
    }

    @Override
    public OmsOrderDeptDO queryByOldOrderDeptId(Long bsOrderDeptId) {
        LambdaQueryWrapper<OmsOrderDeptDO> queryWrapper = new LambdaQueryWrapper<OmsOrderDeptDO>()
                .eq(OmsOrderDeptDO::getBsOrderDeptId, bsOrderDeptId)
                .eq(OmsOrderDeptDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode());
        return baseMapper.selectOne(queryWrapper);
    }

}
