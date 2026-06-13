package com.drstrong.health.order.facade.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.order.constants.constant.OrderConstant;
import com.drstrong.health.order.constants.enums.*;
import com.drstrong.health.order.dao.mongodb.OrderInfoMongoDAO;
import com.drstrong.health.order.dao.mysql.LogisticsCompanyDO;
import com.drstrong.health.order.dao.mysql.OrderOperateHistoryDO;
import com.drstrong.health.order.facade.ICmsOperationFacade;
import com.drstrong.health.order.model.dto.OrderInfoBeforePostsaleVO;
import com.drstrong.health.order.model.entity.*;
import com.drstrong.health.order.model.request.CmsOrderRequest;
import com.drstrong.health.order.model.request.DoctorQueryRequest;
import com.drstrong.health.order.model.vo.*;
import com.drstrong.health.order.remote.outer.plus.*;
import com.drstrong.health.order.service.*;
import com.drstrong.health.order.utils.BigDecimalUtil;
import com.drstrong.health.order.utils.NumberUtils;
import com.drstrong.health.payment.constants.ChannelType;
import com.drstrong.health.payment.model.response.his.PaymentHisPayDetailResponse;
import com.drstrong.health.postsale.constants.PostsaleStatusEnum;
import com.drstrong.health.postsale.constants.PostsaleTypeEnum;
import com.drstrong.health.product.enums.DiscountType;
import com.drstrong.health.product.model.dto.product.ProductDiscountInfoVO;
import com.drstrong.health.product.model.response.store.StoreInfoResponse;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.domain.DoctorInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.drstrong.health.order.utils.RedisKeyUtils.HEALTH_MALL_ORDER;


@Service
@Slf4j
public class CmsOperationFacadeImpl implements ICmsOperationFacade {

    @Resource
    private OrderInfoMongoDAO orderInfoMongoDAO;

    @Resource
    private IOrderOperateHistoryService orderOperateHistoryService;

    @Resource
    private UserRemotePlusService userRemotePlusService;

    @Resource
    private ProductStoreRemotePlusService productStoreRemotePlusService;

    @Resource
    private SupplierRemotePlusService supplierRemotePlusService;

    @Resource
    private PostSale2OrderPlusService postSale2OrderPlusService;

    @Resource
    private ILogisticsCompanyService logisticsCompanyService;

    @Resource
    private IOrderReceiverService orderReceiverService;

    @Resource
    private IOrderItemService orderItemService;

    @Resource
    private IOrderItemPrescriptionService orderItemPrescription;

    @Resource
    private StoreSkuRemotePlusService storeSkuRemotePlusService;

    @Resource
    private IOrderService orderService;

    @Resource
    private DoctorRemotePlusService doctorRemotePlusService;

    @Resource
    private IOrderCombineService orderCombineService;

    private static final String ORDER_AUDIT_CONTROL_KEY = HEALTH_MALL_ORDER + OrderConstant.COLON + "control";

    /**
     * 分页查询订单信息
     *
     * @param cmsOrderRequest
     * @return
     */
    @Override
    public PageResult<CmsOrderInfoVO> pageQueryOrder(CmsOrderRequest cmsOrderRequest) {
        log.info("invoke CmsOperationFacadeImpl.pageQueryOrder,parms:{}", JSONObject.toJSONString(cmsOrderRequest));
        buildDefaultParam(cmsOrderRequest);
        doctorQueryParam(cmsOrderRequest);
        Pair<List<OrderBaseInfoVO>, Long> pair = orderInfoMongoDAO.queryOrderInfo(cmsOrderRequest, Boolean.TRUE);
        if (CollectionUtil.isEmpty(pair.getLeft())) {
            return new PageResult<>(Lists.newArrayList(), 0, cmsOrderRequest.getPageSize(), cmsOrderRequest.getPageNo());
        }
        List<CmsOrderInfoVO> cmsOrderInfoVOList = buildCmsOrderInfoVOList(pair.getLeft(), cmsOrderRequest, Boolean.TRUE);
        return new PageResult<>(cmsOrderInfoVOList, pair.getRight().intValue(), cmsOrderRequest.getPageSize(), cmsOrderRequest.getPageNo());
    }

    /**
     * 查询订单列表
     *
     * @param cmsOrderRequest
     * @return
     */
    @Override
    public List<CmsOrderInfoVO> queryOrderList(CmsOrderRequest cmsOrderRequest) {
        buildDefaultParam(cmsOrderRequest);
        doctorQueryParam(cmsOrderRequest);
        Pair<List<OrderBaseInfoVO>, Long> pair = orderInfoMongoDAO.queryOrderInfo(cmsOrderRequest, Boolean.FALSE);
        if (CollectionUtil.isEmpty(pair.getLeft())) {
            return Lists.newArrayList();
        }
        List<CmsOrderInfoVO> orderBaseInfoVOList = buildCmsOrderInfoVOList(pair.getLeft(), cmsOrderRequest, Boolean.FALSE);
        return orderBaseInfoVOList;
    }

