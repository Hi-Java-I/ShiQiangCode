package com.drstrong.health.order.remote.outer.plus;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.ware.enums.SupplierStatusEnum;
import com.drstrong.health.ware.model.response.SupplierInfoDTO;
import com.drstrong.health.ware.model.response.SupplierInfoResponse;
import com.drstrong.health.ware.model.response.SupplierSkuResponse;
import com.drstrong.health.ware.model.result.ResultVO;
import com.drstrong.health.ware.remote.api.SupplierManageRemoteApi;
import com.drstrong.health.ware.remote.api.SupplierSkuRemoteApi;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 供应商的远程接口
 *
 * @author liuqiuyi
 * @date 2022/8/16 14:56
 */
@Slf4j
@Service
public class SupplierRemotePlusService {

    @Resource
    SupplierManageRemoteApi supplierManageRemoteApi;

    @Resource
    SupplierSkuRemoteApi suppliSkuRemoteApi;

    /**
     * 根据供应商 id 获取供应商信息,并转换成 map
     *
     * @author liuqiuyi
     * @date 2022/8/5 13:52
     */
    public Map<Long, String> getSupplierNameToMap(Set<Long> supplierIds) {
        List<SupplierInfoDTO> supplierInfoList = getSupplierNameByIds(supplierIds);
        return Optional.ofNullable(supplierInfoList).orElse(Lists.newArrayList()).stream()
                .collect(Collectors.toMap(SupplierInfoDTO::getSupplierId, SupplierInfoDTO::getSupplierName, (v1, v2) -> v1));
    }

    /**
     * 根据供应商 id 获取供应商信息,并转换成 map
     *
     * @author liuqiuyi
     * @date 2022/8/5 13:52
     */
    public Map<Long, String> getSupplierCodeToMap(Set<Long> supplierIds) {
        List<SupplierInfoDTO> supplierInfoList = getSupplierNameByIds(supplierIds);
        return Optional.ofNullable(supplierInfoList).orElse(Lists.newArrayList()).stream()
                .collect(Collectors.toMap(SupplierInfoDTO::getSupplierId, SupplierInfoDTO::getSupplierCode, (v1, v2) -> v1));
    }


    public String getStoreName(Long supplierId) {
        List<SupplierInfoDTO> supplierInfoList = getSupplierNameByIds(Sets.newHashSet(supplierId));
        return (supplierInfoList.get(0) != null && supplierInfoList.get(0).getSupplierName() != null) ? supplierInfoList.get(0).getSupplierName() : "";
    }


    public SupplierSkuResponse getSupplierCode(Long supplierId, Long storeId, String skuCode) {
        try {
            ResultVO<SupplierSkuResponse> supplierCode = suppliSkuRemoteApi.getSupplierCode(supplierId, storeId, skuCode);
            if (Objects.isNull(supplierCode) || !supplierCode.isSuccess()) {
                log.error("invoke supplierManageRemoteApi.getSupplierCode() result is error! result:{}", JSON.toJSONString(supplierCode));
                return null;
            }
            return supplierCode.getData();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 根据供应商 id 获取供应商信息
     *
     * @author liuqiuyi
     * @date 2022/8/5 13:52
     */
    public List<SupplierInfoDTO> getSupplierNameByIds(Set<Long> supplierIds) {
        if (CollectionUtils.isEmpty(supplierIds)) {
            return Lists.newArrayList();
        }
        log.info("invoke supplierManageRemoteApi.queryBySupplierIds() param:{}", JSON.toJSONString(supplierIds));
        try {
            ResultVO<List<SupplierInfoDTO>> listResult = supplierManageRemoteApi.queryBySupplierIds(Lists.newArrayList(supplierIds));
            if (Objects.isNull(listResult) || !listResult.isSuccess()) {
                log.error("invoke supplierManageRemoteApi.queryBySupplierIds() result is error! result:{}", JSON.toJSONString(listResult));
                return Lists.newArrayList();
            }
            List<SupplierInfoDTO> supplierInfoList = listResult.getData();
            log.info("invoke supplierManageRemoteApi.queryBySupplierIds() success,result:{}", JSON.toJSONString(supplierInfoList));
            return supplierInfoList;
        } catch (Exception e) {
            log.error("invoke supplierManageRemoteApi.queryBySupplierIds() an error occurred!", e);
            return Lists.newArrayList();
        }
    }

    /**
     * 根据供应商 id 获取供应商信息
     *
     * @author liuqiuyi
     * @date 2022/8/5 13:52
     */
    public SupplierInfoResponse queryByIdOrCode(Long supplierId, String supplierCode) {
        log.info("invoke supplierManageRemoteApi.queryByIdOrCode() param:{},{}", supplierId, supplierCode);
        try {
            ResultVO<SupplierInfoResponse> listResult = supplierManageRemoteApi.queryByIdOrCode(supplierId, supplierCode);
            if (Objects.isNull(listResult) || !listResult.isSuccess()) {
                log.error("invoke supplierManageRemoteApi.queryByIdOrCode() result is error! result:{}", JSON.toJSONString(listResult));
                return null;
            }
            return listResult.getData();
        } catch (Exception e) {
            log.error("invoke supplierManageRemoteApi.queryByIdOrCode() an error occurred!", e);
            return null;
        }
    }

    /**
     * 校验供应商是否为启用状态
     *
     * @author liuqiuyi
     * @date 2024/3/6 13:59
     */
    public Boolean checkSupplierEnableStatus(Long supplierId, String supplierCode) {
        SupplierInfoResponse supplierInfoResponse = queryByIdOrCode(supplierId, supplierCode);
        if (Objects.isNull(supplierInfoResponse)) {
            throw new BusinessException("未获取到供应商信息");
        }
        return SupplierStatusEnum.ENABLE.getCode().equals(supplierInfoResponse.getSupplierStatus());
    }
}
