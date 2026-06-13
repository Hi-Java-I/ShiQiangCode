package com.drstrong.health.datasync.service.mall.order.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.dao.mongodb.OrderInfoMongoDAO;
import com.drstrong.health.datasync.dao.mongodb.ehp.OrderLogMongoRepository;
import com.drstrong.health.datasync.dao.mybatis.ehp.OrderItemMapper;
import com.drstrong.health.datasync.dao.mybatis.ehp.OrderLogMapper;
import com.drstrong.health.datasync.dao.mybatis.ehp.OrderMapper;
import com.drstrong.health.datasync.dao.mybatis.ehp.PayInfoMapper;
import com.drstrong.health.datasync.dao.mybatis.mall.order.OmsOrderMapper;
import com.drstrong.health.datasync.enums.OrderStatusConvertEnum;
import com.drstrong.health.datasync.model.ehp.entity.DrHealthPrescription;
import com.drstrong.health.datasync.model.ehp.entity.DrMedicationRecom;
import com.drstrong.health.datasync.model.ehp.entity.Order;
import com.drstrong.health.datasync.model.ehp.entity.OrderItemDO;
import com.drstrong.health.datasync.model.ehp.entity.OrderLogDO;
import com.drstrong.health.datasync.model.ehp.entity.PayInfoDO;
import com.drstrong.health.datasync.model.ehp.mongo.OrderLogMongoDO;
import com.drstrong.health.datasync.model.mall.order.dto.OrderDataCheckRequest;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderDO;
import com.drstrong.health.datasync.model.mall.order.entity.OrderCombineDO;
import com.drstrong.health.datasync.model.mall.order.entity.OrderOperateHistoryDO;
import com.drstrong.health.datasync.model.mall.order.entity.OrderPrescriptionDO;
import com.drstrong.health.datasync.model.mall.payment.PaymentOrderPayInfoDO;
import com.drstrong.health.datasync.service.cms.CmsUserService;
import com.drstrong.health.datasync.service.ehp.DrHealthPrescriptionService;
import com.drstrong.health.datasync.service.ehp.DrMedicationRecomService;
import com.drstrong.health.datasync.service.mall.common.IncrementPrimaryKeyService;
import com.drstrong.health.datasync.service.mall.order.IOmsOrderService;
import com.drstrong.health.datasync.service.mall.order.IOrderOperateHistoryService;
import com.drstrong.health.datasync.service.mall.order.IOrderPrescriptionService;
import com.drstrong.health.datasync.service.mall.order.OrderCombineService;
import com.drstrong.health.datasync.service.mall.payment.PaymentOrderPayInfoService;
import com.drstrong.health.datasync.service.mall.product.operation.ProductMedicineOperationImpl;
import com.drstrong.health.datasync.utils.RedisKeyUtils;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.constants.enums.PrescriptionTypeEnum;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.MutableTriple;
import org.springframework.boot.autoconfigure.klock.annotation.Dlock;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@DS(DsName.MALL_ORDER)
public class OmsOrderServiceImpl extends ServiceImpl<OmsOrderMapper, OmsOrderDO> implements IOmsOrderService {

    @Resource
    private IOmsOrderService omsOrderService;

    @Resource
    private IOrderPrescriptionService orderPrescriptionService;

    @Resource
    private DataSourceTransactionManager dataSourceTransactionManager;

    @Resource
    private TransactionDefinition transactionDefinition;

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private OrderItemMapper orderItemMapper;

    @Resource
    private PayInfoMapper payInfoMapper;

    @Resource
    private PaymentOrderPayInfoService paymentOrderPayInfoService;

    @Resource
    private OrderCombineService orderCombineService;

    @Resource
    private OrderLogMapper orderLogMapper;

    @Resource
    private DrMedicationRecomService drMedicationRecomService;

    @Resource
    private DrHealthPrescriptionService drHealthPrescriptionService;

    @Resource
    private OrderLogMongoRepository orderLogMongoRepository;

    @Resource
    private IOrderOperateHistoryService orderOperateHistoryService;

    @Resource
    private OrderInfoMongoDAO orderInfoMongoDAO;

    @Resource
    private ProductMedicineOperationImpl productMedicineOperation;

    @Resource
    private IncrementPrimaryKeyService incrementPrimaryKeyService;

    @Resource
    CmsUserService cmsUserService;

    /**
     * 获取数据迁移表主键自增ID
     *
     * @return
     */
    @Override
    public Long getIncrementValue() {
        return incrementPrimaryKeyService.getNextIdByTableName("oms_order");
    }

