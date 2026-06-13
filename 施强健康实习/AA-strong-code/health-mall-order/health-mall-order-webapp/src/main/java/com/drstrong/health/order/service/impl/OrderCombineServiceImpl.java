package com.drstrong.health.order.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.*;
import cn.hutool.json.JSONUtil;
import cn.strong.common.exception.BusinessRequestException;
import cn.strong.common.exception.ParamValiateException;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import com.alibaba.excel.util.DateUtils;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.order.config.OrderConfig;
import com.drstrong.health.order.constants.constant.OrderConstant;
import com.drstrong.health.order.constants.enums.*;
import com.drstrong.health.order.dao.mybatis.OrderCombineMapper;
import com.drstrong.health.order.dao.mysql.OrderOperateHistoryDO;
import com.drstrong.health.order.dao.mysql.query.OrderCombineQuery;
import com.drstrong.health.order.facade.HisPayFacade;
import com.drstrong.health.order.feign.IB2cFeignClient;
import com.drstrong.health.order.model.dto.OrderStatusDTO;
import com.drstrong.health.order.model.entity.*;
import com.drstrong.health.order.model.old.order.OrderPaidByOthersInfoVO;
import com.drstrong.health.order.model.old.order.OrderPayInfoVO;
import com.drstrong.health.order.model.old.prescription.MallPrescriptionDTO;
import com.drstrong.health.order.model.request.OrderListRequest;
import com.drstrong.health.order.model.request.UpdateOrderAddressRequest;
import com.drstrong.health.order.model.request.invoice.InvoiceBuildRequest;
import com.drstrong.health.order.model.request.order.QueryOrderExtendRequest;
import com.drstrong.health.order.model.response.UpdateOrderAddressResp;
import com.drstrong.health.order.model.response.invoice.InvoiceBuildResponse;
import com.drstrong.health.order.model.response.order.*;
import com.drstrong.health.order.model.vo.*;
import com.drstrong.health.order.mq.OrderAutoCheckDelayHandler;
import com.drstrong.health.order.mq.OrderOperateHandler;
import com.drstrong.health.order.mq.OrderQueryPayDelayHandler;
import com.drstrong.health.order.mq.model.event.SyncOrderInfoToMongoEvent;
import com.drstrong.health.order.remote.api.order.OrderLogisticsRemoteApi;
import com.drstrong.health.order.remote.old.IPatientFeignClient;
import com.drstrong.health.order.remote.outer.B2cRemoteService;
import com.drstrong.health.order.remote.outer.PrescriptionRemoteService;
import com.drstrong.health.order.remote.outer.plus.B2cRemotePlusService;
import com.drstrong.health.order.remote.outer.plus.PayRemotePlusService;
import com.drstrong.health.order.remote.outer.plus.ProductChinesePlusService;
import com.drstrong.health.order.remote.outer.plus.ProductRemotePlusService;
import com.drstrong.health.order.service.*;
import com.drstrong.health.order.service.order.OrderQueryFactory;
import com.drstrong.health.order.utils.BigDecimalUtil;
import com.drstrong.health.order.utils.PatientUtil;
import com.drstrong.health.order.utils.RedisKeyUtils;
import com.drstrong.health.payment.model.response.inner.CommonResponse;
import com.drstrong.health.payment.model.response.inner.OrderPayInfoDTO;
import com.drstrong.health.payment.mq.model.PayNotifyBusinessMsg;
import com.drstrong.health.payment.remote.api.PayFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.UcUserIdDTO;
import com.drstrong.health.user.vo.BusinessUserVO;
import com.drstrong.health.user.vo.patient.SimplePatientVO;
import com.drstrong.health.ware.model.result.ResultVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.bo.b2c.ShippingInfoBO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.drstrong.health.order.utils.RedisKeyUtils.HEALTH_MALL_ORDER;

/**
 * @ClassName: OrderCombineServiceImpl
 * @Author:fant
 * @Description: 合并下单相关的service实现类
 * @Date:Create in 16:56 2022/8/5
 * @version: v2.0
 */
@Slf4j
@Service
public class OrderCombineServiceImpl extends CustomServiceImpl<OrderCombineMapper, OrderCombineDO> implements IOrderCombineService {

    @Resource
    private PayRemotePlusService payRemotePlusService;

    @Resource
    private IOrderCombineService orderCombineService;

    @Resource
    private OrderQueryPayDelayHandler orderQueryPayDelayHandler;

    @Resource
    private OrderOperateHandler orderOperateHandler;

    @Resource
    private IOrderService orderService;

    @Resource
    private ProductChinesePlusService productChinesePlusService;

    @Resource
    private IOrderInvoiceService orderInvoiceService;

    @Resource
    private OrderLogisticsRemoteApi orderLogisticsRemoteApi;

    @Resource
    private PayFacade payFacade;

    @Resource
    private IOrderItemService orderItemService;

    @Resource
    private UcUserFacade ucUserFacade;

    @Resource
    private IPatientFeignClient patientFeign;

    @Resource
    private IOrderOperateHistoryService orderOperateHistoryService;

    @Resource
    private IB2cFeignClient ib2cFeignClient;

    @Resource
    private ApplicationEventPublisher applicationEventPublisher;

    @Resource
    private HisPayFacade hisPayFacade;

    @Resource
    private IOrderItemPrescriptionService orderItemPrescriptionService;

    @Resource
    private IOrderPrescriptionService orderPrescriptionService;

    @Resource
    private ProductRemotePlusService productRemotePlusService;

    @Resource
    private PrescriptionRemoteService prescriptionRemoteService;

    @Resource
    private IOrderReceiverService orderReceiverService;

    @Resource
    private OrderPrescriptionInstanceService orderPrescriptionInstanceService;

    @Resource
    private OrderAutoCheckDelayHandler orderAutoCheckDelayHandler;

    @Resource
    private OrderConfig orderConfig;

    @Resource
    private B2cRemotePlusService b2cRemotePlusService;

    @Resource
    private RedissonClient redissonClient;

    @Resource
    private B2cRemoteService b2cRemoteService;

    @Value("${order.modify.address.prompt.text:订单已推送药房发货无法直接修改，仍需修改请拨打客服电话，服务时间：08:30-23:00}")
    private String modifyAddressPromptText;

    private static final Integer REMARK_LIMIT = 100;

    private static final String ORDER_AUDIT_CONTROL_KEY = HEALTH_MALL_ORDER + OrderConstant.COLON + "control";

    private static final Integer ORDER_REVIEW_CONTENT = 256;

    /**
     * 订单列表
     *
     * @param orderListRequest
     * @return
     */
    @Override
    public Page<OrderListInfoResponse> combineOrderList(OrderListRequest orderListRequest) {
        Page<OrderListInfoResponse> page = new Page<>(orderListRequest.getPageNo(), orderListRequest.getPageSize());
        //待付款订单信息
        if (OrderStatusEnum.isWaitPayment(orderListRequest.getOrderStatus())) {
            return page.setRecords(OrderQueryFactory.getByOrderStatus(orderListRequest.getOrderStatus()).getVirtualOrderPageV2(orderListRequest, page));
        }
        List<OrderListInfoResponse> chineseMedicinePage = OrderQueryFactory.getByOrderStatus(orderListRequest.getOrderStatus()).getOrderResponsePage(orderListRequest, page);
        return page.setRecords(chineseMedicinePage);
    }

