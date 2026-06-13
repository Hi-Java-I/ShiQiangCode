package com.drstrong.health.order.facade.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.strong.common.base.Page;
import cn.strong.common.exception.ParamValiateException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.constants.enums.BuyWayEnum;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.dao.mysql.query.OrderQuery;
import com.drstrong.health.order.facade.IMyOrderFacade;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderItemDO;
import com.drstrong.health.order.model.entity.OrderItemPrescriptionDO;
import com.drstrong.health.order.model.request.DoctorQueryRequest;
import com.drstrong.health.order.model.vo.MyOrderVO;
import com.drstrong.health.order.model.vo.OrderAddressVO;
import com.drstrong.health.order.model.vo.OrderBaseVO;
import com.drstrong.health.order.model.vo.OrderStoreProductsVO;
import com.drstrong.health.order.remote.old.IDoctorFeignClient;
import com.drstrong.health.order.remote.outer.plus.DoctorFacadePlus;
import com.drstrong.health.order.remote.outer.plus.ProductRemotePlusService;
import com.drstrong.health.order.remote.outer.plus.RecommendRemotePlus;
import com.drstrong.health.order.remote.outer.plus.StoreRemotePlusService;
import com.drstrong.health.order.service.*;
import com.drstrong.health.order.utils.BigDecimalUtil;
import com.drstrong.health.order.utils.NumberUtils;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.bo.b2c.mall.OrderNumVO;
import com.naiterui.ehp.bp.bo.recommend.PrescriptionSimpleInstanceBO;
import com.naiterui.ehp.bp.domain.DoctorInfoVO;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static com.drstrong.health.order.constants.constant.OrderConstant.PARENT_ORDER;

/**
 * @ClassName: MyOrderFacadeImpl
 * @Author:fant
 * @Description: 小程序我的订单facadeImpl
 * @Date:Create in 10:04 2021/12/10
 * @version: v1.o
 */
@Component
@Slf4j
public class MyOrderFacadeImpl implements IMyOrderFacade {

    @Resource
    private IOrderService orderService;

    @Resource
    private IOrderItemService orderItemService;

    @Resource
    private IOrderReceiverService orderReceiverService;

    @Resource
    private StoreRemotePlusService storeRemotePlusService;

    @Resource
    private IOrderInvoiceService orderInvoiceService;

    @Resource
    private ProductRemotePlusService productRemotePlusService;

    @Resource
    private IOrderCombineService orderCombineService;

    @Resource
    private IOrderItemPrescriptionService orderItemPrescriptionService;

    @Resource
    private RecommendRemotePlus recommendRemotePlus;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Override
    public List<MyOrderVO> getMyOrderList(Integer orderStatus, Long userId, Page<MyOrderVO> page) {
        //全部，待付款，用户 待付款前取消
        List<MyOrderVO> resultList = Lists.newArrayList();
        if (OrderStatusEnum.ALL_STATUS.getCode().equals(orderStatus) || OrderStatusEnum.WAIT_PAYMENT.getCode().equals(orderStatus) || OrderStatusEnum.CANCELED.getCode().equals(orderStatus)) {
            resultList = getMyAllOrCancelOrderList(orderStatus, userId, page);
        } else {
            resultList = getOtherStatusList(orderStatus, userId, page);
        }
        List<String> orderSns = Lists.newArrayListWithExpectedSize(resultList.size());
        Map<String, Set<Long>> orderSnAndSkuIdsMap = Maps.newHashMapWithExpectedSize(resultList.size());
        resultList.forEach(myOrderVO -> {
            orderSns.add(myOrderVO.getOrderSn());
            orderSnAndSkuIdsMap.put(myOrderVO.getOrderSn(), myOrderVO.getProductList().stream().map(OrderStoreProductsVO.ProductVO::getSkuId).collect(Collectors.toSet()));
        });
        List<String> canNotInvoiceOrder = productRemotePlusService.getCanNotInvoiceOrder(orderSnAndSkuIdsMap);
        Map<String, Integer> orderSnAndInvoiceStatusMap = orderInvoiceService.getOrderInvoiceStatus(orderSns);
        resultList.forEach(myOrderVO -> {
            Integer invoiceStatus = orderSnAndInvoiceStatusMap.get(myOrderVO.getOrderSn());
            myOrderVO.setInvoiceStatus(invoiceStatus);
            if (canNotInvoiceOrder.contains(myOrderVO.getOrderSn())) {
                myOrderVO.setInvoiceStatus(0);
            }
        });
        return resultList;
    }

