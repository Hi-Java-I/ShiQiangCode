package com.drstrong.health.order.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.order.config.LogisticsCompanyProperties;
import com.drstrong.health.order.constants.enums.LogisticsCompanyEnum;
import com.drstrong.health.order.constants.enums.LogisticsStatusEnum;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.dao.mysql.DepositOrderInfoDO;
import com.drstrong.health.order.dao.mysql.LogisticsCompanyDO;
import com.drstrong.health.order.model.deposit.LogisticsCompanyBO;
import com.drstrong.health.order.model.entity.LogisticsOrderDO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderInfoMongoDO;
import com.drstrong.health.order.model.entity.OrderItemDO;
import com.drstrong.health.order.mq.OrderLogisticsHandler;
import com.drstrong.health.order.mq.OrderStackHandler;
import com.drstrong.health.order.remote.old.IPatientFeignClient;
import com.drstrong.health.order.remote.outer.plus.SupplierRemotePlusService;
import com.drstrong.health.order.remote.outer.plus.UserRemotePlusService;
import com.drstrong.health.order.service.*;
import com.drstrong.health.third.party.model.supplier.yt.dto.YtOrderInfoDTO;
import com.drstrong.health.third.party.model.supplier.zk.dto.ZkOrderInfoDTO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.drstrong.health.ware.enums.StockUpdateTypeEnum;
import com.drstrong.health.ware.model.deposit.OrderFeedback;
import com.drstrong.health.ware.model.response.SupplierInfoResponse;
import com.drstrong.health.ware.mq.model.OrderUpdateSkuStockMqEvent;
import com.drstrong.health.ware.mq.model.SkuStockQuantityBO;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 确认订单状态服务实现
 *
 * @Author xieYueFeng
 * @Date 2022/08/19/17:48
 */
@Slf4j
@Service
public class DepositOrderStatusServiceImpl implements IDepositOrderStatusService {

    @Resource
    private LogisticsCompanyProperties logisticsCompanyProperties;

    @Resource
    private IOrderService orderService;

    @Resource
    private ILogisticsOrderService logisticsOrderService;

    @Resource
    private IPatientFeignClient patientFeignClient;

    @Resource
    private ILogisticsCompanyService logisticsCompanyService;

    @Resource
    private IDepositOrderInfoService depositOrderInfoService;

    @Resource
    private IOrderItemService orderItemService;

    @Resource
    private OrderStackHandler orderStackHandler;

    @Resource
    private OrderLogisticsHandler orderLogisticsHandler;

    @Resource
    private UserRemotePlusService userRemotePlusService;

    @Resource
    private SupplierRemotePlusService supplierRemotePlusService;

    @Resource
    private OrderInfoMongoService orderInfoMongoService;

    private static final String ZK_OPERATOR = "振康";

    private static final String YT_OPERATOR = "英特";

