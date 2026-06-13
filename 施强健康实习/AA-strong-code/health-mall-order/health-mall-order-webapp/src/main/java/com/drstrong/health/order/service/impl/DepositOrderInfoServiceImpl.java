package com.drstrong.health.order.service.impl;

import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.order.constants.enums.DelFlagEnum;
import com.drstrong.health.order.constants.enums.DepositOrderStatusEnum;
import com.drstrong.health.order.dao.mybatis.DepositOrderInfoMapper;
import com.drstrong.health.order.dao.mysql.DepositOrderInfoDO;
import com.drstrong.health.order.service.IDepositOrderInfoService;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 进销存订单信息 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-25
 */
@Service
public class DepositOrderInfoServiceImpl extends CustomServiceImpl<DepositOrderInfoMapper, DepositOrderInfoDO> implements IDepositOrderInfoService {

    /**
     * @description: 根据订单编号查询进销存订单信息
     * @author: Mars
     * @date: 2021/12/25 23:20
     */
    @Override
    public DepositOrderInfoDO getDepositOrderInfoByOrderSn(String orderSn) {
        List<DepositOrderInfoDO> depositOrderInfoDOList = list(Wrappers.<DepositOrderInfoDO>lambdaQuery().eq(DepositOrderInfoDO::getOrderSn, orderSn));
        return CollectionUtils.isEmpty(depositOrderInfoDOList) ? null : depositOrderInfoDOList.get(0);
    }

    @Override
    public DepositOrderInfoDO getDepositOrderInfoByOrderId(Long orderId) {
        List<DepositOrderInfoDO> depositOrderInfoDOList = list(Wrappers.<DepositOrderInfoDO>lambdaQuery().eq(DepositOrderInfoDO::getOrderId, orderId));
        return CollectionUtils.isEmpty(depositOrderInfoDOList) ? null : depositOrderInfoDOList.get(0);
    }

    @Override
    public DepositOrderInfoDO getDepositOrderInfoByOrderIdAndConfirmStatus(Long orderId) {
        List<DepositOrderInfoDO> depositOrderInfoDOList = list(Wrappers.<DepositOrderInfoDO>lambdaQuery()
                .eq(DepositOrderInfoDO::getOrderStatus, DepositOrderStatusEnum.CONFIRM.getCode())
                .eq(DepositOrderInfoDO::getOrderId, orderId)
                .eq(DepositOrderInfoDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode()));
        return CollectionUtils.isEmpty(depositOrderInfoDOList) ? null : depositOrderInfoDOList.get(0);
    }

    @Override
    public List<DepositOrderInfoDO> getConfirmDepositOrderInfoList(Long storeId) {
        return baseMapper.getConfirmDepositOrderInfo(storeId);
    }

    @Override
    public List<DepositOrderInfoDO> getByOrderSnList(List<String> orderSns) {
        if (orderSns == null || orderSns.size() == 0) {
            return new ArrayList<>(0);
        }
        LambdaQueryWrapper<DepositOrderInfoDO> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.select(DepositOrderInfoDO::getOrderId, DepositOrderInfoDO::getOrderSn, DepositOrderInfoDO::getReturned)
                .in(DepositOrderInfoDO::getOrderSn, orderSns).eq(DepositOrderInfoDO::getDelFlag, DelFlagEnum.UN_DELETED);
        return list(lambdaQueryWrapper);
    }

    /**
     * 根据订单编号更新订单进销存状态
     *
     * @param orderSn
     * @param ReturnedStatus
     */
    @Override
    public void updateDepositOrderReturned(String orderSn, Integer ReturnedStatus) {
        LambdaUpdateWrapper<DepositOrderInfoDO> updateWrapper = new LambdaUpdateWrapper<DepositOrderInfoDO>()
                .eq(DepositOrderInfoDO::getDelFlag,DelFlagEnum.UN_DELETED.getCode())
                .eq(DepositOrderInfoDO::getOrderSn, orderSn)
                .set(DepositOrderInfoDO::getReturned, ReturnedStatus);
        this.update(updateWrapper);
    }


}