    /**
     * 新增/保存订单+处方数据
     *
     * @param omsOrderDOList 父子订单
     */
    @Override
    @Dlock(prefix = RedisKeyUtils.MALL_ORDER_LOCK_ORDER, name = "#orderSn", waitTime = 3, leaseTime = 4)
    public void saveOrUpdateOmsOrderAndPrescription(List<OmsOrderDO> omsOrderDOList, List<OrderPrescriptionDO> orderPrescriptionDOList, List<OrderOperateHistoryDO> orderOperateHistoryDOList, String orderSn) {
        TransactionStatus transactionStatus = dataSourceTransactionManager.getTransaction(transactionDefinition);
        try {
            //新增/修改父子订单信息
            for (OmsOrderDO omsOrderDO : omsOrderDOList) {
                OmsOrderDO omsOrder = getOmsOrderDoByOrderSn(omsOrderDO.getOrderSn());
                if (ObjectUtil.isNull(omsOrder)) {
                    omsOrderDO.setId(getIncrementValue());
                    baseMapper.insert(omsOrderDO);
                } else {
                    omsOrderDO.setId(omsOrder.getId());
                    baseMapper.updateById(omsOrderDO);
                }
            }
            //新增订单处方信息
            if (CollectionUtil.isNotEmpty(orderPrescriptionDOList)) {
                orderPrescriptionDOList.forEach(s -> orderPrescriptionService.saveOrUpdateOrderPrescriptionDO(s, s.getOrderParentSn()));
            }
            //订单日志
            if (CollectionUtil.isNotEmpty(orderOperateHistoryDOList)) {
                orderOperateHistoryDOList.forEach(s -> orderOperateHistoryService.saveOrderOperateHistory(s));
            }
            //mongo记录
            for (OmsOrderDO omsOrderDO : omsOrderDOList) {
                if (OrderTypeEnum.isParentOrderType(omsOrderDO.getOrderType())) {
                    continue;
                }
                orderInfoMongoDAO.saveOrUpdateOrderMongoDO(omsOrderDO);
            }
        } catch (Exception e) {
            dataSourceTransactionManager.rollback(transactionStatus);
            log.error("保存或更新oms_order数据失败,手动回滚事务!参数为:{},异常信息为:", JSONUtil.toJsonStr(omsOrderDOList), e);
            return;
        }
        dataSourceTransactionManager.commit(transactionStatus);
    }

    /**
     * 同步订单数据
     *
     * @param eOrderId
     */
    @Override
    public void syncOmsOrderInfo(Long eOrderId) {
        //获取最新数据
        Order order = orderMapper.selectById(eOrderId);
        if (ObjectUtil.isNull(order)) {
            log.error("保存oms_order数据失败,老数据库中未查到相关信息,eOrderId:{}", eOrderId);
            return;
        }
        if (ObjectUtil.equal(2, order.getRecomType())) {
            log.info("当前订单属于历史中药订单，不进行同步，老的订单id为：{}", eOrderId);
            return;
        }
        OmsOrderDO subOmsOrder = getOmsOrderDoByOrderSn(order.getOrderSn());
        MutableTriple<List<OmsOrderDO>, List<OrderPrescriptionDO>, List<OrderOperateHistoryDO>> orderDOPair = buildDataInfo(subOmsOrder, order);
        // 这里需要注意，如果之前存在父订单，需要使用父订单进行加锁，不然可能出现老订单拆单的场景下重复插入父订单的问题（因为锁住的子订单对象不一样）
        String uniqueKeyOrderSn = StrUtil.isNotBlank(order.getParentOrderSn()) ? order.getParentOrderSn() : order.getOrderSn();
        omsOrderService.saveOrUpdateOmsOrderAndPrescription(orderDOPair.getLeft(), orderDOPair.getMiddle(), orderDOPair.getRight(), uniqueKeyOrderSn);
    }