    /**
     * @title
     * @description 医生查询参数过滤
     * @author liuyi
     * @create 2024/8/28
     * @version 1.0
     * @param[1] cmsOrderRequest
     * \
     */
    private void doctorQueryParam(CmsOrderRequest cmsOrderRequest) {
        if (StrUtil.isBlank(cmsOrderRequest.getDoctorName()) && cmsOrderRequest.getDoctorId() == null) {
            return;
        }
        List<Long> doctorIds = new ArrayList<>();
        if (StrUtil.isBlank(cmsOrderRequest.getDoctorName()) && cmsOrderRequest.getDoctorId() != null) {
            doctorIds.add(cmsOrderRequest.getDoctorId());
            cmsOrderRequest.setDoctorIds(doctorIds);
            return;
        }
        DoctorQueryRequest doctorQueryRequest = new DoctorQueryRequest();
        doctorQueryRequest.setName(cmsOrderRequest.getDoctorName());
        List<DoctorInfoVO> doctorList = doctorRemotePlusService.getDoctorInfoByName(doctorQueryRequest);
        doctorIds = doctorList.stream().map(DoctorInfoVO::getId).collect(Collectors.toList());
        if (StrUtil.isNotBlank(cmsOrderRequest.getDoctorName()) && cmsOrderRequest.getDoctorId() == null) {
            if (CollectionUtils.isEmpty(doctorIds)) {
                doctorIds.add(-1L);
            }
            cmsOrderRequest.setDoctorIds(doctorIds);
        } else if (StrUtil.isNotBlank(cmsOrderRequest.getDoctorName()) && cmsOrderRequest.getDoctorId() != null) {
            List<Long> doctors1 = doctorIds.stream().filter(doctorId -> doctorId.equals(cmsOrderRequest.getDoctorId())).collect(Collectors.toList());
            if (CollectionUtil.isEmpty(doctors1)) {
                doctors1.add(-1L);
            }
            cmsOrderRequest.setDoctorIds(doctors1);
        }
    }
    /**
     * 构建订单列表返回值
     *
     * @param orderBaseInfoVOList
     * @return
     */
    private List<CmsOrderInfoVO> buildCmsOrderInfoVOList(List<OrderBaseInfoVO> orderBaseInfoVOList, CmsOrderRequest cmsOrderRequest, Boolean isPage) {
        if (CollectionUtils.isEmpty(orderBaseInfoVOList)) {
            return Lists.newArrayList();
        }
        Set<Long> storeIds = Sets.newHashSetWithExpectedSize(8);
        Set<Long> supplierIds = Sets.newHashSetWithExpectedSize(8);
        Set<Integer> orderStatusList = Sets.newHashSetWithExpectedSize(8);
        Set<Long> doctorIds = Sets.newHashSetWithExpectedSize(8);
        List<String> orderSnList = Lists.newArrayList();
        Set<String> parentOrderSnList = Sets.newHashSet();
        orderBaseInfoVOList.forEach(orderInfoMongoDO -> {
            storeIds.add(orderInfoMongoDO.getStoreId());
            supplierIds.add(orderInfoMongoDO.getSupplierId());
            orderStatusList.add(orderInfoMongoDO.getOrderSubStatus());
            orderSnList.add(orderInfoMongoDO.getOrderSn());
            parentOrderSnList.add(orderInfoMongoDO.getParentOrderSn());
            doctorIds.add(orderInfoMongoDO.getDoctorId());
        });
        //医生信息
        List<DoctorInfoVO> doctorList = doctorRemotePlusService.getDoctorInfoByIds(doctorIds);
        //店铺信息
        Map<Long, StoreInfoResponse> storeIdAndStoreInfoMap = productStoreRemotePlusService.queryByIds(storeIds).stream().collect(Collectors.toMap(StoreInfoResponse::getId, Function.identity()));
        //供应商信息
        Map<Long, String> supplierNameToMap = supplierRemotePlusService.getSupplierNameToMap(supplierIds);
        //CMS订单状态转换
        Map<Integer, CmsPageOrderStatusEnum> cmsPageOrderStatusEnumMap = CmsPageOrderStatusEnum.getCmsPageOrderStatusEnumByOrderEnumCode(orderStatusList);

        Map<String, OrderCombineDO> orderCombineDOMap = orderCombineService.findByMallOrderSns(parentOrderSnList).stream().collect(Collectors.toMap(OrderCombineDO::getMallOrderSn, Function.identity()));

        List<CmsOrderInfoVO> result = Lists.newArrayList();
        for (OrderBaseInfoVO orderBaseInfoVO : orderBaseInfoVOList) {
            OrderCombineDO orderCombineDO = orderCombineDOMap.get(orderBaseInfoVO.getParentOrderSn());
            CmsOrderInfoVO cmsOrderBaseInfoVO = CmsOrderInfoVO.builder()
                    .orderSn(orderBaseInfoVO.getOrderSn())
                    .parentOrderSn(Optional.ofNullable(orderCombineDO).map(OrderCombineDO::getOrderSn).orElse(null))
                    .orderType(orderBaseInfoVO.getOrderType())
                    .orderTypeName(OrderTypeEnum.getByCode(orderBaseInfoVO.getOrderType()).getName() + "订单")
                    .storeId(orderBaseInfoVO.getStoreId())
                    .supplierId(orderBaseInfoVO.getSupplierId())
                    .supplierName(supplierNameToMap.get(orderBaseInfoVO.getSupplierId()))
                    .userId(orderBaseInfoVO.getUserId())
                    .doctorId(orderBaseInfoVO.getDoctorId())
                    .postsaleStatus(orderBaseInfoVO.getPostsaleStatus())
                    .build();
            if (Objects.nonNull(storeIdAndStoreInfoMap.get(orderBaseInfoVO.getStoreId()))) {
                StoreInfoResponse storeInfoResponse = storeIdAndStoreInfoMap.get(orderBaseInfoVO.getStoreId());
                cmsOrderBaseInfoVO.setStoreName(storeInfoResponse.getStoreName());
            }
            cmsOrderBaseInfoVO.setReceiverName(orderBaseInfoVO.getReceiverName());
            //手机号脱敏
            cmsOrderBaseInfoVO.setReceiverPhone(Objects.nonNull(orderBaseInfoVO.getPhone()) ? StrUtil.hide(orderBaseInfoVO.getPhone(), 3, 7) : null);
            cmsOrderBaseInfoVO.setDeliveryAmount(NumberUtils.integerCentsToYuanBigDecimal(orderBaseInfoVO.getDeliveryAmount()));
            cmsOrderBaseInfoVO.setPayTotalAmount(NumberUtils.integerCentsToYuanBigDecimal(orderBaseInfoVO.getPayTotalAmount()));
            cmsOrderBaseInfoVO.setProductTotalAmount(cmsOrderBaseInfoVO.getPayTotalAmount().subtract(cmsOrderBaseInfoVO.getDeliveryAmount()));

            cmsOrderBaseInfoVO.setDiscountAmount(Objects.isNull(orderBaseInfoVO.getOriginalTotalAmount()) || orderBaseInfoVO.getOriginalTotalAmount() == 0L ? null : BigDecimalUtil.fen2Yuan(orderBaseInfoVO.getOriginalTotalAmount() - orderBaseInfoVO.getProductTotalAmount()));
            cmsOrderBaseInfoVO.setOrderSubStatus(orderBaseInfoVO.getOrderSubStatus());
            cmsOrderBaseInfoVO.setPayTransactionId(orderBaseInfoVO.getPayTransactionId());
            cmsOrderBaseInfoVO.setPayChannel(orderBaseInfoVO.getPayChannel());
            cmsOrderBaseInfoVO.setPayChannelName(Objects.nonNull(orderBaseInfoVO.getPayChannel()) ? ChannelType.getChannelTypeByCode(orderBaseInfoVO.getPayChannel()).getChannelDesc() : CharSequenceUtil.EMPTY);
            cmsOrderBaseInfoVO.setOrderCreateTime(orderBaseInfoVO.getCreatedAt());
            if (StrUtil.isNotBlank(orderBaseInfoVO.getBusinessId())) {
                Set<String> strs = Arrays.asList(orderBaseInfoVO.getBusinessId().split(",")).stream().collect(Collectors.toSet());
                cmsOrderBaseInfoVO.setBusinessId(String.join(StrUtil.COMMA, strs));
            }
            if (StrUtil.isNotBlank(orderBaseInfoVO.getInvoiceStatus())) {
                List<String> strs = Arrays.asList(orderBaseInfoVO.getInvoiceStatus().split(","));
                cmsOrderBaseInfoVO.setInvoiceStatus(Integer.valueOf(strs.get(strs.size() - 1)));
                cmsOrderBaseInfoVO.setInvoiceStatusName(InvoiceStatusEnum.getByCode(cmsOrderBaseInfoVO.getInvoiceStatus()).getName());
            }
            if (PayStatusEnum.NOT_PAID.getCode() != orderBaseInfoVO.getPayStatus()) {
                cmsOrderBaseInfoVO.setPaymentTime(orderBaseInfoVO.getPaymentTime());
            }
            if (Objects.nonNull(orderBaseInfoVO.getDeliveryId()) || OrderStatusEnum.WAIT_DELIVER.getCode() < orderBaseInfoVO.getOrderStatus()) {
                cmsOrderBaseInfoVO.setDeliveryTime(orderBaseInfoVO.getDeliveryTime());
            }
            CmsPageOrderStatusEnum cmsPageOrderStatusEnum = cmsPageOrderStatusEnumMap.get(cmsOrderBaseInfoVO.getOrderSubStatus());
            if (Objects.nonNull(cmsPageOrderStatusEnum)) {
                cmsOrderBaseInfoVO.setOrderSubStatus(cmsPageOrderStatusEnum.getCode());
                cmsOrderBaseInfoVO.setOrderSubStatusName(cmsPageOrderStatusEnum.getName());
                if (isPage) {
                    //售后按钮
                    cmsOrderBaseInfoVO.setAddPostsaleChannel(setCmsOrderBaseInfoVoAddPostsaleChannel(cmsOrderBaseInfoVO.getOrderSubStatus(), cmsOrderBaseInfoVO.getOrderSn()));
                }
            }
            //设置暂停审核原因
            if (isPage) {
                if (RedisUtil.hashOps().hexist(ORDER_AUDIT_CONTROL_KEY, cmsOrderBaseInfoVO.getOrderSn())) {
                    cmsOrderBaseInfoVO.setReason(RedisUtil.hashOps().hget(ORDER_AUDIT_CONTROL_KEY, cmsOrderBaseInfoVO.getOrderSn()));
                }
            }
            //回设订单状态
            againSetOrderStatus(cmsOrderBaseInfoVO, cmsOrderRequest.getOrderSubStatus());
            //设置退款金额和时间
            if (StrUtil.isNotBlank(orderBaseInfoVO.getPostsaleStatus())) {
                List<String> statusStrs = Arrays.asList(orderBaseInfoVO.getPostsaleStatus().split(","));
                Integer postsaleStatus = Integer.valueOf(statusStrs.get(statusStrs.size() - 1));
                if (PostsaleStatusEnum.NO_RECEIVED_REFUND.getCode().equals(postsaleStatus) || PostsaleStatusEnum.RECEIVED_REFUND.getCode().equals(postsaleStatus)) {
                    List<String> returnPriceStrs = Arrays.asList(orderBaseInfoVO.getReturnPrice().split(","));
                    cmsOrderBaseInfoVO.setReturnPrice(BigDecimalUtil.fen2Yuan(BigDecimal.valueOf(Double.valueOf(returnPriceStrs.get(returnPriceStrs.size() - 1)))));
                    cmsOrderBaseInfoVO.setRefundTime(orderBaseInfoVO.getRefundAt());
                }
            }
            //获取医生信息
            if (Objects.nonNull(orderBaseInfoVO.getDoctorId())) {
                Optional<String> doctorName = doctorList.stream().filter(doctorInfoVO -> doctorInfoVO.getId().equals(orderBaseInfoVO.getDoctorId())).map(DoctorInfoVO::getName).findFirst();
                doctorName.ifPresent(cmsOrderBaseInfoVO::setDoctorName);
            }
            result.add(cmsOrderBaseInfoVO);
        }
        return result;
    }

