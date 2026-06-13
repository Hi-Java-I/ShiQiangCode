package com.drstrong.health.order.facade.order.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.enums.PrescriptionRelationBusinessTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.prescription.TreatmentPlanInfoVO;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.drstrong.health.finance.model.response.policy.CommonPolicyInfoResponse;
import com.drstrong.health.finance.model.response.policy.DoctorTeamPolicyInfoResponse;
import com.drstrong.health.order.config.AgreementPredictDeliveryConfig;
import com.drstrong.health.order.constants.constant.PrescriptionOperateConstant;
import com.drstrong.health.order.constants.enums.*;
import com.drstrong.health.order.facade.IShopCartFacade;
import com.drstrong.health.order.facade.order.IOrderCoreFacade;
import com.drstrong.health.order.feign.IAdAssistantFeignClient;
import com.drstrong.health.order.feign.IDoctorFeignClient;
import com.drstrong.health.order.feign.IPatientFeignClient;
import com.drstrong.health.order.helper.OrderConfirmAndSubmitHelper;
import com.drstrong.health.order.model.dto.SubOrdersAndItemsCombineDTO;
import com.drstrong.health.order.model.entity.*;
import com.drstrong.health.order.model.old.prescription.CartPrescriptionDTO;
import com.drstrong.health.order.model.order.SubmitOrderDTO;
import com.drstrong.health.order.model.request.CreateOrderRequest;
import com.drstrong.health.order.model.request.order.OrderConfirmReq;
import com.drstrong.health.order.model.vo.*;
import com.drstrong.health.order.mq.*;
import com.drstrong.health.order.mq.model.event.SyncOrderInfoToMongoEvent;
import com.drstrong.health.order.properties.EventUserProperties;
import com.drstrong.health.order.remote.outer.plus.*;
import com.drstrong.health.order.service.*;
import com.drstrong.health.order.service.eventTrace.ICalculateService;
import com.drstrong.health.order.service.eventTrace.factory.OrderCreateEvent;
import com.drstrong.health.order.service.eventTrace.factory.OrderCreateEventRecordFactory;
import com.drstrong.health.order.utils.BigDecimalUtil;
import com.drstrong.health.order.utils.OrderSnHelper;
import com.drstrong.health.order.utils.PatientUtil;
import com.drstrong.health.product.enums.DiscountType;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.enums.UpOffEnum;
import com.drstrong.health.product.model.response.incentive.SkuPolicyDetailVO;
import com.drstrong.health.product.model.response.medicine.OrderSkuInfoExtendVO;
import com.drstrong.health.product.model.response.product.OrderSkuInfoVO;
import com.drstrong.health.product.model.response.result.BusinessException;
import com.drstrong.health.product.model.response.store.v3.StorePostageVO;
import com.drstrong.health.product.remote.model.request.incentive.QueryAgreementSkuPolicyRequest;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.SimplePatientVO;
import com.drstrong.health.ware.enums.StockUpdateTypeEnum;
import com.drstrong.health.ware.mq.model.OrderUpdateSkuStockMqEvent;
import com.drstrong.health.ware.mq.model.SkuStockQuantityBO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.naiterui.ehp.bp.bo.patient.PatientBO;
import com.naiterui.ehp.bp.domain.DoctorInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.drstrong.health.order.constants.enums.OrderStatusEnum.WAIT_PAYMENT;
import static com.drstrong.health.order.constants.enums.OrderStatusEnum.WAIT_PAYMENT_SUB_WAIT_PAYMENT;
import static com.drstrong.health.order.constants.enums.OrderTypeEnum.PARENT_ORDER_TYPE;
import static com.drstrong.health.order.constants.enums.PayStatusEnum.NOT_PAID;

/**
 * @author liuqiuyi
 * @date 2023/10/31 11:45
 */
@Slf4j
@Service
public class IOrderCoreFacadeImpl implements IOrderCoreFacade {

    @Resource
    private StoreSkuRemotePlusService storeSkuRemotePlusService;

    @Resource
    private OrderConfirmAndSubmitHelper orderConfirmAndSubmitHelper;

    @Resource
    private IDoctorFeignClient doctorFeignClient;

    @Resource
    private UcUserFacade ucUserFacade;

    @Resource
    private IPatientFeignClient iPatientFeignClient;

    @Resource
    private HisRemoteApiPlusService hisRemoteApiPlusService;

    @Resource
    private OrderSnHelper orderSnHelper;

    @Resource
    private IOrderService orderService;

    @Resource
    private IOrderItemService orderItemService;

    @Resource
    private IOrderItemPrescriptionService orderItemPrescription;

    @Resource
    private IOrderReceiverService orderReceiverService;

    @Resource
    private IOrderCombineService orderCombineService;

    @Resource
    private IOrderPrescriptionService orderPrescriptionService;

    @Resource
    private OrderStackHandler orderStackHandler;

    @Resource
    private Order30MinNoPayDelayHandler order30MinNoPayDelayHandler;

    @Resource
    private OrderHealthBdInfoHandler orderHealthBdInfoHandler;

    @Resource
    private OrderAutoCancelDelayHandler orderAutoCancelDelayHandler;

    @Resource
    private IShopCartFacade shopCartFacade;

    @Resource
    private ApplicationEventPublisher applicationEventPublisher;

    @Resource
    private OrderOperateHandler orderOperateHandler;

    @Resource
    private OmsOrderSkuIncentivePolicyService omsOrderSkuIncentivePolicyService;

    @Resource
    private IncentiveBusinessRemoteApiPlus incentiveBusinessRemoteApiPlus;

    @Resource
    private IOmsOrderIncomeSnapshotService omsOrderIncomeSnapshotService;

    @Resource
    private RecommendRemotePlus recommendRemotePlus;

    @Resource
    private ProductRemotePlusService productRemotePlusService;

    @Resource
    private AgreementPredictDeliveryConfig agreementPredictDeliveryConfig;

    @Resource
    private EventTraceSDK eventTraceSDK;

    @Resource
    private EventUserProperties eventUserProperties;

    @Resource
    private IAdAssistantFeignClient adAssistantFeignClient;

    @Resource
    private UserRemotePlusService userRemotePlusService;

    @Resource
    private ICalculateService calculateService;

    @Resource
    private OrderPrescriptionInstanceService orderPrescriptionInstanceService;

    @Resource
    private FinanceRemoteApiPlus financeRemoteApiPlus;

    @Resource
    private DoctorFacade doctorFacade;

    @Value("${his.pay.switch:true}")
    private Boolean hisPaySwitch;

    @Value("${his.pay.tip}")
    private String hisPayTip;

    @Value("${his.pay.patient.error.msg}")
    private String hisPayPatientErrorMsg;

    @Value("${his.pay.cart.error.msg}")
    private String hisPayCartErrorMsg;

    /**
     * 订单结算
     *
     * @param orderConfirmReq
     * @param cartPrescriptionDTO
     * @return
     */
    @Override
    public OrderConfirmResultVO orderConfirm(Long userId, OrderConfirmReq orderConfirmReq, CartPrescriptionDTO cartPrescriptionDTO, Boolean flag) {
        log.info("start invoke orderConfirm cartPrescriptionDTO:{}", JSON.toJSONString(cartPrescriptionDTO));
        OrderConfirmResultVO orderConfirmResultVO = OrderConfirmResultVO.builder().build();

        String serialNumber = Optional.ofNullable(cartPrescriptionDTO)
                .map(CartPrescriptionDTO::getTreatmentPlanInfoVOList)
                .filter(list -> !list.isEmpty())
                .map(list -> list.stream()
                        .sorted(Comparator.comparing(TreatmentPlanInfoVO::getCreateTime).reversed()).findFirst())
                .flatMap(Function.identity())
                .map(TreatmentPlanInfoVO::getSerialNumber)
                .orElse(null);

        //收货地址
        OrderAddressVO address = orderConfirmAndSubmitHelper.getAddress(cartPrescriptionDTO,orderConfirmReq.getShippingInfoId(), userId, serialNumber, orderConfirmReq.getWhetherPartnerHospital(), orderConfirmReq.getCooperationHospitalId());
        if (Objects.nonNull(address)) {
            orderConfirmResultVO.setHasAddress(Boolean.TRUE);
            orderConfirmResultVO.setAddress(address);
            orderConfirmResultVO.setCityId(address.getCityId());
        }
        //查询处方sku实时信息
        OrderSkuInfoVO orderSkuInfoVO = storeSkuRemotePlusService.getStoreSkuInfo(orderConfirmResultVO, cartPrescriptionDTO);
        //购物车信息转成处方sku
        convertCartItemToDetailDTO(orderConfirmResultVO, cartPrescriptionDTO, orderSkuInfoVO);
        //支付方式校验
        checkAllowPayMethod(orderConfirmResultVO, orderConfirmReq, userId, Boolean.FALSE);
        if (ObjectUtil.notEqual(orderConfirmResultVO.getHasAddress(), Boolean.TRUE)) {
            buildNoAddressTreatmentPlanDetailInfo(orderConfirmResultVO, cartPrescriptionDTO.getTreatmentPlanInfoVOList());
            log.info("orderConfirm addreess is null,userId:{}", userId);
            return orderConfirmResultVO;
        }
        //拆单
        executeSplitOrder(orderConfirmResultVO, orderSkuInfoVO);
        //邮费计算
        calcOrderPostage(orderConfirmResultVO, orderSkuInfoVO, cartPrescriptionDTO.getTreatmentPlanInfoVOList());
        checkAllowPayMethod(orderConfirmResultVO, orderConfirmReq, userId, Boolean.TRUE);
        if (flag) {
            //构建订单结算返回值
            buildHasAddressTreatmentPlanDetailInfo(orderConfirmResultVO, cartPrescriptionDTO.getTreatmentPlanInfoVOList());
        }
        log.info("end invoke orderConfirm orderConfirmResultVO:{}", JSON.toJSONString(orderConfirmResultVO));
        return orderConfirmResultVO;
    }

    /**
     * 提交订单
     *
     * @param orderConfirmResultVO 结算VO
     * @param createOrderRequest   结算Request
     * @return
     */
    @Override
    public String createOrder(OrderConfirmResultVO orderConfirmResultVO, CreateOrderRequest createOrderRequest, Long userId) {
        log.info("start invoke createOrder orderConfirmResultVO:{},createOrderRequest:{}", JSON.toJSONString(orderConfirmResultVO), JSON.toJSONString(createOrderRequest));
        //构建订单所需参数
        SubmitOrderDTO submitOrderDTO = buildSubmitOrderInfo(orderConfirmResultVO, createOrderRequest, userId);
        //持久化订单相关数据
        SpringUtil.getBean(IOrderCoreFacade.class).saveOrderInfo(submitOrderDTO);
        //执行订单后置处理
        orderPostProcess(submitOrderDTO);
        return submitOrderDTO.getCombineOrderSn();
    }

    /**
     * 构建订单结算页面展示数据(不存在地址信息/治疗方案维度分组展示)
     *
     * @param orderConfirmResultVO 结算VO
     */
    private void buildNoAddressTreatmentPlanDetailInfo(OrderConfirmResultVO orderConfirmResultVO, List<TreatmentPlanInfoVO> treatmentPlanInfoVOList) {
        Map<String, OrderPrescriptionDetailVO> prescriptionDetailVOMap = orderConfirmResultVO.getOrderPrescriptionDetailVOList().stream().collect(Collectors.toMap(OrderPrescriptionDetailVO::getRecommendSerialNumber, Function.identity()));
        List<TreatmentPlanDetailInfo> treatmentPlanDetailInfoList = Lists.newArrayList();
        Map<Integer, String> defaultChineseImageMap = productRemotePlusService.queryDefaultImageByDosageType(treatmentPlanInfoVOList.stream().flatMap(s -> s.getPrescriptionDetailList().stream().map(TreatmentPlanInfoVO.PrescriptionDetailVO::getDosageType).distinct()).collect(Collectors.toSet()));
        for (TreatmentPlanInfoVO treatmentPlanInfoVO : treatmentPlanInfoVOList) {
            List<TreatmentPlanDetailInfo.SkuDetail> skuDetailList = Lists.newArrayList();
            for (TreatmentPlanInfoVO.PrescriptionDetailVO prescriptionDetailVO : treatmentPlanInfoVO.getPrescriptionDetailList()) {
                OrderPrescriptionDetailVO orderPrescriptionDetailVO = prescriptionDetailVOMap.get(prescriptionDetailVO.getSerialNumber());
                if (PrescriptionTypeEnum.checkChinesePrescriptionType(orderPrescriptionDetailVO.getRecommendType())) {
                    //普通中药
                    TreatmentPlanDetailInfo.SkuDetail chineseSkuDetail = TreatmentPlanDetailInfo.SkuDetail.builder()
                            .productType(ProductTypeEnum.CHINESE.getCode())
                            .recommendType(orderPrescriptionDetailVO.getRecommendType())
                            .build();
                    if (PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(orderPrescriptionDetailVO.getRecommendType())) {
                        //填充协定方名称
                        chineseSkuDetail.setSkuName(orderPrescriptionDetailVO.getPrescriptionName());
                        chineseSkuDetail.setSkuCode(orderPrescriptionDetailVO.getPrescriptionSn());
                        chineseSkuDetail.setSkuPayAmount(BigDecimalUtil.fen2Yuan(orderPrescriptionDetailVO.getAgreementTotalPrice()));
                    } else {
                        chineseSkuDetail.setSkuPayAmount(BigDecimalUtil.fen2Yuan(orderPrescriptionDetailVO.getSkuDetailDTOList().stream().map(OrderPrescriptionDetailVO.OrderSkuDetailInfo::getTotalFinalPrice).reduce(Long::sum).orElse(0L)));
                    }
                    chineseSkuDetail.setImageUrlList(StrUtil.isNotEmpty(defaultChineseImageMap.get(orderPrescriptionDetailVO.getDosageType())) ? Lists.newArrayList(defaultChineseImageMap.get(orderPrescriptionDetailVO.getDosageType())) : Lists.newArrayList());
                    skuDetailList.add(chineseSkuDetail);
                } else {
                    //西药、健康药品
                    for (OrderPrescriptionDetailVO.OrderSkuDetailInfo orderSkuDetailInfo : orderPrescriptionDetailVO.getSkuDetailDTOList()) {
                        TreatmentPlanDetailInfo.SkuDetail westernSkuDetail = TreatmentPlanDetailInfo.SkuDetail.builder()
                                .recommendType(orderPrescriptionDetailVO.getRecommendType())
                                .skuId(orderSkuDetailInfo.getSkuId())
                                .productType(orderSkuDetailInfo.getProductType())
                                .skuCode(orderSkuDetailInfo.getSkuCode())
                                .skuName(orderSkuDetailInfo.getSkuName())
                                .quantity(orderSkuDetailInfo.getQuantity())
                                .imageUrlList(orderSkuDetailInfo.getImageUrlList())
                                .rx(orderSkuDetailInfo.getRx())
                                .skuPayAmount(BigDecimalUtil.fen2Yuan(orderSkuDetailInfo.getFinalPrice()))
                                .build();
                        skuDetailList.add(westernSkuDetail);
                    }
                }
            }
            TreatmentPlanDetailInfo.PriceInfo priceInfo = TreatmentPlanDetailInfo.PriceInfo.builder()
                    .medicineFee(NumberUtil.round(BigDecimalUtil.fen2Yuan(treatmentPlanInfoVO.getTreatmentPlanFee()), 2))
                    .consultationFee(NumberUtil.round(BigDecimalUtil.fen2Yuan(treatmentPlanInfoVO.getConsultationFee()), 2))
                    .totalAmount(NumberUtil.round(BigDecimalUtil.fen2Yuan(treatmentPlanInfoVO.getConsultationFee() + treatmentPlanInfoVO.getTreatmentPlanFee()), 2))
                    .build();
            TreatmentPlanDetailInfo treatmentPlanDetailInfo = TreatmentPlanDetailInfo.builder()
                    .serialNumber(treatmentPlanInfoVO.getSerialNumber())
                    .doctorId(treatmentPlanInfoVO.getDoctorId())
                    .ucDoctorId(treatmentPlanInfoVO.getUcDoctorId())
                    .doctorName(treatmentPlanInfoVO.getDoctorName())
                    .skuDetailList(skuDetailList)
                    .priceInfo(priceInfo)
                    .build();
            treatmentPlanDetailInfoList.add(treatmentPlanDetailInfo);
        }
        orderConfirmResultVO.setTreatmentPlanDetailInfoList(treatmentPlanDetailInfoList);
        orderConfirmResultVO.setOrderPrescriptionDetailVOList(null);
    }

