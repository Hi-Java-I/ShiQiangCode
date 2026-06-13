package com.drstrong.health.datasync.service.mall.payment.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.dao.mybatis.mall.payment.PaymentRefundInfoDOMapper;
import com.drstrong.health.datasync.dao.mybatis.mall.postsale.PostsaleOrderMapper;
import com.drstrong.health.datasync.model.mall.payment.PaymentRefundInfoDO;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderDO;
import com.drstrong.health.datasync.service.mall.payment.PaymentRefundInfoService;
import com.drstrong.health.datasync.service.mall.postsale.PostSaleOrderService;
import com.drstrong.health.product.model.enums.DelFlagEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author huangpeng
 * @description PaymentRefundInfoServiceImpl
 * @since 2024/1/18
 */
@Slf4j
@Service
@DS(DsName.MALL_PAYMENT)
public class PaymentRefundInfoServiceImpl extends ServiceImpl<PaymentRefundInfoDOMapper, PaymentRefundInfoDO> implements PaymentRefundInfoService {


    @Override
    public PaymentRefundInfoDO getByOrderSn(String orderSn) {
        LambdaQueryWrapper<PaymentRefundInfoDO> queryWrapper = new LambdaQueryWrapper<PaymentRefundInfoDO>()
                .eq(PaymentRefundInfoDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .eq(PaymentRefundInfoDO::getOrderSn, orderSn);
        return baseMapper.selectOne(queryWrapper);
    }
}