    /**
     * cms订单详情查询
     *
     * @param orderSn
     * @return
     */
    @Override
    public CmsOrderDetailVO queryOrderDetail(String orderSn) {
        OrderInfoMongoDO orderInfoMongoDO = orderInfoMongoDAO.findByOrderSn(orderSn);
        if (Objects.isNull(orderInfoMongoDO)) {
            return null;
        }
        OrderInfoMongoDO.OrderMongoDO orderBaseInfo = orderInfoMongoDO.getOrderBaseInfo();
        OrderInfoMongoDO.OrderReceiverMongoDO orderReceiverInfoMongo = orderInfoMongoDO.getOrderReceiverInfoMongo();
        //店铺信息
        Map<Long, StoreInfoResponse> storeIdAndStoreInfoMap = productStoreRemotePlusService.queryByIds(Sets.newHashSet(orderBaseInfo.getStoreId())).stream().collect(Collectors.toMap(StoreInfoResponse::getId, Function.identity()));
        //供应商信息
        Map<Long, String> supplierNameToMap = supplierRemotePlusService.getSupplierNameToMap(Sets.newHashSet(orderBaseInfo.getSupplierId()));
        OrderCombineDO orderCombineDO = orderCombineService.getByMallSn(orderBaseInfo.getParentOrderSn());
        CmsOrderDetailVO orderDetailVO = CmsOrderDetailVO.builder()
                .orderSn(orderBaseInfo.getOrderSn())
                .parentOrderSn(Optional.ofNullable(orderCombineDO).map(OrderCombineDO::getOrderSn).orElse(null))
                .orderType(orderBaseInfo.getOrderType())
                .orderTypeName(OrderTypeEnum.getByCode(orderBaseInfo.getOrderType()).getName() + "订单")
                .orderStatus(orderBaseInfo.getOrderStatus())
                .orderStatusName(OrderStatusEnum.getNameByCode(orderBaseInfo.getOrderStatus()))
                .userId(orderBaseInfo.getUserId())
                .storeId(orderBaseInfo.getStoreId())
                .supplierId(orderBaseInfo.getSupplierId())
                .orderCreateTime(orderBaseInfo.getCreatedAt())
                .orderRemark(orderBaseInfo.getRemark())
                .reviewContent(orderBaseInfo.getReviewContent())
                .build();
        if (OrderStatusEnum.FINISHED.getCode().equals(orderBaseInfo.getOrderStatus()) || PayStatusEnum.REFUND_PART.getCode().equals(orderBaseInfo.getPayStatus()) || PayStatusEnum.REFUND_ALL.getCode().equals(orderBaseInfo.getPayStatus()) || PayStatusEnum.REFUND_ALL_PART.getCode().equals(orderBaseInfo.getPayStatus())) {
            orderDetailVO.setCompletedTime(orderBaseInfo.getCompletedTime());
        } else if (OrderStatusEnum.CANCELED.getCode().equals(orderBaseInfo.getOrderStatus())) {
            orderDetailVO.setCompletedTime(orderBaseInfo.getChangedAt());
        }
        if (CollectionUtil.isNotEmpty(storeIdAndStoreInfoMap) && Objects.nonNull(storeIdAndStoreInfoMap.get(orderDetailVO.getStoreId()))) {
            orderDetailVO.setStoreName(storeIdAndStoreInfoMap.get(orderDetailVO.getStoreId()).getStoreName());
        }
        if (CollectionUtil.isNotEmpty(supplierNameToMap) && Objects.nonNull(supplierNameToMap.get(orderDetailVO.getSupplierId()))) {
            orderDetailVO.setSupplierName(supplierNameToMap.get(orderDetailVO.getSupplierId()));
        }
        //cms订单状态
        CmsPageOrderStatusEnum cmsPageOrderStatusEnum = CmsPageOrderStatusEnum.getCmsPageOrderStatusEnumByOrderEnumCode(orderBaseInfo.getOrderSubStatus());
        if (Objects.nonNull(cmsPageOrderStatusEnum)) {
            orderDetailVO.setOrderSubStatus(cmsPageOrderStatusEnum.getCode());
            orderDetailVO.setOrderSubStatusName(cmsPageOrderStatusEnum.getName());
        }
        //收货地址信息
        if (Objects.nonNull(orderReceiverInfoMongo)) {
            orderDetailVO.setReceiverAddress(orderReceiverInfoMongo.getProvince() + orderReceiverInfoMongo.getCity() + orderReceiverInfoMongo.getCounty() + orderReceiverInfoMongo.getDetailAddress());
            orderDetailVO.setReceiverName(orderReceiverInfoMongo.getReceiverName());
            orderDetailVO.setUserPhone(orderReceiverInfoMongo.getPhone());
            orderDetailVO.setCityId(orderReceiverInfoMongo.getCityId());
            orderDetailVO.setDetailAddress(orderReceiverInfoMongo.getDetailAddress());
        }
        //售后按钮
        orderDetailVO.setAddPostsaleChannel(setCmsOrderBaseInfoVoAddPostsaleChannel(orderBaseInfo.getOrderSubStatus(), orderDetailVO.getOrderSn()));
        //支付信息
        CmsOrderDetailVO.OrderPayInfo orderPayInfo = CmsOrderDetailVO.OrderPayInfo.builder()
                .payTotalAmount(BigDecimalUtil.fen2Yuan(orderBaseInfo.getPayTotalAmount()))
                .orderTotalAmount(Objects.isNull(orderBaseInfo.getOriginalTotalAmount()) || orderBaseInfo.getOriginalTotalAmount() == 0L ? BigDecimalUtil.fen2Yuan(orderBaseInfo.getProductTotalAmount() + orderBaseInfo.getDeliveryAmount()) : BigDecimalUtil.fen2Yuan(orderBaseInfo.getOriginalTotalAmount() + orderBaseInfo.getDeliveryAmount()))
                .productTotalAmount(BigDecimalUtil.fen2Yuan(orderBaseInfo.getProductTotalAmount()))
                .deliveryAmount(BigDecimalUtil.fen2Yuan(orderBaseInfo.getDeliveryAmount()))
                .discountAmount(Objects.isNull(orderBaseInfo.getOriginalTotalAmount()) || orderBaseInfo.getOriginalTotalAmount() == 0 || orderBaseInfo.getOriginalTotalAmount() - orderBaseInfo.getProductTotalAmount() == 0 ? null : BigDecimalUtil.fen2Yuan(orderBaseInfo.getOriginalTotalAmount() - orderBaseInfo.getProductTotalAmount()))
                .build();
        if (!PayStatusEnum.NOT_PAID.getCode().equals(orderBaseInfo.getPayStatus())) {
            orderPayInfo.setPayTransactionId(orderBaseInfo.getPayTransactionId());
            orderPayInfo.setPayType(orderBaseInfo.getPayType());
            orderPayInfo.setPayTypeName(PayTypeEnum.getNameByCode(orderBaseInfo.getPayType()));
            orderPayInfo.setPayStatus(orderBaseInfo.getPayStatus());
            orderPayInfo.setPayStatusName(PayStatusEnum.getDescriptionByValue(orderBaseInfo.getPayStatus()));
            orderPayInfo.setPaymentTime(orderBaseInfo.getPaymentTime());
            orderPayInfo.setPayChannel(orderBaseInfo.getPayChannel());
            orderPayInfo.setPayChannelName(Objects.nonNull(orderBaseInfo.getPayChannel()) ? ChannelType.getChannelTypeByCode(orderBaseInfo.getPayChannel()).getChannelDesc() : CharSequenceUtil.EMPTY);
        }
        if (PayTypeEnum.PAY_ZFB_AL_YB.getCode().equals(orderBaseInfo.getPayType())) {
            //医保支付明细
            List<PaymentHisPayDetailResponse> paymentHisPayDetail = orderService.getPaymentHisPayDetail(orderBaseInfo.getOrderSn());
            orderPayInfo.setPaymentHisPayDetail(paymentHisPayDetail);
        }
        orderDetailVO.setOrderPayInfo(orderPayInfo);
        //订单明细
        List<OrderInfoMongoDO.OrderItemMongoDO> orderItemList = orderInfoMongoDO.getOrderItemList();
        if (CollectionUtil.isNotEmpty(orderItemList)) {
            Set<String> codeList = orderItemList.stream().filter(s -> Objects.nonNull(s.getDiscountInfo())).map(s -> s.getDiscountInfo().getDiscountDeatilInfoList().iterator().next().getCode()).collect(Collectors.toSet());
            Set<Long> doctorIds = orderItemList.stream().map(s -> s.getDoctorId()).collect(Collectors.toSet());
            List<DoctorInfoVO> doctorList = doctorRemotePlusService.getDoctorInfoByIds(doctorIds);
            Map<String, ProductDiscountInfoVO> discountInfoVOMap = Maps.newHashMap();
            if (CollectionUtil.isNotEmpty(codeList)) {
                discountInfoVOMap.putAll(storeSkuRemotePlusService.getDiscountInfo(codeList).stream().collect(Collectors.toMap(ProductDiscountInfoVO::getDiscountCode, Function.identity())));
            }
            List<CmsOrderDetailVO.OrderProductInfo> orderProductInfoList = Lists.newArrayList();
            for (OrderInfoMongoDO.OrderItemMongoDO orderItemMongoDO : orderItemList) {
                CmsOrderDetailVO.OrderProductInfo orderProductInfo = CmsOrderDetailVO.OrderProductInfo.builder()
                        .buyWay(orderItemMongoDO.getBuyWay())
                        .buyWayName(BuyWayEnum.getByCode(orderItemMongoDO.getBuyWay()).getName())
                        .recommendId(orderItemMongoDO.getBusinessId())
                        .prescriptionSn(orderItemMongoDO.getBusinessSn())
                        .skuCode(orderItemMongoDO.getSkuCode())
                        .skuName(orderItemMongoDO.getSkuName())
                        .packValue(orderItemMongoDO.getPackValue())
                        .productAmount(BigDecimalUtil.fen2Yuan(orderItemMongoDO.getProductAmount()))
                        .quantity(BigDecimal.valueOf(orderItemMongoDO.getQuantity()))
                        .payAmount(BigDecimalUtil.fen2Yuan(orderItemMongoDO.getPayAmount()))
                        .doctorId(orderItemMongoDO.getDoctorId())
                        .build();
                if (OrderTypeEnum.isChineseMedicineType(orderBaseInfo.getOrderType())) {
                    orderProductInfo.setQuantity(BigDecimalUtil.mg2g(orderProductInfo.getQuantity().longValue()));
                } else {
                    Integer discountAmount = orderItemMongoDO.getProductAmount() - orderItemMongoDO.getOneSkuPayAmount();
                    orderProductInfo.setDiscountAmount(discountAmount == 0L ? null : BigDecimalUtil.fen2Yuan(discountAmount));
                }
                if (Objects.nonNull(orderItemMongoDO.getDiscountInfo()) && CollectionUtil.isNotEmpty(orderItemMongoDO.getDiscountInfo().getDiscountDeatilInfoList())) {
                    String code = orderItemMongoDO.getDiscountInfo().getDiscountDeatilInfoList().iterator().next().getCode();
                    ProductDiscountInfoVO productDiscountInfoVO = discountInfoVOMap.get(code);
                    if (Objects.nonNull(productDiscountInfoVO)) {
                        orderProductInfo.setDiscountInfo(getorderDiscountInfo(productDiscountInfoVO, orderItemMongoDO.getProductAmount().longValue() - orderItemMongoDO.getOneSkuPayAmount().longValue()));
                    }
                }
                orderProductInfo.setProductTotalAmount(BigDecimalUtil.fen2Yuan(orderProductInfo.getQuantity().longValue() * orderItemMongoDO.getProductAmount()));
                //获取医生姓名
                if (Objects.nonNull(orderProductInfo.getDoctorId())) {
                    Optional<String> doctorName = doctorList.stream().filter(doctorInfoVO -> doctorInfoVO.getId().equals(orderProductInfo.getDoctorId())).map(DoctorInfoVO::getName).findFirst();
                    doctorName.ifPresent(orderProductInfo::setDoctorName);
                }
                //计算优惠总价
                orderProductInfo.setDiscountTotalAmount(Objects.isNull(orderProductInfo.getDiscountAmount()) ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : BigDecimalUtil.fen2Yuan(orderItemMongoDO.getProductAmount() * orderItemMongoDO.getQuantity() - orderItemMongoDO.getPayAmount()));
                orderProductInfoList.add(orderProductInfo);
                log.info("queryOrderDetail 优惠单价:{},优惠总价:{}",orderProductInfo.getDiscountAmount(), orderProductInfo.getDiscountTotalAmount() );
            }
            //医生信息提到订单明细
            if (CollectionUtil.isNotEmpty(orderProductInfoList)){
                orderDetailVO.setDoctorName(orderProductInfoList.get(0).getDoctorName());
                orderDetailVO.setDoctorId(orderProductInfoList.get(0).getDoctorId());
            }
            orderDetailVO.setOrderProductInfoList(orderProductInfoList);
        }
        //物流信息
        OrderInfoMongoDO.LogisticsOrderMongoDO logisticsOrderMongoDO = orderInfoMongoDO.getLogisticsOrderMongoDO();
        if (Objects.nonNull(logisticsOrderMongoDO) && StrUtil.isNotBlank(logisticsOrderMongoDO.getOrderSn())) {
            LogisticsCompanyDO logisticsCompanyDO = logisticsCompanyService.getLogisticsCompanyById(logisticsOrderMongoDO.getLogisticsCompanyId());
            CmsOrderDetailVO.OrderLogisticInfo orderLogisticInfo = CmsOrderDetailVO.OrderLogisticInfo.builder()
                    .logisticsCompanyName(Objects.nonNull(logisticsCompanyDO) ? logisticsCompanyDO.getName() : CharSequenceUtil.EMPTY)
                    .deliveryId(logisticsOrderMongoDO.getDeliveryId())
                    .deliveryTime(orderBaseInfo.getDeliveryTime())
                    .build();
            orderDetailVO.setOrderLogisticInfo(orderLogisticInfo);
        }
        //发票信息
        List<OrderInfoMongoDO.OrderInvoiceMongoDO> orderInvoiceMongoDOList = orderInfoMongoDO.getOrderInvoiceMongoDOList();
        if (CollectionUtil.isNotEmpty(orderInvoiceMongoDOList)) {
            OrderInfoMongoDO.OrderInvoiceMongoDO orderInvoiceMongoDO = orderInvoiceMongoDOList.stream().max(Comparator.comparing(OrderInfoMongoDO.OrderInvoiceMongoDO::getId)).get();
            CmsOrderDetailVO.OrderInvoiceInfo orderInvoiceInfo = CmsOrderDetailVO.OrderInvoiceInfo.builder()
                    .invoiceStatus(orderInvoiceMongoDO.getInvoiceStatus())
                    .invoiceStatusName(InvoiceStatusEnum.getByCode(orderInvoiceMongoDO.getInvoiceStatus()).getName())
                    .invoiceNum(orderInvoiceMongoDO.getInvoiceNum())
                    .createdTime(orderInvoiceMongoDO.getCreatedAt())
                    .issueTime(InvoiceStatusEnum.INVOICE_SUCCESS.getCode().equals(orderInvoiceMongoDO.getInvoiceStatus()) ? DateUtil.toLocalDateTime(orderInvoiceMongoDO.getIssueTime()) : null)
                    .build();
            orderDetailVO.setOrderInvoiceInfo(orderInvoiceInfo);
        }
        //售后信息
        List<OrderInfoMongoDO.PostsaleMongoDO> postsaleMongoDOList = orderInfoMongoDO.getPostsaleMongoDOList();
        if (CollectionUtil.isNotEmpty(postsaleMongoDOList)) {
            postsaleMongoDOList = postsaleMongoDOList.stream().sorted(Comparator.comparingLong(OrderInfoMongoDO.PostsaleMongoDO::getId).reversed()).collect(Collectors.toList());
            List<CmsOrderDetailVO.OrderPostsaleInfo> orderPostsaleInfoList = Lists.newArrayList();
            for (OrderInfoMongoDO.PostsaleMongoDO postsaleMongoDO : postsaleMongoDOList) {
                CmsOrderDetailVO.OrderPostsaleInfo orderPostsaleInfo = CmsOrderDetailVO.OrderPostsaleInfo.builder()
                        .postsaleSn(postsaleMongoDO.getPostsaleSn())
                        .receiverName(postsaleMongoDO.getReceiver())
                        .postsaleType(postsaleMongoDO.getPostsaleType())
                        .postsaleTypeName(PostsaleTypeEnum.val(postsaleMongoDO.getPostsaleType()).getContent())
                        .returnAmount(Objects.nonNull(postsaleMongoDO.getReturnPrice()) && postsaleMongoDO.getReturnPrice() != 0 ? BigDecimalUtil.fen2Yuan(postsaleMongoDO.getReturnPrice()) : null)
                        .returnShouldAmount(BigDecimalUtil.fen2Yuan(postsaleMongoDO.getReturnShould()))
                        .createdTime(postsaleMongoDO.getCreatedAt())
                        .refundTime(PostsaleStatusEnum.RECEIVED_REFUND.getCode().equals(postsaleMongoDO.getPostsaleStatus()) || PostsaleStatusEnum.NO_RECEIVED_REFUND.getCode().equals(postsaleMongoDO.getPostsaleStatus()) ? postsaleMongoDO.getRefundAt() : null)
                        .postsaleStatus(postsaleMongoDO.getPostsaleStatus())
                        .postsaleStatusName(PostsaleStatusEnum.getContentByCode(postsaleMongoDO.getPostsaleStatus()))
                        .build();
                orderPostsaleInfoList.add(orderPostsaleInfo);
            }
            orderDetailVO.setOrderPostsaleInfoList(orderPostsaleInfoList);
        }
        //日志信息
        List<CmsOrderLogInfoVO> cmsOrderLogInfoList = getCmsOrderLogInfoList(orderBaseInfo.getOrderSn());
        orderDetailVO.setCmsOrderLogInfoVO(cmsOrderLogInfoList);
        //隐藏协定方订单明细
        orderDetailVO.hideAgreementProductInfoList();
        return orderDetailVO;
    }