    @Override
    public OrderBaseVO getMyOrderDetail(String orderSn) {
        //校验此订单的信息
        OrderDO orderDO = orderService.findByOrderSn(orderSn);
        if (null == orderDO) {
            throw new ParamValiateException("订单编号" + orderSn + "对应的订单不存在!");
        }
        OrderBaseVO orderBaseVO = createOrderDetailBaseInfoByDO(orderDO);
        List<OrderDO> orderList = Lists.newArrayList(orderDO);
        if (PARENT_ORDER.equals(orderDO.getParentOrderSn())) {
            orderList = orderService.findSubOrdersByParentOrderSn(orderDO.getOrderSn());
        }
        List<OrderStoreProductsVO> orderProductsList = getOrderStoreProductsByOrderList(orderList);
        orderBaseVO.setOrderProductsList(orderProductsList);
        return orderBaseVO;
    }

    @Override
    public OrderNumVO getOrderNum(Long userId) {
        OrderNumVO b2cOrderNum = new OrderNumVO();
        //查询当前人的待付款、待发货订单数量
        int waitDeliverNumber = orderService.getWaitDeliverNumber(userId);
        long waitPayNumber = orderCombineService.countByUserIdAndStatus(userId, OrderStatusEnum.WAIT_PAYMENT.getCode());
        b2cOrderNum.setToPay(waitPayNumber);
        b2cOrderNum.setPending(ObjectUtil.defaultIfNull(b2cOrderNum.getPending(), 0L) + waitDeliverNumber);
        return b2cOrderNum;
    }

    private List<OrderStoreProductsVO> getOrderStoreProductsByOrderList(List<OrderDO> subOrderList) {
        List<OrderStoreProductsVO> orderProductsList = Lists.newArrayList();
        Map<String, List<OrderItemDO>> orderSnAndOrderItemListMap = orderItemService.getOrderSnAndOrderItemListMap(subOrderList);

        Set<Long> storeIds = subOrderList.stream().map(OrderDO::getStoreId).collect(Collectors.toSet());
        Map<Long, String> storeIdAndNameMap = storeRemotePlusService.getStoreIdAndNameMap(storeIds);
        //讲与else的逻辑一致 以子订单为遍历主体，组装每个子订单的store信息
        List<OrderItemDO> data = Lists.newArrayList();
        orderSnAndOrderItemListMap.forEach((key, value) -> data.addAll(value));
        Map<String, PrescriptionSimpleInstanceBO> instanceBOMap = generateInstantBoMap(data);
        subOrderList.forEach(subOrder -> {
            OrderStoreProductsVO orderStoreProductsVO = new OrderStoreProductsVO();
            orderStoreProductsVO.setStoreId(subOrder.getStoreId());
            orderStoreProductsVO.setStoreName(storeIdAndNameMap.get(subOrder.getStoreId()));
            orderStoreProductsVO.setStoreTotalAmount(NumberUtils.integerCentsToYuanBigDecimal(subOrder.getProductTotalAmount()));
            List<OrderItemDO> orderItemDOList = orderSnAndOrderItemListMap.get(subOrder.getOrderSn());
            List<OrderStoreProductsVO.ProductVO> productList = getProductListByOrderItems(orderItemDOList, instanceBOMap);
            orderStoreProductsVO.setProductList(productList);
            orderProductsList.add(orderStoreProductsVO);
        });
        return orderProductsList;
    }