    /**
     * 构建订单结算页面展示数据(存在地址信息/治疗方案维度分组展示)
     *
     * @param orderConfirmResultVO 结算VO
     */
    private void buildHasAddressTreatmentPlanDetailInfo(OrderConfirmResultVO orderConfirmResultVO, List<TreatmentPlanInfoVO> treatmentPlanInfoVOList) {
        //订单异常信息处理
        dealOrderAbnormalSkuInfoList(orderConfirmResultVO);
        Map<String, OrderPrescriptionDetailVO> prescriptionDetailVOMap = orderConfirmResultVO.getOrderPrescriptionDetailVOList().stream().collect(Collectors.toMap(OrderPrescriptionDetailVO::getRecommendSerialNumber, Function.identity()));
        Map<String, List<OrderAbnormalSkuInfo>> orderAbnormalSkuInfoMap = orderConfirmResultVO.getOrderAbnormalSkuInfoList().stream().collect(Collectors.groupingBy(OrderAbnormalSkuInfo::getRecommendSerialNumber));
        List<TreatmentPlanDetailInfo> treatmentPlanDetailInfoList = Lists.newArrayList();
        for (TreatmentPlanInfoVO treatmentPlanInfoVO : treatmentPlanInfoVOList) {
            List<TreatmentPlanDetailInfo.SkuDetail> skuDetailList = Lists.newArrayList();
            for (TreatmentPlanInfoVO.PrescriptionDetailVO prescriptionDetailVO : treatmentPlanInfoVO.getPrescriptionDetailList()) {
                List<OrderAbnormalSkuInfo> orderAbnormalSkuInfos = orderAbnormalSkuInfoMap.get(prescriptionDetailVO.getSerialNumber());
                Map<String, OrderAbnormalSkuInfo> abnormalSkuInfoMap = Maps.newHashMap();
                if (CollectionUtil.isNotEmpty(orderAbnormalSkuInfos)) {
                    abnormalSkuInfoMap.putAll(orderAbnormalSkuInfos.stream().collect(Collectors.toMap(OrderAbnormalSkuInfo::getSkuCode, Function.identity())));
                }
                OrderPrescriptionDetailVO orderPrescriptionDetailVO = prescriptionDetailVOMap.get(prescriptionDetailVO.getSerialNumber());
                if (CollectionUtils.isEmpty(orderAbnormalSkuInfos) && PrescriptionTypeEnum.checkChinesePrescriptionType(orderPrescriptionDetailVO.getRecommendType())) {
                    //普通中药
                    TreatmentPlanDetailInfo.SkuDetail chineseSkuDetail = TreatmentPlanDetailInfo.SkuDetail.builder()
                            .productType(ProductTypeEnum.CHINESE.getCode())
                            .recommendType(orderPrescriptionDetailVO.getRecommendType())
                            .build();
                    if (PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(orderPrescriptionDetailVO.getRecommendType())) {
                        //填充协定方名称、物流信息
                        chineseSkuDetail.setSkuCode(orderPrescriptionDetailVO.getPrescriptionSn());
                        chineseSkuDetail.setSkuName(orderPrescriptionDetailVO.getPrescriptionName());
                        chineseSkuDetail.setSkuPayAmount(BigDecimalUtil.fen2Yuan(orderPrescriptionDetailVO.getAgreementTotalPrice()));
                        Pair<String, String> agreementPredictDeliveryMsgPair = agreementPredictDeliveryConfig.getAgreementPredictDeliveryMsg(orderPrescriptionDetailVO.getPrescriptionSn(), orderPrescriptionDetailVO.getDosageType());
                        chineseSkuDetail.setAgreementDeliveryMessage(agreementPredictDeliveryMsgPair.getLeft());
                        chineseSkuDetail.setAgreementDeliveryDetailMessage(agreementPredictDeliveryMsgPair.getRight());
                    } else {
                        chineseSkuDetail.setSkuPayAmount(BigDecimalUtil.fen2Yuan(orderPrescriptionDetailVO.getSkuDetailDTOList().stream().map(OrderPrescriptionDetailVO.OrderSkuDetailInfo::getTotalFinalPrice).reduce(Long::sum).orElse(0L)));
                    }
                    chineseSkuDetail.setImageUrlList(Lists.newArrayList(productRemotePlusService.getChinesefDefaultImage(orderPrescriptionDetailVO.getDosageType())));
                    skuDetailList.add(chineseSkuDetail);
                }
                if (!PrescriptionTypeEnum.checkChinesePrescriptionType(orderPrescriptionDetailVO.getRecommendType())) {
                    //西药、健康药品
                    for (OrderPrescriptionDetailVO.OrderSkuDetailInfo orderSkuDetailInfo : orderPrescriptionDetailVO.getSkuDetailDTOList()) {
                        if (Objects.nonNull(abnormalSkuInfoMap.get(orderSkuDetailInfo.getSkuCode()))) {
                            continue;
                        }
                        TreatmentPlanDetailInfo.SkuDetail westernSkuDetail = TreatmentPlanDetailInfo.SkuDetail.builder()
                                .recommendType(orderPrescriptionDetailVO.getRecommendType())
                                .skuId(orderSkuDetailInfo.getSkuId())
                                .productType(orderSkuDetailInfo.getProductType())
                                .skuCode(orderSkuDetailInfo.getSkuCode())
                                .skuName(orderSkuDetailInfo.getSkuName())
                                .skuPayAmount(BigDecimalUtil.fen2Yuan(orderSkuDetailInfo.getFinalPrice()))
                                .quantity(orderSkuDetailInfo.getQuantity())
                                .imageUrlList(orderSkuDetailInfo.getImageUrlList())
                                .rx(orderSkuDetailInfo.getRx())
                                .build();
                        skuDetailList.add(westernSkuDetail);
                    }
                }
                //异常商品信息
                if (CollectionUtil.isNotEmpty(orderAbnormalSkuInfos)) {
                    Map<Integer, String> imageUrlMap = productRemotePlusService.queryDefaultImageByDosageType(orderAbnormalSkuInfos.stream().filter(s -> PrescriptionTypeEnum.checkChinesePrescriptionType(s.getRecommendType())).map(OrderAbnormalSkuInfo::getDosageType).collect(Collectors.toSet()));
                    for (OrderAbnormalSkuInfo orderAbnormalSkuInfo : orderAbnormalSkuInfos) {
                        TreatmentPlanDetailInfo.SkuDetail orderAbnormalSkuDetail = TreatmentPlanDetailInfo.SkuDetail.builder()
                                .recommendType(orderAbnormalSkuInfo.getRecommendType())
                                .skuId(orderAbnormalSkuInfo.getSkuId())
                                .skuCode(orderAbnormalSkuInfo.getSkuCode())
                                .skuName(orderAbnormalSkuInfo.getSkuName())
                                .quantity(orderAbnormalSkuInfo.getQuantity())
                                .imageUrlList(orderAbnormalSkuInfo.getImageUrlList())
                                .rx(orderAbnormalSkuInfo.getRx())
                                .errorMessage(orderAbnormalSkuInfo.getErrorMessage())
                                .build();
                        if (PrescriptionTypeEnum.checkChinesePrescriptionType(orderAbnormalSkuInfo.getRecommendType())) {
                            orderAbnormalSkuDetail.setSkuPayAmount(BigDecimalUtil.fen2Yuan(orderAbnormalSkuInfo.getTotalFinalPrice()));
                            orderAbnormalSkuDetail.setImageUrlList(Lists.newArrayList(imageUrlMap.get(orderAbnormalSkuInfo.getDosageType())));
                        } else {
                            orderAbnormalSkuDetail.setSkuPayAmount(BigDecimalUtil.fen2Yuan(orderAbnormalSkuInfo.getFinalPrice()));
                        }
                        skuDetailList.add(orderAbnormalSkuDetail);
                    }
                }
            }
            TreatmentPlanDetailInfo.PriceInfo priceInfo = TreatmentPlanDetailInfo.PriceInfo.builder()
                    .medicineFee(NumberUtil.round(BigDecimalUtil.fen2Yuan(treatmentPlanInfoVO.getTreatmentPlanFee()), 2))
                    .consultationFee(NumberUtil.round(BigDecimalUtil.fen2Yuan(treatmentPlanInfoVO.getConsultationFee()), 2))
                    .totalAmount(NumberUtil.round(BigDecimalUtil.fen2Yuan(treatmentPlanInfoVO.getConsultationFee() + treatmentPlanInfoVO.getTreatmentPlanFee()), 2))
                    .build();
            TreatmentPlanDetailInfo treatmentPlanDetailInfo = TreatmentPlanDetailInfo.builder()
                    .serialNumber(treatmentPlanInfoVO.getSerialNumber())
                    .doctorId(treatmentPlanInfoVO.getDoctorId())
                    .ucDoctorId(treatmentPlanInfoVO.getUcDoctorId())
                    .doctorName(treatmentPlanInfoVO.getDoctorName())
                    .skuDetailList(skuDetailList)
                    .priceInfo(priceInfo)
                    .build();
            treatmentPlanDetailInfoList.add(treatmentPlanDetailInfo);
        }
        BigDecimal totalMedicineFee = treatmentPlanInfoVOList.stream().map(s -> BigDecimal.valueOf(s.getTreatmentPlanFee())).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalConsultationFee = treatmentPlanInfoVOList.stream().map(s -> BigDecimal.valueOf(s.getConsultationFee())).reduce(BigDecimal.ZERO, BigDecimal::add);
        orderConfirmResultVO.setTreatmentPlanDetailInfoList(treatmentPlanDetailInfoList);
        OrderConfirmResultVO.OrderPriceInfo orderPriceInfo = OrderConfirmResultVO.OrderPriceInfo.builder()
                .totalMedicineFee(NumberUtil.round(BigDecimalUtil.fen2Yuan(totalMedicineFee), 2))
                .totalConsultationFee(NumberUtil.round(BigDecimalUtil.fen2Yuan(totalConsultationFee), 2))
                .productTotalAmount(NumberUtil.round(BigDecimalUtil.fen2Yuan(orderConfirmResultVO.getProductTotalAmount()), 2))
                .payTotalAmount(NumberUtil.round(BigDecimalUtil.fen2Yuan(orderConfirmResultVO.getPayTotalAmount()), 2))
                .totalSupplierPostageAmount(NumberUtil.round(BigDecimalUtil.fen2Yuan(orderConfirmResultVO.getOrderPostageDetailVO().getTotalSupplierPostageAmount()), 2))
                .build();
        orderConfirmResultVO.setProductTotalAmount(BigDecimal.ZERO);
        orderConfirmResultVO.setOrderAbnormalSkuInfoList(null);
        orderConfirmResultVO.setOrderPostageDetailVO(null);
        orderConfirmResultVO.setOrderPrescriptionDetailVOList(null);
        orderConfirmResultVO.setSupplierOrderInfoList(null);
        orderConfirmResultVO.setOrderPriceInfo(orderPriceInfo);
    }

    /**
     * 订单异常信息格式化
     *
     * @param orderConfirmResultVO
     */
    private void dealOrderAbnormalSkuInfoList(OrderConfirmResultVO orderConfirmResultVO) {
        if (CollectionUtil.isEmpty(orderConfirmResultVO.getOrderAbnormalSkuInfoList())) {
            return;
        }
        for (OrderAbnormalSkuInfo orderAbnormalSkuInfo : orderConfirmResultVO.getOrderAbnormalSkuInfoList()) {
            if (CollectionUtil.isEmpty(orderAbnormalSkuInfo.getOrderErrorInfoList())) {
                continue;
            }
            if (PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(orderAbnormalSkuInfo.getRecommendType()) || PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode().equals(orderAbnormalSkuInfo.getRecommendType())) {
                if (PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(orderAbnormalSkuInfo.getRecommendType())) {
                    Map<Integer, List<OrderAbnormalSkuInfo.OrderErrorInfo>> orderErrorInfoMap = orderAbnormalSkuInfo.getOrderErrorInfoList().stream().collect(Collectors.groupingBy(OrderAbnormalSkuInfo.OrderErrorInfo::getErrorType));
                    String errorMessage = CharSequenceUtil.EMPTY;
                    for (Integer errorType : orderErrorInfoMap.keySet()) {
                        errorMessage = errorMessage + OrderConfirmErrorType.getEnumByCode(errorType).getName() + StrUtil.COMMA;
                    }
                    orderAbnormalSkuInfo.setErrorMessage(errorMessage.substring(0, errorMessage.length() - 1));
                } else {
                    Map<Integer, List<OrderAbnormalSkuInfo.OrderErrorInfo>> orderErrorInfoMap = orderAbnormalSkuInfo.getOrderErrorInfoList().stream().collect(Collectors.groupingBy(OrderAbnormalSkuInfo.OrderErrorInfo::getErrorType));
                    AtomicReference<String> errorMessage = new AtomicReference<>(CharSequenceUtil.EMPTY);
                    orderErrorInfoMap.forEach((type, orderErrorInfoList) -> {
                        String skuName = StrUtil.join("、", orderErrorInfoList.stream().map(OrderAbnormalSkuInfo.OrderErrorInfo::getErrorName).collect(Collectors.toList()));
                        errorMessage.set(errorMessage + skuName + OrderConfirmErrorType.getEnumByCode(type).getName() + StrUtil.COMMA);
                    });
                    orderAbnormalSkuInfo.setErrorMessage(errorMessage.get().substring(0, errorMessage.get().length() - 1));
                }
                orderAbnormalSkuInfo.setChineseDefaultImage(productRemotePlusService.getChinesefDefaultImage(orderAbnormalSkuInfo.getDosageType()));
            } else if (PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode().equals(orderAbnormalSkuInfo.getRecommendType()) || PrescriptionTypeEnum.HEALTH_TYPE.getCode().equals(orderAbnormalSkuInfo.getRecommendType())) {
                OrderAbnormalSkuInfo.OrderErrorInfo orderErrorInfo = orderAbnormalSkuInfo.getOrderErrorInfoList().iterator().next();
                orderAbnormalSkuInfo.setErrorMessage(OrderConfirmErrorType.getEnumByCode(orderErrorInfo.getErrorType()).getName());
            }
            orderAbnormalSkuInfo.setOrderErrorInfoList(null);
        }
    }

    /**
     * 构建订单提交所需参数
     *
     * @param orderConfirmResultVO
     * @param createOrderRequest
     * @return
     */
    private SubmitOrderDTO buildSubmitOrderInfo(OrderConfirmResultVO orderConfirmResultVO, CreateOrderRequest createOrderRequest, Long userId) {
        Integer payType = createOrderRequest.getPayType();
        Long storeId = orderConfirmResultVO.getOrderPrescriptionDetailVOList().get(0).getStoreId();
        if (PayTypeEnum.PAY_ZFB_AL_YB.getCode().equals(createOrderRequest.getPayType()) && !orderConfirmResultVO.getOrderPostageDetailVO().getTotalSupplierPostageAmount().equals(BigDecimal.ZERO)) {
            //医保支付免邮费
            for (OrderPostageDetailVO.SupplierPostageDetail supplierPostageDetail : orderConfirmResultVO.getOrderPostageDetailVO().getSupplierPostageDetailList()) {
                supplierPostageDetail.setSupplierPostageAmount(BigDecimal.ZERO);
            }
        }
        return SubmitOrderDTO.builder()
                .userId(userId)
                .payType(payType)
                .storeId(storeId)
                .productTotalAmount(orderConfirmResultVO.getProductTotalAmount().intValue())
                .deliveryAmount(orderConfirmResultVO.getOrderPostageDetailVO().getTotalSupplierPostageAmount().intValue())
                .payTotalAmount(orderConfirmResultVO.getPayTotalAmount().intValue())
                .remark(null)
                .orderConfirmResultVO(orderConfirmResultVO)
                .build();
    }