    /**
     * 构建订单发货时扣减库存的MQ集合信息
     *
     * @param order
     */
    private List<OrderUpdateSkuStockMqEvent> buildSkuStockMqEventList(OrderDO order) {
        List<OrderItemDO> orderItemList = orderItemService.findItemsByOrderSn(order.getOrderSn());
        List<OrderInfoMongoDO.PostsaleItemMongoDO> postsaleItemMongoDOList = orderInfoMongoService.getOrderPostsaleInfo(order.getOrderSn());
        Map<String, OrderInfoMongoDO.PostsaleItemMongoDO> postsaleItemMongoDOMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(postsaleItemMongoDOList)) {
            Map<String, OrderInfoMongoDO.PostsaleItemMongoDO> saleItemMongoDOMap = postsaleItemMongoDOList.stream().collect(Collectors.toMap(s -> s.getSkuCode() + StrUtil.COLON + s.getBusinessId(), dto -> dto, (v1, v2) -> v2));
            postsaleItemMongoDOMap.putAll(saleItemMongoDOMap);
        }
        return orderItemList.stream().map(orderItem -> {
            //商品存在部分明细发生售后且确认收货
            OrderInfoMongoDO.PostsaleItemMongoDO postsaleItemMongoDO = postsaleItemMongoDOMap.getOrDefault(orderItem.getSkuCode() + StrUtil.COLON + orderItem.getBusinessId(), null);
            Long quantity = Objects.nonNull(postsaleItemMongoDO) ? orderItem.getQuantity() - postsaleItemMongoDO.getReturnQuantity().longValue() : orderItem.getQuantity();
            SkuStockQuantityBO skuStockQuantityBO = new SkuStockQuantityBO(orderItem.getSkuCode(), quantity);
            return OrderUpdateSkuStockMqEvent.builder()
                    .orderSn(order.getOrderSn())
                    .stockUpdateTypeEnum(StockUpdateTypeEnum.UPDATE_TYPE_DELIVERY)
                    .supplierId(order.getSupplierId())
                    .businessId(orderItem.getBusinessId())
                    .skuStockQuantityBO(skuStockQuantityBO)
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmOrderStatus(OrderDO orderDO, OrderFeedback orderFeedback) {
        log.info("invoke confirmOrderStatus param：{},{}", JsonUtils.toJSONString(orderDO), JsonUtils.toJSONString(orderFeedback));
        //更新进销存订单信息
        DepositOrderInfoDO depositOrderInfoDO = depositOrderInfoService.getDepositOrderInfoByOrderId(orderDO.getId());
        log.info("当前进销存订单信息为:{}", JSONUtil.toJsonStr(depositOrderInfoDO));
        boolean notBlank = StringUtils.isNotBlank(orderFeedback.getDeliveryId());
        boolean needUpdate = depositOrderInfoDO.getOrderStatus() < orderFeedback.getStatus() && notBlank;
        if (depositOrderInfoDO.getReturned() < orderFeedback.getReturned() || needUpdate) {
            depositOrderInfoDO.setOrderStatus(orderFeedback.getStatus());
            depositOrderInfoDO.setReturned(orderFeedback.getReturned());
            depositOrderInfoService.updateById(depositOrderInfoDO);
        }
        //查找已经发货状态、而且有物流单号的订单  参考com.naiterui.ehp.bs.b2c.order.service.impl.DepositOrderStatusServiceImpl#confirmOrderStatus
        if (ObjectUtil.notEqual(OrderFeedback.deliver_status, orderFeedback.getStatus())) {
            return;
        }
        log.info("当前订单 {} 已发货,更新订单信息和库存信息", orderDO.getOrderSn());
        OrderDO order = orderService.getById(depositOrderInfoDO.getOrderId());
        //25 订单推送成功
        Integer pushSucceedCode = OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED.getCode();
        //27 三方药店已经接收
        Integer thirdReceiveCode = OrderStatusEnum.WAIT_DELIVER_SUB_PHARMACY_RECEIVED_SUCCEED.getCode();
        if (ObjectUtil.notEqual(pushSucceedCode, order.getOrderSubStatus()) && ObjectUtil.notEqual(thirdReceiveCode, order.getOrderSubStatus())) {
            log.error("订单 {} 当前状态不属于 25 或 27,不更新订单信息和库存信息!", orderDO.getOrderSn());
            return;
        }
        //库存更改:扣减占用，扣减虚拟库存
        orderStackHandler.sendOrderStockMessage(buildSkuStockMqEventList(order));
        //更新订单为已发货
        orderService.deliveryOrder(orderDO.getOrderSn(), null);
        if (StringUtils.isBlank(orderFeedback.getDeliveryId())) {
            log.warn("供应商已发货，却没有物流单号的订单：{}", orderDO.getOrderSn());
            return;
        }
        //添加订单物流关联
        Long logisticsCompanyId = getLogisticsCompanyId(orderFeedback);
        LogisticsOrderDO logisticsOrder = new LogisticsOrderDO();
        // 查询物流信息
        SupplierInfoResponse supplierInfoResponse = supplierRemotePlusService.queryByIdOrCode(orderDO.getSupplierId(), null);
        logisticsOrder.setOrderId(order.getId())
                .setOrderSn(order.getOrderSn())
                .setDeliveryId(orderFeedback.getDeliveryId())
                .setLogisticsCompanyId(logisticsCompanyId)
                .setCreatedBy(supplierInfoResponse.getSupplierName())
                .setChangedBy(supplierInfoResponse.getSupplierName());
        logisticsOrderService.saveOrUpdateLogisticsOrder(logisticsOrder, Boolean.TRUE);
        // 同步物流信息到Mongo
        orderLogisticsHandler.sendOrderLogistics(logisticsOrder);
        //发送发货成功到患者端
        sendMessage(logisticsOrder, order.getUserId());
    }

    /**
     * 同步因特订单状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmYtOrderStatus(OrderDO orderDO, YtOrderInfoDTO ytOrderInfoDTO) {
        log.info("invoke confirmOrderStatus param：{}，{}", JsonUtils.toJSONString(orderDO), JsonUtils.toJSONString(ytOrderInfoDTO));
        Integer sts = ytOrderInfoDTO.getSts();
        OrderDO order = orderService.findByOrderSn(ytOrderInfoDTO.getSourceSerialNumber());
        if (0 == sts) {
            //取消订单
            log.warn("英特返回的订单状态为取消，执行取消订单的逻辑，订单编号为：{}", order.getOrderSn());
            orderService.pharmacyCancel(orderDO.getOrderSn(), null);
        } else if (2 == sts || 3 == sts || 4 == sts) {
            /**
             * 订单已发货
             */
            //1.更新进销存订单状态
            DepositOrderInfoDO orderInfo = depositOrderInfoService.getDepositOrderInfoByOrderId(orderDO.getId());
            orderInfo.setOrderStatus(DepositOrderInfoDO.deliver_status);
            orderInfo.setChangedAt(LocalDateTime.now());
            orderInfo.setChangedBy(YT_OPERATOR);
            depositOrderInfoService.updateById(orderInfo);
            /**
             * 2.库存更改:扣减占用，扣减虚拟库存
             * 仅仅当 subStatus：25：订单推送成功 27：三方药店已经接收
             */
            if (OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED.getCode().equals(order.getOrderSubStatus()) || OrderStatusEnum.WAIT_DELIVER_SUB_PHARMACY_RECEIVED_SUCCEED.getCode().equals(order.getOrderSubStatus())) {
                orderStackHandler.sendOrderStockMessage(buildSkuStockMqEventList(order));
            }
            //3.更新订单状态 -- 已发货
            orderService.deliveryOrder(orderDO.getOrderSn(), null);
            //4.添加订单物流关联
            if (StringUtils.isNotBlank(ytOrderInfoDTO.getMailNo())) {
                Long logisticsCompanyId = getYtLogisticsCompanyId(ytOrderInfoDTO);
                LogisticsOrderDO logisticsOrder = new LogisticsOrderDO();
                logisticsOrder.setOrderId(order.getId())
                        .setOrderSn(order.getOrderSn())
                        .setDeliveryId(ytOrderInfoDTO.getMailNo())
                        .setLogisticsCompanyId(logisticsCompanyId)
                        .setCreatedBy(YT_OPERATOR)
                        .setChangedBy(YT_OPERATOR);
                logisticsOrderService.saveOrUpdateLogisticsOrder(logisticsOrder, Boolean.TRUE);
                //5.同步物流信息到Mongo
                orderLogisticsHandler.sendOrderLogistics(logisticsOrder);
                //6.发送发货成功到患者端
                try {
                    sendMessage(logisticsOrder, order.getUserId());
                } catch (Exception e) {
                    log.error("发送物流消息到公众号失败!", e);
                }
            } else {
                log.warn(YT_OPERATOR + "已发货，却没有物流单号的订单：{}", orderDO.getOrderSn());
            }
        }
    }

