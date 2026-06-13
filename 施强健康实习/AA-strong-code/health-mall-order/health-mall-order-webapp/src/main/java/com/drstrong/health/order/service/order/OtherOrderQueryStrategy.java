package com.drstrong.health.order.service.order;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.dto.HospitalShippingAddressDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.vo.ShippingInfoResponseVO;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.order.config.AgreementPredictDeliveryConfig;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.constants.enums.PayTypeEnum;
import com.drstrong.health.order.constants.enums.PrescriptionTypeEnum;
import com.drstrong.health.order.dao.mysql.query.OrderQuery;
import com.drstrong.health.order.model.entity.*;
import com.drstrong.health.order.model.old.prescription.MallPrescriptionDTO;
import com.drstrong.health.order.model.request.OrderListRequest;
import com.drstrong.health.order.model.response.order.OrderDetailInfoVO;
import com.drstrong.health.order.model.response.order.OrderInfoDetailResponse;
import com.drstrong.health.order.model.response.order.OrderListInfoResponse;
import com.drstrong.health.order.model.vo.OrderAddressVO;
import com.drstrong.health.order.remote.outer.B2cRemoteService;
import com.drstrong.health.order.remote.outer.PrescriptionRemoteService;
import com.drstrong.health.order.remote.outer.plus.*;
import com.drstrong.health.order.service.*;
import com.drstrong.health.order.utils.BigDecimalUtil;
import com.drstrong.health.postsale.constants.PostsaleStatusEnum;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.naiterui.ehp.bp.bo.b2c.ShippingInfoBO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/8/6 17:17
 */

@Service
@Slf4j
public class OtherOrderQueryStrategy extends OrderQueryStrategy implements InitializingBean {

    @Resource
    B2cRemoteService b2cRemoteService;

    @Resource
    private IOrderReceiverService orderReceiverService;

    @Resource
    private PostSale2OrderPlusService postSale2OrderPlusService;

    @Resource
    private IOrderService orderService;

    @Resource
    private IOrderItemService orderItemService;

    @Resource
    private IOrderItemPrescriptionService orderItemPrescriptionService;

    @Resource
    private IOrderPrescriptionService orderPrescriptionService;

    @Resource
    private StoreSkuRemotePlusService storeSkuRemotePlusService;

    @Resource
    private ProductRemotePlusService productRemotePlusService;

    @Resource
    private PrescriptionRemoteService prescriptionRemoteService;

    @Resource
    private AgreementPredictDeliveryConfig agreementPredictDeliveryConfig;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private DoctorRemotePlusService doctorRemotePlusService;

    @Resource
    private OrderPrescriptionInstanceService orderPrescriptionInstanceService;

    @Resource
    private RecommendRemotePlus recommendRemotePlus;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Override
    public void afterPropertiesSet() {
        OrderQueryFactory.register(OrderStatusEnum.WAIT_DELIVER.getCode(), this);
        OrderQueryFactory.register(OrderStatusEnum.WAIT_RECEIVING.getCode(), this);
        OrderQueryFactory.register(OrderStatusEnum.CANCELED.getCode(), this);
        OrderQueryFactory.register(OrderStatusEnum.FINISHED.getCode(), this);
        OrderQueryFactory.register(OrderStatusEnum.DEFAULT.getCode(), this);
    }

