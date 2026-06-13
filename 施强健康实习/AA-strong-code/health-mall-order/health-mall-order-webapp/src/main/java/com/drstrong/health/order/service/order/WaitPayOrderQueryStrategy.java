package com.drstrong.health.order.service.order;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.imapi.api.ImGroupCommonApi;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.constants.enums.PayTypeEnum;
import com.drstrong.health.order.constants.enums.PrescriptionTypeEnum;
import com.drstrong.health.order.dao.mysql.query.OrderCombineQuery;
import com.drstrong.health.order.model.entity.*;
import com.drstrong.health.order.model.old.PrescriptionInstanceRelation;
import com.drstrong.health.order.model.old.prescription.MallPrescriptionDTO;
import com.drstrong.health.order.model.request.OrderListRequest;
import com.drstrong.health.order.model.response.order.OrderDetailInfoVO;
import com.drstrong.health.order.model.response.order.OrderInfoDetailResponse;
import com.drstrong.health.order.model.response.order.OrderListInfoResponse;
import com.drstrong.health.order.model.vo.OrderAddressVO;
import com.drstrong.health.order.remote.outer.PrescriptionRemoteService;
import com.drstrong.health.order.remote.outer.plus.*;
import com.drstrong.health.order.service.*;
import com.drstrong.health.order.utils.BigDecimalUtil;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/8/6 17:13
 */

@Service
@Slf4j
public class WaitPayOrderQueryStrategy extends OrderQueryStrategy implements InitializingBean {

    @Resource
    private IOrderCombineService orderCombineService;

    @Resource
    private IOrderReceiverService orderReceiverService;

    @Resource
    private IOrderService orderService;

    @Resource
    private IOrderItemPrescriptionService orderItemPrescriptionService;

    @Resource
    private IOrderPrescriptionService orderPrescriptionService;

    @Resource
    private IOrderItemService orderItemService;

    @Resource
    private ProductRemotePlusService productRemotePlusService;

    @Resource
    private PrescriptionRemoteService prescriptionRemoteService;

    @Resource
    private OrderPrescriptionInstanceService orderPrescriptionInstanceService;

    @Resource
    private RecommendRemotePlus recommendRemotePlus;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private PatientFacadePlus patientFacadePlus;

    /**
     * 供应链四期 - 分页查询待付款订单列表
     * 待付款以【虚拟父订单维度】进行展示
     *
     * @param orderListRequest
     * @param page
     * @return
     */
    @Override
    public List<OrderListInfoResponse> getVirtualOrderPageV2(OrderListRequest orderListRequest, Page<OrderListInfoResponse> page) {
        OrderCombineQuery orderCombineOrderQuery = BeanUtil.toBean(orderListRequest, OrderCombineQuery.class);
        orderCombineOrderQuery.setOrderStatus(OrderStatusEnum.WAIT_PAYMENT.getCode());
        List<OrderCombineDO> combineOrderList = orderCombineService.selectPage(orderCombineOrderQuery, page);
        return bulidCombineOrderListResponse(combineOrderList);
    }

