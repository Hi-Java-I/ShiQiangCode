package com.drstrong.health.order.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.order.dao.mybatis.OmsOrderSkuIncentivePolicyMapper;
import com.drstrong.health.order.model.entity.OmsOrderSkuIncentivePolicyDO;
import com.drstrong.health.order.service.OmsOrderSkuIncentivePolicyService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

/**
 * @author huangpeng
 * @description 订单sku政策明细服务实现类
 * @since 2024/8/22
 */
@Service
@Slf4j
public class OmsOrderSkuIncentivePolicyServiceImpl extends ServiceImpl<OmsOrderSkuIncentivePolicyMapper, OmsOrderSkuIncentivePolicyDO> implements OmsOrderSkuIncentivePolicyService {

    @Override
    public boolean save(OmsOrderSkuIncentivePolicyDO entity) {
        if (null == entity) {
            return false;
        }
        return super.save(entity);
    }

    @Override
    public List<OmsOrderSkuIncentivePolicyDO> getByOrderSn(String orderSn) {
        if (StrUtil.isEmpty(orderSn)) {
            return Lists.newArrayList();
        }
        return baseMapper.selectList(new LambdaQueryWrapper<OmsOrderSkuIncentivePolicyDO>().eq(OmsOrderSkuIncentivePolicyDO::getOrderSn, orderSn).eq(OmsOrderSkuIncentivePolicyDO::getDelFlag, DelFlagEnum.NO.getValue()));
    }

    @Override
    public List<OmsOrderSkuIncentivePolicyDO> getByOrderSns(List<String> orderSns, Integer sourceType) {
        if (CollectionUtil.isEmpty(orderSns)) {
            return Lists.newArrayList();
        }
        return baseMapper.selectList(new LambdaQueryWrapper<OmsOrderSkuIncentivePolicyDO>()
                .in(OmsOrderSkuIncentivePolicyDO::getOrderSn, orderSns)
                .eq(sourceType != null, OmsOrderSkuIncentivePolicyDO::getSourceType, sourceType)
                .eq(OmsOrderSkuIncentivePolicyDO::getDelFlag, DelFlagEnum.NO.getValue()));
    }

    @Override
    public List<OmsOrderSkuIncentivePolicyDO> listPolicyByInstanceSns(Set<String> instanceSns) {
        if (CollectionUtil.isEmpty(instanceSns)) {
            return Lists.newArrayList();
        }
        return baseMapper.selectList(new LambdaQueryWrapper<OmsOrderSkuIncentivePolicyDO>()
                .in(OmsOrderSkuIncentivePolicyDO::getSerialNumber, instanceSns)
                .eq(OmsOrderSkuIncentivePolicyDO::getDelFlag, DelFlagEnum.NO.getValue()));
    }

}
