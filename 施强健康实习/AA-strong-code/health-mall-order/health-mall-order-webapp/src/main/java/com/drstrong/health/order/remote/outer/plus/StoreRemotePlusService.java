package com.drstrong.health.order.remote.outer.plus;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.order.utils.RemoteUtil;
import com.drstrong.health.product.model.response.productstore.StoreInfoResponse;
import com.drstrong.health.product.model.response.productstore.ThreeSkuInfoResponse;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.productstore.StoreRemoteApi;
import com.drstrong.health.product.remote.model.StorePostageDTO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @ClassName: StoreRemotePlusService
 * @Author:fant
 * @Description: 对店铺远程接口进行二次封装
 * @Date:Create in 15:49 2021/12/15
 * @version: v1.0
 */
@Deprecated
@Service
@Slf4j
public class StoreRemotePlusService {
    @Resource
    private StoreRemoteApi storePostageRemoteApi;


    /**
     * 根据店铺ids以及省份查询店铺在当前省份的运费信息
     * @param storeIds 店铺ids
     * @param province 省份
     * @return
     */
    public List<StorePostageDTO> getStorePostageByIds(Set<Long> storeIds, String province) {
        if (CollectionUtils.isEmpty(storeIds) || StringUtils.isBlank(province)) {
            log.info("invoke StoreRemotePlusService.getStorePostageByIds param is empty,storeIds:{},province:{}", storeIds, province);
            return Lists.newArrayList();
        }
        try {
            log.info("invoke StoreRemotePlusService.getStorePostageByIds param:{}", storeIds);
            List<StorePostageDTO> storePostageDTOList = storePostageRemoteApi.getStorePostageByIds(storeIds, province);
            log.info("invoke StoreRemotePlusService.getStorePostageByIds result:{}", JSON.toJSONString(storePostageDTOList));
            if (null == storePostageDTOList) {
                log.info("invoke StoreRemotePlusService.getStorePostageByIds return null,param:{}", JSON.toJSONString(storeIds));
                return Lists.newArrayList();
            }
            return storePostageDTOList;
        } catch (Exception e) {
            log.error("invoke StoreRemotePlusService.getStorePostageByIds an error occurred,param:{},{}", storeIds, province, e);
            throw e;
        }
    }

    public List<ThreeSkuInfoResponse> getThreeSkuInfo(List<Long> skuIds) {
        return RemoteUtil.getResult(() -> storePostageRemoteApi.queryBySkuIds(skuIds));
    }


    /**
     * 根据店铺ids批量查询店铺信息
     * @param storeIds 店铺集合
     * @return
     */
    public Map<Long, StoreInfoResponse> getStoreInfoByIds(Set<Long> storeIds) {
        if (CollectionUtils.isEmpty(storeIds)) {
            log.info("invoke StoreRemotePlusService.getStoreInfoByIds param is empty,storeIds:{}", storeIds);
            return Maps.newHashMap();
        }
        try {
            log.info("invoke StoreRemotePlusService.getStoreInfoByIds param:{}", storeIds);
            ResultVO<List<StoreInfoResponse>> storesResult = storePostageRemoteApi.queryByStoreIds(storeIds);
            log.info("invoke StoreRemotePlusService.getStoreInfoByIds result:{}", JSON.toJSONString(storesResult));
            if (null == storesResult) {
                log.info("invoke StoreRemotePlusService.getStoreInfoByIds result is null");
                return Maps.newHashMap();
            }
            List<StoreInfoResponse> storeInfoResponseList = storesResult.getData();
            if (CollectionUtils.isEmpty(storeInfoResponseList)) {
                log.info("invoke StoreRemotePlusService.getStoreInfoByIds result list isEmpty param:{}", JSON.toJSONString(storeIds));
                return Maps.newHashMap();
            }
            return storeInfoResponseList.stream().collect(Collectors.toMap(StoreInfoResponse::getStoreId, store -> store, (k1, k2) -> k1));
        } catch (Exception e) {
            log.error("invoke StoreRemotePlusService.getStoreInfoByIds an error occurred,param:{},{}", storeIds, e);
            throw e;
        }
    }

    /**
     * 根据店铺ids批量查询店铺名称
     * @param storeIds 店铺id集合
     * @return
     */
    public Map<Long,String> getStoreIdAndNameMap(Set<Long> storeIds) {
        Map<Long,String> resultMap = Maps.newHashMap();
        if(CollectionUtils.isEmpty(storeIds)){
            return resultMap;
        }
        Map<Long, StoreInfoResponse> storeIdAndStoreInfoMap = this.getStoreInfoByIds(storeIds);
        storeIds.forEach(storeId->{
            StoreInfoResponse storeInfoResponse = storeIdAndStoreInfoMap.get(storeId);
            resultMap.put(storeId,null);
            Optional.ofNullable(storeInfoResponse).ifPresent(storeInfo->{
                resultMap.put(storeId,storeInfo.getStoreName());
            });
        });
        return resultMap;
    }


    /**
     * 根据店铺id查询店铺名称
     * @param storeId 店铺id
     * @return
     */
    public String getStoreNameById(Long storeId){
        if(null == storeId){
            log.info("StoreRemotePlusService.getStoreNameById storeId is null");
            return null;
        }
        Map<Long, StoreInfoResponse> storeInfoByIds = this.getStoreInfoByIds(Sets.newHashSet(storeId));
        StoreInfoResponse storeInfoResponse = storeInfoByIds.get(storeId);
        if(null == storeInfoResponse){
            log.info("StoreRemotePlusService.getStoreNameById storeInfoResponse is null");
            return null;
        }
        return storeInfoResponse.getStoreName();
    }

}