    /**
     * 订单类型枚举值集合
     *
     * @return
     */
    @Override
    public List<OrderTypeVO> getOrderTypeList() {
        List<OrderTypeEnum> orderTypeEnumList = Lists.newArrayList(OrderTypeEnum.CHINESE_MEDICINE_TYPE, OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE, OrderTypeEnum.WESTERN_MEDICINE_TYPE, OrderTypeEnum.HEALTH_MEDICINE_TYPE);
        List<OrderTypeVO> result = Lists.newArrayList();
        for (OrderTypeEnum orderTypeEnum : orderTypeEnumList) {
            OrderTypeVO orderTypeVO = OrderTypeVO.builder()
                    .code(orderTypeEnum.getCode())
                    .name(orderTypeEnum.getName() + "订单")
                    .build();
            result.add(orderTypeVO);
        }
        return result;
    }

    /**
     * 获取订单详情[发起售后前]
     *
     * @param orderSn
     * @return
     */
    @Override
    public OrderInfoBeforePostsaleVO getOrderInfoBeforePostsale(String orderSn) {
        OrderDO orderDO = orderService.findByOrderSn(orderSn);
        if (Objects.isNull(orderDO)) {
            throw new BusinessException("获取订单信息失败");
        }
        //店铺信息
        Map<Long, StoreInfoResponse> storeIdAndStoreInfoMap = productStoreRemotePlusService.queryByIds(Sets.newHashSet(orderDO.getStoreId())).stream().collect(Collectors.toMap(StoreInfoResponse::getId, Function.identity()));
        //供应商信息
        Map<Long, String> supplierNameToMap = supplierRemotePlusService.getSupplierNameToMap(Sets.newHashSet(orderDO.getSupplierId()));
        //收货地址信息
        OrderReceiverDO orderReceiverDO = orderReceiverService.findReceiverByOrderSn(orderDO.getParentOrderSn());
        //订单明细
        List<OrderItemDO> orderItemDOList = orderItemService.findItemsByOrderSn(orderSn);
        OrderInfoBeforePostsaleVO postsaleVO = OrderInfoBeforePostsaleVO.builder()
                .orderSn(orderDO.getOrderSn())
                .storeId(orderDO.getStoreId())
                .supplierId(orderDO.getSupplierId())
                .orderSubStatus(orderDO.getOrderSubStatus())
                .orderType(orderDO.getOrderType())
                .orderTypeName(OrderTypeEnum.getByCode(orderDO.getOrderType()).getName())
                .payTotalAmount(BigDecimalUtil.fen2Yuan(orderDO.getPayTotalAmount()))
                .freightReal(BigDecimalUtil.fen2Yuan(orderDO.getDeliveryAmount()))
                .build();
        if (CollectionUtil.isNotEmpty(storeIdAndStoreInfoMap) && Objects.nonNull(storeIdAndStoreInfoMap.get(postsaleVO.getStoreId()))) {
            postsaleVO.setStoreName(storeIdAndStoreInfoMap.get(postsaleVO.getStoreId()).getStoreName());
        }
        if (CollectionUtil.isNotEmpty(supplierNameToMap) && Objects.nonNull(supplierNameToMap.get(postsaleVO.getSupplierId()))) {
            postsaleVO.setSupplierName(supplierNameToMap.get(postsaleVO.getSupplierId()));
        }
        if (Objects.nonNull(orderReceiverDO)) {
            postsaleVO.setReceiver(orderReceiverDO.getReceiverName());
            postsaleVO.setPhone(orderReceiverDO.getPhone());
        }
        //cms订单状态
        CmsPageOrderStatusEnum cmsPageOrderStatusEnum = CmsPageOrderStatusEnum.getCmsPageOrderStatusEnumByOrderEnumCode(orderDO.getOrderSubStatus());
        if (Objects.nonNull(cmsPageOrderStatusEnum)) {
            postsaleVO.setOrderSubStatusName(cmsPageOrderStatusEnum.getName());
        }
        if (CollectionUtil.isNotEmpty(orderItemDOList)) {
            Set<String> codeList = orderItemDOList.stream().filter(s -> Objects.nonNull(s.getDiscountInfo())).map(s -> s.getDiscountInfo().getDiscountDeatilInfoList().iterator().next().getCode()).collect(Collectors.toSet());
            Map<String, ProductDiscountInfoVO> discountInfoVOMap = Maps.newHashMap();
            if (CollectionUtil.isNotEmpty(codeList)) {
                discountInfoVOMap.putAll(storeSkuRemotePlusService.getDiscountInfo(codeList).stream().collect(Collectors.toMap(ProductDiscountInfoVO::getDiscountCode, Function.identity())));
            }
            List<OrderItemPrescriptionDO> orderItemPrescriptionDOList = orderItemPrescription.getOrderItemPrescriptionListByOrderSn(orderDO.getOrderSn());
            Map<Long, List<OrderItemPrescriptionDO>> BusinessIdAndOrderItemPrescriptionDOMap = orderItemPrescriptionDOList.stream().collect(Collectors.groupingBy(OrderItemPrescriptionDO::getBusinessId));
            List<OrderInfoBeforePostsaleVO.OrderProductInfo> orderProductInfoList = Lists.newArrayList();
            for (OrderItemDO orderItemDO : orderItemDOList) {
                OrderInfoBeforePostsaleVO.OrderProductInfo orderProductInfo = OrderInfoBeforePostsaleVO.OrderProductInfo.builder()
                        .buyWay(orderItemDO.getBuyWay())
                        .buyWayName(BuyWayEnum.getByCode(orderItemDO.getBuyWay()).getName())
                        .skuCode(orderItemDO.getSkuCode())
                        .skuName(orderItemDO.getSkuName())
                        .packValue(orderItemDO.getPackValue())
                        .productAmount(BigDecimalUtil.fen2Yuan(orderItemDO.getProductAmount()))
                        .oneSkuAmount(BigDecimalUtil.fen2Yuan(orderItemDO.getOneSkuPayAmount()))
                        .buyQuantity(BigDecimal.valueOf(orderItemDO.getQuantity()))
                        .returnQuantity(BigDecimal.valueOf(orderItemDO.getQuantity()))
                        .payAmount(BigDecimalUtil.fen2Yuan(orderItemDO.getPayAmount()))
                        .build();
                if (OrderTypeEnum.isChineseMedicineType(orderDO.getOrderType())) {
                    orderProductInfo.setBuyQuantity(BigDecimalUtil.mg2g(orderProductInfo.getBuyQuantity().longValue()));
                    orderProductInfo.setReturnQuantity(orderProductInfo.getBuyQuantity());
                }
                if (CollectionUtil.isNotEmpty(BusinessIdAndOrderItemPrescriptionDOMap.get(orderItemDO.getBusinessId()))) {
                    orderProductInfo.setPrescriptionSn(BusinessIdAndOrderItemPrescriptionDOMap.get(orderItemDO.getBusinessId()).iterator().next().getBusinessSn());
                }
                if (Objects.nonNull(orderItemDO.getDiscountInfo()) && CollectionUtil.isNotEmpty(orderItemDO.getDiscountInfo().getDiscountDeatilInfoList())) {
                    String code = orderItemDO.getDiscountInfo().getDiscountDeatilInfoList().iterator().next().getCode();
                    ProductDiscountInfoVO productDiscountInfoVO = discountInfoVOMap.get(code);
                    if (Objects.nonNull(productDiscountInfoVO)) {
                        orderProductInfo.setDiscountInfo(getorderDiscountInfo(productDiscountInfoVO, orderItemDO.getProductAmount().longValue() - orderItemDO.getOneSkuPayAmount().longValue()));
                    }
                }
                orderProductInfoList.add(orderProductInfo);
            }
            postsaleVO.setOrderProductInfoList(orderProductInfoList);
        }
        return postsaleVO;
    }

