package com.drstrong.health.order.service;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.order.dao.mongodb.OrderInfoMongoDAO;
import com.drstrong.health.order.model.entity.OmsOrderSkuIncentivePolicyDO;
import com.drstrong.health.order.model.entity.OrderInfoMongoDO;
import com.drstrong.health.order.model.entity.OrderItemPrescriptionDO;
import com.drstrong.health.order.model.vo.OrderPrescriptionDetailVO;
import com.drstrong.health.order.mq.model.event.SyncOrderInfoToMongoEvent;
import com.drstrong.health.postsale.constants.PostsaleStatusEnum;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.utils.beans.BeanUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author huangpeng
 * @description OrderInfoMongoService
 * @since 2024/2/7
 */
@Service
public class OrderInfoMongoService {

    @Resource
    private OrderInfoMongoDAO orderInfoMongoDAO;

    /**
     * 同步订单信息到mongo
     *
     * @param orderMongoInfo
     */
    @Transactional(rollbackFor = Exception.class)
    public void syncOrderInfoToMongo(SyncOrderInfoToMongoEvent.OrderMongoInfo orderMongoInfo) {
        if (Objects.isNull(orderMongoInfo)) {
            return;
        }
        if (Objects.nonNull(orderMongoInfo)) {
            OrderInfoMongoDO mongoDO = orderInfoMongoDAO.findByOrderSn(orderMongoInfo.getOrderDO().getOrderSn());
            if (Objects.isNull(mongoDO)) {
                //新增操作
                OrderInfoMongoDO orderInfoMongoDO = OrderInfoMongoDO.builder().delFlag(Boolean.FALSE).build();
                OrderInfoMongoDO.OrderMongoDO orderMongoDO = new OrderInfoMongoDO.OrderMongoDO();
                BeanUtil.copyProperties(orderMongoInfo.getOrderDO(), orderMongoDO);
                orderInfoMongoDO.setOrderBaseInfo(orderMongoDO);
                if (CollectionUtil.isNotEmpty(orderMongoInfo.getOrderItemDOList())) {
                    List<OrderInfoMongoDO.OrderItemMongoDO> orderItemMongoDOList = Lists.newArrayList();
                    BeanUtil.copyList(orderMongoInfo.getOrderItemDOList(), orderItemMongoDOList, OrderInfoMongoDO.OrderItemMongoDO.class);
                    Map<Long, List<OrderItemPrescriptionDO>> businessIdAndOrderItemPrescriptionDOSMap = orderMongoInfo.getOrderItemPrescriptionDOList().stream().collect(Collectors.groupingBy(OrderItemPrescriptionDO::getBusinessId));
                    for (OrderInfoMongoDO.OrderItemMongoDO orderItemMongoDO : orderItemMongoDOList) {
                        List<OrderItemPrescriptionDO> orderItemPrescriptionDOList = businessIdAndOrderItemPrescriptionDOSMap.get(orderItemMongoDO.getBusinessId());
                        if (CollectionUtil.isNotEmpty(orderItemPrescriptionDOList)) {
                            orderItemMongoDO.setBusinessSn(orderItemPrescriptionDOList.iterator().next().getBusinessSn());
                            orderItemMongoDO.setBusinessType(orderItemPrescriptionDOList.iterator().next().getBusinessType());
                        }
                    }
                    orderInfoMongoDO.setOrderItemList(orderItemMongoDOList);
                }
                if (CollectionUtil.isNotEmpty(orderMongoInfo.getOrderSkuIncentivePolicyDOList())) {
                    List<OrderInfoMongoDO.OrderSkuIncentivePolicyMongoDO> orderSkuIncentivePolicyMongoDOList = Lists.newArrayList();
                    for (OmsOrderSkuIncentivePolicyDO policyDO : orderMongoInfo.getOrderSkuIncentivePolicyDOList()) {
                        OrderInfoMongoDO.OrderSkuIncentivePolicyMongoDO orderSkuIncentivePolicyMongoDO = new OrderInfoMongoDO.OrderSkuIncentivePolicyMongoDO();
                        BeanUtil.copyProperties(policyDO, orderSkuIncentivePolicyMongoDO);
                        OrderPrescriptionDetailVO.SaleFeeInfo saleFeeInfo = JSON.parseObject(policyDO.getSaleFeeInfo(), OrderPrescriptionDetailVO.SaleFeeInfo.class);
                        orderSkuIncentivePolicyMongoDO.setMedicineFee(saleFeeInfo.getMedicineFee());
                        orderSkuIncentivePolicyMongoDO.setPolicyFee(saleFeeInfo.getPolicyFee());
                        orderSkuIncentivePolicyMongoDO.setServiceRoundOffFee(saleFeeInfo.getServiceRoundOffFee());
                        orderSkuIncentivePolicyMongoDO.setDoctorSelfSetFee(saleFeeInfo.getDoctorSelfSetFee());
                        orderSkuIncentivePolicyMongoDOList.add(orderSkuIncentivePolicyMongoDO);
                    }
                    orderInfoMongoDO.setOrderSkuIncentivePolicyMongoDOList(orderSkuIncentivePolicyMongoDOList);
                }
                if (Objects.nonNull(orderMongoInfo.getOrderReceiverDO())) {
                    OrderInfoMongoDO.OrderReceiverMongoDO orderReceiverMongoDO = new OrderInfoMongoDO.OrderReceiverMongoDO();
                    BeanUtil.copyProperties(orderMongoInfo.getOrderReceiverDO(), orderReceiverMongoDO);
                    orderInfoMongoDO.setOrderReceiverInfoMongo(orderReceiverMongoDO);
                }
                orderInfoMongoDAO.save(orderInfoMongoDO);
                return;
            }
        }
        //更新操作
        updateOrderInfoToMongo(orderMongoInfo);
    }

