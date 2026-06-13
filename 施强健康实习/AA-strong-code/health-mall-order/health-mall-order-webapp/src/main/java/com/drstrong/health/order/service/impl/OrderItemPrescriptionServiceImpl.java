package com.drstrong.health.order.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.order.constants.enums.DelFlagEnum;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.dao.mybatis.OrderItemPrescriptionMapper;
import com.drstrong.health.order.model.dto.SkuPrescriptionDTO;
import com.drstrong.health.order.model.entity.OrderItemPrescriptionDO;
import com.drstrong.health.order.model.vo.OrderItemPrescriptQueryVO;
import com.drstrong.health.order.model.vo.OrderReceiptedVO;
import com.drstrong.health.order.service.IOrderItemPrescriptionService;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * 订单明细与处方信息关联表服务实现类
 */
@Service
public class OrderItemPrescriptionServiceImpl extends CustomServiceImpl<OrderItemPrescriptionMapper, OrderItemPrescriptionDO> implements IOrderItemPrescriptionService {

    @Resource
    private OrderItemPrescriptionMapper orderItemPrescriptionMapper;

    @Override
    public List<SkuPrescriptionDTO> getSkuPrescriptionByPrescriptionSnList(List<String> PrescriptionSnList) {
        if (CollectionUtil.isEmpty(PrescriptionSnList)) {
            return new ArrayList<>();
        }
        return orderItemPrescriptionMapper.getSkuPrescriptionByPrescriptionSnList(PrescriptionSnList);
    }

    @Override
    public List<OrderItemPrescriptionDO> getOrderItemPrescriptionListByOrderSn(String orderSn) {
        LambdaQueryWrapper<OrderItemPrescriptionDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OrderItemPrescriptionDO::getDelFlag, false)
                .eq(OrderItemPrescriptionDO::getOrderSn, orderSn);
        return super.list(queryWrapper);
    }

    @Override
    public List<OrderItemPrescriptionDO> getOrderItemPrescriptionListByOrderSn(Set<String> orderSns) {
        if (CollUtil.isEmpty(orderSns)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<OrderItemPrescriptionDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OrderItemPrescriptionDO::getDelFlag, false)
                .in(OrderItemPrescriptionDO::getOrderSn, orderSns);
        return super.list(queryWrapper);
    }

    @Override
    public OrderItemPrescriptionDO getOrderItemPrescriptionByPrescription(Long businessId, Integer businessType) {
        List<Integer> request = Lists.newArrayList();
        if (OrderTypeEnum.isChineseMedicineType(businessType)) {
            request.addAll(Arrays.asList(OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode(), OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode()));
        } else {
            request.add(businessType);
        }

        LambdaQueryWrapper<OrderItemPrescriptionDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OrderItemPrescriptionDO::getDelFlag, false)
                .eq(OrderItemPrescriptionDO::getBusinessId, businessId)
                .in(OrderItemPrescriptionDO::getBusinessType, request)
                .orderByDesc(OrderItemPrescriptionDO::getId)
                .last(" limit 1");
        return this.getOne(queryWrapper);
    }

    /**
     * 根据处方获取订单详情
     * <p/>需要注意，西药和健康用品可能会存在一笔处方对应多个订单
     *
     * @param businessId
     * @param businessType
     * @author liuqiuyi
     * @date 2024/4/9 21:17
     */
    @Override
    public List<OrderItemPrescriptionDO> listOrderItemPrescriptionByPrescription(Long businessId, Integer businessType) {
        List<Integer> businessTypeList = Lists.newArrayList();
        if (OrderTypeEnum.isChineseMedicineType(businessType)) {
            businessTypeList.addAll(Arrays.asList(OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode(), OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode()));
        } else {
            businessTypeList.add(businessType);
        }

        LambdaQueryWrapper<OrderItemPrescriptionDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OrderItemPrescriptionDO::getDelFlag, false)
                .eq(OrderItemPrescriptionDO::getBusinessId, businessId)
                .in(OrderItemPrescriptionDO::getBusinessType, businessTypeList)
                .orderByDesc(OrderItemPrescriptionDO::getId);
        return list(queryWrapper);
    }

    @Override
    public List<OrderItemPrescriptionDO> getOrderItemPrescriptionByPrescriptions(List<Long> businessIds, Integer businessType) {
        if (CollectionUtil.isEmpty(businessIds)) {
            return Lists.newArrayList();
        }

        LambdaQueryWrapper<OrderItemPrescriptionDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OrderItemPrescriptionDO::getDelFlag, false)
                .in(OrderItemPrescriptionDO::getBusinessId, businessIds)
                .orderByDesc(OrderItemPrescriptionDO::getId);

        if (OrderTypeEnum.isChineseMedicineType(businessType)) {
            queryWrapper.in(OrderItemPrescriptionDO::getBusinessType, Arrays.asList(OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode(), OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode()));
        } else {
            queryWrapper.eq(OrderItemPrescriptionDO::getBusinessType, businessType);

        }

        return this.list(queryWrapper);
    }

    @Override
    public List<OrderItemPrescriptionDO> listByBusinessSnList(Set<String> businessSnList) {
        if (CollectionUtil.isEmpty(businessSnList)) {
            return Lists.newArrayList();
        }
        return lambdaQuery().eq(OrderItemPrescriptionDO::getDelFlag, false).in(OrderItemPrescriptionDO::getBusinessSn, businessSnList).list();
    }

    @Override
    public List<OrderItemPrescriptionDO> queryOrderItmePresByQuery(OrderItemPrescriptQueryVO orderItemPrescriptQueryVO) {
        if (Objects.isNull(orderItemPrescriptQueryVO) || CollectionUtil.isEmpty(orderItemPrescriptQueryVO.getRecommSns())) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<OrderItemPrescriptionDO> queryWrapper = new LambdaQueryWrapper<OrderItemPrescriptionDO>()
                .eq(OrderItemPrescriptionDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .in(CollectionUtil.isNotEmpty(orderItemPrescriptQueryVO.getRecommSns()),OrderItemPrescriptionDO::getBusinessSn, orderItemPrescriptQueryVO.getRecommSns());
        return orderItemPrescriptionMapper.selectList(queryWrapper);
    }

    @Override
    public List<OrderReceiptedVO> listReceiptedByInstanceSns(List<String> instanceSns) {
        if (CollUtil.isEmpty(instanceSns)){
            return Lists.newArrayList();
        }
        return orderItemPrescriptionMapper.listReceiptedByInstanceSns(instanceSns);
    }
}
