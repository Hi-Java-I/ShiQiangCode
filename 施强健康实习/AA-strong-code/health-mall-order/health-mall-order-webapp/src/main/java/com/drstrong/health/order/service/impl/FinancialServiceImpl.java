package com.drstrong.health.order.service.impl;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.order.constants.enums.CmsPageOrderStatusEnum;
import com.drstrong.health.order.dao.mybatis.OrderItemMapper;
import com.drstrong.health.order.model.request.financial.FinancialRequest;
import com.drstrong.health.order.model.response.financial.FinancialBuyFreightResponse;
import com.drstrong.health.order.model.response.financial.FinancialBuyItemResponse;
import com.drstrong.health.order.model.response.financial.FinancialResponse;
import com.drstrong.health.order.remote.outer.plus.ProductStoreRemotePlusService;
import com.drstrong.health.order.remote.outer.plus.SupplierRemotePlusService;
import com.drstrong.health.order.service.IFinancialService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class FinancialServiceImpl implements IFinancialService {
    @Resource
    private OrderItemMapper orderItemMapper;
    @Resource
    private SupplierRemotePlusService supplierRemotePlusService;
    @Resource
    private ProductStoreRemotePlusService productStoreRemotePlusService;
    @Override
    public PageResult<FinancialBuyItemResponse> buyItemPage(FinancialRequest request) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<FinancialBuyItemResponse> page = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<FinancialBuyItemResponse>(request.getPageNo(), request.getPageSize());
        orderItemMapper.buyItemPage(request,page);
        List<FinancialBuyItemResponse> responses  = page.getRecords();
        buildFinancialResponse(responses);
        return new PageResult<>(responses,(int) page.getTotal(),request.getPageSize(),request.getPageNo());
    }

    @Override
    public List<FinancialBuyItemResponse> buyItemList(FinancialRequest request) {
        List<FinancialBuyItemResponse> financialBuyItemResponses = orderItemMapper.buyItemList(request);
        buildFinancialResponse(financialBuyItemResponses);
        return financialBuyItemResponses;
    }

    public void buildFinancialResponse(List<? extends  FinancialResponse> responses){
        if (CollectionUtils.isEmpty(responses)) {
            return;
        }
        //填充店铺名称
        Set<Long> storeIdSet = responses.stream().map(FinancialResponse::getStoreId).collect(Collectors.toSet());
        Map<Long, String> storeIdAndNameMap = productStoreRemotePlusService.getStoreNameToMap(storeIdSet);
        //填充供应商名称
        Set<Long> supplierIdSet = responses.stream().map(FinancialResponse::getSupplierId).collect(Collectors.toSet());
        Map<Long, String> supplierMap = supplierRemotePlusService.getSupplierNameToMap(supplierIdSet);
        // 配置
        Set<Integer> orderStatusList = responses.stream().map(FinancialResponse::getOrderSubStatus).collect(Collectors.toSet());
        Map<Integer, CmsPageOrderStatusEnum> cmsPageOrderStatusEnumMap = CmsPageOrderStatusEnum.getCmsPageOrderStatusEnumByOrderEnumCode(orderStatusList);
        responses.forEach(i->{
            i.setOrderSubStatusName(Optional.ofNullable(CmsPageOrderStatusEnum.getEnumByCode(i.getOrderSubStatus())).map(CmsPageOrderStatusEnum::getName).orElse(""));
            CmsPageOrderStatusEnum cmsPageOrderStatusEnum = cmsPageOrderStatusEnumMap.get(i.getOrderSubStatus());
            if (Objects.nonNull(cmsPageOrderStatusEnum)) {
                i.setOrderSubStatusName(cmsPageOrderStatusEnum.getName());
            }
            i.setStoreName(Optional.ofNullable(storeIdAndNameMap.get(i.getStoreId())).orElse(""));
            i.setSupplierName(Optional.ofNullable(supplierMap.get(i.getSupplierId())).orElse(""));
        });
    }

    @Override
    public PageResult<FinancialBuyFreightResponse> buyFreightPage(FinancialRequest request) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<FinancialBuyFreightResponse> page = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<FinancialBuyFreightResponse>(request.getPageNo(), request.getPageSize());
        orderItemMapper.buyFreightPage(request,page);
        List<FinancialBuyFreightResponse> responses  = page.getRecords();
        buildFinancialResponse(responses);
        return new PageResult<>(responses,(int) page.getTotal(),request.getPageSize(),request.getPageNo());
    }

    @Override
    public List<FinancialBuyFreightResponse> buyFreightList(FinancialRequest request) {
        List<FinancialBuyFreightResponse> responses =   orderItemMapper.buyFreightList(request);
        buildFinancialResponse(responses);
        return responses;
    }
}