    /**
     * 同步订单信息到mongo(修改操作)
     *
     * @param orderMongoInfo
     */
    public void updateOrderInfoToMongo(SyncOrderInfoToMongoEvent.OrderMongoInfo orderMongoInfo) {
        if (Objects.isNull(orderMongoInfo)) {
            return;
        }
        if (Objects.nonNull(orderMongoInfo.getOrderDO())) {
            orderInfoMongoDAO.updateOrderMongoDO(orderMongoInfo.getOrderDO());
        }
        if (CollectionUtil.isNotEmpty(orderMongoInfo.getOrderItemDOList())) {
            orderInfoMongoDAO.updateOrderItemMongoDO(orderMongoInfo.getOrderItemDOList());
        }
        if (Objects.nonNull(orderMongoInfo.getOrderReceiverDO())) {
            orderInfoMongoDAO.updateOrderReceiverMongoDO(cn.hutool.core.bean.BeanUtil.copyProperties(orderMongoInfo.getOrderReceiverDO(), OrderInfoMongoDO.OrderReceiverMongoDO.class));
        }
        if (Objects.nonNull(orderMongoInfo.getLogisticsOrderDO())) {
            OrderInfoMongoDO.LogisticsOrderMongoDO logisticsOrderMongoDO = cn.hutool.core.bean.BeanUtil.copyProperties(orderMongoInfo.getLogisticsOrderDO(), OrderInfoMongoDO.LogisticsOrderMongoDO.class);
            orderInfoMongoDAO.updateLogisticsOrderMongoDO(logisticsOrderMongoDO);
        }
        if (Objects.nonNull(orderMongoInfo.getOrderInvoiceDO())) {
            orderInfoMongoDAO.updateOrderInvoiceMongoDO(cn.hutool.core.bean.BeanUtil.copyProperties(orderMongoInfo.getOrderInvoiceDO(), OrderInfoMongoDO.OrderInvoiceMongoDO.class));
        }
    }

    /**
     * 同步售后信息至mongo(修改操作)
     *
     * @param orderInfoMongoDO
     */
    public void updatePostsaleOrderInfoToMongo(OrderInfoMongoDO orderInfoMongoDO, String orderSn) {
        if (CollectionUtil.isNotEmpty(orderInfoMongoDO.getPostsaleMongoDOList())) {
            orderInfoMongoDAO.updatePostsaleMongoDO(orderInfoMongoDO.getPostsaleMongoDOList(), orderSn);
        }
        if (CollectionUtil.isNotEmpty(orderInfoMongoDO.getPostsaleItemMongoDOList())) {
            orderInfoMongoDAO.updatePostsaleItemMongoDO(orderInfoMongoDO.getPostsaleItemMongoDOList(), orderSn);
        }
    }

    /**
     * 根据 orderSn 查询订单信息
     */
    public OrderInfoMongoDO findOrderInfoByOrderSn(String orderSn) {
        if (StringUtils.isEmpty(orderSn)) {
            return new OrderInfoMongoDO();
        }
        return orderInfoMongoDAO.findByOrderSn(orderSn);
    }

    /**
     * 根据订单号获取订单未取消的售后明细信息
     *
     * @param orderSn
     * @return
     */
    public List<OrderInfoMongoDO.PostsaleItemMongoDO> getOrderPostsaleInfo(String orderSn) {
        OrderInfoMongoDO orderInfoMongoDO = this.findOrderInfoByOrderSn(orderSn);
        if (Objects.isNull(orderInfoMongoDO) || CollectionUtil.isEmpty(orderInfoMongoDO.getPostsaleMongoDOList())) {
            return Lists.newArrayList();
        }
        OrderInfoMongoDO.PostsaleMongoDO postsaleMongoDO = orderInfoMongoDO.getPostsaleMongoDOList().stream().sorted(Comparator.comparing(OrderInfoMongoDO.PostsaleMongoDO::getId).reversed()).collect(Collectors.toList()).iterator().next();
        if (PostsaleStatusEnum.RECEIVED_NO_REFUND.getCode().equals(postsaleMongoDO.getPostsaleStatus()) || PostsaleStatusEnum.RECEIVED_REFUND.getCode().equals(postsaleMongoDO.getPostsaleStatus())) {
            Map<String, List<OrderInfoMongoDO.PostsaleItemMongoDO>> postsaleItemMongoDOMap = orderInfoMongoDO.getPostsaleItemMongoDOList().stream().collect(Collectors.groupingBy(OrderInfoMongoDO.PostsaleItemMongoDO::getPostsaleSn));
            return postsaleItemMongoDOMap.getOrDefault(postsaleMongoDO.getPostsaleSn(), Lists.newArrayList());
        }
        return Lists.newArrayList();
    }
}