    /**
     * 同步振康订单状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmZkOrderStatus(OrderDO orderDO, ZkOrderInfoDTO zkOrderInfoDTO) {
        log.info("invoke confirmOrderStatus param：{},{}", JsonUtils.toJSONString(orderDO), JsonUtils.toJSONString(zkOrderInfoDTO));
        //1.更新进销存订单状态
        DepositOrderInfoDO orderInfo = depositOrderInfoService.getDepositOrderInfoByOrderId(orderDO.getId());
        orderInfo.setOrderStatus(DepositOrderInfoDO.deliver_status);
        orderInfo.setChangedAt(LocalDateTime.now());
        orderInfo.setChangedBy(ZK_OPERATOR);
        depositOrderInfoService.updateById(orderInfo);
        /**
         * 库存更改:扣减占用，扣减虚拟库存
         * 仅仅当 subStatus：25：订单推送成功 27：三方药店已经接收
         */
        if (OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED.getCode().equals(orderDO.getOrderSubStatus()) || OrderStatusEnum.WAIT_DELIVER_SUB_PHARMACY_RECEIVED_SUCCEED.getCode().equals(orderDO.getOrderSubStatus())) {
            orderStackHandler.sendOrderStockMessage(buildSkuStockMqEventList(orderDO));
        }
        //3.更新订单状态 -- 已发货
        OrderDO order = orderService.findByOrderSn(zkOrderInfoDTO.getOrderId());
        orderService.deliveryOrder(orderDO.getOrderSn(), null);
        //4.添加订单物流关联
        if (StringUtils.isNotBlank(zkOrderInfoDTO.getExpressNo())) {
            Long logisticsCompanyId = getZkLogisticsCompanyId(zkOrderInfoDTO);
            LogisticsOrderDO logisticsOrder = new LogisticsOrderDO();
            logisticsOrder.setOrderId(order.getId())
                    .setOrderSn(order.getOrderSn())
                    .setDeliveryId(zkOrderInfoDTO.getExpressNo())
                    .setLogisticsCompanyId(logisticsCompanyId)
                    .setCreatedBy(ZK_OPERATOR)
                    .setChangedBy(ZK_OPERATOR);
            logisticsOrderService.saveOrUpdateLogisticsOrder(logisticsOrder, Boolean.TRUE);
            //5.同步物流信息到Mongo
            orderLogisticsHandler.sendOrderLogistics(logisticsOrder);
            //6.发送发货成功到患者端
            sendMessage(logisticsOrder, order.getUserId());
        } else {
            log.warn(ZK_OPERATOR + "已发货，却没有物流单号的订单：{}", orderDO.getOrderSn());
        }
    }

    /**
     * 发送发货成功消息到患者端
     *
     * @param logisticsOrder 物流实体类
     * @param userId         下单用户id
     */
    private void sendMessage(LogisticsOrderDO logisticsOrder, Long userId) {
        String name = null;
        Long patientId = null;
        try {
            PatientVO patientVO = userRemotePlusService.selectByUcUserId(userId);
            name = patientVO.getName();
            patientId = patientVO.getId();
        } catch (Exception e) {
            log.error("物流发货获取收货人信息失败,患者id：{}", patientId, e);
        }
        Map<String, Object> paramMap = new HashMap<>(8);
        paramMap.put("id", logisticsOrder.getOrderId());
        paramMap.put("orderSn", logisticsOrder.getOrderSn());
        paramMap.put("patientId", patientId);
        //物流单号
        paramMap.put("deliveryId", logisticsOrder.getDeliveryId());
        name = name != null ? name : "患者";
        paramMap.put("userName", name);
        LogisticsCompanyDO company = logisticsCompanyService.getLogisticsCompanyById(logisticsOrder.getLogisticsCompanyId());
        paramMap.put("logisticseCompany", company.getName());
        try {
            patientFeignClient.patientPush(IPatientFeignClient.PATIENT_PUSH_PLATFORMID, IPatientFeignClient.ORDER_DELIVERY,
                    JSON.toJSONString(paramMap));
            log.info("发送发货消息成功，订单信息{}", logisticsOrder);
        } catch (Exception e) {
            log.error("发送发货消息失败，订单信息{}", logisticsOrder, e);
        }

    }

    private Long getLogisticsCompanyId(OrderFeedback orderFeedback) {
        List<LogisticsCompanyBO> companies = logisticsCompanyProperties.getCompanys();
        Map<Long, Long> map = companies.stream().collect(Collectors.toMap(LogisticsCompanyBO::getExpressUnit, LogisticsCompanyBO::getCompanyId));
        return map.getOrDefault(orderFeedback.getExpressUnit(), getLogisticsCompanyIdDef(orderFeedback));
    }

    /**
     * 中宝回调不包含公司ID
     */
    private Long getLogisticsCompanyIdDef(OrderFeedback orderFeedback) {
        // 顺丰
        if (StringUtils.isBlank(orderFeedback.getDeliveryId()) || orderFeedback.getDeliveryId().startsWith(LogisticsCompanyEnum.SF.getTag())) {
            return LogisticsCompanyEnum.SF.getId();
        }
        // 京东
        if (orderFeedback.getDeliveryId().startsWith(LogisticsCompanyEnum.JD.getTag())) {
            return LogisticsCompanyEnum.JD.getId();
        } else {// 邮政
            return LogisticsCompanyEnum.EMS.getId();
        }
    }

    /**
     * 英特物流公司转换
     */
    private Long getYtLogisticsCompanyId(YtOrderInfoDTO ytOrder) {
        Long logisticsCompanyId = 5L; // 邮政
        if ("1".equals(ytOrder.getShipperCode())) {
            logisticsCompanyId = 3L; // 顺丰
        } else if ("16".equals(ytOrder.getShipperCode())) {
            logisticsCompanyId = 6L; // 京东
        } else if ("4".equals(ytOrder.getShipperCode())) {
            logisticsCompanyId = 1L; // 中通
        } else if ("8".equals(ytOrder.getShipperCode())) {
            logisticsCompanyId = 5L; // 邮政
        }
        return logisticsCompanyId;
    }

    /**
     * 振康物流公司转换
     */
    private Long getZkLogisticsCompanyId(ZkOrderInfoDTO zkOrderInfoDTO) {
        Long logisticsCompanyId = 5L; //邮政
        if (zkOrderInfoDTO.getExpressCompany().indexOf("顺丰") > -1) {
            //顺丰
            logisticsCompanyId = 3L;
        } else if (zkOrderInfoDTO.getExpressCompany().indexOf("京东") > -1) {
            //京东
            logisticsCompanyId = 6L;
        }
        return logisticsCompanyId;
    }
}
