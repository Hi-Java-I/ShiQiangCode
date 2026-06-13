package com.drstrong.health.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.order.model.entity.OmsOrderSkuIncentivePolicyDO;

import java.util.List;
import java.util.Set;

/**
 * @author huangpeng
 * @description OmsOrderSkuIncentivePolicyService
 * @since 2024/8/22
 */

public interface OmsOrderSkuIncentivePolicyService extends IService<OmsOrderSkuIncentivePolicyDO> {

    boolean save(OmsOrderSkuIncentivePolicyDO entity);

    List<OmsOrderSkuIncentivePolicyDO> getByOrderSn(String orderSn);

    List<OmsOrderSkuIncentivePolicyDO> getByOrderSns(List<String> orderSns, Integer sourceType);

    List<OmsOrderSkuIncentivePolicyDO> listPolicyByInstanceSns(Set<String> instanceSns);
}