    /**
     * 组装 oms_order_prescription 表的数据
     *
     * @author liuqiuyi
     * @date 2024/3/19 15:13
     */
    private List<OrderPrescriptionDO> buildOrderPrescriptionDOList(Order order) {
        List<OrderPrescriptionDO> orderPrescriptionDoList = Lists.newArrayList();
        // 1.获取订单关联的处方id
        LambdaQueryWrapper<OrderItemDO> lambdaQueryWrapper = new LambdaQueryWrapper<OrderItemDO>().eq(OrderItemDO::getOrderId, order.getId())
                .select(OrderItemDO::getRecomId);
        List<OrderItemDO> orderItemDOList = orderItemMapper.selectList(lambdaQueryWrapper);
        Map<Long, List<OrderItemDO>> recomIdAndOrderItemDoMap = orderItemDOList.stream().collect(Collectors.groupingBy(OrderItemDO::getRecomId));
        Set<Long> recomIds = recomIdAndOrderItemDoMap.keySet();
        // 处方类型
        PrescriptionTypeEnum prescriptionTypeEnum = PrescriptionTypeEnum.getByCode(order.getRecomType());
        // 2.查询处方信息
        Map<Long, DrMedicationRecom> bussinessIdAndDrMedicationRecomMaps = null;
        Map<Long, DrHealthPrescription> bussinessIdAndDrHealthPrescriptionMaps = null;
        if (PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode().equals(prescriptionTypeEnum.getCode()) || PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode().equals(prescriptionTypeEnum.getCode())) {
            List<DrMedicationRecom> drMedicationRecomList = drMedicationRecomService.lambdaQuery()
                    .in(DrMedicationRecom::getId, recomIds)
                    .select(DrMedicationRecom::getId, DrMedicationRecom::getSerialNumber, DrMedicationRecom::getInvalid, DrMedicationRecom::getRecomName)
                    .list();
            bussinessIdAndDrMedicationRecomMaps = drMedicationRecomList.stream().collect(Collectors.toMap(DrMedicationRecom::getId, Function.identity()));
        } else if (PrescriptionTypeEnum.HEALTH_TYPE.getCode().equals(prescriptionTypeEnum.getCode())) {
            List<DrHealthPrescription> drHealthPrescriptionList = drHealthPrescriptionService.lambdaQuery().in(DrHealthPrescription::getId, recomIds)
                    .select(DrHealthPrescription::getId, DrHealthPrescription::getSerialNumber)
                    .list();
            bussinessIdAndDrHealthPrescriptionMaps = drHealthPrescriptionList.stream().collect(Collectors.toMap(DrHealthPrescription::getId, Function.identity()));
        }
        // 4.组装数据
        for (Map.Entry<Long, List<OrderItemDO>> longListEntry : recomIdAndOrderItemDoMap.entrySet()) {
            Long recomId = longListEntry.getKey();
            List<OrderItemDO> orderItemDOs = longListEntry.getValue();

            OrderItemDO orderItemDO = orderItemDOs.iterator().next();
            OrderPrescriptionDO orderPrescriptionDO = OrderPrescriptionDO.builder()
                    .orderParentSn(StrUtil.blankToDefault(order.getParentOrderSn(), "00" + order.getOrderSn()))
                    .businessType(order.getRecomType())
                    .hospitalId(order.getAgencyId())
                    .businessId(orderItemDO.getRecomId())
                    .doctorId(orderItemDO.getDoctorId())
                    .createdAt(DateUtils.dateToLocalDateTime(order.getCreatedAt()))
                    .createdBy(order.getUcPatientId())
                    .changedAt(DateUtils.dateToLocalDateTime(order.getChangedAt()))
                    .changedBy(order.getUcPatientId())
                    .delFlag(Boolean.FALSE)
                    .build();
            if (PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode().equals(prescriptionTypeEnum.getCode()) || PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode().equals(prescriptionTypeEnum.getCode())) {
                DrMedicationRecom drMedicationRecom = bussinessIdAndDrMedicationRecomMaps.getOrDefault(recomId, new DrMedicationRecom());
                orderPrescriptionDO.setBusinessSn(drMedicationRecom.getSerialNumber());
                orderPrescriptionDO.setInvalid(drMedicationRecom.getInvalid());
            } else if (PrescriptionTypeEnum.HEALTH_TYPE.getCode().equals(prescriptionTypeEnum.getCode())) {
                DrHealthPrescription drHealthPrescription = bussinessIdAndDrHealthPrescriptionMaps.getOrDefault(recomId, new DrHealthPrescription());
                orderPrescriptionDO.setBusinessSn(drHealthPrescription.getSerialNumber());
                orderPrescriptionDO.setInvalid(0);
            }
            orderPrescriptionDoList.add(orderPrescriptionDO);
        }
        return orderPrescriptionDoList;
    }