    /**
     * 支付方式判断
     *
     * @param orderConfirmResultVO 结算信息
     * @param orderConfirmReq      结算请求参数
     * @param userId               患者ID
     * @param checkSplitOrder      判断拆单需要等到拆单后
     */
    @Override
    public void checkAllowPayMethod(OrderConfirmResultVO orderConfirmResultVO, OrderConfirmReq orderConfirmReq, Long userId, Boolean checkSplitOrder) {
        orderConfirmResultVO.setPayType(orderConfirmReq.getOrderSourceType());
        if (!hisPaySwitch) {
            log.info("当前系统医保支付开关未开启");
            return;
        }
        //支付宝小程序
        if (Objects.isNull(orderConfirmReq.getOrderSourceType()) || !orderConfirmReq.getOrderSourceType().equals(PayTypeEnum.PAY_ZFB_AL.getCode())) {
            log.info("当前订单订单确认提交方式不是支付宝小程序,不满足医保支付条件");
            return;
        }
        //订单所有处方医生的医保编码确认
        Set<Long> doctorIds = orderConfirmResultVO.getOrderPrescriptionDetailVOList().stream().map(OrderPrescriptionDetailVO::getDoctorId).collect(Collectors.toSet());
        for (Long doctorId : doctorIds) {
            boolean docketCheck = doctorFeignClient.isBindMedicalCode(doctorId).getData();
            if (!docketCheck) {
                log.info("当前订单所属医生的国家医保编码未录入,不满足医保支付条件,医生id为：{}", doctorId);
                return;
            }
        }
        //订单仅有西药,且整个处方中的药都可进医保
        List<OrderPrescriptionDetailVO> nonWesternOrderPrescriptionDetailVOList = orderConfirmResultVO.getOrderPrescriptionDetailVOList().stream().filter(s -> !PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode().equals(s.getRecommendType())).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(nonWesternOrderPrescriptionDetailVOList)) {
            log.info("当前订单中包含中药或健康用品,目前不满足医保支付条件");
            return;
        }
        //存在拆单时，不满足医保支付
        if (checkSplitOrder && orderConfirmResultVO.getSupplierOrderInfoList().size() > 1) {
            log.info("当前订单存在拆单,目前不满足医保支付条件");
            return;
        }
        //订单中的sku未在his系统中关联，则不支持医保支付
        Set<String> skuCodes = Sets.newHashSet();
        orderConfirmResultVO.getOrderPrescriptionDetailVOList().forEach(s -> skuCodes.addAll(s.getSkuDetailDTOList().stream().map(OrderPrescriptionDetailVO.OrderSkuDetailInfo::getSkuCode).collect(Collectors.toSet())));
        Boolean skuAssociationHis = hisRemoteApiPlusService.checkWesternAllowHisPay(skuCodes);
        if (!skuAssociationHis) {
            log.info("当前订单存在商品未在His系统关联,目前不满足医保支付条件");
            return;
        }
        //患者未实名认证
        Result<List<SimplePatientVO>> patientResult = ucUserFacade.ucId2Patient(userId);
        if (Objects.isNull(patientResult) || CollectionUtil.isEmpty(patientResult.getData())) {
            throw new BusinessException("获取患者信息失败!");
        }
        SimplePatientVO latestPatient = PatientUtil.getLatestPatient(patientResult.getData());
        PatientBO patientBO = iPatientFeignClient.getBaseInfo(latestPatient.getPatientId());
        if (!PatientBO.PATIENT_CERTIFICATION_Y.equals(patientBO.getStatus())) {
            orderConfirmResultVO.setHisPayErrorMsg(hisPayPatientErrorMsg);
            log.info("当前患者未实名认证,目前不满足医保支付条件");
            return;
        }
        //医保仅支持单处方结算
        if (orderConfirmResultVO.getOrderPrescriptionDetailVOList().size() > 1) {
            orderConfirmResultVO.setHisPayErrorMsg(hisPayCartErrorMsg);
            return;
        }
        orderConfirmResultVO.setHisPayFlag(Boolean.TRUE);
        orderConfirmResultVO.setHisPayTip(hisPayTip);
    }

    /**
     * 将购物车信息转成处方sku详细信息
     *
     * @param cartPrescriptionDTO 购物车处方信息
     * @param orderSkuInfoVO      实时sku详情信息
     * @return
     */
    @Override
    public void convertCartItemToDetailDTO(OrderConfirmResultVO orderConfirmResultVO, CartPrescriptionDTO cartPrescriptionDTO, OrderSkuInfoVO orderSkuInfoVO) {
        List<OrderPrescriptionDetailVO> orderPrescriptionDetailVOList = Lists.newArrayList();
        List<TreatmentPlanInfoVO> treatmentPlanInfoVOList = cartPrescriptionDTO.getTreatmentPlanInfoVOList();
        Map<Long, CommonPolicyInfoResponse> agreementPolicyMap = cartPrescriptionDTO.getAgreementPolicyMap();
        Map<String, List<OrderSkuInfoExtendVO>> orderSkuInfoExtendVOMap = orderSkuInfoVO.getOrderSkuInfoExtendVOList().stream().collect(Collectors.groupingBy(OrderSkuInfoExtendVO::getSerialNumber));
        Map<Long, List<OrderSkuInfoExtendVO>> virtualSkuInfoExtendVOMap = orderSkuInfoVO.getVirtualSkuInfoExtendVOList().stream().collect(Collectors.groupingBy(OrderSkuInfoExtendVO::getRecommendId));
        //Map<String, SkuPolicyDetailVO> skuPolicyDetailVOMap = Optional.ofNullable(orderSkuInfoVO.getSkuPolicyDetailVOList()).orElse(Lists.newArrayList()).stream().collect(Collectors.toMap(SkuPolicyDetailVO::getSkuCode, Function.identity()));
        Map<Long, List<VirtualGoodsInfo>> recommendIdAndVirtualGoodsInfoMap = Maps.newHashMap();
        Map<Long, Map<String, DoctorTeamPolicyInfoResponse>> doctorTeamolicyInfos = Optional.ofNullable(cartPrescriptionDTO.getDoctorTeamolicyInfos()).orElse(Maps.newHashMap());
        if (CollectionUtil.isNotEmpty(cartPrescriptionDTO.getVirtualGoodsInfoList())) {
            recommendIdAndVirtualGoodsInfoMap.putAll(cartPrescriptionDTO.getVirtualGoodsInfoList().stream().collect(Collectors.groupingBy(VirtualGoodsInfo::getRecommendId)));
        }
        Map<Long, DoctorVO> doctorInfoVOMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(agreementPolicyMap)) {
            doctorInfoVOMap.putAll(Optional.ofNullable(doctorFacade.selectByUcUserIds(agreementPolicyMap.values().stream().map(s -> Long.valueOf(s.getOwnerId())).collect(Collectors.toList())).getData())
                    .orElse(Lists.newArrayList()).stream().collect(Collectors.toMap(DoctorVO::getUcUserId, dto -> dto, (v1, v2) -> v1)));
        }
        Map<Long, Long> businessIdAndCartIdMap = cartPrescriptionDTO.getBusinessIdAndCartIdMap();
        for (TreatmentPlanInfoVO treatmentPlanInfoVO : treatmentPlanInfoVOList) {
            for (TreatmentPlanInfoVO.PrescriptionDetailVO mallPrescriptionInfoVO : treatmentPlanInfoVO.getPrescriptionDetailList()) {
                Long cartItemId = businessIdAndCartIdMap.get(mallPrescriptionInfoVO.getPrescriptionId());
                List<OrderPrescriptionDetailVO.OrderSkuDetailInfo> skuDetailDTOList = Lists.newArrayList();
                List<OrderPrescriptionDetailVO.OrderSkuDetailInfo> virtualGoodsInfoList = Lists.newArrayList();
                OrderPrescriptionDetailVO orderPrescriptionDetailVO = OrderPrescriptionDetailVO.builder()
                        .cartItemId(cartItemId)
                        .recommendId(mallPrescriptionInfoVO.getPrescriptionId())
                        .serialNumber(treatmentPlanInfoVO.getSerialNumber())
                        .recommendSerialNumber(mallPrescriptionInfoVO.getSerialNumber())
                        .recommendType(mallPrescriptionInfoVO.getPrescriptionType())
                        .dosageType(mallPrescriptionInfoVO.getDosageType())
                        .doctorId(treatmentPlanInfoVO.getDoctorId())
                        .ucDoctorId(treatmentPlanInfoVO.getUcDoctorId())
                        .patientId(treatmentPlanInfoVO.getPatientId())
                        .ucPatientId(treatmentPlanInfoVO.getUcPatientId())
                        .agencyId(treatmentPlanInfoVO.getAgencyId().longValue())
                        .storeId(cartPrescriptionDTO.getStoreId())
                        .skuDetailDTOList(skuDetailDTOList)
                        .virtualGoodsInfoList(Lists.newArrayList())
                        .build();
                if (PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(mallPrescriptionInfoVO.getPrescriptionType())) {
                    TreatmentPlanInfoVO.PrescriptionRecommendInfoVO recommendInfoVO = mallPrescriptionInfoVO.getPrescriptionRecommendInfoList().iterator().next();
                    orderPrescriptionDetailVO.setPrescriptionSn(recommendInfoVO.getBusinessCode());
                    orderPrescriptionDetailVO.setPrescriptionName(recommendInfoVO.getBusinessName());
                    orderPrescriptionDetailVO.setQuantity(recommendInfoVO.getQuantity().intValue());
                    orderPrescriptionDetailVO.setPolicyId(recommendInfoVO.getPolicyId());
                    orderPrescriptionDetailVO.setPolicyValueInfo(recommendInfoVO.getPolicyValueInfo());
                    orderPrescriptionDetailVO.setPolicyExtendInfo(recommendInfoVO.getPolicyExtendInfo());
                    //orderPrescriptionDetailVO.setSkuPolicyDetailVO(skuPolicyDetailVOMap.get(recommendInfoVO.getBusinessCode()));
                    //政策费用信息
                    TreatmentPlanInfoVO.SaleFeeInfo feeInfo = recommendInfoVO.getSaleFeeInfo();
                    Long totalFinalPrice = feeInfo.getMedicineFee().add(feeInfo.getPolicyFee()).add(feeInfo.getServiceRoundOffFee()).subtract(Optional.ofNullable(feeInfo.getPolicyPreferentialFee()).orElse(BigDecimal.ZERO)).add(feeInfo.getDoctorSelfSetFee()).setScale(0, RoundingMode.HALF_UP).longValue();
                    Long finalPrice = BigDecimal.valueOf(totalFinalPrice).divide(recommendInfoVO.getQuantity(), RoundingMode.HALF_UP).longValue();
                    orderPrescriptionDetailVO.setAgreementOriginalPrice(feeInfo.getStoreLatestPrice().longValue());
                    orderPrescriptionDetailVO.setAgreementPrice(finalPrice);
                    orderPrescriptionDetailVO.setAgreementMedicineFee(feeInfo.getSingleMedicineFee().longValue());
                    orderPrescriptionDetailVO.setAgreementOriginalTotalPrice(feeInfo.getStoreLatestPrice().longValue() * recommendInfoVO.getQuantity().intValue());
                    orderPrescriptionDetailVO.setAgreementTotalPrice(totalFinalPrice);
                    OrderPrescriptionDetailVO.SaleFeeInfo saleFeeInfo = BeanUtil.copyProperties(feeInfo, OrderPrescriptionDetailVO.SaleFeeInfo.class);
                    Map<String, DoctorTeamPolicyInfoResponse> stringDoctorTeamPolicyInfoResponseMap = doctorTeamolicyInfos.get(treatmentPlanInfoVO.getUcDoctorId());
                    if (CollectionUtil.isNotEmpty(stringDoctorTeamPolicyInfoResponseMap)) {
                        DoctorTeamPolicyInfoResponse doctorTeamPolicyInfoResponse = stringDoctorTeamPolicyInfoResponseMap.get(orderPrescriptionDetailVO.getPrescriptionSn());
                        saleFeeInfo.setDoctorTeamId(doctorTeamPolicyInfoResponse.getDoctorTeamId());
                        saleFeeInfo.setPolicyInfoOwnerIds(doctorTeamPolicyInfoResponse.getFinalPolicyInfoOwnerIds());
                    }
                    Map<String, List<Integer>> policyOwnerMap = JSONObject.parseObject(recommendInfoVO.getPolicyValueInfo(), Map.class);
                    if (CollectionUtil.isNotEmpty(policyOwnerMap) && CollectionUtil.isNotEmpty(policyOwnerMap.get("1"))) {
                        CommonPolicyInfoResponse commonPolicyInfoResponse = agreementPolicyMap.get(policyOwnerMap.get("1").iterator().next().longValue());
                        Long ownerId = Long.valueOf(commonPolicyInfoResponse.getOwnerId());
                        orderPrescriptionDetailVO.setAgreementType(ownerId == 0 ? 1 : 2);
                        DoctorVO doctorInfoVO = doctorInfoVOMap.get(ownerId);
                        orderPrescriptionDetailVO.setAgreementProprietor(Objects.nonNull(doctorInfoVO) ? doctorInfoVO.getId() : null);
                    }
                    orderPrescriptionDetailVO.setSaleFeeInfo(saleFeeInfo);
                } else if (PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode().equals(mallPrescriptionInfoVO.getPrescriptionType())) {
                    TreatmentPlanInfoVO.PrescriptionRecommendInfoVO recommendInfoVO = mallPrescriptionInfoVO.getPrescriptionRecommendInfoList().iterator().next();
                    orderPrescriptionDetailVO.setQuantity(recommendInfoVO.getQuantity().intValue());
                }
                List<OrderSkuInfoExtendVO> orderSkuInfoExtendVOS = orderSkuInfoExtendVOMap.get(mallPrescriptionInfoVO.getSerialNumber());
                for (OrderSkuInfoExtendVO orderSkuInfoExtendVO : orderSkuInfoExtendVOS) {
                    buildOrderSkuDetailDTO(skuDetailDTOList, orderSkuInfoExtendVO, doctorTeamolicyInfos, treatmentPlanInfoVO.getUcDoctorId());
                }
                if (Objects.nonNull(recommendIdAndVirtualGoodsInfoMap.get(mallPrescriptionInfoVO.getPrescriptionId()))) {
                    Map<String, OrderSkuInfoExtendVO> virtualSkuInfoMap = virtualSkuInfoExtendVOMap.get(mallPrescriptionInfoVO.getPrescriptionId()).stream().collect(Collectors.toMap(OrderSkuInfoExtendVO::getSkuCode, Function.identity()));
                    for (VirtualGoodsInfo virtualGoodsInfo : recommendIdAndVirtualGoodsInfoMap.get(mallPrescriptionInfoVO.getPrescriptionId())) {
                        OrderSkuInfoExtendVO orderSkuInfoExtendVO = virtualSkuInfoMap.get(virtualGoodsInfo.getSkuCode());
                        buildVirtualGoodsInfo(virtualGoodsInfoList, orderSkuInfoExtendVO, virtualGoodsInfo);
                    }
                    orderPrescriptionDetailVO.setVirtualGoodsInfoList(virtualGoodsInfoList);
                }
                orderPrescriptionDetailVOList.add(orderPrescriptionDetailVO);
            }
        }
        orderConfirmResultVO.setOrderPrescriptionDetailVOList(orderPrescriptionDetailVOList);
        log.info("invoke IOrderCoreFacadeImpl.convertCartItemToDetailDTO,orderConfirmResultVO:{}", JSONObject.toJSONString(orderConfirmResultVO));
    }

    /**
     * 组装处方包含虚拟商品明细
     *
     * @param virtualGoodsInfoList
     * @param orderSkuInfoExtendVO
     * @param virtualGoodsInfo
     */
    private void buildVirtualGoodsInfo(List<OrderPrescriptionDetailVO.OrderSkuDetailInfo> virtualGoodsInfoList, OrderSkuInfoExtendVO orderSkuInfoExtendVO, VirtualGoodsInfo virtualGoodsInfo) {
        Long totalPrice = orderSkuInfoExtendVO.getFinalPrice() * virtualGoodsInfo.getQuantity();
        OrderPrescriptionDetailVO.OrderSkuDetailInfo orderSkuDetailDTO = OrderPrescriptionDetailVO.OrderSkuDetailInfo.builder()
                .skuId(orderSkuInfoExtendVO.getSkuId())
                .skuCode(orderSkuInfoExtendVO.getSkuCode())
                .specCode(orderSkuInfoExtendVO.getSpuCode())
                .skuName(orderSkuInfoExtendVO.getSkuName())
                .quantity(virtualGoodsInfo.getQuantity())
                .productType(orderSkuInfoExtendVO.getSkuType())
                .medicineId(orderSkuInfoExtendVO.getMedicineId())
                .medicineName(orderSkuInfoExtendVO.getMedicineName())
                .storeLatestPrice(orderSkuInfoExtendVO.getStoreLatestPrice())
                .productPreferentialPrice(orderSkuInfoExtendVO.getProductPreferentialPrice())
                .medicineFee(orderSkuInfoExtendVO.getMedicineFee())
                .finalPrice(orderSkuInfoExtendVO.getFinalPrice())
                .packageFlag(orderSkuInfoExtendVO.getPackageFlag())
                .skuCanStockList(Lists.newArrayList())
                .totalFinalPrice(totalPrice)
                .totalStoreLatestPrice(totalPrice)
                .skuStatus(orderSkuInfoExtendVO.getSkuStatus())
                .specName(orderSkuInfoExtendVO.getSpecName())
                .backstageCategoryId(orderSkuInfoExtendVO.getBackstageCategoryId())
                .stockLackFlag(orderSkuInfoExtendVO.getStockLackFlag())
                .existFlag(orderSkuInfoExtendVO.getExistFlag())
                .supplierInfo(orderSkuInfoExtendVO.getSupplierInfo())
                .build();
        virtualGoodsInfoList.add(orderSkuDetailDTO);
    }

    /**
     * 组装处方商品明细
     *
     * @param skuDetailDTOList
     * @param orderSkuInfoExtendVO
     */
    private void buildOrderSkuDetailDTO(List<OrderPrescriptionDetailVO.OrderSkuDetailInfo> skuDetailDTOList, OrderSkuInfoExtendVO orderSkuInfoExtendVO, Map<Long, Map<String, DoctorTeamPolicyInfoResponse>> doctorTeamolicyInfos, Long ucDoctorId) {
        List<OrderPrescriptionDetailVO.SkuInventoryInfo> skuInventoryInfoList = Lists.newArrayList();
        OrderPrescriptionDetailVO.SkuActivityInfo skuActivityInfo = null;
        if (CollectionUtil.isNotEmpty(orderSkuInfoExtendVO.getStockInfoVOList())) {
            skuInventoryInfoList = BeanUtil.copyToList(orderSkuInfoExtendVO.getStockInfoVOList(), OrderPrescriptionDetailVO.SkuInventoryInfo.class);
        }
        if (Objects.nonNull(orderSkuInfoExtendVO.getSkuActivityInfo())) {
            skuActivityInfo = BeanUtil.copyProperties(orderSkuInfoExtendVO.getSkuActivityInfo(), OrderPrescriptionDetailVO.SkuActivityInfo.class);
        }
        List<OrderPrescriptionDetailVO.SkuLabelInfo> skuLabelInfoList = Lists.newArrayList();
        if (CollectionUtil.isNotEmpty(orderSkuInfoExtendVO.getSkuLabelInfoList())) {
            skuLabelInfoList = BeanUtil.copyToList(orderSkuInfoExtendVO.getSkuLabelInfoList(), OrderPrescriptionDetailVO.SkuLabelInfo.class);
        }
        List<OrderPrescriptionDetailVO.SkuIncentivePolicyInfo> skuIncentivePolicyInfoList = Lists.newArrayList();
        if (CollectionUtil.isNotEmpty(orderSkuInfoExtendVO.getSkuIncentivePolicyInfoList())) {
            skuIncentivePolicyInfoList = BeanUtil.copyToList(orderSkuInfoExtendVO.getSkuIncentivePolicyInfoList(), OrderPrescriptionDetailVO.SkuIncentivePolicyInfo.class);
            for (OrderPrescriptionDetailVO.SkuIncentivePolicyInfo skuIncentivePolicyInfo : skuIncentivePolicyInfoList) {
                if (CollectionUtil.isNotEmpty(doctorTeamolicyInfos.get(ucDoctorId))) {
                    DoctorTeamPolicyInfoResponse doctorTeamPolicyInfoResponse = doctorTeamolicyInfos.get(ucDoctorId).get(orderSkuInfoExtendVO.getSkuCode());
                    skuIncentivePolicyInfo.getSaleFeeInfo().setDoctorTeamId(doctorTeamPolicyInfoResponse.getDoctorTeamId());
                    skuIncentivePolicyInfo.getSaleFeeInfo().setPolicyInfoOwnerIds(doctorTeamPolicyInfoResponse.getFinalPolicyInfoOwnerIds());
                }
            }
        }
        OrderPrescriptionDetailVO.OrderSkuDetailInfo orderSkuDetailDTO = OrderPrescriptionDetailVO.OrderSkuDetailInfo.builder()
                .skuId(orderSkuInfoExtendVO.getSkuId())
                .skuCode(orderSkuInfoExtendVO.getSkuCode())
                .specCode(orderSkuInfoExtendVO.getSpuCode())
                .skuName(orderSkuInfoExtendVO.getSkuName())
                .quantity(orderSkuInfoExtendVO.getQuantity())
                .productType(orderSkuInfoExtendVO.getSkuType())
                .medicineId(orderSkuInfoExtendVO.getMedicineId())
                .medicineName(orderSkuInfoExtendVO.getMedicineName())
                .packageFlag(orderSkuInfoExtendVO.getPackageFlag())
                .storeLatestPrice(orderSkuInfoExtendVO.getStoreLatestPrice())
                .productPreferentialPrice(orderSkuInfoExtendVO.getProductPreferentialPrice())
                .medicineFee(orderSkuInfoExtendVO.getMedicineFee())
                .finalPrice(orderSkuInfoExtendVO.getFinalPrice())
                .totalFinalPrice(orderSkuInfoExtendVO.getTotalFinalPrice())
                .totalStoreLatestPrice(orderSkuInfoExtendVO.getTotalStoreLatestPrice())
                .skuStatus(orderSkuInfoExtendVO.getSkuStatus())
                .skuCanStockList(skuInventoryInfoList)
                .skuIncentivePolicyInfoList(skuIncentivePolicyInfoList)
                .skuActivityInfo(skuActivityInfo)
                .imageUrlList(orderSkuInfoExtendVO.getImageUrlList())
                .skuLabelInfoList(skuLabelInfoList)
                .rx(orderSkuInfoExtendVO.getRx())
                .specName(orderSkuInfoExtendVO.getSpecName())
                .backstageCategoryId(orderSkuInfoExtendVO.getBackstageCategoryId())
                .stockLackFlag(orderSkuInfoExtendVO.getStockLackFlag())
                .existFlag(orderSkuInfoExtendVO.getExistFlag())
                .build();
        skuDetailDTOList.add(orderSkuDetailDTO);
    }

    /**
     * 处方拆单
     *
     * @param orderConfirmResultVO 结算信息
     * @param orderConfirmResultVO storeSkuInfoPair sku实时详情｜供应商配送优先级｜订单处方关联的sku信息
     * @return
     */
    @Override
    public void executeSplitOrder(OrderConfirmResultVO orderConfirmResultVO, OrderSkuInfoVO orderSkuInfoVO) {
        List<OrderPrescriptionDetailVO> chineseOrderPrescriptionDetailVOList = orderConfirmResultVO.getOrderPrescriptionDetailVOList().stream().filter(s -> PrescriptionTypeEnum.checkChinesePrescriptionType(s.getRecommendType())).collect(Collectors.toList());
        List<OrderPrescriptionDetailVO> medicineOrderPrescriptionDetailVOList = orderConfirmResultVO.getOrderPrescriptionDetailVOList().stream().filter(s -> !PrescriptionTypeEnum.checkChinesePrescriptionType(s.getRecommendType())).collect(Collectors.toList());
        //店铺供应商优先级顺序
        List<Long> storeDeliveryInfoList = orderSkuInfoVO.getStoreDeliveryInfoList();
        //拆单详情
        List<SupplierOrderInfo> supplierOrderInfoList = Lists.newArrayList();
        //订单异常信息(中药: 处方ID:处方ID  西药: 处方ID:skucode)
        Map<String, OrderAbnormalSkuInfo> orderAbnormalSkuInfoMap = Maps.newHashMap();
        //虚拟商品拆单
        splitVirtualOrder(orderConfirmResultVO, supplierOrderInfoList);
        /**
         * 全局sku库存信息：k:skuId-SupplierId V:已购买的数量
         * 避免多个处方中相同的sku分配到同一供应商,因而造成供应商sku库存不足
         */
        HashMap<String, Integer> skuAndSupplierIdAndConsumeQuantityMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(chineseOrderPrescriptionDetailVOList)) {
            /**
             * 中药拆单:一个处方一单
             */
            for (OrderPrescriptionDetailVO orderPrescriptionDetailVO : chineseOrderPrescriptionDetailVOList) {
                Pair<List<SupplierOrderInfo.SupplierSkuInfo>, Long> pair = splitChineseOrder(storeDeliveryInfoList, orderPrescriptionDetailVO, skuAndSupplierIdAndConsumeQuantityMap, orderAbnormalSkuInfoMap);
                if (Objects.isNull(pair)) {
                    //订单异常
                    continue;
                }
                List<SupplierOrderInfo.SupplierSkuInfo> supplierSkuInfoList = pair.getLeft();
                Pair<BigDecimal, BigDecimal> pricePair = null;
                if (PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(orderPrescriptionDetailVO.getRecommendType())) {
                    pricePair = Pair.of(BigDecimal.valueOf(orderPrescriptionDetailVO.getAgreementTotalPrice()), BigDecimal.valueOf(orderPrescriptionDetailVO.getAgreementTotalPrice()));
                } else {
                    pricePair = calTotalPrice(supplierSkuInfoList);
                }
                //各供应商子订单
                SupplierOrderInfo supplierOrderInfo = SupplierOrderInfo.builder()
                        .supplierId(pair.getRight())
                        .recommendIdSet(Sets.newHashSet(orderPrescriptionDetailVO.getRecommendId()))
                        .recommendType(orderPrescriptionDetailVO.getRecommendType())
                        .prescriptionSn(orderPrescriptionDetailVO.getPrescriptionSn())
                        .prescriptionName(orderPrescriptionDetailVO.getPrescriptionName())
                        .dosageType(orderPrescriptionDetailVO.getDosageType())
                        .supplierSkuInfoList(supplierSkuInfoList)
                        .storeLatestPrice(pricePair.getLeft())
                        .totalFinalPrice(pricePair.getRight())
                        .build();
                supplierOrderInfoList.add(supplierOrderInfo);
            }
        }
        if (CollectionUtil.isNotEmpty(medicineOrderPrescriptionDetailVOList)) {
            /**
             * 西药拆单:先根据医生ID,再根据处方类型
             */
            Map<Long, List<OrderPrescriptionDetailVO>> doctorIdAndCreateOrderRecommendDetailDTOMap = medicineOrderPrescriptionDetailVOList.stream().collect(Collectors.groupingBy(OrderPrescriptionDetailVO::getUcDoctorId));
            doctorIdAndCreateOrderRecommendDetailDTOMap.forEach((ucDoctorId, createOrderRecommendDetailDTOList) -> {
                Map<Integer, List<OrderPrescriptionDetailVO>> recommendTypeAndCreateOrderRecommendDetailDTOMap = createOrderRecommendDetailDTOList.stream().collect(Collectors.groupingBy(OrderPrescriptionDetailVO::getRecommendType));
                recommendTypeAndCreateOrderRecommendDetailDTOMap.forEach((recommendType, createOrderRecommendDetailDTOs) -> {
                    //子订单商品信息(西药+健康药品)
                    List<SupplierOrderInfo.SupplierSkuInfo> supplierSkuInfoList = Lists.newArrayList();
                    for (OrderPrescriptionDetailVO orderPrescriptionDetailVO : createOrderRecommendDetailDTOs) {
                        for (OrderPrescriptionDetailVO.OrderSkuDetailInfo orderSkuDetailInfo : orderPrescriptionDetailVO.getSkuDetailDTOList()) {
                            //拆单+商品信息校验
                            splitMedicineOrder(supplierSkuInfoList, orderPrescriptionDetailVO, storeDeliveryInfoList, skuAndSupplierIdAndConsumeQuantityMap, orderSkuDetailInfo, orderAbnormalSkuInfoMap);
                        }
                    }
                    Map<Long, List<SupplierOrderInfo.SupplierSkuInfo>> supplierIdAndSupplierSkuInfosMap = supplierSkuInfoList.stream().collect(Collectors.groupingBy(SupplierOrderInfo.SupplierSkuInfo::getSupplierId));
                    supplierIdAndSupplierSkuInfosMap.forEach((supplierId, supplierSkuInfos) -> {
                        Pair<BigDecimal, BigDecimal> pricePair = calTotalPrice(supplierSkuInfos);
                        //各供应商子订单
                        SupplierOrderInfo supplierOrderInfo = SupplierOrderInfo.builder()
                                .supplierId(supplierId)
                                .recommendIdSet(supplierSkuInfos.stream().map(SupplierOrderInfo.SupplierSkuInfo::getRecommendId).collect(Collectors.toSet()))
                                .recommendType(recommendType)
                                .supplierSkuInfoList(supplierSkuInfos)
                                .storeLatestPrice(pricePair.getLeft())
                                .totalFinalPrice(pricePair.getRight())
                                .build();
                        supplierOrderInfoList.add(supplierOrderInfo);
                    });
                });
            });
        }
        orderConfirmResultVO.setSupplierOrderInfoList(supplierOrderInfoList);
        orderConfirmResultVO.setOrderAbnormalSkuInfoList(Lists.newArrayList(orderAbnormalSkuInfoMap.values()));
        orderConfirmResultVO.setCanSubmitOrder(CollectionUtil.isEmpty(orderAbnormalSkuInfoMap));
    }

    /**
     * 计算订单总价格
     *
     * @param supplierSkuInfos
     * @return
     */
    private Pair<BigDecimal, BigDecimal> calTotalPrice(List<SupplierOrderInfo.SupplierSkuInfo> supplierSkuInfos) {
        BigDecimal totalFinalPrice = BigDecimal.valueOf(supplierSkuInfos.stream().mapToLong(SupplierOrderInfo.SupplierSkuInfo::getTotalFinalPrice).sum());
        BigDecimal storeLatestPrice = BigDecimal.valueOf(supplierSkuInfos.stream().mapToLong(SupplierOrderInfo.SupplierSkuInfo::getTotalStoreLatestPrice).sum());
        //限制sku的购买价格必须大于1分
        storeLatestPrice = storeLatestPrice.compareTo(new BigDecimal(1L)) < 0 ? new BigDecimal(1L) : storeLatestPrice;
        totalFinalPrice = totalFinalPrice.compareTo(new BigDecimal(1L)) < 0 ? new BigDecimal(1L) : totalFinalPrice;
        return Pair.of(storeLatestPrice, totalFinalPrice);
    }

    /**
     * 虚拟商品拆单
     *
     * @param orderConfirmResultVO
     * @param supplierOrderInfoList
     */
    private void splitVirtualOrder(OrderConfirmResultVO orderConfirmResultVO, List<SupplierOrderInfo> supplierOrderInfoList) {
        HashMap<Long, List<SupplierOrderInfo.SupplierSkuInfo>> virtualSupplierSkuInfoMap = Maps.newHashMap();
        for (OrderPrescriptionDetailVO orderPrescriptionDetailVO : orderConfirmResultVO.getOrderPrescriptionDetailVOList()) {
            if (CollectionUtil.isEmpty(orderPrescriptionDetailVO.getVirtualGoodsInfoList())) {
                continue;
            }
            for (OrderPrescriptionDetailVO.OrderSkuDetailInfo orderSkuDetailInfo : orderPrescriptionDetailVO.getVirtualGoodsInfoList()) {
                Long supplierId = orderSkuDetailInfo.getSupplierInfo().iterator().next();
                List<SupplierOrderInfo.SupplierSkuInfo> supplierSkuInfoList = virtualSupplierSkuInfoMap.getOrDefault(supplierId, Lists.newArrayList());
                SupplierOrderInfo.SupplierSkuInfo virtualSupplierSkuInfo = SupplierOrderInfo.SupplierSkuInfo.builder()
                        .supplierId(supplierId)
                        .recommendId(orderPrescriptionDetailVO.getRecommendId())
                        .skuId(orderSkuDetailInfo.getSkuId())
                        .skuCode(orderSkuDetailInfo.getSkuCode())
                        .productType(orderSkuDetailInfo.getProductType())
                        .skuName(orderSkuDetailInfo.getSkuName())
                        .packageFlag(orderSkuDetailInfo.getPackageFlag())
                        .storeLatestPrice(orderSkuDetailInfo.getStoreLatestPrice())
                        .finalPrice(orderSkuDetailInfo.getFinalPrice())
                        .totalFinalPrice(orderSkuDetailInfo.getTotalFinalPrice())
                        .totalStoreLatestPrice(orderSkuDetailInfo.getTotalStoreLatestPrice())
                        .quantity(orderSkuDetailInfo.getQuantity())
                        .build();
                supplierSkuInfoList.add(virtualSupplierSkuInfo);
                virtualSupplierSkuInfoMap.put(supplierId, supplierSkuInfoList);
            }
        }
        virtualSupplierSkuInfoMap.forEach((supplierId, supplierSkuInfoList) -> {
            Pair<BigDecimal, BigDecimal> pricePair = calTotalPrice(supplierSkuInfoList);
            SupplierOrderInfo virtualSupplierOrderInfo = SupplierOrderInfo.builder()
                    .supplierId(supplierId)
                    .recommendIdSet(supplierSkuInfoList.stream().map(SupplierOrderInfo.SupplierSkuInfo::getRecommendId).collect(Collectors.toSet()))
                    .recommendType(PrescriptionTypeEnum.CONSULT_FEE_TYPE.getCode())
                    .supplierSkuInfoList(supplierSkuInfoList)
                    .storeLatestPrice(pricePair.getLeft())
                    .totalFinalPrice(pricePair.getRight())
                    .build();
            supplierOrderInfoList.add(virtualSupplierOrderInfo);
        });
    }

    /**
     * 构建中药订单异常信息
     *
     * @param orderPrescriptionDetailVO
     * @param orderAbnormalSkuInfoMap
     */
    private void buildChineseOrderAbnormalSkuInfo(OrderPrescriptionDetailVO orderPrescriptionDetailVO, OrderPrescriptionDetailVO.OrderSkuDetailInfo orderSkuDetail, List<OrderPrescriptionDetailVO.OrderSkuDetailInfo> skuDetailDTOList, Map<String, OrderAbnormalSkuInfo> orderAbnormalSkuInfoMap, OrderConfirmErrorType orderConfirmErrorType) {
        String key = orderPrescriptionDetailVO.getRecommendId() + StrUtil.COLON + orderPrescriptionDetailVO.getRecommendId();
        OrderAbnormalSkuInfo orderAbnormalSkuInfo = orderAbnormalSkuInfoMap.get(key);
        OrderAbnormalSkuInfo.OrderErrorInfo orderErrorInfo = OrderAbnormalSkuInfo.OrderErrorInfo.builder()
                .errorType(orderConfirmErrorType.getCode())
                .errorName(orderSkuDetail.getSkuName())
                .build();
        if (Objects.isNull(orderAbnormalSkuInfo)) {
            orderAbnormalSkuInfo = OrderAbnormalSkuInfo.builder()
                    .recommendId(orderPrescriptionDetailVO.getRecommendId())
                    .recommendSerialNumber(orderPrescriptionDetailVO.getRecommendSerialNumber())
                    .recommendType(orderPrescriptionDetailVO.getRecommendType())
                    .prescriptionSn(orderPrescriptionDetailVO.getPrescriptionSn())
                    .dosageType(orderPrescriptionDetailVO.getDosageType())
                    .skuName(orderPrescriptionDetailVO.getPrescriptionName())
                    .quantity(orderPrescriptionDetailVO.getQuantity())
                    .orderErrorInfoList(Lists.newArrayList(Lists.newArrayList(orderErrorInfo)))
                    .build();
            if (PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(orderPrescriptionDetailVO.getRecommendType())) {
                orderAbnormalSkuInfo.setFinalPrice(orderPrescriptionDetailVO.getAgreementPrice());
                orderAbnormalSkuInfo.setTotalFinalPrice(orderPrescriptionDetailVO.getAgreementTotalPrice());
            } else {
                BigDecimal finalPrice = BigDecimal.valueOf(skuDetailDTOList.stream().mapToLong(OrderPrescriptionDetailVO.OrderSkuDetailInfo::getFinalPrice).sum());
                BigDecimal totalFinalPrice = BigDecimal.valueOf(skuDetailDTOList.stream().mapToLong(OrderPrescriptionDetailVO.OrderSkuDetailInfo::getTotalFinalPrice).sum());
                orderAbnormalSkuInfo.setFinalPrice(finalPrice.longValue());
                orderAbnormalSkuInfo.setTotalFinalPrice(totalFinalPrice.longValue());
            }
        } else {
            List<OrderAbnormalSkuInfo.OrderErrorInfo> orderErrorInfoList = orderAbnormalSkuInfo.getOrderErrorInfoList();
            orderErrorInfoList.add(orderErrorInfo);
            orderAbnormalSkuInfo.setOrderErrorInfoList(orderErrorInfoList);
        }
        orderAbnormalSkuInfoMap.put(key, orderAbnormalSkuInfo);
    }

    /**
     * 中药拆单
     *
     * @param storeDeliveryInfoList
     * @param orderPrescriptionDetailVO
     * @param skuAndSupplierIdAndConsumeQuantityMap
     * @return
     */
    private Pair<List<SupplierOrderInfo.SupplierSkuInfo>, Long> splitChineseOrder(List<Long> storeDeliveryInfoList, OrderPrescriptionDetailVO orderPrescriptionDetailVO, HashMap<String, Integer> skuAndSupplierIdAndConsumeQuantityMap, Map<String, OrderAbnormalSkuInfo> orderAbnormalSkuInfoMap) {
        List<OrderPrescriptionDetailVO.OrderSkuDetailInfo> skuDetailDTOList = orderPrescriptionDetailVO.getSkuDetailDTOList();
        if (CollectionUtil.isEmpty(storeDeliveryInfoList)) {
            //库存不足(供应商区域禁售)
            List<OrderAbnormalSkuInfo.OrderErrorInfo> orderErrorInfoList = skuDetailDTOList.stream().map(s -> OrderAbnormalSkuInfo.OrderErrorInfo.builder().errorType(OrderConfirmErrorType.LACK_OF_STOCK.getCode()).errorName(s.getSkuName()).build()).collect(Collectors.toList());
            OrderAbnormalSkuInfo orderAbnormalSkuInfo = OrderAbnormalSkuInfo.builder()
                    .recommendId(orderPrescriptionDetailVO.getRecommendId())
                    .recommendSerialNumber(orderPrescriptionDetailVO.getRecommendSerialNumber())
                    .recommendType(orderPrescriptionDetailVO.getRecommendType())
                    .prescriptionSn(orderPrescriptionDetailVO.getPrescriptionSn())
                    .dosageType(orderPrescriptionDetailVO.getDosageType())
                    .skuName(orderPrescriptionDetailVO.getPrescriptionName())
                    .quantity(orderPrescriptionDetailVO.getQuantity())
                    .orderErrorInfoList(Lists.newArrayList(orderErrorInfoList))
                    .build();
            if (PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(orderPrescriptionDetailVO.getRecommendType())) {
                orderAbnormalSkuInfo.setFinalPrice(orderPrescriptionDetailVO.getAgreementPrice());
                orderAbnormalSkuInfo.setTotalFinalPrice(orderPrescriptionDetailVO.getAgreementTotalPrice());
            } else {
                BigDecimal finalPrice = BigDecimal.valueOf(skuDetailDTOList.stream().mapToLong(OrderPrescriptionDetailVO.OrderSkuDetailInfo::getFinalPrice).sum());
                BigDecimal totalFinalPrice = BigDecimal.valueOf(skuDetailDTOList.stream().mapToLong(OrderPrescriptionDetailVO.OrderSkuDetailInfo::getTotalFinalPrice).sum());
                orderAbnormalSkuInfo.setFinalPrice(finalPrice.longValue());
                orderAbnormalSkuInfo.setTotalFinalPrice(totalFinalPrice.longValue());
            }
            orderAbnormalSkuInfoMap.put(orderPrescriptionDetailVO.getRecommendId() + StrUtil.COLON + orderPrescriptionDetailVO.getRecommendId(), orderAbnormalSkuInfo);
            log.warn("供应商区域禁售");
            return null;
        }
        Boolean flag = Boolean.TRUE;
        Long defaultSupplierId = storeDeliveryInfoList.get(storeDeliveryInfoList.size() - 1);
        HashMap<String, List<Long>> skuCodeAndSupplierIdsMap = Maps.newHashMap();
        for (OrderPrescriptionDetailVO.OrderSkuDetailInfo orderSkuDetailInfo : skuDetailDTOList) {
            List<OrderPrescriptionDetailVO.SkuInventoryInfo> skuCanStockList = orderSkuDetailInfo.getSkuCanStockList();
            if (CollectionUtils.isEmpty(skuCanStockList)) {
                //处方存在sku库存不足，整个处方全部归于优先级最低的供应商下
                flag = Boolean.FALSE;
                break;
            }
            skuCodeAndSupplierIdsMap.put(orderSkuDetailInfo.getSkuCode(), skuCanStockList.stream().map(OrderPrescriptionDetailVO.SkuInventoryInfo::getSupplierId).collect(Collectors.toList()));
        }
        if (flag) {
            loop1:
            for (Long supplierId : storeDeliveryInfoList) {
                loop2:
                for (List<Long> supplierIds : Lists.newArrayList(skuCodeAndSupplierIdsMap.values())) {
                    if (!supplierIds.contains(supplierId)) {
                        //表示该供应商和处方内的sku不完全满足
                        break loop2;
                    } else {
                        defaultSupplierId = supplierId;
                        break loop1;
                    }
                }
            }
        }
        boolean orderErrorflag = Boolean.FALSE;
        List<SupplierOrderInfo.SupplierSkuInfo> supplierSkuInfoList = Lists.newArrayList();
        for (OrderPrescriptionDetailVO.OrderSkuDetailInfo orderSkuDetailInfo : skuDetailDTOList) {
            if (!orderSkuDetailInfo.getExistFlag()) {
                //sku不存在
                buildChineseOrderAbnormalSkuInfo(orderPrescriptionDetailVO, orderSkuDetailInfo, skuDetailDTOList, orderAbnormalSkuInfoMap, OrderConfirmErrorType.SKU_NOT_EXIST);
                orderErrorflag = Boolean.TRUE;
                log.warn("sku不存在,skuCode:{},skuName:{}", orderSkuDetailInfo.getSkuCode(), orderSkuDetailInfo.getSkuName());
                continue;
            }
            if (orderSkuDetailInfo.getStockLackFlag()) {
                //库存不足
                buildChineseOrderAbnormalSkuInfo(orderPrescriptionDetailVO, orderSkuDetailInfo, skuDetailDTOList, orderAbnormalSkuInfoMap, OrderConfirmErrorType.LACK_OF_STOCK);
                log.error("sku库存不足,skuCode:{},skuName:{}", orderSkuDetailInfo.getSkuCode(), orderSkuDetailInfo.getSkuName());
                orderErrorflag = Boolean.TRUE;
                continue;
            }
            if (UpOffEnum.DOWN.getCode().equals(orderSkuDetailInfo.getSkuStatus())) {
                //sku下架
                buildChineseOrderAbnormalSkuInfo(orderPrescriptionDetailVO, orderSkuDetailInfo, skuDetailDTOList, orderAbnormalSkuInfoMap, OrderConfirmErrorType.SKU_DOWN);
                orderErrorflag = Boolean.TRUE;
                log.warn("sku处于下架状态,skuCode:{},skuName:{}", orderSkuDetailInfo.getSkuCode(), orderSkuDetailInfo.getSkuName());
                continue;
            }
            Integer needQuantity = orderSkuDetailInfo.getQuantity();
            Integer consumeQuantity = skuAndSupplierIdAndConsumeQuantityMap.getOrDefault(String.join(StrUtil.DASHED, orderSkuDetailInfo.getSkuId().toString(), defaultSupplierId.toString()), 0);
            Long finalDefaultSupplierId = defaultSupplierId;
            List<OrderPrescriptionDetailVO.SkuInventoryInfo> skuInventoryInfoList = orderSkuDetailInfo.getSkuCanStockList().stream().filter(s -> s.getSupplierId().equals(finalDefaultSupplierId)).collect(Collectors.toList());
            if (CollectionUtil.isEmpty(skuInventoryInfoList) || consumeQuantity + needQuantity > skuInventoryInfoList.get(0).getAvailableQuantity()) {
                //库存不足
                buildChineseOrderAbnormalSkuInfo(orderPrescriptionDetailVO, orderSkuDetailInfo, skuDetailDTOList, orderAbnormalSkuInfoMap, OrderConfirmErrorType.LACK_OF_STOCK);
                orderErrorflag = Boolean.TRUE;
                log.warn("sku库存不足,skuCode:{},skuName:{},needQuantity:{},totalConsumeQuantity:{},hasQuantity:{}", orderSkuDetailInfo.getSkuCode(), orderSkuDetailInfo.getSkuName(), needQuantity, needQuantity + consumeQuantity, CollectionUtil.isEmpty(skuInventoryInfoList) ? null : skuInventoryInfoList.get(0).getAvailableQuantity());
            } else {
                skuAndSupplierIdAndConsumeQuantityMap.put(String.join(StrUtil.DASHED, orderSkuDetailInfo.getSkuId().toString(), defaultSupplierId.toString()), consumeQuantity + needQuantity);
            }
            SupplierOrderInfo.SupplierSkuInfo supplierSkuInfo = SupplierOrderInfo.SupplierSkuInfo.builder()
                    .supplierId(defaultSupplierId)
                    .recommendId(orderPrescriptionDetailVO.getRecommendId())
                    .skuId(orderSkuDetailInfo.getSkuId())
                    .skuCode(orderSkuDetailInfo.getSkuCode())
                    .productType(orderSkuDetailInfo.getProductType())
                    .skuName(orderSkuDetailInfo.getSkuName())
                    .quantity(orderSkuDetailInfo.getQuantity())
                    .storeLatestPrice(orderSkuDetailInfo.getStoreLatestPrice())
                    .finalPrice(orderSkuDetailInfo.getFinalPrice())
                    .packageFlag(orderSkuDetailInfo.getPackageFlag())
                    .totalFinalPrice(orderSkuDetailInfo.getTotalFinalPrice())
                    .totalStoreLatestPrice(orderSkuDetailInfo.getTotalStoreLatestPrice())
                    .build();
            supplierSkuInfoList.add(supplierSkuInfo);
        }
        if (orderErrorflag) {
            return null;
        } else {
            return Pair.of(supplierSkuInfoList, defaultSupplierId);
        }
    }

    /**
     * 西药拆单 + 商品信息校验
     *
     * @param orderPrescriptionDetailVO             处方信息
     * @param storeDeliveryInfoList                 供应商配送优先级
     * @param skuAndSupplierIdAndConsumeQuantityMap 全局sku库存信息：k:skuId-SupplierId V:已购买的数量
     * @return sku结算信息
     */
    private void splitMedicineOrder(List<SupplierOrderInfo.SupplierSkuInfo> supplierSkuInfoList, OrderPrescriptionDetailVO orderPrescriptionDetailVO, List<Long> storeDeliveryInfoList, HashMap<String, Integer> skuAndSupplierIdAndConsumeQuantityMap, OrderPrescriptionDetailVO.OrderSkuDetailInfo orderSkuDetailInfo, Map<String, OrderAbnormalSkuInfo> orderAbnormalSkuInfoMap) {
        if (CollectionUtil.isEmpty(storeDeliveryInfoList) || orderSkuDetailInfo.getStockLackFlag()) {
            //库存不足 + 供应商区域禁售
            buildMedicineOrderAbnormalSkuInfo(orderSkuDetailInfo, orderPrescriptionDetailVO, orderAbnormalSkuInfoMap, OrderConfirmErrorType.LACK_OF_STOCK);
            return;
        }
        if (!orderSkuDetailInfo.getExistFlag()) {
            //sku不存在
            buildMedicineOrderAbnormalSkuInfo(orderSkuDetailInfo, orderPrescriptionDetailVO, orderAbnormalSkuInfoMap, OrderConfirmErrorType.SKU_NOT_EXIST);
            return;
        }
        if (UpOffEnum.DOWN.getCode().equals(orderSkuDetailInfo.getSkuStatus())) {
            //sku下架
            buildMedicineOrderAbnormalSkuInfo(orderSkuDetailInfo, orderPrescriptionDetailVO, orderAbnormalSkuInfoMap, OrderConfirmErrorType.SKU_DOWN);
            return;
        }
        /**
         * 根据优先级遍历,默认为店铺中最低优先级的供应商
         */
        SupplierOrderInfo.SupplierSkuInfo supplierSkuInfo = SupplierOrderInfo.SupplierSkuInfo.builder()
                .supplierId(storeDeliveryInfoList.get(storeDeliveryInfoList.size() - 1))
                .recommendId(orderPrescriptionDetailVO.getRecommendId())
                .skuId(orderSkuDetailInfo.getSkuId())
                .skuCode(orderSkuDetailInfo.getSkuCode())
                .productType(orderSkuDetailInfo.getProductType())
                .skuName(orderSkuDetailInfo.getSkuName())
                .storeLatestPrice(orderSkuDetailInfo.getStoreLatestPrice())
                .finalPrice(orderSkuDetailInfo.getFinalPrice())
                .packageFlag(orderSkuDetailInfo.getPackageFlag())
                .totalFinalPrice(orderSkuDetailInfo.getTotalFinalPrice())
                .totalStoreLatestPrice(orderSkuDetailInfo.getTotalStoreLatestPrice())
                .quantity(orderSkuDetailInfo.getQuantity())
                .rx(orderSkuDetailInfo.getRx())
                .imageUrlList(orderSkuDetailInfo.getImageUrlList())
                .build();
        List<OrderPrescriptionDetailVO.SkuInventoryInfo> skuCanStockList = orderSkuDetailInfo.getSkuCanStockList();
        if (CollectionUtils.isEmpty(skuCanStockList)) {
            buildMedicineOrderAbnormalSkuInfo(orderSkuDetailInfo, orderPrescriptionDetailVO, orderAbnormalSkuInfoMap, OrderConfirmErrorType.LACK_OF_STOCK);
            return;
        }
        OrderPrescriptionDetailVO.SkuInventoryInfo skuInventoryInfo = null;
        for (Long supplierId : storeDeliveryInfoList) {
            List<OrderPrescriptionDetailVO.SkuInventoryInfo> skuCanStockDTOList = skuCanStockList.stream().filter(s -> s.getSupplierId().equals(supplierId)).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(skuCanStockDTOList)) {
                skuInventoryInfo = skuCanStockDTOList.get(0);
                break;
            }
        }
        if (Objects.isNull(skuInventoryInfo)) {
            buildMedicineOrderAbnormalSkuInfo(orderSkuDetailInfo, orderPrescriptionDetailVO, orderAbnormalSkuInfoMap, OrderConfirmErrorType.LACK_OF_STOCK);
            return;
        }
        Integer needQuantity = orderSkuDetailInfo.getQuantity();
        Integer consumeQuantity = skuAndSupplierIdAndConsumeQuantityMap.getOrDefault(String.join(StrUtil.DASHED, orderSkuDetailInfo.getSkuId().toString(), skuInventoryInfo.getSupplierId().toString()), 0);
        if (consumeQuantity + needQuantity > skuInventoryInfo.getAvailableQuantity()) {
            //库存不足
            buildMedicineOrderAbnormalSkuInfo(orderSkuDetailInfo, orderPrescriptionDetailVO, orderAbnormalSkuInfoMap, OrderConfirmErrorType.LACK_OF_STOCK);
            return;
        }
        skuAndSupplierIdAndConsumeQuantityMap.put(String.join(StrUtil.DASHED, orderSkuDetailInfo.getSkuId().toString(), skuInventoryInfo.getSupplierId().toString()), consumeQuantity + needQuantity);
        supplierSkuInfo.setSupplierId(skuInventoryInfo.getSupplierId());
        supplierSkuInfoList.add(supplierSkuInfo);
    }

    /**
     * 构建西药订单异常信息
     *
     * @param orderSkuDetailInfo
     * @param orderPrescriptionDetailVO
     * @param orderConfirmErrorType
     * @return
     */
    private void buildMedicineOrderAbnormalSkuInfo(OrderPrescriptionDetailVO.OrderSkuDetailInfo orderSkuDetailInfo, OrderPrescriptionDetailVO orderPrescriptionDetailVO, Map<String, OrderAbnormalSkuInfo> orderAbnormalSkuInfoMap, OrderConfirmErrorType orderConfirmErrorType) {
        String key = orderPrescriptionDetailVO.getRecommendId() + StrUtil.COLON + orderSkuDetailInfo.getSkuCode();
        OrderAbnormalSkuInfo orderAbnormalSkuInfo = orderAbnormalSkuInfoMap.get(key);
        if (Objects.isNull(orderAbnormalSkuInfo)) {
            OrderAbnormalSkuInfo.OrderErrorInfo orderErrorInfo = OrderAbnormalSkuInfo.OrderErrorInfo.builder()
                    .errorType(orderConfirmErrorType.getCode())
                    .errorName(orderSkuDetailInfo.getSkuName())
                    .build();
            orderAbnormalSkuInfo = OrderAbnormalSkuInfo.builder()
                    .recommendId(orderPrescriptionDetailVO.getRecommendId())
                    .recommendSerialNumber(orderPrescriptionDetailVO.getRecommendSerialNumber())
                    .recommendType(orderPrescriptionDetailVO.getRecommendType())
                    .skuId(orderSkuDetailInfo.getSkuId())
                    .skuCode(orderSkuDetailInfo.getSkuCode())
                    .skuName(orderSkuDetailInfo.getSkuName())
                    .quantity(orderSkuDetailInfo.getQuantity())
                    .imageUrlList(orderSkuDetailInfo.getImageUrlList())
                    .rx(orderSkuDetailInfo.getRx())
                    .packageFlag(orderSkuDetailInfo.getPackageFlag())
                    .finalPrice(orderSkuDetailInfo.getFinalPrice())
                    .totalFinalPrice(orderSkuDetailInfo.getTotalFinalPrice())
                    .orderErrorInfoList(Lists.newArrayList(orderErrorInfo))
                    .build();
        } else {
            OrderAbnormalSkuInfo.OrderErrorInfo orderErrorInfo = OrderAbnormalSkuInfo.OrderErrorInfo.builder()
                    .errorType(orderConfirmErrorType.getCode())
                    .errorName(orderSkuDetailInfo.getSkuName())
                    .build();
            if (CollectionUtil.isNotEmpty(orderAbnormalSkuInfo.getOrderErrorInfoList())) {
                orderAbnormalSkuInfo.getOrderErrorInfoList().add(orderErrorInfo);
            } else {
                orderAbnormalSkuInfo.setOrderErrorInfoList(Lists.newArrayList(orderErrorInfo));
            }
        }
        orderAbnormalSkuInfoMap.put(key, orderAbnormalSkuInfo);
    }

    /**
     * 邮费结算
     * 虚拟订单不计算邮费
     *
     * @param orderConfirmResultVO
     * @param orderSkuInfoVO
     */
    @Override
    public void calcOrderPostage(OrderConfirmResultVO orderConfirmResultVO, OrderSkuInfoVO orderSkuInfoVO, List<TreatmentPlanInfoVO> treatmentPlanInfoVOList) {
        log.info("start invoke calcOrderPostage orderConfirmResultVO:{},orderSkuInfoVO:{}", JSON.toJSONString(orderConfirmResultVO), JSON.toJSONString(orderSkuInfoVO));
        StorePostageVO storePostageVO = orderSkuInfoVO.getStorePostageVO();
        //订单全场包邮价格
        BigDecimal freePostage = BigDecimalUtil.yuan2FenBigDecimal(storePostageVO.getFreePostage());
        //价格计算
        Boolean orderFreePostageFlag = treatmentPlanInfoVOList.stream().map(s -> BigDecimal.valueOf(s.getTreatmentPlanFee())).reduce(BigDecimal.ZERO, BigDecimal::add).compareTo(freePostage) >= 0;
        calOrderPrice(orderConfirmResultVO, treatmentPlanInfoVOList);
        //店铺供应商邮费信息
        Map<Long, StorePostageVO.StoreSupplierPostageVO> supplierIdAndStoreSupplierPostageVOMap = storePostageVO.getStoreSupplierPostageList().stream().collect(Collectors.toMap(StorePostageVO.StoreSupplierPostageVO::getSupplierId, Function.identity()));
        //初始化订单邮费对象
        buildDefaultOrderPostage(orderConfirmResultVO, orderConfirmResultVO.getSupplierOrderInfoList(), storePostageVO);
        //店铺所有供应商订单信息(过滤虚拟订单)
        List<SupplierOrderInfo> supplierOrderInfoList = orderConfirmResultVO.getSupplierOrderInfoList().stream().filter(s -> !PrescriptionTypeEnum.CONSULT_FEE_TYPE.getCode().equals(s.getRecommendType())).collect(Collectors.toList());
        if (!orderFreePostageFlag) {
            Map<Long, OrderPostageDetailVO.SupplierPostageDetail> supplierIdAndSupplierPostageDetail = orderConfirmResultVO.getOrderPostageDetailVO().getSupplierPostageDetailList().stream().collect(Collectors.toMap(OrderPostageDetailVO.SupplierPostageDetail::getSupplierId, Function.identity()));
            Map<Long, List<SupplierOrderInfo>> supplierIdAndSupplierOrderInfosMap = supplierOrderInfoList.stream().collect(Collectors.groupingBy(SupplierOrderInfo::getSupplierId));
            supplierIdAndSupplierOrderInfosMap.forEach((supplierId, supplierOrderInfos) -> {
                //正常供应商下的子订单详情
                StorePostageVO.StoreSupplierPostageVO storeSupplierPostageVO = supplierIdAndStoreSupplierPostageVOMap.get(supplierId);
                BigDecimal totalFinalPrice = supplierOrderInfos.stream().map(SupplierOrderInfo::getTotalFinalPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
                if (CollectionUtil.isNotEmpty(storeSupplierPostageVO.getStoreSupplierAreaPostageList())) {
                    BigDecimal supplierFreePostage = BigDecimalUtil.yuan2FenBigDecimal(storeSupplierPostageVO.getFreePostage());
                    Boolean supplierFreePostageFlag = totalFinalPrice.compareTo(supplierFreePostage) >= 0;
                    OrderPostageDetailVO.SupplierPostageDetail supplierPostageDetail = supplierIdAndSupplierPostageDetail.get(supplierId);
                    StorePostageVO.StoreSupplierAreaPostageVO storeSupplierAreaPostageVO = storeSupplierPostageVO.getStoreSupplierAreaPostageList().get(0);
                    supplierPostageDetail.setSupplierFreePostageFlag(supplierFreePostageFlag);
                    supplierPostageDetail.setSupplierPostageAmount(supplierFreePostageFlag ? BigDecimal.ZERO : BigDecimalUtil.yuan2FenBigDecimal(storeSupplierAreaPostageVO.getPostage()));
                }
            });
            BigDecimal totalSupplierPostage = orderConfirmResultVO.getOrderPostageDetailVO().getSupplierPostageDetailList().stream().map(OrderPostageDetailVO.SupplierPostageDetail::getSupplierPostageAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            OrderPostageDetailVO orderPostageDetailVO = orderConfirmResultVO.getOrderPostageDetailVO();
            orderPostageDetailVO.setStoreFreePostageFlag(Boolean.FALSE);
            orderPostageDetailVO.setTotalSupplierPostageAmount(totalSupplierPostage);
            orderConfirmResultVO.setPayTotalAmount(orderConfirmResultVO.getPayTotalAmount().add(totalSupplierPostage));
        }
        log.info("end invoke calcOrderPostage orderConfirmResultVO:{}", JSON.toJSONString(orderConfirmResultVO));
    }

    /**
     * 订单价格计算
     *
     * @param orderConfirmResultVO
     * @param treatmentPlanInfoVOList
     */
    public void calOrderPrice(OrderConfirmResultVO orderConfirmResultVO, List<TreatmentPlanInfoVO> treatmentPlanInfoVOList) {
        BigDecimal payTotalAmount = BigDecimal.valueOf(treatmentPlanInfoVOList.stream().mapToLong(s -> s.getConsultationFee() + s.getTreatmentPlanFee()).sum());
        orderConfirmResultVO.setProductTotalAmount(payTotalAmount);
        orderConfirmResultVO.setPayTotalAmount(payTotalAmount);
    }

    /**
     * 初始化订单邮费对象
     *
     * @param orderConfirmResultVO
     * @param SupplierOrderInfoList
     * @param storePostageVO
     */
    private void buildDefaultOrderPostage(OrderConfirmResultVO orderConfirmResultVO, List<SupplierOrderInfo> SupplierOrderInfoList, StorePostageVO storePostageVO) {
        List<OrderPostageDetailVO.SupplierPostageDetail> supplierPostageDetailList = Lists.newArrayList();
        Set<Long> supplierIds = SupplierOrderInfoList.stream().map(SupplierOrderInfo::getSupplierId).collect(Collectors.toSet());
        for (Long supplierId : supplierIds) {
            OrderPostageDetailVO.SupplierPostageDetail supplierPostageDetail = OrderPostageDetailVO.SupplierPostageDetail.builder()
                    .supplierId(supplierId)
                    .supplierFreePostageFlag(Boolean.TRUE)
                    .supplierPostageAmount(BigDecimal.ZERO)
                    .build();
            supplierPostageDetailList.add(supplierPostageDetail);
        }
        OrderPostageDetailVO orderPostageDetailVO = OrderPostageDetailVO.builder()
                .storeId(storePostageVO.getStoreId())
                .totalSupplierPostageAmount(BigDecimal.ZERO)
                .storeFreePostageFlag(Boolean.TRUE)
                .supplierPostageDetailList(supplierPostageDetailList)
                .build();
        orderConfirmResultVO.setOrderPostageDetailVO(orderPostageDetailVO);
    }

    /**
     * 保存订单数据
     *
     * @param submitOrderDTO 订单信息
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrderInfo(SubmitOrderDTO submitOrderDTO) {
        //父订单信息入库
        saveParentOrder(submitOrderDTO);
        //保存订单关联的治疗方案信息
        saveOrderPrescriptionInstance(submitOrderDTO);
        //子订单信息入库
        saveSubOrdersAndItems(submitOrderDTO);
        //收货人信息入库
        saveOrderReceiver(submitOrderDTO);
        //虚拟父订单信息入库
        saveOrderCombine(submitOrderDTO);
    }

    /**
     * 虚拟父订单信息入库
     *
     * @param submitOrderDTO 订单信息
     */
    private void saveOrderCombine(SubmitOrderDTO submitOrderDTO) {
        OrderCombineDO orderCombineDO = new OrderCombineDO();
        String combineOrderSn = orderSnHelper.getOrderSn(OrderTypeEnum.COMBINE_PARENT_ORDER_TYPE, submitOrderDTO.getUserId());
        submitOrderDTO.setCombineOrderSn(combineOrderSn);
        orderCombineDO.createOrderCombineDO(submitOrderDTO);
        orderCombineService.save(orderCombineDO);
        submitOrderDTO.setOrderCombineDO(orderCombineDO);
    }

    /**
     * 收货人信息入库
     *
     * @param submitOrderDTO 订单信息
     */
    private void saveOrderReceiver(SubmitOrderDTO submitOrderDTO) {
        OrderReceiverDO orderReceiverDO = new OrderReceiverDO();
        orderReceiverDO.createByAddress(submitOrderDTO.getUserId(), submitOrderDTO.getParentOrder().getOrderSn(), OrderReceiverTypeEnum.SHOPPING_ORDER, submitOrderDTO.getOrderConfirmResultVO().getAddress());
        orderReceiverService.save(orderReceiverDO);
        submitOrderDTO.setOrderReceiverDO(orderReceiverDO);
    }

    /**
     * 处理子订单信息和订单详情
     *
     * @param submitOrderDTO 订单信息
     */
    private void saveSubOrdersAndItems(SubmitOrderDTO submitOrderDTO) {
        log.info("start invoke saveSubOrdersAndItems submitOrderDTO:{}", JSON.toJSONString(submitOrderDTO));
        //子订单供应商邮费信息
        Map<Long, OrderPostageDetailVO.SupplierPostageDetail> supplierIdAndPostageDetailMap = submitOrderDTO.getOrderConfirmResultVO().getOrderPostageDetailVO().getSupplierPostageDetailList().stream()
                .collect(Collectors.toMap(OrderPostageDetailVO.SupplierPostageDetail::getSupplierId, Function.identity()));
        //子订单各供应商订单信息
        Map<Long, List<SupplierOrderInfo>> supplierIdAndSupplierOrderInfosMap = submitOrderDTO.getOrderConfirmResultVO().getSupplierOrderInfoList().stream().collect(Collectors.groupingBy(SupplierOrderInfo::getSupplierId));
        //订单处方商品详情
        Map<Long, OrderPrescriptionDetailVO> recommendIdAndOrderPrescriptionDetailVOMap = submitOrderDTO.getOrderConfirmResultVO().getOrderPrescriptionDetailVOList().stream().collect(Collectors.toMap(OrderPrescriptionDetailVO::getRecommendId, Function.identity()));
        //订单处方关联的问诊信息
        Map<String, Long> serialNumberAndConsultIdMap = recommendRemotePlus.queryConsultIdByInstanceId(submitOrderDTO.getOrderConfirmResultVO().getOrderPrescriptionDetailVOList().stream().map(OrderPrescriptionDetailVO::getRecommendSerialNumber).collect(Collectors.toList()));
        List<OrderDO> subOrderDOList = Lists.newArrayList();
        List<OrderItemDO> orderItemDOList = Lists.newArrayList();
        List<OrderUpdateSkuStockMqEvent> skuStockMqEventList = Lists.newArrayList();
        List<OrderItemPrescriptionDO> orderItemPrescriptionList = Lists.newArrayList();
        List<OmsOrderIncomeSnapshotDO> omsOrderIncomeSnapshotDOList = Lists.newArrayList();
        List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyDOList = Lists.newArrayList();
        supplierIdAndSupplierOrderInfosMap.forEach((supplierId, supplierOrderInfoList) -> {
            for (int i = 0; i < supplierOrderInfoList.size(); i++) {
                SupplierOrderInfo supplierOrderInfo = supplierOrderInfoList.get(i);
                OrderPostageDetailVO.SupplierPostageDetail supplierPostageDetail = supplierIdAndPostageDetailMap.get(supplierId);
                //构建子订单信息
                String orderSubSn = buildSubOrderDO(submitOrderDTO, supplierOrderInfo, supplierPostageDetail, supplierId, i, recommendIdAndOrderPrescriptionDetailVOMap, subOrderDOList, omsOrderSkuIncentivePolicyDOList);
                buildAgreementOrderPolicy(omsOrderIncomeSnapshotDOList, recommendIdAndOrderPrescriptionDetailVOMap, supplierOrderInfo, orderSubSn);
                for (SupplierOrderInfo.SupplierSkuInfo supplierSkuInfo : supplierOrderInfo.getSupplierSkuInfoList()) {
                    Long recommendId = supplierSkuInfo.getRecommendId();
                    OrderPrescriptionDetailVO orderPrescriptionDetailVO = recommendIdAndOrderPrescriptionDetailVOMap.get(recommendId);
                    Map<String, OrderPrescriptionDetailVO.OrderSkuDetailInfo> skuCodeAndOrderSkuDetailInfoMap = Maps.newHashMap();
                    skuCodeAndOrderSkuDetailInfoMap.putAll(orderPrescriptionDetailVO.getSkuDetailDTOList().stream().collect(Collectors.toMap(OrderPrescriptionDetailVO.OrderSkuDetailInfo::getSkuCode, Function.identity())));
                    skuCodeAndOrderSkuDetailInfoMap.putAll(orderPrescriptionDetailVO.getVirtualGoodsInfoList().stream().collect(Collectors.toMap(OrderPrescriptionDetailVO.OrderSkuDetailInfo::getSkuCode, Function.identity())));
                    OrderPrescriptionDetailVO.OrderSkuDetailInfo orderSkuDetailInfo = skuCodeAndOrderSkuDetailInfoMap.get(supplierSkuInfo.getSkuCode());
                    //订单明细信息 + 政策信息
                    buildOrderItemInfo(orderItemDOList, omsOrderSkuIncentivePolicyDOList, submitOrderDTO, orderSkuDetailInfo, supplierOrderInfo, orderPrescriptionDetailVO, orderSubSn, supplierId);
                    //商品关联处方信息
                    buildOrderItemPrescriptionDO(orderItemPrescriptionList, submitOrderDTO, orderSkuDetailInfo, serialNumberAndConsultIdMap, orderPrescriptionDetailVO, orderSubSn);
                    //库存MQ事件
                    OrderUpdateSkuStockMqEvent orderUpdateSkuStockMqEvent = OrderUpdateSkuStockMqEvent.builder()
                            .orderSn(orderSubSn)
                            .stockUpdateTypeEnum(StockUpdateTypeEnum.UPDATE_TYPE_PRE_ASSIGN)
                            .businessId(recommendId)
                            .supplierId(supplierId)
                            .skuStockQuantityBO(new SkuStockQuantityBO(orderSkuDetailInfo.getSkuCode(), orderSkuDetailInfo.getQuantity().longValue()))
                            .build();
                    skuStockMqEventList.add(orderUpdateSkuStockMqEvent);
                }
            }
        });
        //子订单入库
        orderService.saveBatch(subOrderDOList);
        //订单商品信息入库
        orderItemService.saveBatch(orderItemDOList);
        //订单商品与处方关联信息入库
        orderItemPrescription.saveBatch(orderItemPrescriptionList);
        //订单关联处方信息入库
        List<OrderPrescriptionDO> orderPrescriptionDOList = buildOrderPrescriptionDOList(submitOrderDTO, serialNumberAndConsultIdMap);
        orderPrescriptionService.saveBatch(orderPrescriptionDOList);
        //协定方政策入库
        omsOrderIncomeSnapshotService.saveBatch(omsOrderIncomeSnapshotDOList);
        //商品政策入库
        omsOrderSkuIncentivePolicyService.saveBatch(omsOrderSkuIncentivePolicyDOList);
        //库存MQ扣减
        orderStackHandler.sendOrderStockMessage(skuStockMqEventList);
        //根据组装的处方数据,清空购物车商品/变更处方状态
        Map<Integer, List<OrderPrescriptionDetailVO>> typeAndOrderPrescriptionDetailVOMap = submitOrderDTO.getOrderConfirmResultVO().getOrderPrescriptionDetailVOList().stream().collect(Collectors.groupingBy(OrderPrescriptionDetailVO::getRecommendType));
        Map<Integer, Set<Long>> prescriptionInfo = Maps.newHashMap();
        typeAndOrderPrescriptionDetailVOMap.forEach((type, orderPrescriptionDetailVOs) -> {
            prescriptionInfo.put(type, orderPrescriptionDetailVOs.stream().map(OrderPrescriptionDetailVO::getRecommendId).collect(Collectors.toSet()));
        });
        shopCartFacade.updateCartAndPrescription(prescriptionInfo, PrescriptionOperateConstant.TO_PAY);
        submitOrderDTO.setSubOrderDOList(subOrderDOList);
        submitOrderDTO.setOrderItemDOList(orderItemDOList);
        submitOrderDTO.setOrderItemPrescriptionList(orderItemPrescriptionList);
        submitOrderDTO.setOrderPrescriptionDOList(orderPrescriptionDOList);
        submitOrderDTO.setOmsOrderSkuIncentivePolicyDOList(omsOrderSkuIncentivePolicyDOList);
        Set<Long> prescriptionIds = submitOrderDTO.getOrderConfirmResultVO().getOrderPrescriptionDetailVOList().stream().map(OrderPrescriptionDetailVO::getRecommendId).collect(Collectors.toSet());
        SubOrdersAndItemsCombineDTO subOrdersAndItemsCombineDTO = new SubOrdersAndItemsCombineDTO(subOrderDOList, orderItemDOList, prescriptionIds, orderItemPrescriptionList, null);
        submitOrderDTO.setSubOrdersAndItemsCombineDTO(subOrdersAndItemsCombineDTO);
        log.info("end invoke saveSubOrdersAndItems submitOrderDTO:{}", JSON.toJSONString(submitOrderDTO));
    }

    /**
     * 构建订单明细信息 + 西药商品政策信息
     *
     * @param orderItemDOList
     * @param submitOrderDTO
     * @param supplierOrderInfo
     * @param orderPrescriptionDetailVO
     * @param orderSubSn
     * @param supplierId
     */
    private void buildOrderItemInfo(List<OrderItemDO> orderItemDOList, List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyDOList, SubmitOrderDTO submitOrderDTO, OrderPrescriptionDetailVO.OrderSkuDetailInfo orderSkuDetailInfo, SupplierOrderInfo supplierOrderInfo, OrderPrescriptionDetailVO orderPrescriptionDetailVO, String orderSubSn, Long supplierId) {
        OrderPrescriptionDetailVO.SkuInventoryInfo skuInventoryInfo = orderSkuDetailInfo.getSkuCanStockList().stream().filter(s -> supplierId.equals(s.getSupplierId())).findFirst().orElse(null);
        OrderItemDO orderItemDO = OrderItemDO.builder()
                .orderSn(orderSubSn)
                .buyWay(BuyWayEnum.recommendTypeToBuyWay(supplierOrderInfo.getRecommendType()))
                .doctorId(orderPrescriptionDetailVO.getDoctorId())
                .storeId(submitOrderDTO.getStoreId())
                .supplierId(supplierId)
                .skuId(orderSkuDetailInfo.getSkuId())
                .skuCode(orderSkuDetailInfo.getSkuCode())
                .productType(orderSkuDetailInfo.getProductType())
                .spuCode(orderSkuDetailInfo.getSpecCode())
                .skuName(orderSkuDetailInfo.getSkuName())
                .masterImageUrl(CollectionUtil.isNotEmpty(orderSkuDetailInfo.getImageUrlList()) ? orderSkuDetailInfo.getImageUrlList().get(0) : null)
                .productId(orderSkuDetailInfo.getMedicineId())
                .productName(orderSkuDetailInfo.getMedicineName())
                .quantity(orderSkuDetailInfo.getQuantity())
                .productAmount(orderSkuDetailInfo.getStoreLatestPrice().intValue())
                .productPreferentialPrice(orderSkuDetailInfo.getProductPreferentialPrice().intValue())
                .medicineFee(orderSkuDetailInfo.getMedicineFee().intValue())
                .oneSkuPayAmount(orderSkuDetailInfo.getFinalPrice().intValue())
                .payAmount(orderSkuDetailInfo.getTotalFinalPrice().intValue())
                .purchasePrice(Objects.nonNull(skuInventoryInfo) ? skuInventoryInfo.getCostPrice().intValue() : 0)
                .hasDiscount(Objects.nonNull(orderSkuDetailInfo.getSkuActivityInfo()))
                .labelDetail(CollectionUtil.isNotEmpty(orderSkuDetailInfo.getSkuLabelInfoList()) ? BeanUtil.copyToList(orderSkuDetailInfo.getSkuLabelInfoList(), OrderItemDO.SkuLabelInfo.class) : null)
                .discountInfo(buildOrderDiscountInfo(orderSkuDetailInfo.getSkuActivityInfo()))
                .packValue(orderSkuDetailInfo.getSpecName())
                .productCategoryId(orderSkuDetailInfo.getBackstageCategoryId())
                .rx(orderSkuDetailInfo.getRx())
                .businessId(orderPrescriptionDetailVO.getRecommendId())
                .createdBy(submitOrderDTO.getUserId())
                .changedBy(submitOrderDTO.getUserId())
                .build();
        orderItemDOList.add(orderItemDO);
        if (ObjectUtil.notEqual(PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode(), orderPrescriptionDetailVO.getRecommendType()) && CollectionUtil.isNotEmpty(orderSkuDetailInfo.getSkuIncentivePolicyInfoList())) {
            for (OrderPrescriptionDetailVO.SkuIncentivePolicyInfo skuIncentivePolicyInfo : orderSkuDetailInfo.getSkuIncentivePolicyInfoList()) {
                OmsOrderSkuIncentivePolicyDO omsOrderSkuIncentivePolicyDO = OmsOrderSkuIncentivePolicyDO.builder()
                        .orderSn(orderItemDO.getOrderSn())
                        .serialNumber(orderPrescriptionDetailVO.getRecommendSerialNumber())
                        .businessId(orderPrescriptionDetailVO.getRecommendId())
                        .businessType(orderPrescriptionDetailVO.getRecommendType())
                        .sourceType(skuIncentivePolicyInfo.getSourceType())
                        .sourceCode(StrUtil.isNotEmpty(skuIncentivePolicyInfo.getSourceCode()) ? skuIncentivePolicyInfo.getSourceCode() : orderItemDO.getSkuCode())
                        .quantity(Objects.nonNull(skuIncentivePolicyInfo.getQuantity()) ? skuIncentivePolicyInfo.getQuantity() : BigDecimal.valueOf(skuIncentivePolicyInfo.getSkuNum()))
                        .skuCode(orderItemDO.getSkuCode())
                        .skuNum(skuIncentivePolicyInfo.getSkuNum())
                        .oneSkuPayAmount(orderItemDO.getOneSkuPayAmount())
                        .saleFeeInfo(JSON.toJSONString(skuIncentivePolicyInfo.getSaleFeeInfo()))
                        .payAmount(orderItemDO.getPayAmount())
                        .incentivePolicyId(skuIncentivePolicyInfo.getPolicyId())
                        .policyValueInfo(skuIncentivePolicyInfo.getPolicyValueInfo())
                        .policyExtendInfo(skuIncentivePolicyInfo.getPolicyExtendInfo())
                        .createdBy(orderItemDO.getCreatedBy())
                        .changedBy(orderItemDO.getChangedBy())
                        .build();
                if (ObjectUtil.notEqual(omsOrderSkuIncentivePolicyDO.getSkuNum(), orderItemDO.getQuantity())) {
                    omsOrderSkuIncentivePolicyDO.setPayAmount(omsOrderSkuIncentivePolicyDO.getOneSkuPayAmount() * omsOrderSkuIncentivePolicyDO.getSkuNum().intValue());
                }
                if (Objects.nonNull(orderItemDO.getDiscountInfo())) {
                    omsOrderSkuIncentivePolicyDO.setPayAmount(orderItemDO.getPayAmount());
                }
                omsOrderSkuIncentivePolicyDOList.add(omsOrderSkuIncentivePolicyDO);
            }
        }
    }

    private OrderItemDO.OrderDiscountInfo buildOrderDiscountInfo(OrderPrescriptionDetailVO.SkuActivityInfo skuActivityInfo) {
        if (Objects.isNull(skuActivityInfo)) {
            return null;
        }
        OrderItemDO.OrderDiscountInfo.DiscountDeatilInfo discountDeatilInfo = OrderItemDO.OrderDiscountInfo.DiscountDeatilInfo.builder()
                .type(DiscountType.ACTIVITY_PACKAGE.getCode())
                .id(skuActivityInfo.getId())
                .code(skuActivityInfo.getActivityPackageCode())
                .build();
        OrderItemDO.OrderDiscountInfo orderDiscountInfo = OrderItemDO.OrderDiscountInfo.builder()
                .discountDeatilInfoList(Lists.newArrayList(discountDeatilInfo))
                .build();
        return orderDiscountInfo;
    }

    /**
     * 构建订单明细处方信息
     *
     * @param orderItemPrescriptionList
     * @param submitOrderDTO
     * @param orderSkuDetailInfo
     * @param serialNumberAndConsultIdMap
     * @param orderPrescriptionDetailVO
     * @param orderSubSn
     */
    private void buildOrderItemPrescriptionDO(List<OrderItemPrescriptionDO> orderItemPrescriptionList, SubmitOrderDTO submitOrderDTO, OrderPrescriptionDetailVO.OrderSkuDetailInfo orderSkuDetailInfo, Map<String, Long> serialNumberAndConsultIdMap, OrderPrescriptionDetailVO orderPrescriptionDetailVO, String orderSubSn) {
        OrderItemPrescriptionDO orderItemPrescriptionDO = OrderItemPrescriptionDO.builder()
                .orderSn(orderSubSn)
                .skuCode(orderSkuDetailInfo.getSkuCode())
                .productType(orderSkuDetailInfo.getProductType())
                .quantity(orderSkuDetailInfo.getQuantity())
                .businessType(orderPrescriptionDetailVO.getRecommendType())
                .businessId(orderPrescriptionDetailVO.getRecommendId())
                .businessSn(orderPrescriptionDetailVO.getRecommendSerialNumber())
                .createdBy(submitOrderDTO.getUserId())
                .changedBy(submitOrderDTO.getUserId())
                .build();
        if (ProductTypeEnum.VIRTUAL_GOODS.getCode().equals(orderSkuDetailInfo.getProductType())) {
            orderItemPrescriptionDO.setBusinessId(serialNumberAndConsultIdMap.get(orderItemPrescriptionDO.getBusinessSn()));
            orderItemPrescriptionDO.setBusinessSn(orderPrescriptionDetailVO.getSerialNumber());
        }
        orderItemPrescriptionList.add(orderItemPrescriptionDO);
    }

    /**
     * 构建子订单
     *
     * @param submitOrderDTO
     * @param supplierOrderInfo
     * @param supplierPostageDetail
     * @return
     */
    private String buildSubOrderDO(SubmitOrderDTO submitOrderDTO, SupplierOrderInfo supplierOrderInfo, OrderPostageDetailVO.SupplierPostageDetail supplierPostageDetail, Long supplierId, int i, Map<Long, OrderPrescriptionDetailVO> recommendIdAndOrderPrescriptionDetailVOMap, List<OrderDO> subOrderDOList, List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyDOList) {
        BigDecimal freightAmount = i == 0 ? supplierPostageDetail.getSupplierPostageAmount() : BigDecimal.ZERO;
        Integer payTotalAmount = BigDecimalUtil.bigDecimalToInteger(supplierOrderInfo.getTotalFinalPrice().add(freightAmount));
        OrderTypeEnum orderTypeEnum = OrderTypeEnum.recommendTypeToOrderType(supplierOrderInfo.getRecommendType());
        DeliveryTypeEnum deliveryTypeEnum = DeliveryTypeEnum.orderTypeToDeliveryType(orderTypeEnum.getCode());
        String orderSubSn = orderSnHelper.getOrderSn(orderTypeEnum, submitOrderDTO.getUserId());
        OrderDO subOrderDO = OrderDO.builder()
                .orderSn(orderSubSn)
                .parentOrderSn(submitOrderDTO.getParentOrder().getOrderSn())
                .userId(submitOrderDTO.getUserId())
                .storeId(submitOrderDTO.getStoreId())
                .supplierId(supplierId)
                .orderStatus(WAIT_PAYMENT.getCode())
                .orderSubStatus(WAIT_PAYMENT_SUB_WAIT_PAYMENT.getCode())
                .payStatus(NOT_PAID.getCode())
                .orderType(orderTypeEnum.getCode())
                .sourceType(submitOrderDTO.getPayType())
                .payChannel(submitOrderDTO.getPayType())
                .payType(submitOrderDTO.getPayType())
                .productTotalAmount(BigDecimalUtil.bigDecimalToInteger(supplierOrderInfo.getTotalFinalPrice()))
                .originalTotalAmount(BigDecimalUtil.bigDecimalToInteger(supplierOrderInfo.getStoreLatestPrice()))
                .payTotalAmount(payTotalAmount)
                .deliveryAmount(BigDecimalUtil.bigDecimalToInteger(freightAmount))
                .deliveryType(deliveryTypeEnum.getCode())
                .createdBy(submitOrderDTO.getUserId())
                .changedBy(submitOrderDTO.getUserId())
                .build();
        subOrderDOList.add(subOrderDO);
        if (OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(subOrderDO.getOrderType())) {
            OrderPrescriptionDetailVO orderPrescriptionDetailVO = recommendIdAndOrderPrescriptionDetailVOMap.get(supplierOrderInfo.getRecommendIdSet().iterator().next());
            OmsOrderSkuIncentivePolicyDO omsOrderSkuIncentivePolicyDO = OmsOrderSkuIncentivePolicyDO.builder()
                    .orderSn(subOrderDO.getOrderSn())
                    .serialNumber(orderPrescriptionDetailVO.getRecommendSerialNumber())
                    .businessId(orderPrescriptionDetailVO.getRecommendId())
                    .businessType(PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode())
                    .sourceType(PrescriptionRelationBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())
                    .sourceCode(orderPrescriptionDetailVO.getPrescriptionSn())
                    .quantity(BigDecimal.valueOf(orderPrescriptionDetailVO.getQuantity()))
                    .skuCode(orderPrescriptionDetailVO.getPrescriptionSn())
                    .skuNum(orderPrescriptionDetailVO.getQuantity())
                    .oneSkuPayAmount(orderPrescriptionDetailVO.getAgreementPrice().intValue())
                    .payAmount(orderPrescriptionDetailVO.getAgreementTotalPrice().intValue())
                    .saleFeeInfo(JSON.toJSONString(orderPrescriptionDetailVO.getSaleFeeInfo()))
                    .incentivePolicyId(orderPrescriptionDetailVO.getPolicyId())
                    .policyValueInfo(orderPrescriptionDetailVO.getPolicyValueInfo())
                    .policyExtendInfo(orderPrescriptionDetailVO.getPolicyExtendInfo())
                    .createdBy(submitOrderDTO.getUserId())
                    .changedBy(submitOrderDTO.getUserId())
                    .build();
            omsOrderSkuIncentivePolicyDOList.add(omsOrderSkuIncentivePolicyDO);
        }
        return subOrderDO.getOrderSn();
    }

    /**
     * 构建订单处方明细信息
     *
     * @param submitOrderDTO
     * @return
     */
    private List<OrderPrescriptionDO> buildOrderPrescriptionDOList(SubmitOrderDTO submitOrderDTO, Map<String, Long> serialNumberAndConsultIdMap) {
        List<OrderPrescriptionDO> orderPrescriptionDOList = Lists.newArrayList();
        for (OrderPrescriptionDetailVO orderPrescriptionDetailVO : submitOrderDTO.getOrderConfirmResultVO().getOrderPrescriptionDetailVOList()) {
            OrderPrescriptionDO orderPrescriptionDO = OrderPrescriptionDO.builder()
                    .orderParentSn(submitOrderDTO.getParentOrder().getOrderSn())
                    .businessId(orderPrescriptionDetailVO.getRecommendId())
                    .doctorId(orderPrescriptionDetailVO.getDoctorId())
                    .hospitalId(orderPrescriptionDetailVO.getAgencyId().intValue())
                    .businessSn(orderPrescriptionDetailVO.getRecommendSerialNumber())
                    .businessType(orderPrescriptionDetailVO.getRecommendType())
                    .createdBy(submitOrderDTO.getUserId())
                    .changedBy(submitOrderDTO.getUserId())
                    .build();
            if (PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(orderPrescriptionDetailVO.getRecommendType())) {
                //协定方名称、编码信息
                orderPrescriptionDO.setBusinessDesc(orderPrescriptionDetailVO.getPrescriptionName());
                orderPrescriptionDO.setBusinessCode(orderPrescriptionDetailVO.getPrescriptionSn());
            }
            orderPrescriptionDOList.add(orderPrescriptionDO);
            if (CollectionUtil.isNotEmpty(orderPrescriptionDetailVO.getVirtualGoodsInfoList())) {
                //处方关联的问诊信息(businessId表示诊断ID)
                OrderPrescriptionDO prescriptionDO = OrderPrescriptionDO.builder()
                        .orderParentSn(submitOrderDTO.getParentOrder().getOrderSn())
                        .businessId(serialNumberAndConsultIdMap.get(orderPrescriptionDetailVO.getRecommendSerialNumber()))
                        .doctorId(orderPrescriptionDetailVO.getDoctorId())
                        .hospitalId(orderPrescriptionDetailVO.getAgencyId().intValue())
                        .businessSn(CharSequenceUtil.EMPTY)
                        .businessType(PrescriptionTypeEnum.CONSULT_FEE_TYPE.getCode())
                        .createdBy(submitOrderDTO.getUserId())
                        .changedBy(submitOrderDTO.getUserId())
                        .build();
                orderPrescriptionDOList.add(prescriptionDO);
            }
        }
        return orderPrescriptionDOList;
    }

    /**
     * 协定方政策
     *
     * @param omsOrderIncomeSnapshotDOList
     * @param supplierOrderInfo
     * @param orderSn
     */
    private void buildAgreementOrderPolicy(List<OmsOrderIncomeSnapshotDO> omsOrderIncomeSnapshotDOList, Map<Long, OrderPrescriptionDetailVO> recommendIdAndOrderPrescriptionDetailVOMap, SupplierOrderInfo supplierOrderInfo, String orderSn) {
        if (!PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(supplierOrderInfo.getRecommendType())) {
            return;
        }
        OrderPrescriptionDetailVO orderPrescriptionDetailVO = recommendIdAndOrderPrescriptionDetailVOMap.get(supplierOrderInfo.getRecommendIdSet().iterator().next());
        QueryAgreementSkuPolicyRequest queryAgreementSkuPolicyRequest = new QueryAgreementSkuPolicyRequest();
        queryAgreementSkuPolicyRequest.setSkuCode(orderPrescriptionDetailVO.getRecommendSerialNumber());
        queryAgreementSkuPolicyRequest.setAgencyId(orderPrescriptionDetailVO.getAgencyId());
        OmsOrderIncomeSnapshotDO omsOrderIncomeSnapshotDO = OmsOrderIncomeSnapshotDO.builder()
                .orderSn(orderSn)
                .prescriptionSn(orderPrescriptionDetailVO.getPrescriptionSn())
                .issuer(orderPrescriptionDetailVO.getDoctorId())
                .proprietor(orderPrescriptionDetailVO.getAgreementProprietor())
                .prescriptionType(orderPrescriptionDetailVO.getAgreementType())
                .issuerRate(BigDecimal.ZERO)
                .proprietorRate(BigDecimal.ZERO)
                .proprietorRightRate(BigDecimal.ZERO)
                .createdBy(GlobalConstant.ADMIN)
                .changedBy(GlobalConstant.ADMIN)
                .build();
        omsOrderIncomeSnapshotDOList.add(omsOrderIncomeSnapshotDO);
        /*SkuPolicyDetailVO skuPolicyDetailVO = orderPrescriptionDetailVO.getSkuPolicyDetailVO();
        if (Objects.nonNull(skuPolicyDetailVO)) {
            Integer ownershipType = skuPolicyDetailVO.getOwnershipType();
            omsOrderIncomeSnapshotDO.setPrescriptionType(Optional.ofNullable(ownershipType).orElse(0));
            PlatformSkuPolicyDetailVO platformSkuPolicyDetail = skuPolicyDetailVO.getPlatformSkuPolicyDetail();
            List<SkuIncentivePolicyVO> skuIncentivePolicyList = skuPolicyDetailVO.getSkuIncentivePolicyList();
            if (ObjectUtil.equals(ownershipType, OwnershipTypeEnum.ALL.getCode()) && ObjectUtil.isNotNull(platformSkuPolicyDetail)) {
                log.info("协定方订单为平台协定方skuCode:{},orderSn:{}", orderPrescriptionDetailVO.getPrescriptionSn(), orderSn);
                //走平台协定方政策
                List<PlatformSkuPolicyDetailVO.DoctorPolicyInfo> doctorPolicyInfos = platformSkuPolicyDetail.getDoctorPolicyInfos();
                List<SkuIncentivePolicyVO> incentivePolicy = platformSkuPolicyDetail.getIncentivePolicy();
                if (CollUtil.isEmpty(doctorPolicyInfos)) {
                    //平台默认政策
                    skuIncentivePolicyList = incentivePolicy;
                } else {
                    //查询是否有个人政策，无则取默认政策
                    Map<Long, PlatformSkuPolicyDetailVO.DoctorPolicyInfo> doctorPolicyInfoMap = doctorPolicyInfos.stream().collect(Collectors.toMap(PlatformSkuPolicyDetailVO.DoctorPolicyInfo::getDoctorId, Function.identity()));
                    if (ObjectUtil.isNotNull(doctorPolicyInfoMap.get(orderPrescriptionDetailVO.getDoctorId()))) {
                        log.info("该协定方订单有医生个人政策,doctorId:{},PrescriptionSn:{}", orderPrescriptionDetailVO.getDoctorId(), orderPrescriptionDetailVO.getPrescriptionSn());
                        skuIncentivePolicyList = doctorPolicyInfoMap.get(orderPrescriptionDetailVO.getDoctorId()).getPolicyList();
                    } else {
                        skuIncentivePolicyList = incentivePolicy;
                    }
                }
            } else if (ObjectUtil.equals(ownershipType, OwnershipTypeEnum.DOCTOR.getCode())) {
                List<SkuOwnershipVO.DoctorInfo> doctorInfos = Optional.ofNullable(skuPolicyDetailVO.getSkuOwnershipVO().getDoctorInfoList()).orElse(Lists.newArrayList());
                if (CollUtil.isNotEmpty(doctorInfos)) {
                    omsOrderIncomeSnapshotDO.setProprietor(doctorInfos.get(0).getDoctorId());
                }
            }
            if (CollUtil.isNotEmpty(skuIncentivePolicyList)) {
                Map<String, BigDecimal> policyMap = skuIncentivePolicyList.stream().collect(Collectors.toMap(SkuIncentivePolicyVO::getPolicyConfigName, SkuIncentivePolicyVO::getPolicyValue, (v1, v2) -> v1));
                String incomeFromSalesOfPropertyOwners = incentiveBusinessRemoteApiPlus.incomeFromSalesOfPropertyOwners;
                String incomeFromSalesOfNonPropertyOwners = incentiveBusinessRemoteApiPlus.incomeFromSalesOfNonPropertyOwners;
                String propertyRightIncomeOfPropertyOwner = incentiveBusinessRemoteApiPlus.propertyRightIncomeOfPropertyOwner;
                omsOrderIncomeSnapshotDO.setIssuerRate(BigDecimalUtil.fen2YuanRound4(policyMap.getOrDefault(incomeFromSalesOfNonPropertyOwners, BigDecimal.ZERO)));
                omsOrderIncomeSnapshotDO.setProprietorRate(BigDecimalUtil.fen2YuanRound4(policyMap.getOrDefault(incomeFromSalesOfPropertyOwners, BigDecimal.ZERO)));
                omsOrderIncomeSnapshotDO.setProprietorRightRate(BigDecimalUtil.fen2YuanRound4(policyMap.getOrDefault(propertyRightIncomeOfPropertyOwner, BigDecimal.ZERO)));
            }
        }*/
    }

    /**
     * 保存订单关联的治疗方案信息
     *
     * @param submitOrderDTO
     */
    private void saveOrderPrescriptionInstance(SubmitOrderDTO submitOrderDTO) {
        List<OrderPrescriptionInstanceDO> orderPrescriptionInstanceDOList = Lists.newArrayList();
        List<String> serialNumberList = submitOrderDTO.getOrderConfirmResultVO().getOrderPrescriptionDetailVOList().stream().map(OrderPrescriptionDetailVO::getSerialNumber).distinct().collect(Collectors.toList());
        for (String serialNumber : serialNumberList) {
            OrderPrescriptionInstanceDO orderPrescriptionInstanceDO = OrderPrescriptionInstanceDO.builder()
                    .orderParentSn(submitOrderDTO.getParentOrder().getOrderSn())
                    .instanceSn(serialNumber)
                    .createdBy(submitOrderDTO.getUserId())
                    .changedBy(submitOrderDTO.getUserId())
                    .build();
            orderPrescriptionInstanceDOList.add(orderPrescriptionInstanceDO);
        }
        orderPrescriptionInstanceService.saveBatch(orderPrescriptionInstanceDOList);
    }

    /**
     * 创建父订单信息
     *
     * @param submitOrderDTO 订单信息
     */
    private void saveParentOrder(SubmitOrderDTO submitOrderDTO) {
        String orderParentSn = orderSnHelper.getOrderSn(PARENT_ORDER_TYPE, submitOrderDTO.getPayType().longValue());
        OrderDO parentOrderDO = OrderDO.builder()
                .orderSn(orderParentSn)
                .userId(submitOrderDTO.getUserId())
                .orderStatus(WAIT_PAYMENT.getCode())
                .orderSubStatus(WAIT_PAYMENT_SUB_WAIT_PAYMENT.getCode())
                .payStatus(NOT_PAID.getCode())
                .orderType(PARENT_ORDER_TYPE.getCode())
                .sourceType(submitOrderDTO.getPayType())
                .payChannel(submitOrderDTO.getPayType())
                .payType(submitOrderDTO.getPayType())
                .productTotalAmount(submitOrderDTO.getProductTotalAmount())
                .payTotalAmount(submitOrderDTO.getPayTotalAmount())
                .deliveryAmount(submitOrderDTO.getDeliveryAmount())
                .remark(submitOrderDTO.getRemark())
                .createdBy(submitOrderDTO.getUserId())
                .changedBy(submitOrderDTO.getUserId())
                .build();
        orderService.save(parentOrderDO);
        submitOrderDTO.setParentOrder(parentOrderDO);
    }

    /**
     * 订单后置处理
     *
     * @param submitOrderDTO 订单信息
     */
    @Override
    public void orderPostProcess(SubmitOrderDTO submitOrderDTO) {
        log.info("invoke orderPostProcess submitOrderDTO:{}", JSON.toJSONString(submitOrderDTO));
        //订单信息同步mongodb
        List<OrderDO> subOrderDOList = submitOrderDTO.getSubOrderDOList();
        Map<String, List<OrderItemDO>> orderSnAndOrderItemDOMap = submitOrderDTO.getOrderItemDOList().stream().collect(Collectors.groupingBy(OrderItemDO::getOrderSn));
        Map<String, List<OrderItemPrescriptionDO>> orderSnAndOrderItemPrescriptionDOMap = submitOrderDTO.getOrderItemPrescriptionList().stream().collect(Collectors.groupingBy(OrderItemPrescriptionDO::getOrderSn));
        Map<String, List<OmsOrderSkuIncentivePolicyDO>> orderSnAndOrderSkuIncentivePolicyDOMap = submitOrderDTO.getOmsOrderSkuIncentivePolicyDOList().stream().collect(Collectors.groupingBy(OmsOrderSkuIncentivePolicyDO::getOrderSn));
        for (OrderDO orderDO : subOrderDOList) {
            SyncOrderInfoToMongoEvent.OrderMongoInfo orderMongoInfo = SyncOrderInfoToMongoEvent.OrderMongoInfo.builder()
                    .orderDO(orderDO)
                    .orderItemDOList(orderSnAndOrderItemDOMap.get(orderDO.getOrderSn()))
                    .orderItemPrescriptionDOList(orderSnAndOrderItemPrescriptionDOMap.get(orderDO.getOrderSn()))
                    .orderReceiverDO(submitOrderDTO.getOrderReceiverDO())
                    .orderSkuIncentivePolicyDOList(orderSnAndOrderSkuIncentivePolicyDOMap.get(orderDO.getOrderSn()))
                    .build();
            applicationEventPublisher.publishEvent(new SyncOrderInfoToMongoEvent(orderMongoInfo));
        }
        //同步维表数据MQ
        orderHealthBdInfoHandler.sendOrderBdInfo(submitOrderDTO, submitOrderDTO.getSubOrdersAndItemsCombineDTO());
        //30min未支付，给患者发送消息
        order30MinNoPayDelayHandler.send30MinNoPay(submitOrderDTO.getCombineOrderSn());
        //发送订单1h自动取消的延时队列
        orderAutoCancelDelayHandler.sendOrderAutoCheck(submitOrderDTO.getCombineOrderSn());
        //发送操作日志
        orderOperateHandler.sendOrderSubmitOperate(submitOrderDTO.getOrderCombineDO(), null, OrderStatusEnum.WAIT_PAYMENT.getCode(), submitOrderDTO.getParentOrder(), submitOrderDTO.getSubOrdersAndItemsCombineDTO());
        // 发送MQ处理订单埋点
        eventTraceSDK.preSaveBusinessEventRecord(new OrderCreateEvent(), new OrderCreateEventRecordFactory(submitOrderDTO, eventUserProperties, adAssistantFeignClient, userRemotePlusService, incentiveBusinessRemoteApiPlus, calculateService, financeRemoteApiPlus));
    }
}