    /**
     * 订单详情
     *
     * @param orderSn 虚拟父订单编号/子订单编号
     * @return
     */
    @Override
    public OrderInfoDetailResponse getOrderDetail(String orderSn) {
        OrderDO orderDO = orderService.findByOrderSn(orderSn);
        if (Objects.isNull(orderDO)) {
            //待付款--虚拟父订单详情
            OrderCombineDO orderCombineDO = orderCombineService.findByOrderSn(orderSn);
            if (Objects.nonNull(orderCombineDO)) {
                return OrderQueryFactory.getByOrderStatus(OrderStatusEnum.WAIT_PAYMENT.getCode()).getOrderDetail(orderSn);
            }
        } else {
            return OrderQueryFactory.getByOrderStatus(OrderStatusEnum.DEFAULT.getCode()).getOrderDetail(orderSn);
        }
        return null;
    }

    /**
     * 获取订单支付信息
     *
     * @param orderSn 虚拟父订单编码
     * @return
     */
    private OrderPayInfoVO getOrderPayInfoVO(String orderSn) {
        CommonResponse<OrderPayInfoDTO> payerUcUserId = payFacade.getPayerUcUserId(orderSn);
        OrderPayInfoDTO orderPayInfoDTO = payerUcUserId.getData();
        Long payerUserId = orderPayInfoDTO.getPayByUserId();
        String payerName = payerUserId != 0 ? getPatientName(payerUserId) : "您的好友";
        return OrderPayInfoVO.builder()
                .payBy(payerName)
                .payTime(orderPayInfoDTO.getPayTime())
                .payWay(orderPayInfoDTO.getPayWay())
                .build();
    }

    /**
     * 订单他人代付
     *
     * @param orderSn 虚拟父订单编码
     * @return
     */
    @Override
    public OrderPaidByOthersInfoVO orderPaidByOthers(String orderSn) {
        log.info("start invoke orderPaidByOthers orderSn:{}", orderSn);
        //参数校验
        OrderCombineDO orderCombineDO = this.getByCombineOrderSn(orderSn);
        Ensure.that(orderCombineDO).isNotNull().orThrowBusinessException("虚拟父订单不存在");
        String createName = getPatientName(orderCombineDO.getUserId());
        String headUrl = patientFeign.getHeadUrl(orderCombineDO.getUserId()).getData().get(0);
        //订单商品详情
        List<OrderDetailInfoVO> orderDetailInfoVOList = buildOrderDetailInfoVOList(orderCombineDO);
        OrderPaidByOthersInfoVO orderPaidByOthersInfoVO = OrderPaidByOthersInfoVO.builder()
                .ucPatientId(orderCombineDO.getUserId())
                .headUrl(headUrl)
                .createdBy(createName)
                .orderId(orderCombineDO.getId())
                .orderSn(orderCombineDO.getOrderSn())
                .orderTime(DateUtil.date(orderCombineDO.getCreatedAt()))
                .realPayAmount(BigDecimalUtil.fen2Yuan(orderCombineDO.getPayTotalAmount()))
                .deliveryAmount(BigDecimalUtil.fen2Yuan(orderCombineDO.getDeliveryAmount()))
                .orderStatus(orderCombineDO.getOrderStatus())
                .payStatus(orderCombineDO.getPayStatus())
                .orderStatusName(OrderStatusEnum.getNameByCode(orderCombineDO.getOrderStatus()))
                .orderPayInfoVO(getOrderPayInfoVO(orderSn))
                .orderDetailInfoVOList(orderDetailInfoVOList)
                .itemQuantity(orderDetailInfoVOList.size())
                .timeLeft(((DateUtil.date(orderCombineDO.getCreatedAt()).getTime() + 60 * 60 * 1000) - System.currentTimeMillis()) / 1000)
                .build();
        log.info("end invoke orderPaidByOthersInfoVO:{}", JSONUtil.toJsonStr(orderPaidByOthersInfoVO));
        return orderPaidByOthersInfoVO;
    }