    /**
     * 构建订单数据
     *
     * @param subOmsOrder
     * @param order
     * @return
     */
    private MutableTriple<List<OmsOrderDO>, List<OrderPrescriptionDO>, List<OrderOperateHistoryDO>> buildDataInfo(OmsOrderDO subOmsOrder, Order order) {
        List<OmsOrderDO> omsOrderDOList = Lists.newArrayList();
        List<OrderPrescriptionDO> orderPrescriptionDOList = Lists.newArrayList();
        List<OrderOperateHistoryDO> orderOperateHistoryDOList = Lists.newArrayList();
        // 1.组装 oms_order_prescription
        if (Objects.isNull(subOmsOrder)) {
            subOmsOrder = new OmsOrderDO();
            orderPrescriptionDOList = buildOrderPrescriptionDOList(order);
        }
        /*
         * 2.订单支付信息(优先从service_pay_info表查询，没有再查询payment_order_pay_info)
         * <p/> payment_order_pay_info.order_sn 中药订单迁移之前存储的是父订单编号,后面存储的虚拟父订单编号
         */
        String payOrderSn = order.getOrderSn();
        if (payOrderSn.contains(StrUtil.DASHED)) {
            payOrderSn = order.getOrderSn().split(StrUtil.DASHED)[0];
        }
        PaymentOrderPayInfoDO paymentOrderPayInfoDO = null;
        PayInfoDO payInfoDO = null;
        // 不是待支付才需要查询支付信息
        if (ObjectUtil.notEqual(0, order.getPayStatus())) {
            LambdaQueryWrapper<PayInfoDO> queryWrapper = new LambdaQueryWrapper<PayInfoDO>().eq(PayInfoDO::getOrderSn, payOrderSn);
            payInfoDO = payInfoMapper.selectOne(queryWrapper);
            if (Objects.isNull(payInfoDO)) {
                String parentOrderSn = Objects.isNull(order.getParentOrderSn()) ? order.getOrderSn() : order.getParentOrderSn();
                paymentOrderPayInfoDO = paymentOrderPayInfoService.getInfoByOrderSn(parentOrderSn);
                OrderCombineDO orderCombineDO = orderCombineService.getByB2COrderSn(parentOrderSn);
                if (Objects.nonNull(orderCombineDO)) {
                    paymentOrderPayInfoDO = paymentOrderPayInfoService.getInfoByOrderSn(orderCombineDO.getOrderSn());
                }
            }
        }
        paymentOrderPayInfoDO = Optional.ofNullable(paymentOrderPayInfoDO).orElse(new PaymentOrderPayInfoDO());

        // 3.订单完成时间
        OrderLogDO orderLogDO = Optional.ofNullable(queryReceiverTime(order.getId())).orElse(new OrderLogDO());
        subOmsOrder.setOrderSn(order.getOrderSn());
        subOmsOrder.setEOrderId(order.getId());
        subOmsOrder.setParentOrderSn(StrUtil.blankToDefault(order.getParentOrderSn(), "00" + order.getOrderSn()));
        subOmsOrder.setUserId(order.getUcPatientId());
        subOmsOrder.setStoreId(order.getAgencyId().longValue());
        subOmsOrder.setSupplierId(getSupplierId(order.getWarehouseId(), order.getPharmacyId()));
        subOmsOrder.setPaymentTime(Objects.nonNull(payInfoDO) && Objects.nonNull(payInfoDO.getPayTime()) ? DateUtils.dateToLocalDateTime(payInfoDO.getPayTime()) : paymentOrderPayInfoDO.getPayTime());
        subOmsOrder.setOrderStatus(OrderStatusConvertEnum.getNewOrderStatusByOldStatus(order.getOrderStatus()));
        subOmsOrder.setOrderSubStatus(getOrderSubStatus(order.getOrderStatus(), order.getId(), order.getOrderSn(), subOmsOrder.getPaymentTime()));
        subOmsOrder.setPayType(order.getPayType());
        subOmsOrder.setPayStatus(order.getPayStatus());
        subOmsOrder.setPayTransactionId(Objects.nonNull(payInfoDO) ? payInfoDO.getChannelTradeSn() : paymentOrderPayInfoDO.getTransactionId());
        subOmsOrder.setPayChannel(Objects.nonNull(payInfoDO) ? payInfoDO.getChannelType() : paymentOrderPayInfoDO.getChannelType());
        subOmsOrder.setDeliveryType(1);
        subOmsOrder.setOrderType(order.getRecomType());
        subOmsOrder.setSourceType(1);
        subOmsOrder.setHasDiscount(Boolean.FALSE);
        subOmsOrder.setPayTotalAmount(order.getRealPay());
        subOmsOrder.setDeliveryAmount(order.getFreight());
        subOmsOrder.setProductTotalAmount(order.getTotalAmount());
        subOmsOrder.setNeedInvoice(ObjectUtil.equal(order.getNeedInvoice(), 1));
        subOmsOrder.setRemark(StrUtil.blankToDefault(order.getRemark(), CharSequenceUtil.EMPTY));
        subOmsOrder.setChangedAt(Optional.ofNullable(order.getChangedAt()).map(DateUtils::dateToLocalDateTime).orElse(LocalDateTime.now()));
        subOmsOrder.setDeliveryTime(Optional.ofNullable(order.getSendTime()).map(DateUtils::dateToLocalDateTime).orElse(subOmsOrder.getCreatedAt()));
        subOmsOrder.setReceiverTime(Optional.ofNullable(orderLogDO.getCreatedAt()).map(DateUtils::dateToLocalDateTime).orElse(subOmsOrder.getCreatedAt()));
        subOmsOrder.setCompletedTime(Optional.ofNullable(order.getCompletedTime()).map(DateUtils::dateToLocalDateTime).orElse(subOmsOrder.getCreatedAt()));
        subOmsOrder.setCreatedAt(Optional.ofNullable(order.getCreatedAt()).map(DateUtils::dateToLocalDateTime).orElse(LocalDateTime.now()));
        subOmsOrder.setCreatedBy(order.getUcPatientId());
        subOmsOrder.setChangedBy(order.getUcPatientId());
        subOmsOrder.setDelFlag(Boolean.FALSE);
        subOmsOrder.setPatientDelFlag(ObjectUtil.equal(order.getPatientDelFlag(), 1));
        subOmsOrder.setReviewContent(order.getReviewContent());
        omsOrderDOList.add(subOmsOrder);
        if (subOmsOrder.getOrderStatus() <= OrderStatusEnum.WAIT_DELIVER.getCode()) {
            //更新父订单状态信息
            LambdaUpdateWrapper<OmsOrderDO> updateWrapper = new LambdaUpdateWrapper<OmsOrderDO>().eq(OmsOrderDO::getOrderSn, subOmsOrder.getParentOrderSn())
                    .set(OmsOrderDO::getOrderStatus, subOmsOrder.getOrderStatus())
                    .set(OmsOrderDO::getOrderSubStatus, subOmsOrder.getOrderSubStatus())
                    .set(Objects.nonNull(subOmsOrder.getPayStatus()), OmsOrderDO::getPayStatus, subOmsOrder.getPayStatus())
                    .set(Objects.nonNull(subOmsOrder.getPaymentTime()), OmsOrderDO::getPaymentTime, subOmsOrder.getPaymentTime())
                    .set(Objects.nonNull(subOmsOrder.getPayTransactionId()), OmsOrderDO::getPayTransactionId, subOmsOrder.getPayTransactionId())
                    .set(Objects.nonNull(subOmsOrder.getPayChannel()), OmsOrderDO::getPayChannel, subOmsOrder.getPayChannel())
                    .set(Objects.nonNull(subOmsOrder.getPayType()), OmsOrderDO::getPayType, subOmsOrder.getPayType());
            this.update(updateWrapper);
        }
        /*
         * 构建父订单数据
         */
        if (Objects.isNull(subOmsOrder.getId())) {
            OmsOrderDO parentOmsOrder = getOmsOrderDoByOrderSn(order.getParentOrderSn());
            if (Objects.isNull(parentOmsOrder)) {
                parentOmsOrder = BeanUtil.toBean(subOmsOrder, OmsOrderDO.class);
                parentOmsOrder.setOrderSn(subOmsOrder.getParentOrderSn());
                parentOmsOrder.setParentOrderSn("0");
                parentOmsOrder.setOrderType(OrderTypeEnum.PARENT_ORDER_TYPE.getCode());
                parentOmsOrder.setEOrderId(order.getId());
                parentOmsOrder.setSupplierId(0L);
            } else {
                //父订单已经存在,表明已经存在至少一条子订单数据
                Boolean hasParentOrderSn = checkHasParentOrderSn(order.getParentOrderSn());
                if (hasParentOrderSn) {
                    //金额字段累加
                    parentOmsOrder.setProductTotalAmount(parentOmsOrder.getProductTotalAmount() + subOmsOrder.getProductTotalAmount());
                    parentOmsOrder.setPayTotalAmount(parentOmsOrder.getPayTotalAmount() + subOmsOrder.getPayTotalAmount());
                    parentOmsOrder.setDeliveryAmount(parentOmsOrder.getDeliveryAmount() + subOmsOrder.getDeliveryAmount());
                }
            }
            omsOrderDOList.add(parentOmsOrder);
        }
        /*
         * 订单日志(只新增无修改)
         */
        List<OrderLogMongoDO> orderLogMongoDOList = queryEOrderLog(order.getId());
        Integer orderLogCount = orderOperateHistoryService.selectTotalByOrderSn(order.getOrderSn());
        if (CollectionUtil.isNotEmpty(orderLogMongoDOList) && orderLogMongoDOList.size() > orderLogCount) {
            for (int i = orderLogCount; i < orderLogMongoDOList.size(); i++) {
                OrderLogMongoDO orderLogMongoDO = orderLogMongoDOList.get(i);
                Long operateUserId = cmsUserService.converUserId(orderLogMongoDO.getCreatedBy(), order.getUcPatientId());
                OrderOperateHistoryDO orderOperateHistoryDO = OrderOperateHistoryDO.builder()
                        .orderType(order.getRecomType())
                        .orderSn(order.getOrderSn())
                        .operateType(operateUserId == 0L ? 2 : 0)
                        .operateUserId(operateUserId)
                        .content(orderLogMongoDO.getContent())
                        .beforeOrderStatus(OrderStatusConvertEnum.getNewOrderStatusByOldStatus(orderLogMongoDO.getBeforeOrderStatus()))
                        .beforeOrderSubStatus(getOrderSubStatus(orderLogMongoDO.getBeforeOrderStatus(), order.getId(), order.getOrderSn(), null))
                        .afterOrderStatus(OrderStatusConvertEnum.getNewOrderStatusByOldStatus(orderLogMongoDO.getAfterOrderStatus()))
                        .afterOrderSubStatus(getOrderSubStatus(orderLogMongoDO.getAfterOrderStatus(), order.getId(), order.getOrderSn(), null))
                        .createdAt(Optional.ofNullable(orderLogMongoDO.getCreatedAt()).map(DateUtils::dateToLocalDateTime).orElse(LocalDateTime.now()))
                        .createdBy(operateUserId)
                        .changedAt(Optional.ofNullable(orderLogMongoDO.getChangedAt()).map(DateUtils::dateToLocalDateTime).orElse(LocalDateTime.now()))
                        .changedBy(operateUserId)
                        .delFlag(Boolean.FALSE)
                        .build();
                orderOperateHistoryDOList.add(orderOperateHistoryDO);
            }
        }
        return MutableTriple.of(omsOrderDOList, orderPrescriptionDOList, orderOperateHistoryDOList);
    }