    /**
     * 构建商品明细单个优惠信息
     *
     * @param productDiscountInfoVO
     * @param discountAmount        单sku优惠价格(分)
     * @return
     */
    @Override
    public String getorderDiscountInfo(ProductDiscountInfoVO productDiscountInfoVO, Long discountAmount) {
        String discountFormat = "【%s】%s(%s) -%s元";
        return String.format(discountFormat, DiscountType.getEnumByCode(productDiscountInfoVO.getType()).getValue(), productDiscountInfoVO.getDiscountName(), productDiscountInfoVO.getId(), BigDecimalUtil.fen2Yuan(discountAmount));
    }

    @Override
    public List<CmsOrderInfoVO> queryOrderListByRecomId(Long recomId) {
        if (Objects.isNull(recomId)) {
            return Lists.newArrayList();
        }
        List<OrderItemDO> orderItemDOList = orderItemService.findItemsByBusinessIds(Sets.newHashSet(recomId));
        List<OrderDO> orderDOList = orderService.findByOrderSnList(orderItemDOList.stream().map(OrderItemDO::getOrderSn).distinct().collect(Collectors.toList()));
        List<OrderReceiverDO> orderReceiverDOList = orderReceiverService.findReceiverByOrderSns(orderDOList.stream().map(OrderDO::getParentOrderSn).collect(Collectors.toSet()));
        Map<String, OrderReceiverDO> orderReceiverDOMap = orderReceiverDOList.stream().collect(Collectors.toMap(OrderReceiverDO::getOrderSn, Function.identity()));
        Map<Integer, CmsPageOrderStatusEnum> cmsPageOrderStatusEnumMap = CmsPageOrderStatusEnum.getCmsPageOrderStatusEnumByOrderEnumCode(orderDOList.stream().map(OrderDO::getOrderSubStatus).collect(Collectors.toSet()));
        List<CmsOrderInfoVO> result = Lists.newArrayList();
        for (OrderDO orderDO : orderDOList) {
            if (OrderTypeEnum.VIRTUAL_ORDER.getCode().equals(orderDO.getOrderType())) {
                continue;
            }
            CmsOrderInfoVO cmsOrderInfoVO = CmsOrderInfoVO.builder()
                    .orderSn(orderDO.getOrderSn())
                    .userId(orderDO.getUserId())
                    .receiverName(orderReceiverDOMap.get(orderDO.getParentOrderSn()).getReceiverName())
                    .productTotalAmount(BigDecimalUtil.fen2Yuan(orderDO.getProductTotalAmount()))
                    .deliveryAmount(BigDecimalUtil.fen2Yuan(orderDO.getDeliveryAmount()))
                    .payTotalAmount(BigDecimalUtil.fen2Yuan(orderDO.getPayTotalAmount()))
                    .orderCreateTime(orderDO.getCreatedAt())
                    .build();
            CmsPageOrderStatusEnum cmsPageOrderStatusEnum = cmsPageOrderStatusEnumMap.get(orderDO.getOrderSubStatus());
            if (Objects.nonNull(cmsPageOrderStatusEnum)) {
                cmsOrderInfoVO.setOrderSubStatus(cmsPageOrderStatusEnum.getCode());
                cmsOrderInfoVO.setOrderSubStatusName(cmsPageOrderStatusEnum.getName());
            }
            result.add(cmsOrderInfoVO);
        }
        return result;
    }

