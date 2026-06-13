package com.drstrong.health.order.mq;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.order.config.MqTopicConfig;
import com.drstrong.health.order.constants.enums.OrderDeptDoctorTypeEnum;
import com.drstrong.health.order.constants.enums.PrescriptionTypeEnum;
import com.drstrong.health.order.model.dto.SubOrdersAndItemsCombineDTO;
import com.drstrong.health.order.model.entity.OmsOrderSkuIncentivePolicyDO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderItemPrescriptionDO;
import com.drstrong.health.order.model.entity.OrderPrescriptionDO;
import com.drstrong.health.order.model.order.SubmitOrderDTO;
import com.drstrong.health.order.model.vo.OrderPrescriptionDetailVO;
import com.drstrong.health.order.mq.model.event.OrderHealthBdInfoEvent;
import com.drstrong.health.product.model.enums.OwnershipTypeEnum;
import com.drstrong.health.product.model.response.incentive.SkuOwnershipVO;
import com.drstrong.health.product.model.response.incentive.SkuPolicyDetailVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @ClassName: OrderHealthBdInfoHandler
 * @Author:fant
 * @Description: 发送MQ处理维表数据(oms_order_dept)
 * @Date:Create in 10:17 2022/1/14
 * @version: v1.0
 */
@Slf4j
@Service
public class OrderHealthBdInfoHandler extends BaseMqMessageHandler {

    @Resource
    private MqTopicConfig mqTopicConfig;

    /**
     * 发送MQ处理维表数据(oms_order_dept)
     *
     * @param orderPrescriptionDOList
     * @param subOrdersAndItemsCombineDTO
     */
    @Deprecated
    public void sendOrderHealthBdInfo(List<OrderPrescriptionDO> orderPrescriptionDOList, SubOrdersAndItemsCombineDTO subOrdersAndItemsCombineDTO) {
    }

    private OrderHealthBdInfoEvent getOrderHealthBdInfoEvent(Map<String, OrderDO> orderSnAndIdMap, OrderPrescriptionDO orderPrescriptionDO, OrderItemPrescriptionDO orderItemPrescriptionDO) {
        OrderHealthBdInfoEvent orderHealthBdInfoEvent = new OrderHealthBdInfoEvent();
        orderHealthBdInfoEvent.setCategory(6);
        orderHealthBdInfoEvent.setDoctorId(orderPrescriptionDO.getDoctorId());
        orderHealthBdInfoEvent.setOrderId(orderSnAndIdMap.get(orderItemPrescriptionDO.getOrderSn()).getId());
        orderHealthBdInfoEvent.setOrderSn(orderItemPrescriptionDO.getOrderSn());
        return orderHealthBdInfoEvent;
    }

