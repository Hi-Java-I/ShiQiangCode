package com.drstrong.health.order.facade.impl;

import cn.strong.common.exception.ParamValiateException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.order.constants.enums.CmsPageOrderStatusEnum;
import com.drstrong.health.order.constants.enums.InvoiceStatusEnum;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.dao.mybatis.OrderMapper;
import com.drstrong.health.order.facade.ICmsOrderFacade;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderPrescriptionDO;
import com.drstrong.health.order.model.entity.OrderReceiverDO;
import com.drstrong.health.order.model.request.OrderInvoiceSearchRequest;
import com.drstrong.health.order.model.vo.CmsOrderInvoiceBaseInfoVO;
import com.drstrong.health.order.model.vo.ContainHealthOrderVO;
import com.drstrong.health.order.model.vo.StatusVO;
import com.drstrong.health.order.remote.outer.plus.ProductStoreRemotePlusService;
import com.drstrong.health.order.remote.outer.plus.SupplierRemotePlusService;
import com.drstrong.health.order.service.IOrderReceiverService;
import com.drstrong.health.order.service.IOrderService;
import com.drstrong.health.order.utils.BigDecimalUtil;
import com.drstrong.health.order.utils.NumberUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @ClassName: CmsOrderFacadeImpl
 * @Author:fant
 * @Description: cms订单facade
 * @Date:Create in 21:01 2021/12/20
 * @version: v1.0
 */
@Service
@Slf4j
public class CmsOrderFacadeImpl implements ICmsOrderFacade {

    @Resource
    private IOrderService orderService;

    @Resource
    private IOrderReceiverService orderReceiverService;

    @Resource
    ProductStoreRemotePlusService productStoreRemotePlusService;

    @Resource
    SupplierRemotePlusService supplierRemotePlusService;

    @Resource
    OrderMapper orderMapper;

    @Override
    public void cancelOrder(String orderSn, Integer operateType, Long userId) {
        if (StringUtils.isBlank(orderSn)) {
            throw new ParamValiateException("订单编号orderSn不能为空!");
        }
        orderService.cmsCancelOrder(orderSn, operateType, userId);
    }

    @Override
    public List<StatusVO> getSubOrderStatusList() {
        CmsPageOrderStatusEnum[] values = CmsPageOrderStatusEnum.values();
        List<StatusVO> resultList = Lists.newArrayListWithExpectedSize(values.length);
        for (CmsPageOrderStatusEnum value : values) {
            StatusVO statusVO = new StatusVO();
            statusVO.setCode(value.getCode());
            statusVO.setValue(value.getName());
            resultList.add(statusVO);
        }
        return resultList;
    }

    @Override
    public List<StatusVO> getOrderInvoiceStatusList() {
        InvoiceStatusEnum[] values = InvoiceStatusEnum.values();
        List<StatusVO> resultList = Lists.newArrayListWithExpectedSize(values.length);
        for (InvoiceStatusEnum value : values) {
            StatusVO statusVO = new StatusVO();
            statusVO.setCode(value.getCode());
            statusVO.setValue(value.getName());
            resultList.add(statusVO);
        }
        return resultList;
    }

    @Override
    public List<StatusVO> getOrderStatusList() {
        OrderStatusEnum[] values = OrderStatusEnum.values();
        List<StatusVO> resultList = Lists.newArrayListWithExpectedSize(values.length);
        for (OrderStatusEnum value : values) {
            Integer code = value.getCode();
            if (code < 10) {
                StatusVO statusVO = new StatusVO();
                statusVO.setCode(value.getCode());
                statusVO.setValue(value.getName());
                resultList.add(statusVO);
            }
        }
        return resultList;
    }