    /**
     * 重新设置订单状态
     * cms页面订单状态 [A,B,C] -> 对应后端订单状态 D
     * 那么页面传入 B 时,查询出来的后端的订单 D 不知道该转成 ABC 哪一个状态,所以只好跟入参状态保持一致
     */
    private void againSetOrderStatus(CmsOrderInfoVO cmsOrderInfoVO, Integer orderSubStatus) {
        if (Objects.isNull(orderSubStatus)) {
            return;
        }
        cmsOrderInfoVO.setOrderSubStatus(orderSubStatus);
        String orderSubStatusName = Optional.ofNullable(CmsPageOrderStatusEnum.getEnumByCode(orderSubStatus)).map(CmsPageOrderStatusEnum::getName).orElse("");
        cmsOrderInfoVO.setOrderSubStatusName(orderSubStatusName);
    }

    /**
     * 默认参数组装
     * 1.默认查询创建时间一月内的订单
     * 2.默认查询所有子订单
     *
     * @param cmsOrderRequest
     * @return
     */
    private void buildDefaultParam(CmsOrderRequest cmsOrderRequest) {
        if (Objects.nonNull(cmsOrderRequest.getOrderSubStatus())) {
            List<Integer> orderStatusLists = CmsPageOrderStatusEnum.getOrderStatusCodesByCmsEnumCode(cmsOrderRequest.getOrderSubStatus());
            if (CollectionUtils.isEmpty(orderStatusLists)) {
                return;
            }
            cmsOrderRequest.setOrderSubStatusList(orderStatusLists);
        }
        if (StrUtil.isNotEmpty(cmsOrderRequest.getParentOrderSn())) {
            OrderCombineDO orderCombineDO = orderCombineService.findByOrderSn(cmsOrderRequest.getParentOrderSn());
            cmsOrderRequest.setParentOrderSn(Optional.ofNullable(orderCombineDO).map(OrderCombineDO::getMallOrderSn).orElse(null));
        }
        if (Objects.isNull(cmsOrderRequest.getOrderType())) {
            //默认查询所有子订单-不包含虚拟订单
            List<Integer> orderTypeList = Lists.newArrayList(OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode(),
                    OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode(),
                    OrderTypeEnum.HEALTH_MEDICINE_TYPE.getCode(),
                    OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode());
            cmsOrderRequest.setOrderTypeList(orderTypeList);
        }

    }