    /**
     * 根据订单DO对象获取订单基础信息
     *
     * @param orderDO
     * @return
     */
    private OrderBaseVO createOrderDetailBaseInfoByDO(OrderDO orderDO) {
        OrderBaseVO orderBaseVO = new OrderBaseVO();
        String parentOrderSn = orderService.getParentOrderSn(null, orderDO);
        OrderAddressVO orderAddressVO = orderReceiverService.getOrderAddressVOByDO(parentOrderSn);
        orderBaseVO.setOrderAddressVO(orderAddressVO);
        orderBaseVO.setOrderRemark(orderDO.getRemark());
        orderBaseVO.setProductTotalAmount(NumberUtils.integerCentsToYuanBigDecimal(orderDO.getProductTotalAmount()));
        orderBaseVO.setDeliveryAmount(NumberUtils.integerCentsToYuanBigDecimal(orderDO.getDeliveryAmount()));
        orderBaseVO.setDeliveryType(orderDO.getDeliveryType());
        orderBaseVO.setTotalAmount(NumberUtils.integerCentsToYuanBigDecimal(orderDO.getPayTotalAmount()));
        orderBaseVO.setOrderSn(orderDO.getOrderSn());
        orderBaseVO.setOrderStatus(orderDO.getOrderStatus());
        orderBaseVO.setCreateAt(orderDO.getCreatedAt());
        return orderBaseVO;
    }

    private List<MyOrderVO> getOtherStatusList(Integer orderStatus, Long userId, Page<MyOrderVO> page) {
        log.info("MyOrderFacadeImpl.getOtherStatusList start,orderStatus:{},page:{}", orderStatus, page);
        List<MyOrderVO> resultList = Lists.newArrayList();
        List<OrderDO> subOrderList = orderService.findSubOrderByPage(orderStatus, userId, page);
        if (CollectionUtils.isEmpty(subOrderList)) {
            return resultList;
        }
        Map<String, List<OrderItemDO>> orderSnAndOrderItemListMap = orderItemService.getOrderSnAndOrderItemListMap(subOrderList);
        getSubOtherList(resultList, orderSnAndOrderItemListMap, subOrderList);
        log.info("MyOrderFacadeImpl.getOtherStatusList end,result:{}", resultList);
        return resultList;
    }

    /**
     * 获取其他状态的子订单列表
     *
     * @param resultList                 结果列表
     * @param orderSnAndOrderItemListMap 订单编号跟订单item列表的Map
     * @param subOrderList               结果订单列表
     */
    @Override
    public void getSubOtherList(List<MyOrderVO> resultList, Map<String, List<OrderItemDO>> orderSnAndOrderItemListMap, List<OrderDO> subOrderList) {
        if (CollectionUtils.isEmpty(subOrderList)) {
            return;
        }
        List<OrderItemDO> data = Lists.newArrayList();
        orderSnAndOrderItemListMap.forEach((key, value) -> data.addAll(value));
        Map<String, PrescriptionSimpleInstanceBO> instanceBOMap = generateInstantBoMap(data);
        subOrderList.forEach(subOrder -> {
            MyOrderVO myOrderVO = new MyOrderVO();
            myOrderVO.setOrderSn(subOrder.getOrderSn());
            myOrderVO.setDeliveryAmount(NumberUtils.integerCentsToYuanBigDecimal(subOrder.getDeliveryAmount()));
            myOrderVO.setTotalAmount(NumberUtils.integerCentsToYuanBigDecimal(subOrder.getPayTotalAmount()));
            myOrderVO.setProductTotalAmount(NumberUtils.integerCentsToYuanBigDecimal(subOrder.getProductTotalAmount()));
            myOrderVO.setOrderStatus(subOrder.getOrderStatus());
            myOrderVO.setParentOrderSn(subOrder.getParentOrderSn());
            List<OrderItemDO> subOrderItem = orderSnAndOrderItemListMap.get(subOrder.getOrderSn());
            List<OrderStoreProductsVO.ProductVO> productList = getProductListByOrderItems(subOrderItem, instanceBOMap);
            myOrderVO.setProductGroupList(getSupplierProductListByOrderItems(subOrderItem));
            myOrderVO.setProductList(productList);
            myOrderVO.setProductTotalNumber(productList.size());
            myOrderVO.setCreatedAt(DateUtil.date(subOrder.getCreatedAt()));
            myOrderVO.setRemarks(subOrder.getRemark());
            myOrderVO.setReviewContent(subOrder.getReviewContent());
            myOrderVO.setPayStatus(subOrder.getPayStatus());
            resultList.add(myOrderVO);
        });
    }