    /**
     * 构建供应商ID
     *
     * @param warehouseId
     * @param pharmacyId
     * @return
     */
    private Long getSupplierId(Long warehouseId, Long pharmacyId) {
        Map<Long, Long> pharmacyIdSupplierIdMap = productMedicineOperation.pharmacyIdSupplierIdMap;
        if (CollectionUtil.isEmpty(pharmacyIdSupplierIdMap)) {
            return null;
        }
        if (Objects.nonNull(warehouseId)) {
            return pharmacyIdSupplierIdMap.get(warehouseId);
        } else if (Objects.nonNull(pharmacyId)) {
            return pharmacyIdSupplierIdMap.get(pharmacyId);
        }
        return null;
    }

    /**
     * 构建订单子状态
     *
     * @param oldOrderStatus
     * @param eOrderId
     * @param orderSn
     * @return
     */
    private Integer getOrderSubStatus(Integer oldOrderStatus, Long eOrderId, String orderSn, LocalDateTime payTime) {
        if (Objects.isNull(oldOrderStatus)) {
            return -1;
        }
        //获取最后一次操作日志
        LambdaQueryWrapper<OrderLogDO> queryWrapper = new LambdaQueryWrapper<OrderLogDO>()
                .eq(OrderLogDO::getOrderId, eOrderId)
                .eq(OrderLogDO::getAfterOrderStatus, oldOrderStatus)
                .orderByDesc(OrderLogDO::getId).last("limit 1");
        String content = Optional.ofNullable(orderLogMapper.selectOne(queryWrapper)).map(OrderLogDO::getContent).orElse(null);
        // 2. 2022-03-30 之后，日志信息放在mongo中了。。。。
        if (StrUtil.isBlank(content)) {
            content = Optional.ofNullable(orderLogMongoRepository.queryByAfterOrderStatusLast(eOrderId, oldOrderStatus)).map(OrderLogMongoDO::getContent).orElse("");
        }
        return OrderStatusConvertEnum.getNewOrderSubStatusByOldStatus(oldOrderStatus, content, orderSn, eOrderId, payTime);
    }