    /**
     * 订单发起售后按钮展示逻辑
     *
     * @param orderSubStatus
     */
    public Integer setCmsOrderBaseInfoVoAddPostsaleChannel(Integer orderSubStatus, String orderSn) {
        if (OrderStatusEnum.WAIT_DELIVER_SUB_WAIT_CHECK.getCode().equals(orderSubStatus) || OrderStatusEnum.WAIT_DELIVER_SUB_AUTO_PASS.getCode().equals(orderSubStatus) ||
                OrderStatusEnum.WAIT_DELIVER_SUB_CMS_PASS.getCode().equals(orderSubStatus) || OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_FAILED.getCode().equals(orderSubStatus) ||
                OrderStatusEnum.WAIT_DELIVER_SUB_PHARMACY_RECEIVED_FAILED.getCode().equals(orderSubStatus)) {
            //允许整单取消
            return CmsOrderInfoVO.POSTSALE_BUTTON_DIRECT_ADD;
        }
        if (OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED.getCode().equals(orderSubStatus) || OrderStatusEnum.WAIT_DELIVER_SUB_PHARMACY_RECEIVED_SUCCEED.getCode().equals(orderSubStatus) ||
                OrderStatusEnum.WAIT_RECEIVING_SUB_HAS_LOGISTICS.getCode().equals(orderSubStatus) || OrderStatusEnum.WAIT_RECEIVING_SUB_HAS_NOT_LOGISTICS.getCode().equals(orderSubStatus) ||
                OrderStatusEnum.FINISHED_SUB_FINISHED.getCode().equals(orderSubStatus)) {
            if (postSale2OrderPlusService.checkOrderHasUnfinishedPostSale(orderSn)) {
                //存在未完成售后单
                return CmsOrderInfoVO.POSTSALE_BUTTON_NONE;
            }
            // 允许发起售后
            return CmsOrderInfoVO.POSTSALE_BUTTON_ADD;
        }
        return CmsOrderInfoVO.POSTSALE_BUTTON_NONE;
    }