    @Override
    public List<ContainHealthOrderVO> getByHealthId(Long healthId) {
        List<ContainHealthOrderVO> resultList = Lists.newArrayList();
        if (null == healthId) {
            return resultList;
        }
        //根据healthId查询对应的父订单信息
        List<OrderPrescriptionDO> orderPrescriptionList = null;
        if (CollectionUtils.isEmpty(orderPrescriptionList)) {
            return resultList;
        }
        Set<String> orderParentSns = orderPrescriptionList.stream().map(OrderPrescriptionDO::getOrderParentSn).collect(Collectors.toSet());
        //根据父订单编号列表查询包含健康辅助方的子订单列表
        List<OrderDO> containHealthOrderList = orderService.findContainHealthOrders(orderParentSns);
        if (CollectionUtils.isEmpty(containHealthOrderList)) {
            return resultList;
        }
        List<OrderReceiverDO> receiverList = orderReceiverService.findReceiverByOrderSns(orderParentSns);
        Map<String, String> orderSnAndReceiverNameMap = receiverList.stream().collect(Collectors.toMap(OrderReceiverDO::getOrderSn, OrderReceiverDO::getReceiverName, (k1, k2) -> k1));
        containHealthOrderList.forEach(orderDO -> {
            ContainHealthOrderVO containHealthOrderVO = new ContainHealthOrderVO();
            BeanUtils.copyProperties(orderDO, containHealthOrderVO);
            containHealthOrderVO.setProductTotalAmount(NumberUtils.integerCentsToYuanBigDecimal(orderDO.getPayTotalAmount()));
            containHealthOrderVO.setDeliveryAmount(NumberUtils.integerCentsToYuanBigDecimal(orderDO.getDeliveryAmount()));
            containHealthOrderVO.setPayTotalAmount(NumberUtils.integerCentsToYuanBigDecimal(orderDO.getPayTotalAmount()));
            containHealthOrderVO.setHealthId(healthId);
            containHealthOrderVO.setReceiverName(orderSnAndReceiverNameMap.get(orderDO.getParentOrderSn()));
            resultList.add(containHealthOrderVO);
        });
        return resultList;
    }

    @Override
    public PageResult<CmsOrderInvoiceBaseInfoVO> pageSearchInvoiceOrders(OrderInvoiceSearchRequest request) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<CmsOrderInvoiceBaseInfoVO> entityPage = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(request.getPageNo(), request.getPageSize());
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<CmsOrderInvoiceBaseInfoVO> cmsOrderInvoiceBaseInfoVOPage = orderMapper.pageCmsSearchOrderInvoiceInfo(entityPage, request);
        List<CmsOrderInvoiceBaseInfoVO> records = cmsOrderInvoiceBaseInfoVOPage.getRecords();
        buildCmsOrderInvoiceInfoVO(records);
        return new PageResult<>(cmsOrderInvoiceBaseInfoVOPage.getRecords(), (int) cmsOrderInvoiceBaseInfoVOPage.getTotal(), (int) cmsOrderInvoiceBaseInfoVOPage.getSize(), (int) cmsOrderInvoiceBaseInfoVOPage.getPages());
    }

    @Override
    public List<CmsOrderInvoiceBaseInfoVO> listSearchInvoiceOrders(OrderInvoiceSearchRequest request) {
        List<CmsOrderInvoiceBaseInfoVO> cmsOrderInvoiceBaseInfoVOS = orderMapper.listCmsSearchOrderInvoiceInfo(request);
        buildCmsOrderInvoiceInfoVO(cmsOrderInvoiceBaseInfoVOS);
        return cmsOrderInvoiceBaseInfoVOS;
    }

    private void buildCmsOrderInvoiceInfoVO(List<CmsOrderInvoiceBaseInfoVO> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        Set<Long> storeIds = Sets.newHashSetWithExpectedSize(8);
        Set<Long> supplierIds = Sets.newHashSetWithExpectedSize(8);
        list.forEach(cmsOrderInvoiceBaseInfoVO -> {
            storeIds.add(cmsOrderInvoiceBaseInfoVO.getStoreId());
            supplierIds.add(cmsOrderInvoiceBaseInfoVO.getSupplierId());
        });
        Map<Long, String> storeNameToMap = productStoreRemotePlusService.getStoreNameToMap(storeIds);
        Map<Long, String> supplierNameToMap = supplierRemotePlusService.getSupplierNameToMap(supplierIds);
        list.forEach(cmsOrderInvoiceBaseInfoVO -> {
            cmsOrderInvoiceBaseInfoVO.setStoreName(storeNameToMap.get(cmsOrderInvoiceBaseInfoVO.getStoreId()));
            cmsOrderInvoiceBaseInfoVO.setSupplierName(supplierNameToMap.get(cmsOrderInvoiceBaseInfoVO.getSupplierId()));
            BigDecimal quantity = NumberUtils.mg2g(cmsOrderInvoiceBaseInfoVO.getQuantity().intValue());
            cmsOrderInvoiceBaseInfoVO.setQuantity(quantity);
            cmsOrderInvoiceBaseInfoVO.setPayTotalAmount(BigDecimalUtil.fen2Yuan(cmsOrderInvoiceBaseInfoVO.getPayTotalAmount()));
            cmsOrderInvoiceBaseInfoVO.setInvoiceAmount(BigDecimalUtil.fen2Yuan(cmsOrderInvoiceBaseInfoVO.getInvoiceAmount()));
            cmsOrderInvoiceBaseInfoVO.setSupplierCode(StringUtils.EMPTY);
        });
    }


}
