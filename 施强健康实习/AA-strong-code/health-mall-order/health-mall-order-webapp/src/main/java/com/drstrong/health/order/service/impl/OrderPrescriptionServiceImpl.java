package com.drstrong.health.order.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.drstrong.health.order.constants.enums.PrescriptionTypeEnum;
import com.drstrong.health.order.dao.mybatis.OrderPrescriptionMapper;
import com.drstrong.health.order.model.entity.OrderPrescriptionDO;
import com.drstrong.health.order.service.IOrderPrescriptionService;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 订单扩展表：订单包含的西药/中药/健康辅助方信息主表 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
@Service
public class OrderPrescriptionServiceImpl extends CustomServiceImpl<OrderPrescriptionMapper, OrderPrescriptionDO> implements IOrderPrescriptionService {

    @Override
    public List<OrderPrescriptionDO> findByBusinessIds(List<Long> businessIds) {
        if (CollectionUtils.isEmpty(businessIds)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<OrderPrescriptionDO> queryWrapper = new LambdaQueryWrapper<OrderPrescriptionDO>()
                .eq(OrderPrescriptionDO::getDelFlag, Boolean.FALSE)
                .in(OrderPrescriptionDO::getBusinessId, businessIds);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<OrderPrescriptionDO> findByBusinessIdsAndType(Set<Long> businessIds, Integer type) {
        if (CollectionUtils.isEmpty(businessIds)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<OrderPrescriptionDO> queryWrapper = new LambdaQueryWrapper<OrderPrescriptionDO>()
                .eq(OrderPrescriptionDO::getDelFlag, Boolean.FALSE)
                .eq(OrderPrescriptionDO::getBusinessType, PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode())
                .in(OrderPrescriptionDO::getBusinessId, businessIds);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<OrderPrescriptionDO> findByOrderParentSn(String orderParentSn) {
        QueryWrapper<OrderPrescriptionDO> qw = new QueryWrapper<>();
        qw.lambda().eq(OrderPrescriptionDO::getOrderParentSn, orderParentSn).eq(OrderPrescriptionDO::getDelFlag, false);
        return baseMapper.selectList(qw);
    }

    /**
     * 根据父订单id查询对应的健康辅助方相关信息
     *
     * @param orderParentSn
     * @author liuqiuyi
     * @date 2022/9/26 17:22
     */
    @Override
    public List<OrderPrescriptionDO> findByOrderParentSnList(Set<String> orderParentSn) {
        if (CollectionUtils.isEmpty(orderParentSn)) {
            return Lists.newArrayList();
        }
        QueryWrapper<OrderPrescriptionDO> qw = new QueryWrapper<>();
        qw.lambda().in(OrderPrescriptionDO::getOrderParentSn, orderParentSn).eq(OrderPrescriptionDO::getDelFlag, false);
        return baseMapper.selectList(qw);
    }

    @Override
    public List<OrderPrescriptionDO> findByOrderParentSnAndInvalid(String orderParentSn) {
        QueryWrapper<OrderPrescriptionDO> qw = new QueryWrapper<>();
        qw.lambda().eq(OrderPrescriptionDO::getOrderParentSn, orderParentSn)
                .eq(OrderPrescriptionDO::getDelFlag, false)
                .eq(OrderPrescriptionDO::getInvalid, false);
        return baseMapper.selectList(qw);
    }

    @Override
    public List<OrderPrescriptionDO> findByBusinessIdAndUserIdAndTypes(Long businessId, Long userId, List<Integer> businessTypes) {
        if (null == businessId || null == userId) {
            return Lists.newArrayList();
        }
        QueryWrapper<OrderPrescriptionDO> qw = new QueryWrapper<>();
        qw.lambda().eq(OrderPrescriptionDO::getBusinessId, businessId)
                .eq(OrderPrescriptionDO::getCreatedBy, userId)
                .in(OrderPrescriptionDO::getBusinessType, businessTypes)
                .eq(OrderPrescriptionDO::getDelFlag, false);
        return baseMapper.selectList(qw);
    }

    @Override
    public OrderPrescriptionDO findByOrderParentSnAndBusinessType(String orderParentSn, Integer businessType) {
        if (CharSequenceUtil.isEmpty(orderParentSn) || null == businessType) {
            return null;
        }
        QueryWrapper<OrderPrescriptionDO> qw = new QueryWrapper<>();
        qw.lambda().eq(OrderPrescriptionDO::getOrderParentSn, orderParentSn)
                .eq(OrderPrescriptionDO::getBusinessType, businessType)
                .eq(OrderPrescriptionDO::getDelFlag, false).last("limit 1");
        return baseMapper.selectOne(qw);
    }

    @Override
    public OrderPrescriptionDO findByBusinessSnAndType(String businessSn, Integer businessType) {
        if (CharSequenceUtil.isEmpty(businessSn) || null == businessType) {
            return null;
        }
        QueryWrapper<OrderPrescriptionDO> qw = new QueryWrapper<>();
        qw.lambda().eq(OrderPrescriptionDO::getBusinessSn, businessSn)
                .eq(OrderPrescriptionDO::getBusinessType, businessType)
                .eq(OrderPrescriptionDO::getDelFlag, false);
        return baseMapper.selectOne(qw);
    }

    @Override
    public List<OrderPrescriptionDO> findByBusinessSnListAndType(Set<String> businessSnList, Integer businessType) {
        if (CollectionUtils.isEmpty(businessSnList) || null == businessType) {
            return null;
        }
        QueryWrapper<OrderPrescriptionDO> qw = new QueryWrapper<>();
        qw.lambda().in(OrderPrescriptionDO::getBusinessSn, businessSnList)
                .eq(OrderPrescriptionDO::getBusinessType, businessType)
                .eq(OrderPrescriptionDO::getDelFlag, false);
        return baseMapper.selectList(qw);
    }

    @Override
    public List<OrderPrescriptionDO> findByOrderParentSnAndBusinessIdListAndType(String orderParentSn, Set<Long> businessIds, Integer businessType) {
        if (CollectionUtils.isEmpty(businessIds) || null == businessType) {
            return Lists.newArrayList();
        }
        QueryWrapper<OrderPrescriptionDO> qw = new QueryWrapper<>();
        qw.lambda().in(OrderPrescriptionDO::getBusinessId, businessIds)
                .eq(OrderPrescriptionDO::getOrderParentSn, orderParentSn)
                .eq(OrderPrescriptionDO::getBusinessType, businessType)
                .eq(OrderPrescriptionDO::getDelFlag, false);
        return baseMapper.selectList(qw);
    }
}