    /**
     * 获取操作日志信息
     *
     * @param orderSn
     * @return
     */
    private List<CmsOrderLogInfoVO> getCmsOrderLogInfoList(String orderSn) {
        List<OrderOperateHistoryDO> orderOperateHistoryList = orderOperateHistoryService.findByOrderSn(orderSn);
        List<CmsOrderLogInfoVO> cmsOrderLogInfoList = Lists.newArrayListWithExpectedSize(orderOperateHistoryList.size());
        orderOperateHistoryList.forEach(orderOperateHistoryDO -> {
            CmsOrderLogInfoVO cmsOrderLogInfoVO = new CmsOrderLogInfoVO();
            cmsOrderLogInfoVO.setCreateAt(orderOperateHistoryDO.getCreatedAt());
            //转换订单状态和备注信息
            CmsPageOrderStatusEnum pageOrderStatusEnum = CmsPageOrderStatusEnum.getCmsPageOrderStatusEnumByOrderEnumCode(orderOperateHistoryDO.getAfterOrderSubStatus());
            if (Objects.nonNull(pageOrderStatusEnum)) {
                cmsOrderLogInfoVO.setOperateStatus(pageOrderStatusEnum.getCode());
                cmsOrderLogInfoVO.setRemark(pageOrderStatusEnum.getOrderRemark(orderOperateHistoryDO.getRemark()));
            } else {
                cmsOrderLogInfoVO.setOperateStatus(0);
                cmsOrderLogInfoVO.setRemark("");
            }
            cmsOrderLogInfoVO.setUserId(orderOperateHistoryDO.getOperateUserId());
            cmsOrderLogInfoVO.setUserName(userRemotePlusService.getUserNameByIdAndUserType(orderOperateHistoryDO.getOperateUserId(), orderOperateHistoryDO.getOperateType()));
            cmsOrderLogInfoList.add(cmsOrderLogInfoVO);
        });
        return cmsOrderLogInfoList;
    }
}