    /**
     * 构建订单列表信息
     *
     * @param combineOrderList
     * @return
     */
    private List<OrderListInfoResponse> bulidCombineOrderListResponse(List<OrderCombineDO> combineOrderList) {
        List<OrderListInfoResponse> orderDetailResponseList = Lists.newArrayList();
        List<OrderDO> orderList = orderService.findSubOrdersByParentOrderSns(combineOrderList.stream().map(OrderCombineDO::getMallOrderSn).collect(Collectors.toList()));
        Map<String, List<OrderDO>> orderSnAndOrderMap = orderList.stream().collect(Collectors.groupingBy(OrderDO::getParentOrderSn));
        //查询协定方名称
        List<OrderItemPrescriptionDO> orderItemPrescriptionDOList = orderItemPrescriptionService.getOrderItemPrescriptionListByOrderSn(orderList.stream().map(OrderDO::getOrderSn).collect(Collectors.toSet()));
        Map<String, List<OrderItemPrescriptionDO>> orderSnAndOrderItemPrescriptionDOListMap = orderItemPrescriptionDOList.stream().collect(Collectors.groupingBy(OrderItemPrescriptionDO::getOrderSn));
        for (OrderCombineDO orderCombineDO : combineOrderList) {
            OrderListInfoResponse orderListInfoResponse = OrderListInfoResponse.builder()
                    .orderSn(orderCombineDO.getOrderSn())
                    .createdAt(Date.from(orderCombineDO.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant()))
                    .productAmount(BigDecimalUtil.fen2Yuan(orderCombineDO.getPayTotalAmount() - orderCombineDO.getDeliveryAmount()))
                    .payTotalAmount(BigDecimalUtil.fen2Yuan(orderCombineDO.getPayTotalAmount()))
                    .deliveryAmount(BigDecimalUtil.fen2Yuan(orderCombineDO.getDeliveryAmount()))
                    .orderStatus(orderCombineDO.getOrderStatus())
                    .orderStatusName(OrderStatusEnum.getNameByCode(orderCombineDO.getOrderStatus()))
                    .tips(OrderInfoDetailResponse.ORDER_AUTO_CANCEL_TIPS)
                    .build();
            //构建订单明细信息
            List<OrderDO> orderDOS = orderSnAndOrderMap.get(orderCombineDO.getMallOrderSn());
            List<OrderDetailInfoVO> detailInfoVOS = getOrderListDetailInfoList(orderCombineDO, orderDOS, orderItemPrescriptionDOList, orderSnAndOrderItemPrescriptionDOListMap);
            Integer allConsultationFee = orderDOS.stream().filter(s -> OrderTypeEnum.VIRTUAL_ORDER.getCode().equals(s.getOrderType())).map(OrderDO::getPayTotalAmount).reduce(Integer::sum).orElse(0);
            orderListInfoResponse.setConsultationFee(BigDecimalUtil.fen2Yuan(allConsultationFee));
            orderListInfoResponse.setProductAmount(orderListInfoResponse.getProductAmount().subtract(orderListInfoResponse.getConsultationFee()));
            orderListInfoResponse.setOrderDetailInfoVOList(detailInfoVOS);
            orderDetailResponseList.add(orderListInfoResponse);
        }
        return orderDetailResponseList;
    }