    @Override
    public List<MyOrderVO> getMyAllOrCancelOrderList(OrderQuery orderQuery, Page<MyOrderVO> page) {
        log.info("MyOrderFacadeImpl.getMyAllOrCancelOrderList start,orderStatus:{},page:{}", orderQuery.getOrderStatus(), page);
        List<MyOrderVO> resultList = Lists.newArrayList();
        if (OrderStatusEnum.ALL_STATUS.getCode().equals(orderQuery.getOrderStatus())) {
            orderQuery.setOrderStatus(null);
        }

        List<OrderDO> parentOrderList = orderService.findMyParentOrderByPage(orderQuery, page);
        if (CollectionUtils.isEmpty(parentOrderList)) {
            return resultList;
        }
        //数据准备
        List<String> parentOrderSns = parentOrderList.stream().map(OrderDO::getOrderSn).collect(Collectors.toList());
        List<OrderDO> subOrderSnList = orderService.findSubOrdersByParentOrderSns(parentOrderSns);
        Map<String, List<OrderDO>> parentSnAndSubOrderListMap = subOrderSnList.stream().collect(Collectors.groupingBy(OrderDO::getParentOrderSn));
        Map<String, List<OrderItemDO>> orderSnAndOrderItemListMap = orderItemService.getOrderSnAndOrderItemListMap(subOrderSnList);


        List<OrderItemDO> data = Lists.newArrayList();
        orderSnAndOrderItemListMap.forEach((key, value) -> data.addAll(value));
        Map<String, PrescriptionSimpleInstanceBO> instanceBOMap = generateInstantBoMap(data);

        parentOrderList.forEach(parentOrder -> {
            List<OrderDO> subOrderList = parentSnAndSubOrderListMap.get(parentOrder.getOrderSn());
            if (CollectionUtils.isEmpty(subOrderList)) {
                return;
            }
            //待付款||系统自动取消||用户手动取消
            if (Objects.equals(OrderStatusEnum.WAIT_PAYMENT.getCode(), parentOrder.getOrderStatus()) || Objects.equals(OrderStatusEnum.CANCELED_SUB_AUTO.getCode(), parentOrder.getOrderSubStatus()) || Objects.equals(OrderStatusEnum.CANCELED_SUB_CUSTOMER.getCode(), parentOrder.getOrderSubStatus())) {
                MyOrderVO myOrderVO = new MyOrderVO();
                myOrderVO.setOrderSn(parentOrder.getOrderSn());
                myOrderVO.setDeliveryAmount(NumberUtils.integerCentsToYuanBigDecimal(parentOrder.getDeliveryAmount()));
                myOrderVO.setTotalAmount(NumberUtils.integerCentsToYuanBigDecimal(parentOrder.getPayTotalAmount()));
                myOrderVO.setOrderStatus(parentOrder.getOrderStatus());
                myOrderVO.setParentOrderSn(parentOrder.getParentOrderSn());
                myOrderVO.setRemarks(parentOrder.getRemark());
                myOrderVO.setReviewContent(parentOrder.getReviewContent());
                myOrderVO.setCreatedAt(DateUtil.date(parentOrder.getCreatedAt()));
                myOrderVO.setPayStatus(parentOrder.getPayStatus());
                myOrderVO.setPayType(parentOrder.getPayType());
                myOrderVO.setProductTotalAmount(NumberUtils.integerCentsToYuanBigDecimal(parentOrder.getProductTotalAmount()));
                List<OrderItemDO> orderItemList = Lists.newArrayList();
                subOrderList.forEach(subOrder -> {
                    List<OrderItemDO> subOrderItem = orderSnAndOrderItemListMap.get(subOrder.getOrderSn());
                    if (!CollectionUtils.isEmpty(subOrderItem)) {
                        orderItemList.addAll(subOrderItem);
                    }
                });
                List<OrderStoreProductsVO.ProductVO> productList = getProductListByOrderItems(orderItemList, instanceBOMap);
                myOrderVO.setProductGroupList(getSupplierProductListByOrderItems(orderItemList));
                myOrderVO.setProductList(productList);
                myOrderVO.setProductTotalNumber(productList.size());
                resultList.add(myOrderVO);
            } else {
                getSubOtherList(resultList, orderSnAndOrderItemListMap, subOrderList);
            }
        });
        log.info("MyOrderFacadeImpl.getMyAllOrCancelOrderList end,result:{}", resultList);
        return resultList;
    }