    private OrderLogDO queryReceiverTime(Long eOrderId) {
        LambdaQueryWrapper<OrderLogDO> wrapper = new LambdaQueryWrapper<OrderLogDO>()
                .eq(OrderLogDO::getOrderId, eOrderId)
                .eq(OrderLogDO::getAfterOrderStatus, 7)
                .orderByDesc(OrderLogDO::getId)
                .last("limit 1");
        OrderLogDO orderLogDO = orderLogMapper.selectOne(wrapper);
        if (ObjectUtil.isNotNull(orderLogDO)) {
            return orderLogDO;
        }
        OrderLogMongoDO orderLogMongoDO = orderLogMongoRepository.queryByAfterOrderStatusLast(eOrderId, 7);
        if (ObjectUtil.isNotNull(orderLogMongoDO)) {
            return BeanUtil.copyProperties(orderLogMongoDO, OrderLogDO.class, "id");
        }
        return null;
    }

    private List<OrderLogMongoDO> queryEOrderLog(Long eOrderId) {
        //获取最后一次操作日志
        LambdaQueryWrapper<OrderLogDO> queryWrapper = new LambdaQueryWrapper<OrderLogDO>()
                .eq(OrderLogDO::getOrderId, eOrderId)
                .orderByAsc(OrderLogDO::getId);
        List<OrderLogDO> orderLogDOS = orderLogMapper.selectList(queryWrapper);
        if (CollectionUtil.isNotEmpty(orderLogDOS)) {
            return BeanUtil.copyToList(orderLogDOS, OrderLogMongoDO.class, CopyOptions.create().setIgnoreProperties("id"));
        }
        // 2022-03-30 之后，日志信息放在mongo中了。。。。
        return orderLogMongoRepository.listByOrderIdOrderByCreate(eOrderId);
    }

