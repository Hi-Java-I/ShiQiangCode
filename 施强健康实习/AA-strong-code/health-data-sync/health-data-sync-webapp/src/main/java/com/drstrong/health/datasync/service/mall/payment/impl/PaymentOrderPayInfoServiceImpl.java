package com.drstrong.health.datasync.service.mall.payment.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.dao.mybatis.mall.payment.PaymentOrderPayInfoDOMapper;
import com.drstrong.health.datasync.model.mall.payment.PaymentOrderPayInfoDO;
import com.drstrong.health.datasync.service.mall.payment.PaymentOrderPayInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author huangpeng
 * @description PaymentOrderPayInfoServiceImpl
 * @since 2024/1/22
 */
@Slf4j
@Service
@DS(DsName.MALL_PAYMENT)
public class PaymentOrderPayInfoServiceImpl extends ServiceImpl<PaymentOrderPayInfoDOMapper, PaymentOrderPayInfoDO> implements PaymentOrderPayInfoService {

    /**
     * 根据订单号获取订单支付信息
     *
     * @param orderSn
     * @return
     */
    @Override
    public PaymentOrderPayInfoDO getInfoByOrderSn(String orderSn) {
        LambdaQueryWrapper<PaymentOrderPayInfoDO> queryWrapper = new LambdaQueryWrapper<PaymentOrderPayInfoDO>()
                .eq(PaymentOrderPayInfoDO::getOrderSn, orderSn)
                .eq(PaymentOrderPayInfoDO::getOrderType, 1)
                .last("limit 1");
        return baseMapper.selectOne(queryWrapper);

    }

}