    private List<OrderStoreProductsVO> getSupplierProductListByOrderItems(List<OrderItemDO> orderItemList) {
        List<OrderStoreProductsVO> resultList = Lists.newArrayList();

        if (CollUtil.isEmpty(orderItemList)) {
            return resultList;
        }

        Map<Long, List<OrderItemDO>> supplier = orderItemList.stream().collect(Collectors.groupingBy(OrderItemDO::getSupplierId));

        List<OrderItemDO> data = Lists.newArrayList();
        supplier.forEach((key, value) -> data.addAll(value));
        Map<String, PrescriptionSimpleInstanceBO> instanceBOMap = generateInstantBoMap(data);
        if (!CollectionUtils.isEmpty(supplier)) {
            supplier.keySet().forEach(supplierId -> {
                OrderStoreProductsVO orderStoreProductsVO = new OrderStoreProductsVO();
                orderStoreProductsVO.setSupplierId(supplierId);
                List<OrderStoreProductsVO.ProductVO> productList = getProductListByOrderItems(supplier.get(supplierId), instanceBOMap);
                orderStoreProductsVO.setProductList(productList);
                orderStoreProductsVO.setStoreTotalAmount(productList.stream().map(OrderStoreProductsVO.ProductVO::getPayAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
                resultList.add(orderStoreProductsVO);
            });
        }
        return resultList;
    }

    /**
     * 根据订单明细对象获取订单商品列表vo对象
     *
     * @param orderItemList 订单明细表对象
     * @return
     */
    private List<OrderStoreProductsVO.ProductVO> getProductListByOrderItems(List<OrderItemDO> orderItemList, Map<String, PrescriptionSimpleInstanceBO> instanceBOMap) {
        List<OrderStoreProductsVO.ProductVO> productList = Lists.newArrayList();
        if (CollectionUtils.isEmpty(orderItemList)) {
            return productList;
        }
        dealAgreementOrder(orderItemList, productList, instanceBOMap);
        dealOtherOrder(orderItemList, productList);

        return productList;
    }

    private void dealOtherOrder(List<OrderItemDO> orderItemList, List<OrderStoreProductsVO.ProductVO> productList) {
        List<OrderItemDO> otherOrderItem = orderItemList.stream().filter(x -> !BuyWayEnum.AGREEMENT_PRESCRIPTION_BUY_WAY.getCode().equals(x.getBuyWay())).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(otherOrderItem)) {
            otherOrderItem.forEach(orderItemDO -> {
                OrderStoreProductsVO.ProductVO productVO = new OrderStoreProductsVO.ProductVO();
                BeanUtils.copyProperties(orderItemDO, productVO);
                if (BuyWayEnum.CONSULTATION_FEE_BUY_WAY.getCode().equals(orderItemDO.getBuyWay())) {
                    productVO.setProductAmount(NumberUtils.integerCentsToYuanBigDecimal(orderItemDO.getPayAmount()));
                } else {
                    productVO.setProductAmount(NumberUtils.integerCentsToYuanBigDecimal(orderItemDO.getProductAmount()));
                }
                productVO.setPayAmount(NumberUtils.integerCentsToYuanBigDecimal(orderItemDO.getPayAmount()));
                productList.add(productVO);
            });
        }
    }

    private void dealAgreementOrder(List<OrderItemDO> orderItemList, List<OrderStoreProductsVO.ProductVO> productList, Map<String, PrescriptionSimpleInstanceBO> instanceBOMap) {
        List<OrderItemDO> agreementOrderItem = orderItemList.stream().filter(x -> BuyWayEnum.AGREEMENT_PRESCRIPTION_BUY_WAY.getCode().equals(x.getBuyWay())).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(agreementOrderItem)) {
            Map<String, List<OrderItemDO>> agreement = agreementOrderItem.stream().collect(Collectors.groupingBy(OrderItemDO::getOrderSn));
            agreement.keySet().forEach(key -> {
                OrderStoreProductsVO.ProductVO productVO = new OrderStoreProductsVO.ProductVO();
                OrderItemDO orderItemDO = agreement.get(key).get(0);
                BeanUtils.copyProperties(orderItemDO, productVO);
                if (MapUtil.isNotEmpty(instanceBOMap)) {
                    PrescriptionSimpleInstanceBO prescriptionSimpleInstanceBO = instanceBOMap.get(key);
                    if (null != prescriptionSimpleInstanceBO) {
                        productVO.setProductName(prescriptionSimpleInstanceBO.getPrescriptionName());
                        productVO.setSkuName(prescriptionSimpleInstanceBO.getPrescriptionName());
                        productVO.setProductAmount(BigDecimalUtil.fen2Yuan(prescriptionSimpleInstanceBO.getPrescriptionAmount()));
                        productVO.setPayAmount(BigDecimalUtil.fen2Yuan(prescriptionSimpleInstanceBO.getPrescriptionAmount()));
                        productList.add(productVO);
                    }
                }
            });
        }
    }