    /**
     * 发送MQ处理维表数据(oms_order_dept)
     *
     * @param submitOrderDTO
     * @param subOrdersAndItemsCombineDTO
     */
    public void sendOrderBdInfo(SubmitOrderDTO submitOrderDTO, SubOrdersAndItemsCombineDTO subOrdersAndItemsCombineDTO) {
        List<OrderPrescriptionDO> orderPrescriptionDOList = submitOrderDTO.getOrderPrescriptionDOList();
        List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyDOList = submitOrderDTO.getOmsOrderSkuIncentivePolicyDOList();
        if (CollectionUtils.isEmpty(orderPrescriptionDOList) || Objects.isNull(subOrdersAndItemsCombineDTO)) {
            return;
        }
        Map<Long, List<OrderItemPrescriptionDO>> businessIdAndItemMap = subOrdersAndItemsCombineDTO.getOrderItemPrescriptionList().stream().collect(Collectors.groupingBy(OrderItemPrescriptionDO::getBusinessId));
        Map<String, OrderDO> orderSnAndIdMap = subOrdersAndItemsCombineDTO.getSubOrderDOList().stream().collect(Collectors.toMap(OrderDO::getOrderSn, dto -> dto, (v1, v2) -> v1));
        Map<String, OmsOrderSkuIncentivePolicyDO> skuIncentivePolicyDOMap = omsOrderSkuIncentivePolicyDOList.stream().filter(s -> PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(s.getBusinessType())).collect(Collectors.toMap(OmsOrderSkuIncentivePolicyDO::getOrderSn, Function.identity()));
        Map<String, OrderPrescriptionDetailVO> prescriptionDetailVOMap = submitOrderDTO.getOrderConfirmResultVO().getOrderPrescriptionDetailVOList().stream().collect(Collectors.toMap(OrderPrescriptionDetailVO::getRecommendSerialNumber, Function.identity()));
        List<OrderHealthBdInfoEvent> orderHealthBdInfoEvents = Lists.newArrayList();
        orderPrescriptionDOList.forEach(orderPrescriptionDO -> {
            Map<String, List<OrderItemPrescriptionDO>> orderSnAndOrderItemMap = businessIdAndItemMap.get(orderPrescriptionDO.getBusinessId()).stream().collect(Collectors.groupingBy(OrderItemPrescriptionDO::getOrderSn));
            orderSnAndOrderItemMap.forEach((orderSn, orderItemPrescriptionDOList) -> {
                OrderHealthBdInfoEvent orderHealthBdInfoEvent = new OrderHealthBdInfoEvent();
                orderHealthBdInfoEvent.setCategory(6);
                orderHealthBdInfoEvent.setDoctorId(orderPrescriptionDO.getDoctorId());
                orderHealthBdInfoEvent.setOrderId(orderSnAndIdMap.get(orderSn).getId());
                orderHealthBdInfoEvent.setOrderSn(orderSn);
                orderHealthBdInfoEvent.setDoctorType(OrderDeptDoctorTypeEnum.ISSUER.getCode());
                orderHealthBdInfoEvent.setCreatedAt(DateUtils.localDateTimeToDate(orderSnAndIdMap.get(orderSn).getCreatedAt()).getTime());
                orderHealthBdInfoEvents.add(orderHealthBdInfoEvent);
                OmsOrderSkuIncentivePolicyDO omsOrderSkuIncentivePolicyDO = skuIncentivePolicyDOMap.get(orderSn);
                if (Objects.nonNull(omsOrderSkuIncentivePolicyDO)) {
                    OrderPrescriptionDetailVO orderPrescriptionDetailVO = prescriptionDetailVOMap.get(omsOrderSkuIncentivePolicyDO.getSerialNumber());
                    //Long proprietor = getProprietor(orderPrescriptionDetailVO);
                    Long proprietor = orderPrescriptionDetailVO.getAgreementProprietor();
                    if (Objects.nonNull(proprietor)) {
                        OrderHealthBdInfoEvent agreementEvent = getOrderHealthBdInfoEvent(orderSnAndIdMap, orderPrescriptionDO, orderItemPrescriptionDOList.iterator().next());
                        agreementEvent.setDoctorId(proprietor);
                        agreementEvent.setDoctorType(OrderDeptDoctorTypeEnum.PROPRIETOR.getCode());
                        agreementEvent.setCreatedAt(DateUtils.localDateTimeToDate(orderSnAndIdMap.get(orderSn).getCreatedAt()).getTime());
                        orderHealthBdInfoEvents.add(agreementEvent);
                    }
                }
            });
        });
        sendOrderHealthBdInfoMsg(orderHealthBdInfoEvents);
    }

    /**
     * 获取协定方权属人
     *
     * @param orderPrescriptionDetailVO
     * @return
     */
    private Long getProprietor(OrderPrescriptionDetailVO orderPrescriptionDetailVO) {
        if (Objects.isNull(orderPrescriptionDetailVO.getSkuPolicyDetailVO())) {
            return null;
        }
        SkuPolicyDetailVO skuPolicyDetailVO = orderPrescriptionDetailVO.getSkuPolicyDetailVO();
        if (ObjectUtil.equals(skuPolicyDetailVO.getOwnershipType(), OwnershipTypeEnum.DOCTOR.getCode())) {
            List<SkuOwnershipVO.DoctorInfo> doctorInfos = Optional.ofNullable(skuPolicyDetailVO.getSkuOwnershipVO().getDoctorInfoList()).orElse(Lists.newArrayList());
            if (CollUtil.isNotEmpty(doctorInfos)) {
                return doctorInfos.get(0).getDoctorId();
            }
        }
        return null;
    }

    public void sendOrderHealthBdInfoMsg(List<OrderHealthBdInfoEvent> orderHealthBdInfoEvents) {
        if (CollectionUtils.isEmpty(orderHealthBdInfoEvents)) {
            return;
        }
        orderHealthBdInfoEvents.forEach(orderHealthBdInfoEvent -> {
            this.sendMsg(mqTopicConfig.getOrderBdInfoTopic(), mqTopicConfig.getOrderBdInfoTag(), orderHealthBdInfoEvent);
        });
    }
}
