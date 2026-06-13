package com.drstrong.health.order.remote.outer.plus;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.order.constants.constant.OrderConstant;
import com.drstrong.health.ware.model.SupplierPostageDTO;
import com.drstrong.health.ware.model.response.SupplierInfoResponse;
import com.drstrong.health.ware.model.result.ResultVO;
import com.drstrong.health.ware.remote.api.SupplierManageRemoteApi;
import com.drstrong.health.ware.remote.api.SupplierPostageRemoteApi;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * @ClassName: SupplierPostageRemotePlusService
 * @Author:fant
 * @Description: 对供应商远程接口进行二次封装
 * @Date:Create in 19:22 2022/8/11
 * @version: v2.0
 */
@Slf4j
@Service
public class SupplierPostageRemotePlusService {

    @Resource
    private SupplierPostageRemoteApi supplierPostageRemoteApi;

    @Resource
    private SupplierManageRemoteApi supplierManageRemoteApi;

    /**
     * 根据店铺ids以及省份查询店铺在当前省份的运费信息
     *
     * @param supplierIds 店铺ids
     * @param cityId      省份
     * @return
     */
    public List<SupplierPostageDTO> getSupplierPostageByIds(Set<Long> supplierIds, Long cityId) {
        if (CollectionUtils.isEmpty(supplierIds) || null == cityId) {
            log.info("invoke SupplierPostageRemotePlusService.getSupplierPostageByIds param is empty,supplierIds:{},province:{}", supplierIds, cityId);
            return Lists.newArrayList();
        }
        try {
            log.info("invoke SupplierPostageRemotePlusService.getSupplierPostageByIds param:{}", supplierIds);
            List<SupplierPostageDTO> supplierPostageList = supplierPostageRemoteApi.getSupplierPostageByIds(supplierIds, cityId);
            log.info("invoke SupplierPostageRemotePlusService.getSupplierPostageByIds result:{}", JSON.toJSONString(supplierPostageList));
            if (null == supplierPostageList) {
                log.info("invoke SupplierPostageRemotePlusService.getSupplierPostageByIds return null,param:{}", JSON.toJSONString(supplierIds));
                return Lists.newArrayList();
            }
            return supplierPostageList;
        } catch (Exception e) {
            log.info("invoke SupplierPostageRemotePlusService.getSupplierPostageByIds an error occurred,param:{},{}", supplierIds, cityId, e);
            throw e;
        }
    }


    /**
     * 获取所有的供应商信息
     *
     * @return
     */
    public List<SupplierInfoResponse> getAllSuppliers() {
        List<SupplierInfoResponse> resultList = Lists.newArrayList();
        try {
            log.info("invoke SupplierPostageRemotePlusService.getAllSuppliers");
            ResultVO<List<SupplierInfoResponse>> supplierList = supplierManageRemoteApi.queryAll();
            log.info("invoke SupplierPostageRemotePlusService.getAllSuppliers result:{}", JSON.toJSONString(supplierList));
            if (null == supplierList) {
                log.info("invoke SupplierPostageRemotePlusService.getAllSuppliers return null");
                return resultList;
            }
            if (!Objects.equals(OrderConstant.SUCCEED, supplierList.getCode())) {
                log.info("SupplierPostageRemotePlusService.getAllSuppliers fail");
                return resultList;
            }
            if(CollectionUtils.isEmpty(supplierList.getData())){
                return resultList;
            }
            return supplierList.getData();
        } catch (Exception e) {
            log.error("invoke SupplierPostageRemotePlusService.getAllSuppliers an error occurred", e);
            throw e;
        }
    }


}