    /**
     * 订单详情
     *
     * @param orderSn 虚拟父订单编号
     * @return
     */
    @Override
    public OrderInfoDetailResponse getOrderDetail(String orderSn) {
        OrderCombineDO orderCombineDO = orderCombineService.findByOrderSn(orderSn);
        Ensure.that(orderCombineDO).isNotNull().orThrowBusinessException("订单不存在");
        OrderDO orderDO = orderService.findByOrderSn(orderCombineDO.getMallOrderSn());
        OrderInfoDetailResponse orderDetailResponse = OrderInfoDetailResponse.builder()
                .orderSn(orderCombineDO.getOrderSn())
                .createdAt(Date.from(orderCombineDO.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant()))
                .productAmount(BigDecimalUtil.fen2Yuan(orderCombineDO.getPayTotalAmount() - orderCombineDO.getDeliveryAmount()))
                .payTotalAmount(BigDecimalUtil.fen2Yuan(orderCombineDO.getPayTotalAmount()))
                .deliveryAmount(BigDecimalUtil.fen2Yuan(orderCombineDO.getDeliveryAmount()))
                .orderStatus(orderCombineDO.getOrderStatus())
                .orderStatusStr(OrderStatusEnum.getNameByCode(orderCombineDO.getOrderStatus()))
                .orderSubStatus(orderDO.getOrderSubStatus())
                .orderSubStatusStr(OrderStatusEnum.getNameByCode(orderDO.getOrderSubStatus()))
                .payType(orderDO.getPayType())
                .paymentMethod(PayTypeEnum.getNameByCode(orderDO.getPayType()))
                .tips(OrderInfoDetailResponse.ORDER_AUTO_CANCEL_TIPS)
                .remark(orderDO.getRemark())
                .reviewContent(orderDO.getReviewContent())
                .showUpdateAddress(OrderStatusEnum.WAIT_PAYMENT.getCode().equals(orderDO.getOrderStatus()) || OrderStatusEnum.WAIT_DELIVER_SUB_WAIT_CHECK.getCode().equals(orderDO.getOrderSubStatus()))
                .build();
        //订单收货信息
        OrderReceiverDO orderReceiverDO = orderReceiverService.findReceiverByOrderSn(orderDO.getOrderSn());
        if (Objects.nonNull(orderReceiverDO)) {
            OrderAddressVO orderAddressVO = OrderAddressVO.builder()
                    .orderSn(orderReceiverDO.getOrderSn())
                    .shippingInfoId(orderReceiverDO.getShippingInfoId())
                    .receiverName(orderReceiverDO.getReceiverName())
                    .phone(orderReceiverDO.getPhone())
                    .postCode(orderReceiverDO.getPostCode())
                    .cityId(orderReceiverDO.getCityId())
                    .city(orderReceiverDO.getCity())
                    .county(orderReceiverDO.getCounty())
                    .province(orderReceiverDO.getProvince())
                    .detailAddress(orderReceiverDO.getDetailAddress())
                    .build();
            orderAddressVO.setFullAddressByVO(orderAddressVO);
            orderDetailResponse.setOrderAddressVO(orderAddressVO);
        }
        List<OrderDO> orderDOList = orderService.findSubOrdersByParentOrderSn(orderCombineDO.getMallOrderSn());
        //查询协定方名称
        List<OrderItemPrescriptionDO> orderItemPrescriptionDOList = orderItemPrescriptionService.getOrderItemPrescriptionListByOrderSn(orderDOList.stream().map(OrderDO::getOrderSn).collect(Collectors.toSet()));
        Map<String, List<OrderItemPrescriptionDO>> orderSnAndOrderItemPrescriptionDOListMap = orderItemPrescriptionDOList.stream().collect(Collectors.groupingBy(OrderItemPrescriptionDO::getOrderSn));
        //构建订单明细信息
        List<OrderDetailInfoVO> detailInfoVOS = getOrderListDetailInfoList(orderCombineDO, orderDOList, orderItemPrescriptionDOList, orderSnAndOrderItemPrescriptionDOListMap);
        Integer allConsultationFee = orderDOList.stream().filter(s -> OrderTypeEnum.VIRTUAL_ORDER.getCode().equals(s.getOrderType())).map(OrderDO::getPayTotalAmount).reduce(Integer::sum).orElse(0);
        orderDetailResponse.setConsultationFee(BigDecimalUtil.fen2Yuan(allConsultationFee));
        orderDetailResponse.setProductAmount(orderDetailResponse.getProductAmount().subtract(orderDetailResponse.getConsultationFee()));
        Map<Long, List<OrderDetailInfoVO>> orderDetailInfoVOMap = detailInfoVOS.stream().collect(Collectors.groupingBy(OrderDetailInfoVO::getSupplierId));
        List<OrderInfoDetailResponse.OrderDetailInfo> orderDetailInfoList = buildOrderDetailInfoList(orderDetailInfoVOMap);
        orderDetailResponse.setOrderDetailInfoList(orderDetailInfoList);

        //获取群聊id
        LambdaQueryWrapper<OrderPrescriptionInstanceDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderPrescriptionInstanceDO::getOrderParentSn, orderCombineDO.getMallOrderSn())
                .eq(OrderPrescriptionInstanceDO::getDelFlag, false)
                .last("limit 1");
        OrderPrescriptionInstanceDO instance = orderPrescriptionInstanceService.getOne(wrapper);
        Optional.ofNullable(instance)
                .map(OrderPrescriptionInstanceDO::getInstanceSn)
                .map(recommendRemotePlus::queryByInstanceSn)
                .ifPresent(relation -> {
                    PatientGroupChatIdDTO patientGroupChatIdDTO = imRemotePlus.getPatientGroupChatId(relation.getUcPatientId(), relation.getUcDoctorId());
                    if (Objects.nonNull(patientGroupChatIdDTO)){
                        orderDetailResponse.setPrivateGroupId(patientGroupChatIdDTO.getPrivateGroupId());
                    }
                    DoctorVO doctorVO = doctorFacadePlus.selectByUcUserId(relation.getUcDoctorId());
                    PatientVO patientVO = patientFacadePlus.selectByUcUserId(relation.getUcPatientId());
                    orderDetailResponse.setDoctorVO(doctorVO);
                    orderDetailResponse.setPatientVO(patientVO);
                });
        return orderDetailResponse;
    }

    /**
     * 格式化处理待付款详情页数据(按照拆单逻辑展示)
     *
     * @param orderDetailInfoVOMap
     * @return
     */
    private List<OrderInfoDetailResponse.OrderDetailInfo> buildOrderDetailInfoList(Map<Long, List<OrderDetailInfoVO>> orderDetailInfoVOMap) {
        List<OrderInfoDetailResponse.OrderDetailInfo> orderDetailInfoList = Lists.newArrayList();
        orderDetailInfoVOMap.forEach((supplierId, orderDetailInfoVOList) -> {
            List<OrderDetailInfoVO> chineseOrderDetailInfoVOS = Lists.newArrayList();
            List<OrderDetailInfoVO> weaternOrderDetailInfoVOS = Lists.newArrayList();
            List<OrderDetailInfoVO> healthOrderDetailInfoVOS = Lists.newArrayList();
            //List<OrderDetailInfoVO> virtualOrderDetailInfoVOS = Lists.newArrayList();
            for (OrderDetailInfoVO orderDetailInfoVO : orderDetailInfoVOList) {
                if (OrderTypeEnum.isChineseMedicineType(orderDetailInfoVO.getOrderType())) {
                    chineseOrderDetailInfoVOS.add(orderDetailInfoVO);
                } else if (OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode().equals(orderDetailInfoVO.getOrderType())) {
                    weaternOrderDetailInfoVOS.add(orderDetailInfoVO);
                } else if (OrderTypeEnum.HEALTH_MEDICINE_TYPE.getCode().equals(orderDetailInfoVO.getOrderType())) {
                    healthOrderDetailInfoVOS.add(orderDetailInfoVO);
                }/* else if (OrderTypeEnum.VIRTUAL_ORDER.getCode().equals(orderDetailInfoVO.getOrderType())) {
                    virtualOrderDetailInfoVOS.add(orderDetailInfoVO);
                }*/
            }
            if (CollectionUtil.isNotEmpty(chineseOrderDetailInfoVOS)) {
                OrderInfoDetailResponse.OrderDetailInfo orderDetailInfo = OrderInfoDetailResponse.OrderDetailInfo.builder()
                        .supplierId(supplierId)
                        .orderType(OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode())
                        .orderDetailInfoVOList(chineseOrderDetailInfoVOS)
                        .build();
                orderDetailInfoList.add(orderDetailInfo);
            }
            if (CollectionUtil.isNotEmpty(weaternOrderDetailInfoVOS)) {
                OrderInfoDetailResponse.OrderDetailInfo orderDetailInfo = OrderInfoDetailResponse.OrderDetailInfo.builder()
                        .supplierId(supplierId)
                        .orderType(OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode())
                        .orderDetailInfoVOList(weaternOrderDetailInfoVOS)
                        .build();
                orderDetailInfoList.add(orderDetailInfo);
            }
            if (CollectionUtil.isNotEmpty(healthOrderDetailInfoVOS)) {
                OrderInfoDetailResponse.OrderDetailInfo orderDetailInfo = OrderInfoDetailResponse.OrderDetailInfo.builder()
                        .supplierId(supplierId)
                        .orderType(OrderTypeEnum.HEALTH_MEDICINE_TYPE.getCode())
                        .orderDetailInfoVOList(healthOrderDetailInfoVOS)
                        .build();
                orderDetailInfoList.add(orderDetailInfo);
            }
        });
        return orderDetailInfoList;
    }

    /**
     * 构建订单明细信息
     *
     * @param orderCombineDO
     * @param orderDOList
     * @param orderItemPrescriptionDOList
     * @param orderSnAndOrderItemPrescriptionDOListMap
     * @return
     */
    private List<OrderDetailInfoVO> getOrderListDetailInfoList(OrderCombineDO orderCombineDO, List<OrderDO> orderDOList, List<OrderItemPrescriptionDO> orderItemPrescriptionDOList, Map<String, List<OrderItemPrescriptionDO>> orderSnAndOrderItemPrescriptionDOListMap) {
        Map<String, Long> orderSnAndBussineseIdMap = Maps.newHashMap();
        Map<Long, MallPrescriptionDTO> prescriptionDTOMap = Maps.newHashMap();
        Map<Integer, List<OrderDO>> orderDOMap = orderDOList.stream().collect(Collectors.groupingBy(OrderDO::getOrderType));
        if (CollectionUtil.isNotEmpty(orderDOMap.get(OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode())) || CollectionUtil.isNotEmpty(orderDOMap.get(OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode()))) {
            orderSnAndBussineseIdMap.putAll(orderItemService.findItemsByOrderSns(orderDOList.stream().map(OrderDO::getOrderSn).collect(Collectors.toList())).stream().collect(Collectors.toMap(OrderItemDO::getOrderSn, OrderItemDO::getBusinessId, (v1, v2) -> v1)));
            prescriptionDTOMap.putAll(prescriptionRemoteService.getChinesePrescription(orderSnAndBussineseIdMap.values().stream().collect(Collectors.toSet())).stream().collect(Collectors.toMap(MallPrescriptionDTO::getPrescriptionId, Function.identity())));
        }
        Map<Integer, String> defaultImageMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(prescriptionDTOMap)) {
            Set<Integer> dosageTypes = prescriptionDTOMap.values().stream().map(MallPrescriptionDTO::getDosageType).collect(Collectors.toSet());
            defaultImageMap.putAll(productRemotePlusService.queryDefaultImageByDosageType(dosageTypes));
        }
        List<OrderDetailInfoVO> orderListDetailInfoList = Lists.newArrayList();
        orderDOMap.forEach((orderType, orderDOs) -> {
            if (OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode().equals(orderType)) {
                for (OrderDO orderDO : orderDOs) {
                    MallPrescriptionDTO mallPrescriptionDTO = prescriptionDTOMap.get(orderSnAndBussineseIdMap.get(orderDO.getOrderSn()));
                    OrderDetailInfoVO orderDetailInfoVO = OrderDetailInfoVO.builder()
                            .supplierId(orderDO.getSupplierId())
                            .orderType(orderDO.getOrderType())
                            .payAmount(BigDecimalUtil.fen2Yuan(orderDO.getProductTotalAmount()))
                            .chineseDefaultImage(defaultImageMap.get(mallPrescriptionDTO.getDosageType()))
                            .build();
                    orderListDetailInfoList.add(orderDetailInfoVO);
                }
            } else if (OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(orderType)) {
                List<OrderPrescriptionDO> orderPrescriptionDOList = orderPrescriptionService.findByOrderParentSnAndBusinessIdListAndType(orderCombineDO.getMallOrderSn(), orderItemPrescriptionDOList.stream().map(OrderItemPrescriptionDO::getBusinessId).collect(Collectors.toSet()), PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode());
                Map<Long, OrderPrescriptionDO> businessIdAndOrderPrescriptionDOMap = orderPrescriptionDOList.stream().collect(Collectors.toMap(OrderPrescriptionDO::getBusinessId, Function.identity()));
                for (OrderDO orderDO : orderDOs) {
                    MallPrescriptionDTO mallPrescriptionDTO = prescriptionDTOMap.get(orderSnAndBussineseIdMap.get(orderDO.getOrderSn()));
                    OrderDetailInfoVO orderDetailInfoVO = OrderDetailInfoVO.builder()
                            .supplierId(orderDO.getSupplierId())
                            .orderType(orderDO.getOrderType())
                            .payAmount(BigDecimalUtil.fen2Yuan(orderDO.getPayTotalAmount()))
                            .chineseDefaultImage(defaultImageMap.get(mallPrescriptionDTO.getDosageType()))
                            .build();
                    if (CollectionUtil.isNotEmpty(orderSnAndOrderItemPrescriptionDOListMap) && Objects.nonNull(orderSnAndOrderItemPrescriptionDOListMap.get(orderDO.getOrderSn()))) {
                        Long businessId = orderSnAndOrderItemPrescriptionDOListMap.get(orderDO.getOrderSn()).iterator().next().getBusinessId();
                        if (CollectionUtil.isNotEmpty(businessIdAndOrderPrescriptionDOMap) && Objects.nonNull(businessIdAndOrderPrescriptionDOMap.get(businessId))) {
                            orderDetailInfoVO.setSkuName(businessIdAndOrderPrescriptionDOMap.get(businessId).getBusinessDesc());
                        }
                    }
                    orderListDetailInfoList.add(orderDetailInfoVO);
                }
            } else if (OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode().equals(orderType) || OrderTypeEnum.HEALTH_MEDICINE_TYPE.getCode().equals(orderType)) {
                Map<String, OrderDO> orderSnAndOrderDOMap = orderDOs.stream().collect(Collectors.toMap(OrderDO::getOrderSn, Function.identity()));
                List<OrderItemDO> orderItemDOList = orderItemService.findItemsByOrderSns(orderDOs.stream().map(OrderDO::getOrderSn).collect(Collectors.toList()));
                //处方+skucode确保唯一性分组
                Map<String, OrderItemDO> orderItemDOMap = orderItemDOList.stream().collect(Collectors.toMap(this::joinRecommendIdAndSkuCode, Function.identity()));
                orderItemDOMap.forEach((recommendIdAndSkuCode, orderItemDO) -> {
                    OrderDO orderDO = orderSnAndOrderDOMap.get(orderItemDO.getOrderSn());
                    OrderDetailInfoVO orderDetailInfoVO = OrderDetailInfoVO.builder()
                            .supplierId(orderDO.getSupplierId())
                            .orderType(orderDO.getOrderType())
                            .skuName(orderItemDO.getSkuName())
                            .skuCode(orderItemDO.getSkuCode())
                            .payAmount(BigDecimalUtil.fen2Yuan(orderItemDO.getPayAmount()))
                            .oneSkuPayAmount(BigDecimalUtil.fen2Yuan(orderItemDO.getOneSkuPayAmount()))
                            .quantity(orderItemDO.getQuantity())
                            .imageUrl(orderItemDO.getMasterImageUrl())
                            .rx(orderItemDO.getRx())
                            .build();
                    orderListDetailInfoList.add(orderDetailInfoVO);
                });
            }
        });
        return orderListDetailInfoList;
    }

    private String joinRecommendIdAndSkuCode(OrderItemDO orderItemDO) {
        return String.join(StrUtil.DASHED, orderItemDO.getBusinessId().toString(), orderItemDO.getSkuCode());
    }

    @Override
    public void afterPropertiesSet() {
        OrderQueryFactory.register(OrderStatusEnum.WAIT_PAYMENT.getCode(), this);
    }
}