    @Override
    public OmsOrderDO getOmsOrderDoByEorderId(Long eOrderId) {
        LambdaQueryWrapper<OmsOrderDO> queryWrapper = new LambdaQueryWrapper<OmsOrderDO>()
                .eq(OmsOrderDO::getEOrderId, eOrderId)
                .eq(OmsOrderDO::getDelFlag, Boolean.FALSE)
                .ne(OmsOrderDO::getParentOrderSn, "0");
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public OmsOrderDO getParentOmsOrderDoByEorderId(Long eOrderId) {
        LambdaQueryWrapper<OmsOrderDO> queryWrapper = new LambdaQueryWrapper<OmsOrderDO>()
                .eq(OmsOrderDO::getEOrderId, eOrderId)
                .eq(OmsOrderDO::getDelFlag, Boolean.FALSE);
        List<OmsOrderDO> omsOrderDOList = baseMapper.selectList(queryWrapper);
        if (CollectionUtil.isEmpty(omsOrderDOList)) {
            return null;
        }
        // 筛选出父订单编号为 0 的，如果有，则就是父订单
        Optional<OmsOrderDO> optionalOmsOrderDO = omsOrderDOList.stream().filter(omsOrderDO -> StrUtil.equals("0", omsOrderDO.getParentOrderSn())).findFirst();
        if (optionalOmsOrderDO.isPresent()) {
            return optionalOmsOrderDO.get();
        }
        // 如果没有，则根据父订单编号在查询一遍
        String parentOrderSn = omsOrderDOList.get(0).getParentOrderSn();
        return getOmsOrderDoByOrderSn(parentOrderSn);
    }

    @Override
    public OmsOrderDO getOmsOrderDoByOrderSn(String orderSn) {
        if (StrUtil.isBlank(orderSn)) {
            return null;
        }
        LambdaQueryWrapper<OmsOrderDO> queryWrapper = new LambdaQueryWrapper<OmsOrderDO>()
                .eq(OmsOrderDO::getOrderSn, orderSn)
                .eq(OmsOrderDO::getDelFlag, Boolean.FALSE);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public List<OmsOrderDO> getOmsOrderDoByParentOrderSn(String parentOrderSn) {
        if (StrUtil.isBlank(parentOrderSn)) {
            return null;
        }
        LambdaQueryWrapper<OmsOrderDO> queryWrapper = new LambdaQueryWrapper<OmsOrderDO>()
                .eq(OmsOrderDO::getParentOrderSn, parentOrderSn)
                .eq(OmsOrderDO::getDelFlag, Boolean.FALSE);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public Boolean checkHasParentOrderSn(String parentOrderSn) {
        if (StrUtil.isBlank(parentOrderSn)) {
            return Boolean.FALSE;
        }
        LambdaQueryWrapper<OmsOrderDO> queryWrapper = new LambdaQueryWrapper<OmsOrderDO>()
                .eq(OmsOrderDO::getParentOrderSn, parentOrderSn)
                .eq(OmsOrderDO::getDelFlag, Boolean.FALSE)
                .last("limit 1");
        return Objects.nonNull(baseMapper.selectOne(queryWrapper));
    }

    /**
     * 校验是否为西药订单
     *
     * @param omsOrderDO
     * @return
     */
    @Override
    public Boolean checkIsWesternOrder(OmsOrderDO omsOrderDO) {
        if (ObjectUtil.isNull(omsOrderDO)) {
            return Boolean.FALSE;
        }
        return ObjectUtil.equals(omsOrderDO.getOrderType(), OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode());
    }

    @Override
    public List<OmsOrderDO> queryWesternOrder(OrderDataCheckRequest orderDataCheckRequest) {
        if (CollectionUtil.isNotEmpty(orderDataCheckRequest.getOldOrderIdList())) {
            LambdaQueryWrapper<OmsOrderDO> queryWrapper = new LambdaQueryWrapper<OmsOrderDO>()
                    .in(OmsOrderDO::getEOrderId, orderDataCheckRequest.getOldOrderIdList())
                    .eq(OmsOrderDO::getDelFlag, DelFlagEnum.NO.getValue());
            return baseMapper.selectList(queryWrapper);
        }
        // 按条件查询
        LambdaQueryWrapper<OmsOrderDO> queryWrapper = new LambdaQueryWrapper<OmsOrderDO>()
                .ge(ObjectUtil.isNotEmpty(orderDataCheckRequest.getStartTime()), OmsOrderDO::getCreatedAt, orderDataCheckRequest.getStartTime())
                .le(ObjectUtil.isNotEmpty(orderDataCheckRequest.getEndTime()), OmsOrderDO::getCreatedAt, orderDataCheckRequest.getEndTime())
                .ne(OmsOrderDO::getEOrderId, 0L)
                .eq(OmsOrderDO::getOrderType, OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode())
                .eq(OmsOrderDO::getDelFlag, DelFlagEnum.NO.getValue());
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<OmsOrderDO> queryOmsOrderByOrderSnList(Set<String> orderSnList) {
        if (CollectionUtil.isEmpty(orderSnList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<OmsOrderDO> queryWrapper = new LambdaQueryWrapper<OmsOrderDO>()
                .eq(OmsOrderDO::getDelFlag, DelFlagEnum.NO.getValue())
                .in(OmsOrderDO::getOrderSn, orderSnList);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<String> queryOrderSnByOrderTypeList(Set<Integer> orderTypeList) {
        if (CollectionUtil.isEmpty(orderTypeList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<OmsOrderDO> queryWrapper = new LambdaQueryWrapper<OmsOrderDO>()
                .eq(OmsOrderDO::getDelFlag, DelFlagEnum.NO.getValue())
                .in(OmsOrderDO::getOrderType, orderTypeList);
        return baseMapper.selectList(queryWrapper).stream().map(OmsOrderDO::getOrderSn).collect(Collectors.toList());
    }

    @Override
    public OmsOrderDO queryOmsOrderByOrdeId(Long id) {
        if (Objects.isNull(id)) {
            return null;
        }
        LambdaQueryWrapper<OmsOrderDO> queryWrapper = new LambdaQueryWrapper<OmsOrderDO>()
                .eq(OmsOrderDO::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(OmsOrderDO::getId, id);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public Set<String> queryNeedSyncSkuCode() {
        return baseMapper.queryNeedSyncSkuCode();
    }

    /**
     * 查询预占库存数
     *
     * @param skuCode
     * @return key=supplier_id  value=预占库存数
     * @author liuqiuyi
     * @date 2024/2/7 16:21
     */
    @Override
    public Map<Long, Long> queryWillQuantity(String skuCode) {
        if (StrUtil.isBlank(skuCode)) {
            return Maps.newHashMap();
        }
        return baseMapper.queryWillQuantity(skuCode);
    }

    /**
     * 查询占用库存数
     *
     * @param skuCode
     * @return key=supplier_id  value=占用库存数
     * @author liuqiuyi
     * @date 2024/2/7 16:21
     */
    @Override
    public Map<Long, Long> queryTakeUpQuantity(String skuCode) {
        if (StrUtil.isBlank(skuCode)) {
            return Maps.newHashMap();
        }
        return baseMapper.queryTakeUpQuantity(skuCode);
    }
}