    /**
     * 构建他人代付订单商品明细
     *
     * @param orderCombineDO
     * @return
     */
    private List<OrderDetailInfoVO> buildOrderDetailInfoVOList(OrderCombineDO orderCombineDO) {
        List<OrderDO> orderDOList = orderService.findSubOrdersByParentOrderSn(orderCombineDO.getMallOrderSn());
        Map<Integer, List<OrderDO>> orderDOMap = orderDOList.stream().collect(Collectors.groupingBy(OrderDO::getOrderType));
        Map<String, Long> orderSnAndBussineseIdMap = Maps.newHashMap();
        Map<Long, MallPrescriptionDTO> prescriptionDTOMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(orderDOMap.get(OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode())) || CollectionUtil.isNotEmpty(orderDOMap.get(OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode()))) {
            orderSnAndBussineseIdMap.putAll(orderItemService.findItemsByOrderSns(orderDOList.stream().map(OrderDO::getOrderSn).collect(Collectors.toList())).stream().collect(Collectors.toMap(OrderItemDO::getOrderSn, OrderItemDO::getBusinessId, (v1, v2) -> v1)));
            prescriptionDTOMap.putAll(prescriptionRemoteService.getChinesePrescription(orderSnAndBussineseIdMap.values().stream().collect(Collectors.toSet())).stream().collect(Collectors.toMap(MallPrescriptionDTO::getPrescriptionId, Function.identity())));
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
                            .chineseDefaultImage(productRemotePlusService.getChinesefDefaultImage(mallPrescriptionDTO.getDosageType()))
                            .build();
                    orderListDetailInfoList.add(orderDetailInfoVO);
                }
            } else if (OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(orderType)) {
                //查询协定方名称
                List<OrderItemPrescriptionDO> orderItemPrescriptionDOList = orderItemPrescriptionService.getOrderItemPrescriptionListByOrderSn(orderDOList.stream().map(OrderDO::getOrderSn).collect(Collectors.toSet()));
                Map<String, List<OrderItemPrescriptionDO>> orderSnAndOrderItemPrescriptionDOListMap = orderItemPrescriptionDOList.stream().collect(Collectors.groupingBy(OrderItemPrescriptionDO::getOrderSn));
                List<OrderPrescriptionDO> orderPrescriptionDOList = orderPrescriptionService.findByOrderParentSnAndBusinessIdListAndType(orderCombineDO.getMallOrderSn(), orderItemPrescriptionDOList.stream().map(OrderItemPrescriptionDO::getBusinessId).collect(Collectors.toSet()), PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode());
                Map<Long, OrderPrescriptionDO> businessIdAndOrderPrescriptionDOMap = orderPrescriptionDOList.stream().collect(Collectors.toMap(OrderPrescriptionDO::getBusinessId, Function.identity()));
                for (OrderDO orderDO : orderDOs) {
                    MallPrescriptionDTO mallPrescriptionDTO = prescriptionDTOMap.get(orderSnAndBussineseIdMap.get(orderDO.getOrderSn()));
                    OrderDetailInfoVO orderDetailInfoVO = OrderDetailInfoVO.builder()
                            .supplierId(orderDO.getSupplierId())
                            .orderType(orderDO.getOrderType())
                            .payAmount(BigDecimalUtil.fen2Yuan(orderDO.getPayTotalAmount()))
                            .chineseDefaultImage(productRemotePlusService.getChinesefDefaultImage(mallPrescriptionDTO.getDosageType()))
                            .build();
                    if (CollectionUtil.isNotEmpty(orderSnAndOrderItemPrescriptionDOListMap) && Objects.nonNull(orderSnAndOrderItemPrescriptionDOListMap.get(orderDO.getOrderSn()))) {
                        Long businessId = orderSnAndOrderItemPrescriptionDOListMap.get(orderDO.getOrderSn()).iterator().next().getBusinessId();
                        if (CollectionUtil.isNotEmpty(businessIdAndOrderPrescriptionDOMap) && Objects.nonNull(businessIdAndOrderPrescriptionDOMap.get(businessId))) {
                            orderDetailInfoVO.setSkuName(businessIdAndOrderPrescriptionDOMap.get(businessId).getBusinessDesc());
                        }
                    }
                    orderListDetailInfoList.add(orderDetailInfoVO);
                }
            } else if (OrderTypeEnum.VIRTUAL_ORDER.getCode().equals(orderType)) {
                List<OrderItemDO> orderItemDOList = orderItemService.findItemsByOrderSns(orderDOs.stream().map(OrderDO::getOrderSn).collect(Collectors.toList()));
                Map<Long, List<OrderItemDO>> businessIdAndOrderItemDOListMap = orderItemDOList.stream().collect(Collectors.groupingBy(OrderItemDO::getBusinessId));
                businessIdAndOrderItemDOListMap.forEach((businessId, orderItemDOs) -> {
                    OrderDetailInfoVO orderDetailInfoVO = OrderDetailInfoVO.builder()
                            .orderType(OrderTypeEnum.VIRTUAL_ORDER.getCode())
                            .skuName(orderItemDOs.iterator().next().getSkuName())
                            .payAmount(BigDecimalUtil.fen2Yuan(orderItemDOs.stream().map(s -> BigDecimal.valueOf(s.getPayAmount())).reduce(BigDecimal.ZERO, BigDecimal::add)))
                            .build();
                    orderListDetailInfoList.add(orderDetailInfoVO);
                });
            } else if (OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode().equals(orderType) || OrderTypeEnum.HEALTH_MEDICINE_TYPE.getCode().equals(orderType)) {
                Map<String, OrderDO> orderSnAndOrderDOMap = orderDOs.stream().collect(Collectors.toMap(OrderDO::getOrderSn, Function.identity()));
                List<OrderItemDO> orderItemDOList = orderItemService.findItemsByOrderSns(orderDOs.stream().map(OrderDO::getOrderSn).collect(Collectors.toList()));
                //处方+skucode确保唯一性分组
                Map<String, OrderItemDO> orderItemDOMap = orderItemDOList.stream().collect(Collectors.toMap(this::joinRecommendIdAndSkuCode, Function.identity()));
                orderItemDOMap.forEach((recommendIdAndSkuCode, orderItemDO) -> {
                    OrderDO orderDO = orderSnAndOrderDOMap.get(orderItemDO.getOrderSn());
                    OrderDetailInfoVO orderDetailInfoVO = OrderDetailInfoVO.builder()
                            .orderType(orderDO.getOrderType())
                            .skuName(orderItemDO.getSkuName())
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

    private String getPatientName(Long ucUserId) {
        //调用用户中心接口获取用户信息
        List<SimplePatientVO> data = ucUserFacade.ucId2Patient(ucUserId).getData();
        log.info("获取他人代付订单详情 调用用户中心根据UCID获取patientId  result:{}", data);
        SimplePatientVO patientVO = PatientUtil.getLatestPatient(data);
        String nickName = StringUtils.isEmpty(patientVO.getPatientNickName()) ? DesensitizedUtil.mobilePhone(patientVO.getMobile()) : patientVO.getPatientNickName();
        return StringUtils.isEmpty(patientVO.getPatientName()) ? nickName : patientVO.getPatientName();
    }


    @Override
    public List<OrderCombineDO> selectPage(OrderCombineQuery orderCombineOrderQuery, Page<?> page) {
        Ensure.that(orderCombineOrderQuery).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return getBaseMapper().pageByQuery(page, orderCombineOrderQuery);
    }

    @Override
    public Result combineRemoveOrder(String orderSn) {
        Ensure.that(orderSn).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        orderService.removeOrder(orderSn);
        return Result.success();
    }


    @Override
    public OrderCombineDO findByOrderSn(String combineOrderSn) {
        if (StringUtils.isBlank(combineOrderSn)) {
            log.info("OrderCombineService findByOrderSn orderSn is blank");
            return null;
        }
        QueryWrapper<OrderCombineDO> qw = new QueryWrapper<>();
        qw.lambda().eq(OrderCombineDO::getOrderSn, combineOrderSn).eq(OrderCombineDO::getDelFlag, false);
        return this.getOne(qw);
    }

    @Override
    public boolean updateOrderStatusByOrderSn(String combineOrderSn, Integer orderStatus, Long userId) {
        if (StringUtils.isBlank(combineOrderSn) || null == orderStatus) {
            return false;
        }
        UpdateWrapper<OrderCombineDO> uw = new UpdateWrapper<>();
        uw.lambda().eq(OrderCombineDO::getOrderSn, combineOrderSn).eq(OrderCombineDO::getDelFlag, false);
        uw.set("order_status", orderStatus);
        uw.set("changed_at", LocalDateTime.now());
        if (null != userId) {
            uw.set("user_id", userId);
        }
        return this.update(uw);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void combineAutoCancel(String combineOrderSn, Long userId) {
        log.info("combineAutoCancel start combineOrderSn:{}", combineOrderSn);
        if (StringUtils.isBlank(combineOrderSn)) {
            return;
        }
        OrderCombineDO orderCombineDO = this.findByOrderSn(combineOrderSn);
        if (null == orderCombineDO || !Objects.equals(orderCombineDO.getOrderStatus(), OrderStatusEnum.WAIT_PAYMENT.getCode())) {
            log.info("虚拟父订单为空，或者不是待付款状态，无需处理，虚拟父订单编号为：{}", combineOrderSn);
            return;
        }
        //修改虚拟父订单为已取消
        this.updateOrderStatusByOrderSn(combineOrderSn, OrderStatusEnum.CANCELED.getCode(), userId);
        //发送操作日志  需要submit携带返回值
        orderOperateHandler.sendOrderSubmitOperate(orderCombineDO, orderCombineDO.getOrderStatus(), OrderStatusEnum.CANCELED.getCode(), null, null);
        //商城
        if (StringUtils.isNotBlank(orderCombineDO.getMallOrderSn())) {
            log.info("combineAutoCancel mallAutoCancel combineOrderSn:{}", combineOrderSn);
            orderService.autoCancel(orderCombineDO.getMallOrderSn(), userId);
        }
        //取消成功，关单
        payRemotePlusService.closeOrder(combineOrderSn);
    }

    /**
     * 合并支付回调逻辑处理
     *
     * @param message 支付回调成功结果对象
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void combinePayCallBack(PayNotifyBusinessMsg message) {
        log.info("combinePayCallBack start message:{}", JSONUtil.toJsonStr(message));
        if (null == message || StringUtils.isBlank(message.getOrderSn())) {
            log.info("message is null or orderSn is blank");
            return;
        }
        OrderCombineDO combineOrder = this.findByOrderSn(message.getOrderSn());
        // 1.支付成功：修改虚拟父订单支付状态
        if (OrderConstant.PAY_SUCCEED.equals(message.getPayStatus())) {
            this.updateOrderStatusByOrderSn(message.getOrderSn(), OrderStatusEnum.WAIT_DELIVER.getCode(), combineOrder.getUserId());
            //1.2 发送操作日志  需要submit携带返回值
            orderOperateHandler.sendOrderSubmitOperate(combineOrder, combineOrder.getOrderStatus(), OrderStatusEnum.WAIT_DELIVER.getCode(), null, null);
        }
        //2.商城
        if (StringUtils.isNotBlank(combineOrder.getMallOrderSn())) {
            message.setOrderSn(combineOrder.getMallOrderSn());
            orderService.payCallBack(message);
        }
        Long payerUserId = message.getPayerUserId();
        // 4.判断支付人与订单创建人id是否一致来推送微信
        if (payerUserId != null && !combineOrder.getUserId().equals(payerUserId)) {
            log.info("支付人：{}, 下单人：{}，开始推送他人代付消息", payerUserId, combineOrder.getUserId());
            pushPayMsgToUser(message, combineOrder.getUserId());
        }
    }

    private void pushPayMsgToUser(PayNotifyBusinessMsg payMessage, Long ucPatientId) {
        try {
            Long payerUserId = payMessage.getPayerUserId();
            List<SimplePatientVO> data = ucUserFacade.ucId2Patient(ucPatientId).getData();
            log.info("调用用户中心根据UCID获取patientId  result:{}", data);
            SimplePatientVO latestPatient = PatientUtil.getLatestPatient(data);
            Long patientId = latestPatient.getPatientId();
            String payUserName;
            if (payerUserId == 0) {
                payUserName = "您的好友";
            } else {
                //支付者id及医生id获取对应姓名
                Result<BusinessUserVO> businessUserVOResult = ucUserFacade.ucId2User(UcUserIdDTO.builder()
                        .ucPatientId(payerUserId).build());
                log.info("调用用户中心根据UCID获取businessUserVOResult:{}", businessUserVOResult);
                SimplePatientVO patientVO = businessUserVOResult.getData().getPatientVOS().get(0);
                String mobile = StringUtils.isEmpty(patientVO.getMobile()) ? "您的好友" : DesensitizedUtil.mobilePhone(patientVO.getMobile());
                String nickName = StringUtils.isEmpty(patientVO.getPatientNickName()) ? mobile : patientVO.getPatientNickName();
                payUserName = StringUtils.isEmpty(patientVO.getPatientName()) ? nickName : patientVO.getPatientName();
            }
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("amount", payMessage.getTotalFee() / 100F);
            paramMap.put("patientId", patientId);
            paramMap.put("payTime", DateUtils.format(new Date(payMessage.getPayTime()), DateUtils.DATE_FORMAT_19));
            paramMap.put("payUserName", payUserName);
            //orderType 订单类别 写死 1 商品订单   2 问诊订单
            paramMap.put("orderType", 1);
            patientFeign.patientPush(2, 13, JSON.toJSONString(paramMap));
            log.info("推送消息成功, orderSn：{}, paramMap:{}", payMessage.getOrderSn(), paramMap);
        } catch (Exception e) {
            log.error("推送他人代付消息失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void combineCustomerCancel(String combineOrderSn, Long userId) {
        if (StringUtils.isBlank(combineOrderSn)) {
            throw new BusinessException("订单编号不能为空");
        }
        OrderCombineDO orderCombineDO = this.findByOrderSn(combineOrderSn);
        if (null == orderCombineDO || !Objects.equals(orderCombineDO.getOrderStatus(), OrderStatusEnum.WAIT_PAYMENT.getCode())) {
            throw new BusinessException("订单非待付款，不可取消，请刷新页面");
        }
        //修改虚拟父订单为已取消
        this.updateOrderStatusByOrderSn(combineOrderSn, OrderStatusEnum.CANCELED.getCode(), userId);
        //发送操作日志  需要submit携带返回值
        orderOperateHandler.sendOrderSubmitOperate(orderCombineDO, orderCombineDO.getOrderStatus(), OrderStatusEnum.CANCELED.getCode(), null, null);
        if (StringUtils.isNotBlank(orderCombineDO.getMallOrderSn())) {
            orderService.customerCancel(orderCombineDO.getMallOrderSn(), userId);
        }
        //取消成功关单
        payRemotePlusService.closeOrder(combineOrderSn);
    }

    @Override
    public Long countByUserIdAndStatus(Long userId, Integer orderStatus) {
        return getBaseMapper().countByUserIdAndStatus(userId, orderStatus);
    }

    @Override
    public List<OrderCombineDO> findByMallOrderSns(Set<String> mallOrderSns) {
        if (CollectionUtils.isEmpty(mallOrderSns)) {
            log.info("OrderCombineService findByMallOrderSns mallOrderSns is blank");
            return Lists.newArrayList();
        }
        QueryWrapper<OrderCombineDO> qw = new QueryWrapper<>();
        qw.lambda().in(OrderCombineDO::getMallOrderSn, mallOrderSns).eq(OrderCombineDO::getDelFlag, false);
        return this.list(qw);
    }

    @Override
    public OrderSubmitResultVO combinePayNowOrder(String combineOrderSn, Integer originType, String ip, String token, String psnToken) {
        Long userId = UserUtil.getUserId();
        OrderCombineDO orderCombineDO = findByOrderSn(combineOrderSn);
        if (null == orderCombineDO) {
            throw new BusinessException("订单编号：" + combineOrderSn + "，对应的订单不存在，请检查!");
        }
        if (!OrderStatusEnum.WAIT_PAYMENT.getCode().equals(orderCombineDO.getOrderStatus())) {
            throw new BusinessException("订单状态异常，请刷新页面后重试!");
        }
        Integer agencyId = productChinesePlusService.getAgencyIdByStoreId(orderCombineDO.getStoreId()).intValue();
        OrderSubmitResultVO submitResultVO = payRemotePlusService.pay(userId, orderCombineDO.getId(), orderCombineDO.getOrderSn(), originType, orderCombineDO.getPayTotalAmount(), ip, token, agencyId, psnToken);
        //5分钟后还没有回调，需要主动查询支付
        orderQueryPayDelayHandler.sendOrderQueryPay(combineOrderSn);

        // 是否含有诊疗服务费
        submitResultVO.setConsultFeeFlag(getConsultFlag(orderCombineDO));
        return submitResultVO;
    }

    private boolean getConsultFlag(OrderCombineDO orderCombineDO) {
        if (null != orderCombineDO && CharSequenceUtil.isNotEmpty(orderCombineDO.getMallOrderSn())) {
            List<OrderDO> subOrder = orderService.findSubOrdersByParentOrderSn(orderCombineDO.getMallOrderSn());
            return subOrder.stream().anyMatch(x -> OrderTypeEnum.VIRTUAL_ORDER.getCode().equals(x.getOrderType()));
        }
        return false;
    }

    @Override
    public String combineGetInvoiceQueryUrl(String orderSn) {
        return orderInvoiceService.getInvoiceQueryUrl(orderSn);
    }

    @Override
    public void combineRefundInvoice(String orderSn) {
        orderInvoiceService.applyRedInvoice(orderSn);
    }

    @Override
    public InvoiceButtonVO combineButton(String orderSn) {
        return orderInvoiceService.button(orderSn);
    }

    @Override
    public OrderCombineDO getByMallSn(String orderSn) {
        Assert.isTrue(orderSn != null, () -> new BusinessException("获取虚拟订单SN失败"));
        return this.getOne(new LambdaQueryWrapper<OrderCombineDO>()
                .eq(OrderCombineDO::getDelFlag, 0)
                .eq(OrderCombineDO::getMallOrderSn, orderSn)
                .last("LIMIT 1")
        );
    }

    /**
     * 查询虚拟父订单信息
     * <p/>供应链四期迁移后，老数据之前可能没有父订单，直接去查询oms_order_combine表会报错，所以需要进行兼容处理
     *
     * @param orderSn 订单编号
     * @return 虚拟父订单
     */
    @Override
    public OrderCombineDO getByOrderSnCompatibleOldData(String orderSn) {
        OrderDO orderDO = orderService.findByOrderSn(orderSn);
        // 1.如果当前是父订单
        if (StrUtil.equals("0", orderDO.getParentOrderSn())) {
            // 不是迁移过来的老数据，通过mallOrderSn查询
            if (ObjectUtil.equals(0L, orderDO.getEOrderId())) {
                return getByMallSn(orderDO.getOrderSn());
            } else {
                // 是迁移过来的老数据，通过 b2cOrderSn 查询,这里需要注意，之前的老订单可能不存在父订单信息，所以这里要查询两次
                OrderCombineDO orderCombineDO = getByB2cSn(orderDO.getOrderSn());
                if (ObjectUtil.isNotNull(orderCombineDO)) {
                    return orderCombineDO;
                }
                // 说明是之前的老数据，且没有父订单，数据同步的时候，我们手动设置了一个新的父订单，这里需要找到之前的子订单，在通过子订单查询
                List<OrderDO> orderDOList = orderService.findSubOrdersByParentOrderSn(orderSn);
                return CollectionUtil.isEmpty(orderDOList) ? null : getByB2cSn(orderDOList.get(0).getOrderSn());
            }
        } else {
            // 2.如果是子订单
            // 不是迁移过来的老数据，通过mallOrderSn查询
            if (ObjectUtil.equals(0L, orderDO.getEOrderId())) {
                return getByMallSn(orderDO.getParentOrderSn());
            } else {
                // 是迁移过来的老数据，通过 b2cOrderSn 查询,这里需要注意，之前的老订单可能不存在父订单信息，所以这里要查询两次
                OrderCombineDO orderCombineDO = getByB2cSn(orderDO.getParentOrderSn());
                if (ObjectUtil.isNotNull(orderCombineDO)) {
                    return orderCombineDO;
                }
                // 说明是之前的老数据，且没有父订单，数据同步的时候，我们手动设置了一个新的父订单，这里直接通过子订单查询
                return getByB2cSn(orderSn);
            }
        }
    }

    @Override
    public OrderCombineDO getByB2cSn(String orderSn) {
        Assert.isTrue(orderSn != null, () -> new BusinessException("获取虚拟订单SN失败"));
        return this.getOne(new LambdaQueryWrapper<OrderCombineDO>()
                .eq(OrderCombineDO::getDelFlag, 0)
                .eq(OrderCombineDO::getB2cOrderSn, orderSn)
                .last("LIMIT 1")
        );
    }

    @Override
    public OrderCombineDO getByCombineOrderSn(String combineOrderSn) {
        Assert.isTrue(combineOrderSn != null, () -> new BusinessException("获取订单信息失败"));
        return this.getOne(new LambdaQueryWrapper<OrderCombineDO>()
                .eq(OrderCombineDO::getDelFlag, 0)
                .eq(OrderCombineDO::getOrderSn, combineOrderSn)
                .last("LIMIT 1")
        );
    }

    @Override
    public List<OrderCombineDO> getByCombineOrderSnList(Set<String> combineOrderSnList) {
        Assert.isTrue(CollectionUtil.isNotEmpty(combineOrderSnList), () -> new BusinessException("获取订单信息参数不能为空"));
        return this.list(new LambdaQueryWrapper<OrderCombineDO>()
                .eq(OrderCombineDO::getDelFlag, 0)
                .in(OrderCombineDO::getOrderSn, combineOrderSnList)
        );
    }

    @Override
    public Result<OrderLogisticsVO> getOrderLogistics(String orderSn) {
        return orderLogisticsRemoteApi.logisticsDetail(orderSn);
    }

    @Override
    public void auditControl(OrderAuditControlVO orderAuditControl) {
        this.checkParam(orderAuditControl);
        Integer operateType = orderAuditControl.getOperateType();
        String orderSn = orderAuditControl.getOrderSn();
        String reason = orderAuditControl.getReason();
        log.info("调用mallOrder操作订单审核,参数为:{}", JSONUtil.toJsonStr(orderAuditControl));
        OrderDO orderDO = orderService.findByOrderSn(orderSn);
        if (Objects.isNull(orderDO)) {
            throw new BusinessException("订单不存在");
        }
        if (!OrderStatusEnum.WAIT_DELIVER_SUB_WAIT_CHECK.getCode().equals(orderDO.getOrderSubStatus())) {
            throw new BusinessException("订单状态不符合");
        }
        String remark = "";
        if (OrderAuditControlEnum.AUDIT_PAUSE.getCode().equals(operateType)) {
            //暂停操作，记录暂停订单+原因
            RedisUtil.hashOps().hset(ORDER_AUDIT_CONTROL_KEY, orderSn, reason);
            remark = Strings.join(Arrays.asList(OrderAuditControlEnum.AUDIT_PAUSE.getName(), reason), '。');
        }
        if (OrderAuditControlEnum.AUDIT_RECOVER.getCode().equals(operateType)) {
            //恢复操作，移除暂停订单+原因
            RedisUtil.hashOps().hdel(ORDER_AUDIT_CONTROL_KEY, orderSn);
            remark = OrderAuditControlEnum.AUDIT_RECOVER.getName() + '。';
            orderService.autoCheckSubOrder(orderSn, null);
        }
        sendLog(orderAuditControl.getOperator(), OrderStatusEnum.WAIT_DELIVER_SUB_WAIT_CHECK.getCode(), orderSn, remark, OrderOperateTypeEnum.ADMIN.getCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reviewOrder(OrderReviewVO orderReviewVO) {
        String orderSn = orderReviewVO.getOrderSn();
        checkReviewPublicParam(orderReviewVO);
        if (orderReviewVO.getOperateType().equals(OrderReviewTypeEnum.REVIEW_TYPE_REMOVE.getCode())) {
            orderReviewVO.setReviewContent("");
        }
        OrderDO orderDO = orderService.findByOrderSn(orderSn);
        if (Objects.isNull(orderDO)) {
            throw new BusinessException("订单不存在");
        }
        //更新订单评价
        orderService.updateOrderReviewByOrderSn(orderSn, orderReviewVO.getReviewContent());
        //记录日志
        String operateContent = StringUtils.join(orderReviewVO.getAgencyName(), OrderReviewTypeEnum.getReviewTypeName(orderReviewVO.getOperateType()), orderReviewVO.getReviewContent());
        sendLog(0L, orderDO.getOrderSubStatus(), orderSn, operateContent, OrderOperateTypeEnum.SYSTEM.getCode());
        // 同步cms页面展示
        OrderStatusDTO orderStatusDTO = new OrderStatusDTO();
        orderStatusDTO.setOrderSns(Lists.newArrayList(orderSn));
        orderStatusDTO.setReviewContent(orderReviewVO.getReviewContent());
        //同步mongo
        SyncOrderInfoToMongoEvent.OrderMongoInfo orderMongoInfo = SyncOrderInfoToMongoEvent.OrderMongoInfo.builder()
                .orderDO(orderService.getByOrderSn(orderSn))
                .build();
        applicationEventPublisher.publishEvent(new SyncOrderInfoToMongoEvent(orderMongoInfo));
    }

    /**
     * 查询订单扩展信息
     * <p> 用于医保支付信息查询 </>
     *
     * @param queryOrderExtendRequest
     * @author liuqiuyi
     * @date 2023/2/12 14:52
     */
    @Override
    public OrderExtendResponse queryOrderExtend(QueryOrderExtendRequest queryOrderExtendRequest) {
        log.info("invoke queryOrderExtend() param:{}", JSONUtil.toJsonStr(queryOrderExtendRequest));
        // 1.查询虚拟父订单信息,并判断西药订单是否存在(目前医保只对接西药)
        List<OrderCombineDO> combineOrderSnList = getByCombineOrderSnList(queryOrderExtendRequest.getOrderCombineSnList());
        Assert.isTrue(CollectionUtil.isNotEmpty(combineOrderSnList), () -> new BusinessException("虚拟父订单不存在"));
        // 2.查询 西药 的订单信息
        Map<String, OrderCombineDO> westernOrderSnCombineDoMap = combineOrderSnList.stream()
                .collect(Collectors.toMap(orderCombineDO -> StrUtil.isNotBlank(orderCombineDO.getB2cOrderSn()) ? orderCombineDO.getB2cOrderSn() : orderCombineDO.getMallOrderSn(), dto -> dto, (v1, v2) -> v1));
        List<RecommDetailResponse> westernRecommDetailResponseList = hisPayFacade.queryWesternRecommDetail(westernOrderSnCombineDoMap.keySet());
        // 3.设置虚拟父订单号
        if (CollectionUtil.isNotEmpty(westernRecommDetailResponseList)) {
            westernRecommDetailResponseList.forEach(recommDetailResponse -> {
                OrderCombineDO orderCombineDO = westernOrderSnCombineDoMap.get(recommDetailResponse.getB2cOrderSn());
                if (Objects.isNull(orderCombineDO)) {
                    orderCombineDO = westernOrderSnCombineDoMap.get(recommDetailResponse.getB2cParentOrderSn());
                }
                recommDetailResponse.setOrderCombineSn(Optional.ofNullable(orderCombineDO).map(OrderCombineDO::getOrderSn).orElse(""));
            });
        }
        return OrderExtendResponse.builder().westernRecommDetailResponseList(westernRecommDetailResponseList).build();
    }

    @Override
    public void combineMeiKeBuildInvoice(InvoiceBuildRequest invoiceBuildRequest) {
        checkInvoiceParam(invoiceBuildRequest);
        orderInvoiceService.meiKeBuildInvoice(invoiceBuildRequest);
    }

    private void checkInvoiceParam(InvoiceBuildRequest invoiceBuildRequest) {
        if (org.apache.commons.lang3.StringUtils.isNotBlank(invoiceBuildRequest.getReceiveEmail()) && !Validator.isEmail(invoiceBuildRequest.getReceiveEmail())) {
            throw new ParamValiateException("邮箱不合法!");
        }
        if (org.apache.commons.lang3.StringUtils.isNotBlank(invoiceBuildRequest.getAccountOpenBank()) && invoiceBuildRequest.getAccountOpenBank().length() > 70) {
            throw new ParamValiateException("开户银行长度最多70个字符!");
        }
        if (org.apache.commons.lang3.StringUtils.isNotBlank(invoiceBuildRequest.getBuyerAccount()) && (invoiceBuildRequest.getBuyerAccount().length() > 30 || !Validator.isGeneral(invoiceBuildRequest.getBuyerAccount()))) {
            throw new ParamValiateException("银行账号长度最多30个字符，仅支持英文数字!");
        }
        if (org.apache.commons.lang3.StringUtils.isNotBlank(invoiceBuildRequest.getBusinessAddress()) && invoiceBuildRequest.getBusinessAddress().length() > 80) {
            throw new ParamValiateException("企业地址长度最多80个字符!");
        }
        if (org.apache.commons.lang3.StringUtils.isNotBlank(invoiceBuildRequest.getBusinessPhone()) && invoiceBuildRequest.getBusinessPhone().length() > 20) {
            throw new ParamValiateException("企业电话长度最多20个字符!");
        }
        if (ObjectUtil.equals(invoiceBuildRequest.getInvoiceTitleType(), 1) && StrUtil.isEmpty(invoiceBuildRequest.getInvoiceTaxNo())) {
            throw new ParamValiateException("税号不能为空!");
        }
    }

    @Override
    public InvoiceBuildResponse combineMeiKeBuildInvoiceInfo(String orderSn) {
        return orderInvoiceService.meiKeBuildInvoiceInfo(orderSn);
    }

    @Override
    public InvoiceBuildResponse reApplyMaycurInvoice(String orderSn) {
        orderInvoiceService.reApplyMaycurInvoice(orderSn);
        return combineMeiKeBuildInvoiceInfo(orderSn);
    }

    private void checkReviewPublicParam(OrderReviewVO orderReviewVO) {
        String reviewContent = orderReviewVO.getReviewContent();
        if (StringUtils.isNotEmpty(reviewContent) && reviewContent.length() > ORDER_REVIEW_CONTENT) {
            throw new BusinessException("点评内容过长");
        }
        if (StringUtils.isEmpty(OrderReviewTypeEnum.getReviewTypeName(orderReviewVO.getOperateType()))) {
            throw new BusinessException("无法识别的操作");
        }
        ResultVO<String> agencyNameResult = ib2cFeignClient.getAgencyName(orderReviewVO.getAgencyId());
        log.info("调用B2C获取药房名称结果为->{}", JsonUtils.toJSONString(agencyNameResult));
        if (!agencyNameResult.isSuccess()) {
            throw new BusinessException(agencyNameResult.getMsg());
        } else {
            orderReviewVO.setAgencyName(agencyNameResult.getMsg());
        }
    }

    private void checkParam(OrderAuditControlVO orderAuditControl) {
        Integer operateType = orderAuditControl.getOperateType();
        String reason = orderAuditControl.getReason();
        if (StringUtils.isEmpty(OrderAuditControlEnum.getAuditControlName(operateType))) {
            throw new BusinessException("无法识别的操作类型");
        }
        if (operateType.equals(OrderAuditControlEnum.AUDIT_PAUSE.getCode())) {
            if (StringUtils.isEmpty(reason) || StringUtils.isEmpty(reason.trim()) || reason.trim().length() > REMARK_LIMIT) {
                throw new BusinessException("备注限制100以内，必填");
            }
            orderAuditControl.setReason(reason.trim());
        }
    }

    private void sendLog(Long userId, Integer orderSubStatus, String orderSn, String operateContent, Integer operateType) {
        OrderOperateHistoryDO orderOperateHistoryDO = new OrderOperateHistoryDO();
        orderOperateHistoryDO.setOrderSn(orderSn);
        orderOperateHistoryDO.setOperateUserId(userId);
        orderOperateHistoryDO.setOperateType(operateType);
        orderOperateHistoryDO.setRemark(operateContent);
        orderOperateHistoryDO.setAfterOrderSubStatus(orderSubStatus);
        orderOperateHistoryService.save(orderOperateHistoryDO);
    }

    /**
     * 查询虚拟父订单表,且B2c订单不为空
     *
     * @param dateStart
     * @param dateEnd
     * @param orderStatus
     * @author liuqiuyi
     * @date 2024/2/18 13:55
     */
    @Override
    public Set<String> getCombineOrderSnByB2cOrderNotNull(LocalDateTime dateStart, LocalDateTime dateEnd, Integer orderStatus) {
        return lambdaQuery().eq(OrderCombineDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .ne(OrderCombineDO::getB2cOrderId, 0)
                .eq(ObjectUtil.isNotNull(orderStatus), OrderCombineDO::getOrderStatus, orderStatus)
                .ge(ObjectUtil.isNotNull(dateStart), OrderCombineDO::getCreatedAt, dateStart)
                .le(ObjectUtil.isNotNull(dateEnd), OrderCombineDO::getCreatedAt, dateEnd)
                .list()
                .stream().map(OrderCombineDO::getOrderSn)
                .collect(Collectors.toSet());
    }

    @Override
    public String getCombineOrderSnSnByOrderSn(String orderSn) {
        if (CharSequenceUtil.isEmpty(orderSn)) {
            return CharSequenceUtil.EMPTY;
        }
        OrderDO orderDO = orderService.findByOrderSn(orderSn);
        if (null == orderDO || CharSequenceUtil.isEmpty(orderDO.getParentOrderSn())) {
            return CharSequenceUtil.EMPTY;
        }
        OrderCombineDO orderCombineDO = getByMallSn(orderDO.getParentOrderSn());
        if (null == orderCombineDO) {
            return CharSequenceUtil.EMPTY;
        }
        return orderCombineDO.getOrderSn();
    }

    @Override
    public void batchCancelOrder(List<String> instanceSnList) {
        if (CollectionUtil.isEmpty(instanceSnList)) {
            return;
        }
        List<OrderPrescriptionInstanceDO> orderPrescriptionInstanceDOList = orderPrescriptionInstanceService.getBaseMapper().selectList(new LambdaQueryWrapper<OrderPrescriptionInstanceDO>()
                .in(OrderPrescriptionInstanceDO::getInstanceSn, instanceSnList)
                .eq(OrderPrescriptionInstanceDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode()));
        if (CollectionUtil.isEmpty(orderPrescriptionInstanceDOList)) {
            return;
        }
        List<OrderCombineDO> orderCombineDOS = this.baseMapper.selectList(new LambdaQueryWrapper<OrderCombineDO>()
                .eq(OrderCombineDO::getOrderStatus, OrderStatusEnum.WAIT_PAYMENT.getCode())
                .in(OrderCombineDO::getMallOrderSn, orderPrescriptionInstanceDOList.stream().map(OrderPrescriptionInstanceDO::getOrderParentSn).collect(Collectors.toList()))
                .eq(OrderCombineDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode()));
        if (CollectionUtil.isNotEmpty(orderCombineDOS)) {
            orderCombineDOS.forEach(s -> this.combineCustomerCancel(s.getOrderSn(), s.getUserId()));
            log.info("end invoke batchCancelOrder orderSnS:{}", JSON.toJSONString(orderCombineDOS.stream().map(OrderCombineDO::getOrderSn).collect(Collectors.toSet())));
        }
    }

    @Override
    public UpdateOrderAddressResponse updateAddressList(String orderSn) {
        // 虚拟父订单SN or 子订单SN
        OrderDO orderDO = getOrderByOrderSn(orderSn);
        if (ObjectUtil.isNull(orderDO)) {
            return null;
        }
        String parentOrderSn = getParentOrderSn(orderDO);
        // 查询收货地址
        OrderReceiverDO orderReceiverDO = orderReceiverService.findReceiverByOrderSn(parentOrderSn);
        Long orderShippingInfoId = orderReceiverDO.getShippingInfoId();
        // 查找本人的收货地址信息（排除自己）
        Long ucParentId = UserUtil.getUserId();
        List<ShippingInfoBO> myAddressList = b2cRemotePlusService.getMyAddressOrderByChangeAt(ucParentId);
        // 赋值
        List<ShippingInfoBO> shippingInfoBOList = myAddressList.stream().filter(myAddress -> ObjectUtil.equals(orderShippingInfoId, myAddress.getShippingInfoId())).collect(Collectors.toList());
        UpdateOrderAddressResponse response = new UpdateOrderAddressResponse();
        if (ObjectUtil.isNotNull(orderReceiverDO)) {
            Integer defaultAddr = 0;
            if (CollectionUtil.isNotEmpty(shippingInfoBOList)) {
                if (ObjectUtil.isNotNull(shippingInfoBOList.get(0).getDefaultAddr())) {
                    defaultAddr = shippingInfoBOList.get(0).getDefaultAddr();
                }
            }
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
                    .defaultAddr(defaultAddr)
                    .build();
            orderAddressVO.setFullAddressByVO(orderAddressVO);
            response.setOrderAddressVO(orderAddressVO);
        }
        response.setShippingInfoBOList(myAddressList.stream().filter(myAddress -> ObjectUtil.notEqual(orderShippingInfoId, myAddress.getShippingInfoId())).collect(Collectors.toList()));
        return response;
    }

    private OrderDO getOrderByOrderSn(String orderSn) {
        if (StrUtil.isEmpty(orderSn)) {
            return null;
        }
        OrderCombineDO orderCombineDO = this.getByCombineOrderSn(orderSn);
        if (ObjectUtil.isNotNull(orderCombineDO)) {
            // 说明是虚拟父订单SN
            orderSn = orderCombineDO.getMallOrderSn();
        }
        // 查询订单信息（商城父订单SN or 子订单SN）
        OrderDO orderDO = orderService.findByOrderSn(orderSn);
        if (ObjectUtil.isNull(orderDO)) {
            log.error("查找不到订单信息，orderSn:{}", orderSn);
            return null;
        }
        if (ObjectUtil.notEqual(orderDO.getUserId(), UserUtil.getUserId())) {
            log.error("下单用户不是该患者，orderSn:{}", orderSn);
            return null;
        }
        return orderDO;
    }

    private String getParentOrderSn(OrderDO orderDO) {
        String parentOrderSn = orderDO.getParentOrderSn();
        if (OrderConstant.PARENT_ORDER.equals(parentOrderSn)) {
            // 父订单
            parentOrderSn = orderDO.getOrderSn();
        }
        return parentOrderSn;
    }

    @Override
    public UpdateOrderAddressResp updatePatientEndAddress(UpdateOrderAddressRequest request) {
        UpdateOrderAddressResp resp = new UpdateOrderAddressResp();
        if (ObjectUtil.isNull(request)) {
            resp.setResultFlag(Boolean.FALSE);
            return resp;
        }
        if (StrUtil.isEmpty(request.getOrderSn())) {
            resp.setResultFlag(Boolean.FALSE);
            return resp;
        }
        // 虚拟父订单SN or 子订单SN
        String orderSn = request.getOrderSn();
        OrderDO orderDO = getOrderByOrderSn(orderSn);
        if (ObjectUtil.isNull(orderDO)) {
            resp.setResultFlag(Boolean.FALSE);
            return resp;
        }
        UpdateOrderAddressResp checkOrderStatusFlag = checkCurrentOrderStatus(orderDO);
        if (!checkOrderStatusFlag.getResultFlag()) {
            // 如果说已经校验失败了，那就直接返回
            return checkOrderStatusFlag;
        }
        // 判断一下是进入修改收货地址页面还是修改收货地址
        if (ObjectUtil.isNotNull(request.getShippingInfoId())) {
            Long shippingInfoId = request.getShippingInfoId();
            String parentOrderSn = getParentOrderSn(orderDO);
            // 查询要修改的收货地址信息（自己的收货地址信息）
            ShippingInfoBO shippingInfoBO = b2cRemoteService.getAddress(UserUtil.getUserId(), shippingInfoId);
            OrderAddressVO orderAddressVO = buildOrderAddressVO(shippingInfoBO, parentOrderSn);
            RLock lock = redissonClient.getLock(RedisKeyUtils.ORDER_UPDATE_LOCK + OrderConstant.COLON + parentOrderSn);
            try {
                // 修改收货地址逻辑 (拿锁，30s，续锁)
                boolean locked = lock.tryLock(30, TimeUnit.SECONDS);
                if (!locked) {
                    // 说明没有获取锁，他在推送订单
                    log.info("患者修改收货地址获取锁失败，orderSn:{}", orderDO.getOrderSn());
                    resp.setResultFlag(Boolean.FALSE);
                    resp.setResultMsg(modifyAddressPromptText);
                    return resp;
                }
                // 获取锁，开始修改收货地址
                return orderReceiverService.updateByOrderSnAndSyncToMongoForPatient(orderDO.getOrderSn(), orderAddressVO);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("患者修改收货地址获取锁失败，系统繁忙，orderSn:{}", orderDO.getOrderSn());
                throw new BusinessException("系统繁忙，请稍后重试");
            } finally {
                // 确保只有持有锁的线程能释放(防止30s过后锁失效，审核拿到锁，删除审核的锁)
                if (lock.isLocked() && lock.isHeldByCurrentThread()) {
                    lock.unlock();
                    OrderDO parentOrderDO = orderService.findByOrderSn(parentOrderSn);
                    // 订单自动审核是审核父订单，因此需要查询一下父订单信息
                    if (checkOrderPushException(parentOrderDO)) {
                        // 发送延迟消息（60s，以免锁未正常释放，导致再次失败，状态不变）
                        log.info("该订单已自动审核，但状态仍是待审核，发送MQ再次审核推送三方，parentOrderDO:{}", parentOrderDO);
                        orderAutoCheckDelayHandler.sendOrderAutoCheckByDelayTime(parentOrderDO.getOrderSn(), 60);
                    }
                }
            }
        } else {
            // 进入页面
            return checkOrderStatusFlag;
        }
    }

    /**
     * 校验订单状态
     */
    private UpdateOrderAddressResp checkCurrentOrderStatus(OrderDO orderDO) {
        UpdateOrderAddressResp resp = new UpdateOrderAddressResp();
        // 当前订单状态 = 待付款 or 待审核
        if (OrderStatusEnum.WAIT_PAYMENT.getCode().equals(orderDO.getOrderStatus()) || OrderStatusEnum.WAIT_DELIVER_SUB_WAIT_CHECK.getCode().equals(orderDO.getOrderSubStatus())) {
            // 判断父订单下所有子订单状态是否 = 待付款 or 待审核 or 已取消
            String parentOrderSn = orderDO.getParentOrderSn();
            if (OrderConstant.PARENT_ORDER.equals(parentOrderSn)) {
                // 虚拟父订单
                parentOrderSn = orderDO.getOrderSn();
            }
            List<OrderDO> subOrderList = orderService.findSubOrdersByParentOrderSn(parentOrderSn);
            if (CollectionUtil.isEmpty(subOrderList)) {
                log.error("未找到子订单信息, orderDO:{}", orderDO);
                resp.setResultFlag(Boolean.FALSE);
                return resp;
            }
            // 校验状态 - 所有子订单状态是否 = 待付款 or 待审核 or 已取消
            boolean checkSubOrderStatus = subOrderList.stream().allMatch(subOrder -> OrderStatusEnum.WAIT_PAYMENT.getCode().equals(subOrder.getOrderStatus())
                    || OrderStatusEnum.CANCELED.getCode().equals(subOrder.getOrderStatus())
                    || OrderStatusEnum.WAIT_DELIVER_SUB_WAIT_CHECK.getCode().equals(subOrder.getOrderSubStatus()));
            if (!checkSubOrderStatus) {
                resp.setResultFlag(Boolean.FALSE);
                resp.setResultMsg(modifyAddressPromptText);
                return resp;
            }
            resp.setResultFlag(Boolean.TRUE);
            return resp;
        } else if (OrderStatusEnum.CANCELED.getCode().equals(orderDO.getOrderStatus())) {
            // 订单状态 = 已取消
            resp.setResultFlag(Boolean.FALSE);
            resp.setResultMsg("订单已取消，地址修改失败");
            return resp;
        } else {
            resp.setResultFlag(Boolean.FALSE);
            resp.setResultMsg(modifyAddressPromptText);
            return resp;
        }
    }

    /**
     * 校验订单推送异常（即MQ已消费自动审核，但仍处理待审核状态）
     * 订单创建时间+15min < 当前时间 && 状态 = 待审核（说明已经审核过了，但是状态还是待审核）
     */
    private boolean checkOrderPushException(OrderDO orderDO) {
        return ObjectUtil.isNotNull(orderDO.getCreatedAt()) && orderDO.getCreatedAt().plusSeconds(orderConfig.getAutoCheckDelayTime()).isBefore(LocalDateTime.now())
                && OrderStatusEnum.WAIT_DELIVER_SUB_WAIT_CHECK.getCode().equals(orderDO.getOrderSubStatus());
    }

    private OrderAddressVO buildOrderAddressVO(ShippingInfoBO shippingInfoBO, String parentOrderSn) {
        if (ObjectUtil.isNull(shippingInfoBO)) {
            return null;
        }
        OrderAddressVO orderAddressVO = new OrderAddressVO();
        orderAddressVO.setOrderSn(parentOrderSn);
        orderAddressVO.setShippingInfoId(shippingInfoBO.getShippingInfoId());
        orderAddressVO.setReceiverName(shippingInfoBO.getReceiver());
        orderAddressVO.setPhone(shippingInfoBO.getPhone());
        orderAddressVO.setPostCode(shippingInfoBO.getZipcode());
        orderAddressVO.setCityId(shippingInfoBO.getCityId());
        orderAddressVO.setCity(shippingInfoBO.getCity());
        orderAddressVO.setCounty(shippingInfoBO.getCounty());
        orderAddressVO.setProvince(shippingInfoBO.getProvince());
        orderAddressVO.setDetailAddress(shippingInfoBO.getAddr());
        orderAddressVO.setFullAddressByVO(orderAddressVO);
        orderAddressVO.setOperatorId(UserUtil.getUserId());
        return orderAddressVO;
    }
}