    public Map<String, PrescriptionSimpleInstanceBO> generateInstantBoMap(List<OrderItemDO> orderItemList) {
        List<OrderItemDO> agreementOrderItem = orderItemList.stream().filter(x -> BuyWayEnum.AGREEMENT_PRESCRIPTION_BUY_WAY.getCode().equals(x.getBuyWay())).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(agreementOrderItem)) {
            Map<String, List<OrderItemDO>> agreement = agreementOrderItem.stream().collect(Collectors.groupingBy(OrderItemDO::getOrderSn));
            return generateAgreementMap(Lists.newArrayList(agreement.keySet()));
        }
        return Maps.newHashMap();
    }

    /**
     * 根据订单编号查询订单关联处方信息
     *
     * @param orderSns
     * @return
     */
    @Override
    public Map<String, PrescriptionSimpleInstanceBO> generateAgreementMap(List<String> orderSns) {
        if (CollectionUtil.isEmpty(orderSns)) {
            return Maps.newHashMap();
        }
        List<OrderItemPrescriptionDO> orderItemPrescriptionListByOrderSn = orderItemPrescriptionService.getOrderItemPrescriptionListByOrderSn(orderSns.stream().collect(Collectors.toSet()));
        Map<String, List<OrderItemPrescriptionDO>> map = orderItemPrescriptionListByOrderSn.stream().collect(Collectors.groupingBy(OrderItemPrescriptionDO::getOrderSn));
        Map<String, PrescriptionSimpleInstanceBO> result = Maps.newHashMap();
        List<OrderItemPrescriptionDO> pendingDealData = Lists.newArrayList();
        map.values().forEach(pendingDealData::addAll);
        List<Long> recommendIds = pendingDealData.stream().map(OrderItemPrescriptionDO::getBusinessId).distinct().collect(Collectors.toList());
        Map<Long, PrescriptionSimpleInstanceBO> instantIds = recommendRemotePlus.getByInstantIds(recommendIds);
        map.keySet().forEach(x -> result.put(x, instantIds.get(map.get(x).get(0).getBusinessId())));
        return result;
    }

    /**
     * 获取我的全部或者取消订单状态的订单列表
     *
     * @param orderStatus
     * @param page
     * @return
     */
    public List<MyOrderVO> getMyAllOrCancelOrderList(Integer orderStatus, Long userId, Page<MyOrderVO> page) {
        OrderQuery orderQuery = new OrderQuery();
        orderQuery.setOrderStatus(orderStatus);
        orderQuery.setUserId(userId);
        return this.getMyAllOrCancelOrderList(orderQuery, page);
    }

    @Override
    public MyOrderVO getDoctorPatientOrder(Long ucDoctorId, Long ucPatientId) {
        log.info("查询医生和患者关联的订单入参 ucDoctorId:{},patientId:{}", ucDoctorId, ucPatientId);
        DoctorVO doctorVOResult = doctorFacadePlus.queryDoctorByIdOrUcUserId(null, ucDoctorId);

        Long doctorId = doctorVOResult.getId();

        // 查询医生和患者关联的订单
        OrderDO order = orderService.findOrdersByDoctorIdAndPatientId(doctorId, ucPatientId);
        
        if (Objects.isNull( order)){
            return null;
        }
        // 转换为MyOrderVO对象
        MyOrderVO myOrderVO = new MyOrderVO();
        myOrderVO.setOrderSn(order.getOrderSn());
        myOrderVO.setOrderStatus(order.getOrderStatus());
        myOrderVO.setParentOrderSn(order.getParentOrderSn());
        myOrderVO.setRemarks(order.getRemark());
        myOrderVO.setReviewContent(order.getReviewContent());
        myOrderVO.setPayStatus(order.getPayStatus());
        myOrderVO.setPayType(order.getPayType());
        
        return myOrderVO;
    }
}