    /**
     * 供应链四期 - 分页查询订单信息[子订单维度｜已支付]
     *
     * @param orderListRequest
     * @param page
     */
    @Override
    public List<OrderListInfoResponse> getOrderResponsePage(OrderListRequest orderListRequest, Page<OrderListInfoResponse> page) {
        OrderQuery orderQuery = BeanUtil.toBean(orderListRequest, OrderQuery.class);
        orderQuery.setPatientDelFlag(Boolean.FALSE);
        List<OrderDO> orderDOList = orderService.findSubOrderByPage(orderQuery, page).stream().filter(s -> !OrderTypeEnum.VIRTUAL_ORDER.getCode().equals(s.getOrderType())).collect(Collectors.toList());
        List<OrderListInfoResponse> orderDetailResponseList = Lists.newArrayList();
        if (CollectionUtil.isEmpty(orderDOList)) {
            return orderDetailResponseList;
        }
        //订单明细信息
        List<OrderItemDO> orderItemDOList = orderItemService.findItemsByOrderSns(orderDOList.stream().map(OrderDO::getOrderSn).collect(Collectors.toList()));
        Map<String, List<OrderItemDO>> orderSnAndOrderItemDOListMap = orderItemDOList.stream().collect(Collectors.groupingBy(OrderItemDO::getOrderSn));
        //售后信息
        Map<String, Integer> postSaleMap = postSale2OrderPlusService.getAllCountByOrderSns(orderDOList.stream().map(OrderDO::getOrderSn).collect(Collectors.toList()), Arrays.stream(PostsaleStatusEnum.values()).map(PostsaleStatusEnum::getCode).collect(Collectors.toSet()));
        //查询协定方名称
        List<OrderItemPrescriptionDO> orderItemPrescriptionDOList = orderItemPrescriptionService.getOrderItemPrescriptionListByOrderSn(orderDOList.stream().map(OrderDO::getOrderSn).collect(Collectors.toSet()));
        Map<String, List<OrderItemPrescriptionDO>> orderSnAndOrderItemPrescriptionDOListMap = orderItemPrescriptionDOList.stream().collect(Collectors.groupingBy(OrderItemPrescriptionDO::getOrderSn));
        Map<String, Long> chineseOrderPrescriptionMap = orderItemPrescriptionDOList.stream().filter(s -> s.getBusinessType().equals(PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode()) || s.getBusinessType().equals(PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode()))
                .collect(Collectors.toMap(OrderItemPrescriptionDO::getOrderSn, OrderItemPrescriptionDO::getBusinessId, (v1, v2) -> v1));
        Map<Long, MallPrescriptionDTO> prescriptionDTOMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(chineseOrderPrescriptionMap)) {
            prescriptionDTOMap.putAll(prescriptionRemoteService.getChinesePrescription(chineseOrderPrescriptionMap.values().stream().collect(Collectors.toSet())).stream().collect(Collectors.toMap(MallPrescriptionDTO::getPrescriptionId, Function.identity())));
        }
        for (OrderDO orderDO : orderDOList) {
            OrderListInfoResponse orderListInfoResponse = OrderListInfoResponse.builder()
                    .orderSn(orderDO.getOrderSn())
                    .createdAt(Date.from(orderDO.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant()))
                    .productAmount(orderDO.getOriginalTotalAmount() == 0L ? BigDecimalUtil.fen2Yuan(orderDO.getProductTotalAmount()) : BigDecimalUtil.fen2Yuan(orderDO.getOriginalTotalAmount()))
                    .payTotalAmount(BigDecimalUtil.fen2Yuan(orderDO.getPayTotalAmount()))
                    .deliveryAmount(BigDecimalUtil.fen2Yuan(orderDO.getDeliveryAmount()))
                    .orderStatus(orderDO.getOrderStatus())
                    .orderStatusName(OrderStatusEnum.getNameByCode(orderDO.getOrderStatus()))
                    .hasPostsale(CollectionUtil.isNotEmpty(postSaleMap) && Objects.nonNull(postSaleMap.get(orderDO.getOrderSn())))
                    .reviewContent(orderDO.getReviewContent())
                    .build();
            String chineseDefaultImage = null;
            if (OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode().equals(orderDO.getOrderType()) || OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(orderDO.getOrderType())) {
                MallPrescriptionDTO mallPrescriptionDTO = prescriptionDTOMap.get(chineseOrderPrescriptionMap.get(orderDO.getOrderSn()));
                chineseDefaultImage = productRemotePlusService.getChinesefDefaultImage(mallPrescriptionDTO.getDosageType());
            }
            List<OrderDetailInfoVO> detailInfoVOS = getOrderDetailInfoVOList(orderDO, orderListInfoResponse.getProductAmount(), orderSnAndOrderItemDOListMap, orderItemPrescriptionDOList, orderSnAndOrderItemPrescriptionDOListMap, prescriptionDTOMap, chineseDefaultImage, StrUtil.isBlank(orderListInfoResponse.getReviewContent()));
            orderListInfoResponse.setOrderDetailInfoVOList(detailInfoVOS);
            orderListInfoResponse.setHideInvoice(checkHideInvoiceInfo(orderDO));
            orderDetailResponseList.add(orderListInfoResponse);
        }
        return orderDetailResponseList;
    }

    private Boolean checkHideInvoiceInfo(OrderDO orderDO) {
        //校验店铺是否配置发票信息
        Boolean checkStoreInvoiceInfo = storeSkuRemotePlusService.checkStoreInvoiceInfo(orderDO.getStoreId());
        if (!checkStoreInvoiceInfo) {
            return Boolean.TRUE;
        }
        if (OrderStatusEnum.isFinished(orderDO.getOrderStatus())) {
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    /**
     * 订单详情
     *
     * @param orderSn 父订单编号
     * @return
     */
    @Override
    public OrderInfoDetailResponse getOrderDetail(String orderSn) {
        OrderDO orderDO = orderService.findByOrderSn(orderSn);
        Ensure.that(orderDO).isNotNull().orThrowBusinessException("订单不存在");
        OrderInfoDetailResponse orderDetailResponse = OrderInfoDetailResponse.builder()
                .orderSn(orderDO.getOrderSn())
                .createdAt(Date.from(orderDO.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant()))
                .productAmount(orderDO.getOriginalTotalAmount() == 0L ? BigDecimalUtil.fen2Yuan(orderDO.getProductTotalAmount()) : BigDecimalUtil.fen2Yuan(orderDO.getOriginalTotalAmount()))
                .productAmount(BigDecimalUtil.fen2Yuan(orderDO.getProductTotalAmount()))
                .payTotalAmount(BigDecimalUtil.fen2Yuan(orderDO.getPayTotalAmount()))
                .deliveryAmount(BigDecimalUtil.fen2Yuan(orderDO.getDeliveryAmount()))
                .orderStatus(orderDO.getOrderStatus())
                .orderStatusStr(OrderStatusEnum.getNameByCode(orderDO.getOrderStatus()))
                .orderSubStatus(orderDO.getOrderSubStatus())
                .orderSubStatusStr(OrderStatusEnum.getNameByCode(orderDO.getOrderSubStatus()))
                .payType(orderDO.getPayType())
                .paymentMethod(PayTypeEnum.getNameByCode(orderDO.getPayType()))
                .remark(orderDO.getRemark())
                .reviewContent(orderDO.getReviewContent())
                .showUpdateAddress(OrderStatusEnum.WAIT_PAYMENT.getCode().equals(orderDO.getOrderStatus()) || OrderStatusEnum.WAIT_DELIVER_SUB_WAIT_CHECK.getCode().equals(orderDO.getOrderSubStatus()))
                .build();
        //订单收货信息
        OrderReceiverDO orderReceiverDO = orderReceiverService.findReceiverByOrderSn(orderDO.getParentOrderSn());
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
        //订单明细信息
        List<OrderItemDO> orderItemDOList = orderItemService.findItemsByOrderSns(Lists.newArrayList(orderSn));
        // 合作医院地址判断，如果是合作医院地址，则不展示修改地址按钮
        handleShowUpdateAddress(orderDO.getUserId(), orderItemDOList, orderReceiverDO, orderDetailResponse);
        Map<String, List<OrderItemDO>> orderSnAndOrderItemDOListMap = orderItemDOList.stream().collect(Collectors.groupingBy(OrderItemDO::getOrderSn));
        //售后信息
        Map<String, Integer> postSaleMap = postSale2OrderPlusService.getAllCountByOrderSns(Lists.newArrayList(orderSn), Arrays.stream(PostsaleStatusEnum.values()).map(PostsaleStatusEnum::getCode).collect(Collectors.toSet()));
        //查询协定方名称
        List<OrderItemPrescriptionDO> orderItemPrescriptionDOList = orderItemPrescriptionService.getOrderItemPrescriptionListByOrderSn(orderSn);
        Map<String, List<OrderItemPrescriptionDO>> orderSnAndOrderItemPrescriptionDOListMap = orderItemPrescriptionDOList.stream().collect(Collectors.groupingBy(OrderItemPrescriptionDO::getOrderSn));
        String chineseDefaultImage = null;
        Map<Long, MallPrescriptionDTO> prescriptionDTOMap = Maps.newHashMap();
        if (OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode().equals(orderDO.getOrderType()) || OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(orderDO.getOrderType())) {
            List<MallPrescriptionDTO> mallPrescriptionDTOS = prescriptionRemoteService.getChinesePrescription(Sets.newHashSet(orderItemDOList.iterator().next().getBusinessId()));
            if (CollectionUtil.isNotEmpty(mallPrescriptionDTOS)) {
                MallPrescriptionDTO mallPrescriptionDTO = mallPrescriptionDTOS.iterator().next();
                prescriptionDTOMap.put(orderItemDOList.iterator().next().getBusinessId(), mallPrescriptionDTO);
                chineseDefaultImage = productRemotePlusService.getChinesefDefaultImage(mallPrescriptionDTO.getDosageType());
            }
        }
        List<OrderDetailInfoVO> detailInfoVOS = getOrderDetailInfoVOList(orderDO, orderDetailResponse.getProductAmount(), orderSnAndOrderItemDOListMap, orderItemPrescriptionDOList, orderSnAndOrderItemPrescriptionDOListMap, prescriptionDTOMap, chineseDefaultImage, StrUtil.isBlank(orderDetailResponse.getReviewContent()));
        Map<Long, List<OrderDetailInfoVO>> orderDetailInfoVOMap = detailInfoVOS.stream().collect(Collectors.groupingBy(OrderDetailInfoVO::getSupplierId));
        List<OrderInfoDetailResponse.OrderDetailInfo> orderDetailInfoList = Lists.newArrayList();
        orderDetailInfoVOMap.forEach((supplierId, orderDetailInfoVOList) -> {
            OrderInfoDetailResponse.OrderDetailInfo orderDetailInfo = OrderInfoDetailResponse.OrderDetailInfo.builder()
                    .supplierId(supplierId)
                    .orderDetailInfoVOList(orderDetailInfoVOList)
                    .build();
            orderDetailInfoList.add(orderDetailInfo);
        });
        orderDetailResponse.setOrderDetailInfoList(orderDetailInfoList);
        orderDetailResponse.setHideInvoice(checkHideInvoiceInfo(orderDO));
        orderDetailResponse.setHasPostsale(CollectionUtil.isNotEmpty(postSaleMap) && Objects.nonNull(postSaleMap.get(orderDO.getOrderSn())));

        //获取群聊id
        LambdaQueryWrapper<OrderPrescriptionInstanceDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderPrescriptionInstanceDO::getOrderParentSn, orderDO.getParentOrderSn())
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
     * 构建订单明细信息
     *
     * @param orderDO
     * @param orderSnAndOrderItemDOListMap
     * @param orderItemPrescriptionDOList
     * @param orderSnAndOrderItemPrescriptionDOListMap
     * @return
     */
    private List<OrderDetailInfoVO> getOrderDetailInfoVOList(OrderDO orderDO, BigDecimal payTotalAmount, Map<String, List<OrderItemDO>> orderSnAndOrderItemDOListMap, List<OrderItemPrescriptionDO> orderItemPrescriptionDOList, Map<String, List<OrderItemPrescriptionDO>> orderSnAndOrderItemPrescriptionDOListMap, Map<Long, MallPrescriptionDTO> prescriptionDTOMap, String chineseDefaultImage, Boolean flag) {
        List<OrderDetailInfoVO> orderListDetailInfoList = Lists.newArrayList();
        if (OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode().equals(orderDO.getOrderType())) {
            List<OrderDetailInfoVO> orderListDetailInfos = Lists.newArrayList();
            if (OrderStatusEnum.CANCELED.getCode().equals(orderDO.getOrderStatus()) && (OrderStatusEnum.CANCELED_SUB_AUTO.getCode().equals(orderDO.getOrderSubStatus()) || OrderStatusEnum.CANCELED_SUB_CUSTOMER.getCode().equals(orderDO.getOrderSubStatus()))) {
                OrderDetailInfoVO orderDetailInfoVO = OrderDetailInfoVO.builder()
                        .supplierId(orderDO.getSupplierId())
                        .orderType(orderDO.getOrderType())
                        .payAmount(BigDecimalUtil.fen2Yuan(orderDO.getProductTotalAmount()))
                        .build();
                orderListDetailInfos.add(orderDetailInfoVO);
            } else {
                for (OrderItemDO orderItemDO : orderSnAndOrderItemDOListMap.get(orderDO.getOrderSn())) {
                    OrderDetailInfoVO orderDetailInfoVO = OrderDetailInfoVO.builder()
                            .supplierId(orderDO.getSupplierId())
                            .orderType(orderDO.getOrderType())
                            .skuName(orderItemDO.getSkuName())
                            .payAmount(BigDecimalUtil.fen2Yuan(orderItemDO.getPayAmount()))
                            .build();
                    orderListDetailInfos.add(orderDetailInfoVO);
                }
            }
            OrderDetailInfoVO orderDetailInfoVO = OrderDetailInfoVO.builder()
                    .supplierId(orderDO.getSupplierId())
                    .orderType(OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode())
                    .payAmount(payTotalAmount)
                    .orderDetailInfoVOList(orderListDetailInfos)
                    .chineseDefaultImage(chineseDefaultImage)
                    .build();
            orderListDetailInfoList.add(orderDetailInfoVO);
        } else if (OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(orderDO.getOrderType())) {
            List<OrderPrescriptionDO> orderPrescriptionDOList = orderPrescriptionService.findByOrderParentSnAndBusinessIdListAndType(orderDO.getParentOrderSn(), orderItemPrescriptionDOList.stream().map(OrderItemPrescriptionDO::getBusinessId).collect(Collectors.toSet()), PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode());
            Map<Long, OrderPrescriptionDO> businessIdAndOrderPrescriptionDOMap = orderPrescriptionDOList.stream().collect(Collectors.toMap(OrderPrescriptionDO::getBusinessId, Function.identity()));
            OrderDetailInfoVO orderDetailInfoVO = OrderDetailInfoVO.builder()
                    .supplierId(orderDO.getSupplierId())
                    .orderType(orderDO.getOrderType())
                    .payAmount(BigDecimalUtil.fen2Yuan(orderDO.getPayTotalAmount()))
                    .chineseDefaultImage(chineseDefaultImage)
                    .build();
            if (CollectionUtil.isNotEmpty(orderSnAndOrderItemPrescriptionDOListMap) && Objects.nonNull(orderSnAndOrderItemPrescriptionDOListMap.get(orderDO.getOrderSn()))) {
                Long businessId = orderSnAndOrderItemPrescriptionDOListMap.get(orderDO.getOrderSn()).iterator().next().getBusinessId();
                if (CollectionUtil.isNotEmpty(businessIdAndOrderPrescriptionDOMap) && Objects.nonNull(businessIdAndOrderPrescriptionDOMap.get(businessId))) {
                    orderDetailInfoVO.setSkuName(businessIdAndOrderPrescriptionDOMap.get(businessId).getBusinessDesc());
                }
                if (OrderStatusEnum.WAIT_DELIVER.getCode().equals(orderDO.getOrderStatus()) && flag) {
                    //协定方待发货状态下且没有药房备注展示预计发货信息
                    MallPrescriptionDTO mallPrescriptionDTO = prescriptionDTOMap.get(businessId);
                    if (Objects.nonNull(mallPrescriptionDTO)) {
                        Pair<String, String> agreementPredictDeliveryMsgPair = agreementPredictDeliveryConfig.getAgreementPredictDeliveryMsg(mallPrescriptionDTO.getPrescriptionSn(), mallPrescriptionDTO.getDosageType());
                        orderDetailInfoVO.setAgreementDeliveryMessage(agreementPredictDeliveryMsgPair.getLeft());
                        orderDetailInfoVO.setAgreementDeliveryDetailMessage(agreementPredictDeliveryMsgPair.getRight());
                    }
                }
            }
            orderListDetailInfoList.add(orderDetailInfoVO);
        } else if (OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode().equals(orderDO.getOrderType()) || OrderTypeEnum.HEALTH_MEDICINE_TYPE.getCode().equals(orderDO.getOrderType())) {
            List<OrderItemDO> orderItemDOList = Optional.ofNullable(orderSnAndOrderItemDOListMap.get(orderDO.getOrderSn())).orElse(Lists.newArrayList());
            for (OrderItemDO orderItemDO : orderItemDOList) {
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
            }
        }
        return orderListDetailInfoList;
    }


    private void handleShowUpdateAddress(Long ucPatientId, List<OrderItemDO> orderItemDOList, OrderReceiverDO orderReceiverDO, OrderInfoDetailResponse orderDetailResponse) {


        log.info("handleShowUpdateAddress : orderDetailResponse:{}", orderDetailResponse);

        if (CollUtil.isEmpty(orderItemDOList) || Objects.isNull(orderReceiverDO) || !orderDetailResponse.getShowUpdateAddress()) {
            log.info( "handleShowUpdateAddress未进入后续操作：orderItemDOList是否为空{}", Objects.isNull(orderItemDOList));
            log.info( "handleShowUpdateAddress未进入后续操作：orderReceiverDO是否为空{}", Objects.isNull(orderReceiverDO));
            log.info("handleShowUpdateAddress未进入后续操作 : getShowUpdateAddress:{}",orderDetailResponse.getShowUpdateAddress() );
            return;
        }

        //通过orderReceiverDO的shippingInfoId去远程查询p_shipping_info表里对应的add_source字段，
        // 通过该字段去判断是否是合作医院下单（添加地址来源 0患者 1BD 2合作医院）
        ShippingInfoResponseVO vo = b2cRemoteService.getShippingInfoResponseVO(orderReceiverDO.getShippingInfoId()).getData();
        if(vo !=null && vo.getAddSource() == 2){
            orderDetailResponse.setShowUpdateAddress(Boolean.FALSE);
            return;
        }

        log.info("handleShowUpdateAddress : orderItemDOList0:{}", orderItemDOList.get(0));
        Long doctorId = orderItemDOList.get(0).getDoctorId();
        DoctorVO doctorVO = doctorFacadePlus.queryDoctorByIdOrUcUserId(doctorId, null);
        if (Objects.isNull(doctorVO) || Objects.isNull(doctorVO.getHospitalId())) {
            return;
        }
        HospitalShippingAddressDTO hospitalAddress = doctorRemotePlusService.getHospitalShippingAddress(Long.valueOf(doctorVO.getHospitalId()));

        log.info("handleShowUpdateAddress : doctorVO:{}", orderReceiverDO);
        log.info("handleShowUpdateAddress : hospitalAddress:{}", hospitalAddress);
        if (Objects.nonNull(hospitalAddress)
                && Objects.equals(hospitalAddress.getAddressPhone(), orderReceiverDO.getPhone())
                && Objects.equals(hospitalAddress.getAddr(), orderReceiverDO.getDetailAddress())
                && Objects.equals(hospitalAddress.getAddressAreaId(), orderReceiverDO.getCityId())) {
            orderDetailResponse.setShowUpdateAddress(Boolean.FALSE);
        }
        log.info("handleShowUpdateAddress : orderDetailResponseEND:{}", orderDetailResponse);

    }

}
