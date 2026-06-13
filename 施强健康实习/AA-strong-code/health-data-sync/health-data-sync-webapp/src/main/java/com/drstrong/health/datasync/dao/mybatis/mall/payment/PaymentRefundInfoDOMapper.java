package com.drstrong.health.datasync.dao.mybatis.mall.payment;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.mall.payment.PaymentRefundInfoDO;

/**
 * @author huangpeng
 * @description PaymentRefundInfoDOMapper
 * @since 2024/1/18
 */
@DS(DsName.MALL_PAYMENT)
public interface PaymentRefundInfoDOMapper extends BaseMapper<PaymentRefundInfoDO> {
}
