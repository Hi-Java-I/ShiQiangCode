package com.drstrong.health.order.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.order.constants.enums.CartProductTypeEnum;
import com.drstrong.health.order.constants.enums.InvoiceTypeEnum;
import com.drstrong.health.order.constants.enums.OrderDeptDoctorTypeEnum;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.dao.mongodb.WholeOrderInfoMongoDAO;
import com.drstrong.health.order.dao.mybatis.OrderMapper;
import com.drstrong.health.order.dao.mysql.LogisticsCompanyDO;
import com.drstrong.health.order.dao.mysql.OrderDeptDO;
import com.drstrong.health.order.dao.mysql.OrderShopCartDO;
import com.drstrong.health.order.factory.OrderSupplierOperateFactory;
import com.drstrong.health.order.feign.IB2cFeignClient;
import com.drstrong.health.order.model.dto.SubOrdersAndItemsCombineDTO;
import com.drstrong.health.order.model.entity.*;
import com.drstrong.health.order.model.old.OldCartItem;
import com.drstrong.health.order.model.old.prescription.MallPrescriptionBaseInfoDTO;
import com.drstrong.health.order.model.old.prescription.request.QueryRecommendDetailRequest;
import com.drstrong.health.order.model.request.cart.CartQuestRequest;
import com.drstrong.health.order.mq.OrderHealthBdInfoHandler;
import com.drstrong.health.order.mq.model.event.OrderHealthBdInfoEvent;
import com.drstrong.health.order.mq.model.event.OrderInfoToMongoEvent;
import com.drstrong.health.order.remote.outer.plus.PrescriptionRemotePlusService;
import com.drstrong.health.order.remote.outer.plus.ProductStoreRemotePlusService;
import com.drstrong.health.order.service.*;
import com.drstrong.health.order.service.cart.ShopCartService;
import com.drstrong.health.order.third.supplier.IOrderSupplierOperate;
import com.drstrong.health.postsale.remote.api.Postsale2OrderRemoteApi;
import com.drstrong.health.product.model.request.store.AgencyStoreVO;
import com.drstrong.health.ware.enums.SupplierNewEnum;
import com.drstrong.health.ware.model.result.ResultVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toMap;

/**
 * @author liuqiuyi
 * @date 2022/9/27 10:13
 */
@Slf4j
@Service
public class DataRenovateServiceImpl implements IDataRenovateService {
    @Resource
    private IOrderDeptService orderDeptService;

    @Resource
    private OrderHealthBdInfoHandler orderHealthBdInfoHandler;

    @Resource
    private IOrderService orderService;

    @Resource
    private IOrderPrescriptionService orderPrescriptionService;

    @Resource
    private ApplicationEventPublisher applicationEventPublisher;

    @Resource
    private IOrderItemPrescriptionService orderItemPrescriptionService;

    @Resource
    private IOrderReceiverService orderReceiverService;

    @Resource
    private IOrderInvoiceService orderInvoiceService;

    @Resource
    private WholeOrderInfoMongoDAO wholeOrderInfoMongoDAO;

    @Resource
    private ILogisticsOrderService logisticsOrderService;

    @Resource
    private ILogisticsCompanyService logisticsCompanyService;

    @Resource
    private Postsale2OrderRemoteApi postsale2OrderRemoteApi;

    @Resource
    private IB2cFeignClient ib2cFeignClient;

    @Resource
    private ShopCartService shopCartService;

    @Resource
    private PrescriptionRemotePlusService prescriptionRemotePlusService;

    @Resource
    private ProductStoreRemotePlusService productStoreRemotePlusService;

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private IOrderItemService orderItemService;

    @Resource
    private IOmsOrderIncomeSnapshotService omsOrderIncomeSnapshotService;

    @Resource
    private OrderSupplierOperateFactory orderSupplierOperateFactory;

