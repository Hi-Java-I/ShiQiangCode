package com.drstrong.health.order.remote.outer.plus;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.product.model.request.store.AgencyStoreVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.model.response.store.StoreInfoResponse;
import com.drstrong.health.product.remote.api.chinese.ChineseRemoteApi;
import com.drstrong.health.product.remote.api.store.StoreRemoteApi;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 商城店铺远程接口
 * <p> 最新的店铺信息,之前的 StoreRemotePlusService 已经弃用</>
 *
 * @author liuqiuyi
 * @date 2022/8/11 10:06
 */
@Slf4j
@Service
public class ProductStoreRemotePlusService {

    @Resource
    private StoreRemoteApi storeRemoteApi;

    @Resource
    private ChineseRemoteApi chineseRemoteApi;

    /**
     * 根据店铺 id 获取店铺名称,转成 map
     *
     * @author liuqiuyi
     * @date 2022/8/11 10:49
     */
    public Map<Long, String> getStoreNameToMap(Set<Long> storeIds) {
        List<StoreInfoResponse> responseList = queryByIds(storeIds);
        return responseList.stream().collect(Collectors.toMap(StoreInfoResponse::getId, StoreInfoResponse::getStoreName, (v1, v2) -> v1));
    }

    public String getStoreName(Long storeId) {
        List<StoreInfoResponse> responseList = queryByIds(Sets.newHashSet(storeId));
        return (responseList.get(0) != null && responseList.get(0).getStoreName() != null) ? responseList.get(0).getStoreName() : "";
    }

    public List<StoreInfoResponse> queryByIds(Set<Long> storeIds) {
        log.info("invoke storeRemoteApi.queryByIds() param:{}", storeIds);
        try {
            ResultVO<List<StoreInfoResponse>> listResultVO = storeRemoteApi.queryByIds(storeIds);
            if (Objects.isNull(listResultVO) || !listResultVO.isSuccess()) {
                log.error("invoke storeRemoteApi.queryByIds() return result is error!,result:{}", JSON.toJSONString(listResultVO));
                return Lists.newArrayList();
            }
            return listResultVO.getData();
        } catch (Exception e) {
            log.error("invoke storeRemoteApi.queryByIds() an error occurred!!", e);
            return Lists.newArrayList();
        }
    }

    /**
     * 根据agencyId获取店铺id
     *
     * @author liuqiuyi
     * @date 2023/10/25 10:57
     */
    public List<AgencyStoreVO> listStoreByAgencyIds(Set<Long> agencyIds) {
        log.info("invoke chineseRemoteApi.listStoreByAgencyIds() param:{}", agencyIds);
        try {
            ResultVO<List<AgencyStoreVO>> listResultVO = chineseRemoteApi.listStoreByAgencyIds(agencyIds);
            if (Objects.isNull(listResultVO) || !listResultVO.isSuccess()) {
                log.error("invoke chineseRemoteApi.listStoreByAgencyIds() return result is error!,result:{}", JSON.toJSONString(listResultVO));
                return Lists.newArrayList();
            }
            return listResultVO.getData();
        } catch (Exception e) {
            log.error("invoke chineseRemoteApi.listStoreByAgencyIds() an error occurred!!", e);
            return Lists.newArrayList();
        }
    }
}