    @Override
    public void repairOrderDeptData(String date, Set<String> orderSnList, Boolean currentTime) {
        String startDate = CharSequenceUtil.EMPTY;
        String endDate = CharSequenceUtil.EMPTY;
        if (StrUtil.isNotBlank(date)) {
            try {
                Date datetime = cn.hutool.core.date.DateUtil.parse(date, "yyyy-MM-dd");
                startDate = cn.hutool.core.date.DateUtil.formatDateTime(new Date(datetime.getTime()));
                endDate = cn.hutool.core.date.DateUtil.formatDateTime(new Date(datetime.getTime() + 24 * 60 * 60 * 1000));
            } catch (Exception e) {
                throw new BusinessException("日期格式错误,正确格式:yyyy-MM-dd");
            }
        } else {
            startDate = cn.hutool.core.date.DateUtil.formatDateTime(new Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000));
            endDate = cn.hutool.core.date.DateUtil.formatDateTime(new Date(System.currentTimeMillis()));
        }
        List<OrderDO> chineseOrderdolist = Lists.newArrayList();
        if (CollectionUtil.isNotEmpty(orderSnList)) {
            chineseOrderdolist = orderMapper.selectList(new LambdaQueryWrapper<OrderDO>().in(OrderDO::getOrderSn, orderSnList).in(OrderDO::getOrderType, Sets.newHashSet(OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode(),
                    OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode(),
                    OrderTypeEnum.HEALTH_MEDICINE_TYPE.getCode(),
                    OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode())).eq(OrderDO::getDelFlag, DelFlagEnum.NO.getValue()));
        } else {
            chineseOrderdolist = orderMapper.getMissingOrderDeptData(startDate, endDate, Sets.newHashSet(OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode(),
                    OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode(),
                    OrderTypeEnum.HEALTH_MEDICINE_TYPE.getCode(),
                    OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode()), OrderDeptDoctorTypeEnum.ISSUER.getCode());
        }
        if (CollectionUtils.isEmpty(chineseOrderdolist)) {
            log.info("需要修复的中药订单维表数据为空");
        } else {
            List<List<OrderDO>> allOrderList = Lists.partition(chineseOrderdolist, 200);
            allOrderList.forEach(orderDeptDOS -> {
                List<String> orderSns = orderDeptDOS.stream().map(OrderDO::getOrderSn).collect(Collectors.toList());
                orderDeptService.deleteByOrderSns(orderSns, "system", OrderDeptDoctorTypeEnum.ISSUER.getCode());
                log.info("中药订单维表数据修复,逻辑删除了这些数据,orderSn为:{}", JSONUtil.toJsonStr(orderSns));
            });
            Map<String, OrderDO> orderSnAndOrderDOMap = chineseOrderdolist.stream().collect(toMap(OrderDO::getOrderSn, Function.identity()));
            List<OrderHealthBdInfoEvent> orderHealthBdInfoEvents = Lists.newArrayListWithCapacity(chineseOrderdolist.size());
            Map<String, List<OrderItemDO>> orderSnAndOrderItemDOMap = orderItemService.findItemsByOrderSns(chineseOrderdolist.stream().map(OrderDO::getOrderSn).collect(Collectors.toList())).stream().collect(groupingBy(OrderItemDO::getOrderSn));
            orderSnAndOrderItemDOMap.forEach((orderSn, orderItemDOList) -> {
                OrderHealthBdInfoEvent orderHealthBdInfoEvent = new OrderHealthBdInfoEvent();
                orderHealthBdInfoEvent.setCategory(6);
                orderHealthBdInfoEvent.setDoctorId(orderItemDOList.iterator().next().getDoctorId());
                orderHealthBdInfoEvent.setOrderSn(orderSn);
                orderHealthBdInfoEvent.setOrderId(orderSnAndOrderDOMap.get(orderSn).getId());
                orderHealthBdInfoEvent.setDoctorType(OrderDeptDoctorTypeEnum.ISSUER.getCode());
                if (currentTime) {
                    orderHealthBdInfoEvent.setCreatedAt(System.currentTimeMillis());
                } else {
                    orderHealthBdInfoEvent.setCreatedAt(DateUtils.localDateTimeToDate(orderSnAndOrderDOMap.get(orderSn).getCreatedAt()).getTime());
                }
                orderHealthBdInfoEvents.add(orderHealthBdInfoEvent);
            });
            orderHealthBdInfoHandler.sendOrderHealthBdInfoMsg(orderHealthBdInfoEvents);
            log.info("修复的中药订单维表数据,orderHealthBdInfoEvents:{}", JSONObject.toJSONString(orderHealthBdInfoEvents));
        }
        List<OrderDO> agreementOrderdolist = Lists.newArrayList();
        if (CollectionUtil.isNotEmpty(orderSnList)) {
            agreementOrderdolist = orderMapper.selectList(new LambdaQueryWrapper<OrderDO>().in(OrderDO::getOrderSn, orderSnList)
                    .in(OrderDO::getOrderType, Sets.newHashSet(OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode()))
                    .eq(OrderDO::getDelFlag, DelFlagEnum.NO.getValue()));
        } else {
            agreementOrderdolist = orderMapper.getMissingOrderDeptData(startDate, endDate, Sets.newHashSet(OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode()), OrderDeptDoctorTypeEnum.PROPRIETOR.getCode());
        }
        List<OmsOrderIncomeSnapshotDO> omsOrderIncomeSnapshotDOList = omsOrderIncomeSnapshotService.getOmsOrderIncomeByOrderSns(agreementOrderdolist.stream().map(OrderDO::getOrderSn).collect(Collectors.toList()));
        if (CollectionUtils.isEmpty(agreementOrderdolist) || CollectionUtils.isEmpty(omsOrderIncomeSnapshotDOList)) {
            log.info("需要修复的权属人协定方订单维表数据为空");
        } else {
            List<String> orderSns = omsOrderIncomeSnapshotDOList.stream().map(OmsOrderIncomeSnapshotDO::getOrderSn).collect(Collectors.toList());
            List<List<String>> allOrderSnList = Lists.partition(orderSns, 200);
            allOrderSnList.forEach(orderSn -> {
                orderDeptService.deleteByOrderSns(orderSn, "system", OrderDeptDoctorTypeEnum.PROPRIETOR.getCode());
                log.info("协定方订单维表数据修复,逻辑删除了这些数据,orderSn为:{}", JSONUtil.toJsonStr(orderSn));
            });
            Map<String, OmsOrderIncomeSnapshotDO> incomeSnapshotMap = omsOrderIncomeSnapshotDOList.stream().collect(Collectors.toMap(OmsOrderIncomeSnapshotDO::getOrderSn, v -> v, (v1, v2) -> v1));
            Map<String, OrderDO> orderSnAndOrderDOMap = agreementOrderdolist.stream().collect(toMap(OrderDO::getOrderSn, Function.identity()));
            List<OrderHealthBdInfoEvent> orderHealthBdInfoEvents = Lists.newArrayListWithCapacity(omsOrderIncomeSnapshotDOList.size());
            incomeSnapshotMap.forEach((orderSn, omsOrderIncomeSnapshotDO) -> {
                OrderHealthBdInfoEvent agreementEvent = new OrderHealthBdInfoEvent();
                agreementEvent.setCategory(6);
                agreementEvent.setOrderSn(orderSn);
                agreementEvent.setOrderId(orderSnAndOrderDOMap.get(orderSn).getId());
                agreementEvent.setDoctorId(omsOrderIncomeSnapshotDO.getProprietor());
                agreementEvent.setDoctorType(OrderDeptDoctorTypeEnum.PROPRIETOR.getCode());
                if (currentTime) {
                    agreementEvent.setCreatedAt(System.currentTimeMillis());
                } else {
                    agreementEvent.setCreatedAt(DateUtils.localDateTimeToDate(orderSnAndOrderDOMap.get(orderSn).getCreatedAt()).getTime());
                }
                orderHealthBdInfoEvents.add(agreementEvent);
            });
            orderHealthBdInfoHandler.sendOrderHealthBdInfoMsg(orderHealthBdInfoEvents);
            log.info("修复的协定方订单维表数据,orderHealthBdInfoEvents:{}", JSONObject.toJSONString(orderHealthBdInfoEvents));
        }
    }

    /**
     * 用于 erp 组织架构变动后,重新跑尾表的数据使用x
     *
     * @param subOrderSnList 要修复的子订单集合
     * @author liuqiuyi
     * @date 2022/9/27 10:11
     */
    @Override
    public Integer updateDept(List<String> subOrderSnList) {
        if (CollectionUtils.isEmpty(subOrderSnList)) {
            throw new BusinessException("参数不能为空!");
        }
        // 1.先逻辑删除尾表中已有的数据
        LambdaQueryWrapper<OrderDeptDO> queryWrapper = new LambdaQueryWrapper<OrderDeptDO>()
                .eq(OrderDeptDO::getDelFlag, DelFlagEnum.NO.getValue())
                .in(OrderDeptDO::getOrderSn, subOrderSnList);
        List<OrderDeptDO> orderDeptDOList = orderDeptService.list(queryWrapper);
        if (CollectionUtils.isEmpty(orderDeptDOList)) {
            log.info("未找到需要修复的数据,结束!");
            return 0;
        }
        // 分批删除
        List<List<OrderDeptDO>> allOrderList = Lists.partition(orderDeptDOList, 200);
        allOrderList.forEach(orderDeptDOS -> {
            List<Long> idList = orderDeptDOS.stream().map(OrderDeptDO::getId).collect(Collectors.toList());
            orderDeptService.deleteByIds(idList, "system");
            log.info("尾表数据修复,逻辑删除了这些数据,id为:{}", JSONUtil.toJsonStr(idList));
        });
        // 2.重新获取所有的订单信息,发送 MQ 到 b2c, 生成尾表数据
        Map<String, OrderDeptDO> orderSnDeptDOMap = orderDeptDOList.stream().collect(toMap(OrderDeptDO::getOrderSn, dto -> dto, (v1, v2) -> v1));
        List<OrderHealthBdInfoEvent> orderHealthBdInfoEvents = Lists.newArrayListWithCapacity(orderSnDeptDOMap.size());
        orderSnDeptDOMap.forEach((k, v) -> {
            OrderHealthBdInfoEvent orderHealthBdInfoEvent = new OrderHealthBdInfoEvent();
            orderHealthBdInfoEvent.setCategory(6);
            orderHealthBdInfoEvent.setDoctorId(v.getDoctorId());
            orderHealthBdInfoEvent.setOrderSn(k);
            orderHealthBdInfoEvent.setOrderId(v.getOrderId());
            orderHealthBdInfoEvents.add(orderHealthBdInfoEvent);
        });
        orderHealthBdInfoHandler.sendOrderHealthBdInfoMsg(orderHealthBdInfoEvents);
        return orderDeptDOList.size();
    }

    /**
     * 用于出现数据缺失的场景下,手动补充数据
     *
     * @param subOrderSnList 子订单编号集合
     * @author liuqiuyi
     * @date 2022/9/27 10:11
     */
    @Override
    public Integer addDept(List<String> subOrderSnList) {
        // 1.先根据子订单找到父订单,组装父子订单 map
        List<OrderDO> orderDOList = orderService.findByOrderSnList(subOrderSnList);
        Map<String, String> subOrderSnAndParentOrderSn = orderDOList.stream()
                .filter(orderDO -> OrderTypeEnum.isChineseMedicineType(orderDO.getOrderType()))
                .collect(toMap(OrderDO::getOrderSn, OrderDO::getParentOrderSn, (v1, v2) -> v1));
        if (CollectionUtils.isEmpty(subOrderSnAndParentOrderSn)) {
            log.info("未找到需要添加的尾表数据,结束!");
            return 0;
        }
        // 组装 orderSn 和 id 的map
        Map<String, Long> orderSnIdMap = orderDOList.stream().collect(toMap(OrderDO::getOrderSn, OrderDO::getId, (v1, v2) -> v1));
        // 2.通过父订单获取医生信息集合
        Map<String, List<OrderPrescriptionDO>> parentOrderSnOrderDoMap = orderPrescriptionService.findByOrderParentSnList(Sets.newHashSet(subOrderSnAndParentOrderSn.values())).stream().collect(groupingBy(OrderPrescriptionDO::getOrderParentSn));
        if (CollectionUtils.isEmpty(parentOrderSnOrderDoMap)) {
            log.info("根据父订单未获取处方信息,结束!");
            return 0;
        }
        // 3.组装参数
        Set<String> successOrderSnList = Sets.newHashSetWithExpectedSize(subOrderSnList.size());
        List<OrderHealthBdInfoEvent> orderHealthBdInfoEvents = Lists.newArrayListWithCapacity(subOrderSnList.size());
        for (String subOrderSn : subOrderSnList) {
            String parentOrderSn = subOrderSnAndParentOrderSn.get(subOrderSn);
            if (StringUtils.isEmpty(parentOrderSn)) {
                continue;
            }
            List<OrderPrescriptionDO> orderPrescriptionDOList = parentOrderSnOrderDoMap.get(parentOrderSn);
            if (CollectionUtils.isEmpty(orderPrescriptionDOList)) {
                continue;
            }
            Long orderId = orderSnIdMap.get(subOrderSn);
            if (Objects.isNull(orderId)) {
                continue;
            }
            orderPrescriptionDOList.forEach(orderPrescriptionDO -> {
                OrderHealthBdInfoEvent orderHealthBdInfoEvent = new OrderHealthBdInfoEvent();
                orderHealthBdInfoEvent.setCategory(6);
                orderHealthBdInfoEvent.setDoctorId(orderPrescriptionDO.getDoctorId());
                orderHealthBdInfoEvent.setOrderSn(subOrderSn);
                orderHealthBdInfoEvent.setOrderId(orderId);
                orderHealthBdInfoEvents.add(orderHealthBdInfoEvent);
            });
            successOrderSnList.add(subOrderSn);
        }
        orderHealthBdInfoHandler.sendOrderHealthBdInfoMsg(orderHealthBdInfoEvents);

        return successOrderSnList.size();
    }

    /**
     * 在已知消息体的情况下,手动重发尾表 MQ 消息
     *
     * @param orderHealthBdInfoEvents
     * @author liuqiuyi
     * @date 2022/9/27 19:30
     */
    @Override
    public Integer mqReSend(List<OrderHealthBdInfoEvent> orderHealthBdInfoEvents) {
        if (CollectionUtils.isEmpty(orderHealthBdInfoEvents)) {
            throw new BusinessException("参数不能为空!");
        }
        orderHealthBdInfoHandler.sendOrderHealthBdInfoMsg(orderHealthBdInfoEvents);
        return orderHealthBdInfoEvents.size();
    }

    /**
     * 根据订单编号,手动增加 whole_order_info 数据
     *
     * @param orderSnList
     * @author liuqiuyi
     * @date 2022/12/1 15:08
     */
    @Override
    public void addOrderMongo(Set<String> orderSnList) {
        Assert.notEmpty(orderSnList, "入参不能为空!");

        orderSnList.forEach(orderSn -> {
            // 1.查询父类信息
            OrderDO parentOrder = buildOrderDO(orderSn);
            Assert.notNull(parentOrder, "订单编号不正确,请检查!");
            String parentOrderOrderSn = parentOrder.getOrderSn();
            // 2.查询子订单的信息和扩展信息
            SubOrdersAndItemsCombineDTO subOrdersAndItemsCombineDTO = buildSubOrdersAndItemsCombineDTO(orderSn);
            // 3.查询收货信息
            OrderReceiverDO orderReceiverDO = orderReceiverService.findReceiverByOrderSn(parentOrderOrderSn);
            // 4.查询父订单扩展信息
            List<OrderPrescriptionDO> orderPrescriptionDOList = orderPrescriptionService.findByOrderParentSn(parentOrderOrderSn);
            applicationEventPublisher.publishEvent(new OrderInfoToMongoEvent(new OrderInfoToMongoEvent.OrderMongoCombineInfo(parentOrder, subOrdersAndItemsCombineDTO, orderReceiverDO, orderPrescriptionDOList, null, null)));
        });
    }

    /**
     * 根据订单编号,手动更新 whole_order_info 中发票和物流信息
     *
     * @param orderSnList
     * @author liuqiuyi
     * @date 2022/12/1 16:30
     */
    @Override
    public void updateMongoOtherInfo(Set<String> orderSnList) {
        Assert.notEmpty(orderSnList, "入参不能为空!");
        orderSnList.forEach(orderSn -> {
            // 补充发票信息
            WholeOrderInfoMongoDO.OrderInvoiceMongoDO orderInvoiceMongoDO = buildOrderInvoiceMongoDO(orderSn);
            wholeOrderInfoMongoDAO.updateByOrderInvoiceMongoDO(orderInvoiceMongoDO);
            // 补充物流信息
            WholeOrderInfoMongoDO.LogisticsOrderMongoDO logisticsOrderMongoDO = buildLogisticsOrderMongoDO(orderSn);
            wholeOrderInfoMongoDAO.updateByLogisticsOrderMongoDO(logisticsOrderMongoDO);
            // 补充售后信息
            postsale2OrderRemoteApi.sendSycPostsaleInfoToOrderMqByOrderSn(orderSn);
        });
    }

    private WholeOrderInfoMongoDO.LogisticsOrderMongoDO buildLogisticsOrderMongoDO(String orderSn) {
        LogisticsOrderDO logisticsOrderDO = logisticsOrderService.getLogisticsOrderByOrderSn(orderSn);
        if (ObjectUtil.isNull(logisticsOrderDO)) {
            return null;
        }
        LogisticsCompanyDO logisticsCompanyDO = logisticsCompanyService.getLogisticsCompanyById(logisticsOrderDO.getLogisticsCompanyId());
        WholeOrderInfoMongoDO.LogisticsOrderMongoDO logisticsOrderMongoDO = BeanUtil.copyProperties(logisticsOrderDO, WholeOrderInfoMongoDO.LogisticsOrderMongoDO.class);
        logisticsOrderMongoDO.setLogisticsCompanyName(logisticsCompanyDO.getName());
        return logisticsOrderMongoDO;
    }

    private WholeOrderInfoMongoDO.OrderInvoiceMongoDO buildOrderInvoiceMongoDO(String orderSn) {
        OrderInvoiceDO orderInvoiceDO = orderInvoiceService.findOrderInvoiceByOrderSnAndType(orderSn, InvoiceTypeEnum.POSITIVE_INVOICE.getCode());
        if (ObjectUtil.isNull(orderInvoiceDO)) {
            return null;
        }
        WholeOrderInfoMongoDO.OrderInvoiceMongoDO orderInvoiceMongoDO = BeanUtil.copyProperties(orderInvoiceDO, WholeOrderInfoMongoDO.OrderInvoiceMongoDO.class);
        orderInvoiceMongoDO.setInvoiceTime(orderInvoiceDO.getChangedAt());
        return orderInvoiceMongoDO;
    }

    private SubOrdersAndItemsCombineDTO buildSubOrdersAndItemsCombineDTO(String orderSn) {
        OrderDO orderDO = orderService.findByOrderSn(orderSn);
        List<OrderItemDO> orderItemDOList = orderItemService.findItemsByOrderSn(orderSn);
        List<OrderItemPrescriptionDO> orderItemPrescriptionList = orderItemPrescriptionService.getOrderItemPrescriptionListByOrderSn(orderSn);
        Set<Long> prescriptionIds = orderItemPrescriptionList.stream().map(OrderItemPrescriptionDO::getBusinessId).collect(Collectors.toSet());
        return new SubOrdersAndItemsCombineDTO(Lists.newArrayList(orderDO), orderItemDOList, prescriptionIds, orderItemPrescriptionList, null);
    }

    private OrderDO buildOrderDO(String orderSn) {
        OrderDO orderDO = orderService.findByOrderSn(orderSn);
        if (ObjectUtil.isNull(orderDO) || StrUtil.equals(orderDO.getParentOrderSn(), "0")) {
            log.error("根据订单编号未找到订单信息,或者找到的是父订单,请检查!orderSn:{}", orderSn);
            return null;
        }
        return orderService.findByOrderSn(orderDO.getParentOrderSn());
    }

    /**
     * 数据修复：供应链四期上线完成后，将老系统中未购买的购物车数据同步到新的商城购物车中
     * <p/> 一次性接口，调用后可删除
     * <p/> 数据同步范围：西药处方-近24h  健康辅助方-近6个月
     *
     * @author liuqiuyi
     * @date 2023/10/24 14:13
     */
    @Override
    public void oldCartSync() {
        log.info("【购物车数据同步】开始同步");
        int pageIndex = 0;
        // 1.获取店铺id和agencyId的对应关系
        Map<Long, Long> agencyIdStoreIdMap = productStoreRemotePlusService.listStoreByAgencyIds(Sets.newHashSet(1L, 2L))
                .stream().collect(toMap(AgencyStoreVO::getAgencyId, AgencyStoreVO::getStoreId, (v1, v2) -> v1));
        // 2.数据同步
        while (true) {
            // 1.调用b2c查询未购买的西药处方
//            List<OldCartItem> westCartItemList = doQueryOldCartItem(OldCartItem.WEST_TYPE, pageIndex);
//            if (CollectionUtil.isNotEmpty(westCartItemList)) {
//				saveCartItem(westCartItemList, CartProductTypeEnum.WEST_MEDICINE, agencyIdStoreIdMap);
//				log.info("【购物车数据同步】当前页码是：{}，本次共保存了 {} 条西药购物车数据", pageIndex, westCartItemList.size());
//            }
            // 2.调用b2c查询未购买的健康用品
            List<OldCartItem> healthCartItemList = doQueryOldCartItem(OldCartItem.HEALTH_TYPE, pageIndex);
            if (CollectionUtil.isNotEmpty(healthCartItemList)) {
                saveCartItem(healthCartItemList, CartProductTypeEnum.HEALTH_AID, agencyIdStoreIdMap);
                log.info("【购物车数据同步】当前页码是：{}，本次共保存了 {} 条健康辅助方购物车数据", pageIndex, healthCartItemList.size());
            }
            pageIndex++;
//			if (CollectionUtil.isEmpty(westCartItemList) && CollectionUtil.isEmpty(healthCartItemList)) {
//				log.info("【购物车数据同步】当前页码是：{}，未查询到任何待同步数据，数据同步完成", pageIndex);
//				break;
//			}
            if (CollectionUtil.isEmpty(healthCartItemList)) {
                log.info("【购物车数据同步】当前页码是：{}，未查询到任何待同步数据，数据同步完成", pageIndex);
                break;
            }
        }
        log.info("【购物车数据同步】完成");
    }

    private void saveCartItem(List<OldCartItem> oldCartItemList, CartProductTypeEnum cartProductTypeEnum, Map<Long, Long> agencyIdStoreIdMap) {
        // 1.1 根据处方id查询现在的购物车
        Set<Long> recommendIds = oldCartItemList.stream().map(OldCartItem::getRecomId).collect(Collectors.toSet());
        CartQuestRequest westQueryParam = CartQuestRequest.builder().businessIdList(recommendIds).cartProductTypeEnum(cartProductTypeEnum).build();
        Set<Long> alreadyExistsCartIds = shopCartService.listByParam(westQueryParam).stream().map(OrderShopCartDO::getBusinessId).collect(Collectors.toSet());
        // 1.2 查询处方的过期时间和所属的agencyId
        QueryRecommendDetailRequest queryRecommendDetailRequest;
        if (ObjectUtil.equal(CartProductTypeEnum.HEALTH_AID, cartProductTypeEnum)) {
            queryRecommendDetailRequest = QueryRecommendDetailRequest.builder().healthPrescriptionIds(recommendIds).build();
        } else {
            queryRecommendDetailRequest = QueryRecommendDetailRequest.builder().prescriptionIds(recommendIds).build();
        }
        Map<Long, MallPrescriptionBaseInfoDTO> recommendIdBaseInfoMap = prescriptionRemotePlusService.queryRecommendBaseInfo(queryRecommendDetailRequest)
                .stream().collect(toMap(MallPrescriptionBaseInfoDTO::getPrescriptionId, dto -> dto, (v1, v2) -> v1));
        // 1.2 去除重复的，避免重复插入数据
        List<OrderShopCartDO> orderShopCartDOList = oldCartItemList.stream()
                .filter(oldCartItem -> !alreadyExistsCartIds.contains(oldCartItem.getRecomId()))
                .map(oldCartItem -> {
                    try {
                        OrderShopCartDO orderShopCartDO = new OrderShopCartDO(oldCartItem.getUcPatientId(), oldCartItem.getRecomId(), cartProductTypeEnum.getCode(), 1);
                        MallPrescriptionBaseInfoDTO mallPrescriptionBaseInfoDTO = recommendIdBaseInfoMap.getOrDefault(oldCartItem.getRecomId(), new MallPrescriptionBaseInfoDTO());
                        if (ObjectUtil.notEqual(CartProductTypeEnum.HEALTH_AID, cartProductTypeEnum)) {
                            orderShopCartDO.setExpireAt(mallPrescriptionBaseInfoDTO.getExpireAt());
                        } else {
                            Date expireAt = DateUtil.parseStrToDateTime("2000-01-01 00:00:00");
                            orderShopCartDO.setExpireAt(expireAt);
                        }
                        orderShopCartDO.setStoreId(agencyIdStoreIdMap.get(Long.valueOf(mallPrescriptionBaseInfoDTO.getAgencyId())));
                        orderShopCartDO.setCreatedAt(DateUtils.dateToLocalDateTime(oldCartItem.getCreatedAt()));
                        orderShopCartDO.setChangedAt(DateUtils.dateToLocalDateTime(oldCartItem.getChangedAt()));
                        orderShopCartDO.setCreatedBy(oldCartItem.getUcPatientId().toString());
                        orderShopCartDO.setChangedBy(oldCartItem.getUcPatientId().toString());
                        return orderShopCartDO;
                    } catch (Exception e) {
                        log.error("组装新购物车数据失败,老的购物车处方id为:{},用户id为:{}", oldCartItem.getRecomId(), oldCartItem.getUcPatientId(), e);
                        return null;
                    }
                })
                .filter(ObjectUtil::isNotNull)
                .collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(orderShopCartDOList)) {
            shopCartService.batchInsert(orderShopCartDOList);
        }
    }

    private List<OldCartItem> doQueryOldCartItem(Integer recomType, Integer pageIndex) {
        ResultVO<List<OldCartItem>> westCartItemListResult = ib2cFeignClient.queryOldCartItem(recomType, pageIndex);
        if (ObjectUtil.isNull(westCartItemListResult) || !westCartItemListResult.isSuccess()) {
            log.error("【购物车数据同步】查询b2c获取老的购物车数据失败，请求参数为:{},{}", recomType, pageIndex);
            return Lists.newArrayList();
        }
        return Optional.ofNullable(westCartItemListResult.getData()).orElse(Lists.newArrayList());
    }

    /**
     * 重新推送订单到供应商,无视订单状态,用于极端场景数据推送
     *
     * @param orderSnList
     * @author liuqiuyi
     * @date 2025/2/3 15:34
     */
    @Override
    public void rePushOrder(List<String> orderSnList) {
        List<OrderDO> orderDOList = orderService.findByOrderSnList(Lists.newArrayList(orderSnList));
        IOrderSupplierOperate orderSupplierOperate = orderSupplierOperateFactory.getOrderSupplierOperate(SupplierNewEnum.GSP.getCode());
        orderSupplierOperate.rePushOrderIgnoreStatus(orderDOList);
    }
}
