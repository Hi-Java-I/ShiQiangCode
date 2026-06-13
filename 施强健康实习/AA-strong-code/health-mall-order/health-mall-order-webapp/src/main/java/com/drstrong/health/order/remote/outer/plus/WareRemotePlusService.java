package com.drstrong.health.order.remote.outer.plus;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.constants.constant.OrderConstant;
import com.drstrong.health.order.utils.RemoteUtil;
import com.drstrong.health.ware.model.dto.pharmacyorder.PharmacyOrderDto;
import com.drstrong.health.ware.model.result.ResultVO;
import com.drstrong.health.ware.model.vo.SkuHasStockListVO;
import com.drstrong.health.ware.model.vo.SkuHasStockVO;
import com.drstrong.health.ware.model.vo.SkuStockNumListVO;
import com.drstrong.health.ware.model.vo.SkuStockNumVO;
import com.drstrong.health.ware.model.vo.pharmacyorder.PharmacyDeliveryOrderVO;
import com.drstrong.health.ware.remote.api.PharmacyGoodsRemoteApi;
import com.drstrong.health.ware.remote.api.PharmacyOrderRemoteApi;
import com.drstrong.health.ware.remote.api.StockManageRemoteApi;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @ClassName: WareRemotePlusService
 * @Author:fant
 * @Description: 对库存的远程接口封装
 * @Date:Create in 19:54 2021/12/15
 * @version: v1.0
 */
@Service
@Slf4j
public class WareRemotePlusService {

    @Resource
    private PharmacyGoodsRemoteApi pharmacyGoodsRemoteApi;

    @Resource
    private PharmacyOrderRemoteApi pharmacyOrderRemoteApi;

    @Resource
    private StockManageRemoteApi stockManageRemoteApi;

    /**
     * @description: 向三方药店提交订单
     * @author: Mars
     * @date: 2021/12/26 19:17
     */
    public boolean addOrder2Pharmacy(Long pharmacyId, PharmacyOrderDto pharmacyOrderDto) {
        return RemoteUtil.getData(() -> pharmacyOrderRemoteApi.addOrder(pharmacyId, pharmacyOrderDto));
    }

    /**
     * @description: 获取三方药店订单发货信息
     * @author: Mars
     * @date: 2021/12/26 19:17
     */
    public List<PharmacyDeliveryOrderVO> getPharmacyDeliveryOrderList(Long pharmacyId, List<String> orderSnList) {
        return RemoteUtil.getData(() -> pharmacyOrderRemoteApi.getPharmacyDeliveryOrderList(pharmacyId, orderSnList));
    }

    /**
     * key:skuId
     * value:hasStock
     *
     * @param skuIds
     * @return
     */
    public Map<Long, Boolean> getSkuHasStockMap(List<Long> skuIds) {
        Map<Long, Boolean> resultMap = Maps.newHashMap();
        skuIds.forEach(skuId->{
            resultMap.put(skuId,false);
        });
        if (CollectionUtils.isEmpty(skuIds)) {
            log.info("invoke WareRemotePlusService.getSkuHasStockMap param is empty");
            return resultMap;
        }
        try {
            log.info("invoke WareRemotePlusService.getSkuHasStockMap param:{}", skuIds);
            Result<SkuHasStockListVO> skuHasStockResult = pharmacyGoodsRemoteApi.getSkuHasStock(skuIds);
            log.info("invoke WareRemotePlusService.getSkuHasStockMap result:{}", JSON.toJSONString(skuHasStockResult));
            if (null == skuHasStockResult) {
                log.info("invoke WareRemotePlusService.getSkuHasStockMap return null,param:{}", JSON.toJSONString(skuIds));
                return resultMap;
            }
            if (!Objects.equals(OrderConstant.SUCCEED, skuHasStockResult.getCode())) {
                log.info("invoke WareRemotePlusService.getSkuHasStockMap return fail code,param:{}", JSON.toJSONString(skuIds));
                return resultMap;
            }
            SkuHasStockListVO skuHasStockListVO = skuHasStockResult.getData();
            Map<Long, Boolean> skuIdAndHasStockMap = skuHasStockListVO.getSkuHasStockList().stream().collect(Collectors.toMap(SkuHasStockVO::getSkuId, SkuHasStockVO::getHasStock, (k1, k2) -> k1));
            skuIds.forEach(skuId -> {
                resultMap.put(skuId, skuIdAndHasStockMap.get(skuId));
            });
            return resultMap;
        } catch (Exception e) {
            log.error("invoke WareRemotePlusService.getSkuHasStockMap an error occurred,param:{}", skuIds, e);
            throw e;
        }
    }

    /**
     * key:skuId
     * value:stockNum
     *
     * @param skuIds
     * @return
     */
    public Map<Long, Integer> getSkuStockNumMap(List<Long> skuIds) {
        if (CollectionUtils.isEmpty(skuIds)) {
            log.info("invoke WareRemotePlusService.getSkuStockNumMap param is empty");
            return Maps.newHashMap();
        }
        try {
            log.info("invoke WareRemotePlusService.getSkuStockNumMap param:{}", skuIds);
            Result<SkuStockNumListVO> skuStockNumResult = pharmacyGoodsRemoteApi.getSkuStockNum(skuIds);
            log.info("invoke WareRemotePlusService.getSkuStockNumMap result:{}", JSON.toJSONString(skuStockNumResult));
            if (null == skuStockNumResult) {
                log.info("invoke WareRemotePlusService.getSkuStockNumMap return null,param:{}", JSON.toJSONString(skuIds));
                return Maps.newHashMap();
            }
            if (!Objects.equals(OrderConstant.SUCCEED, skuStockNumResult.getCode())) {
                log.info("invoke WareRemotePlusService.getSkuStockNumMap return fail code,param:{}", JSON.toJSONString(skuIds));
                return Maps.newHashMap();
            }
            SkuStockNumListVO skuStockNumListVO = skuStockNumResult.getData();
            return skuStockNumListVO.getSkuStockNumList().stream().collect(Collectors.toMap(SkuStockNumVO::getSkuId, SkuStockNumVO::getStockNum, (k1, k2) -> k1));
        } catch (Exception e) {
            log.error("invoke WareRemotePlusService.getSkuStockNumMap an error occurred,param:{}", skuIds, e);
            throw e;
        }
    }

    /**
     * 根据skuCode获取三方编码
     *
     * @author liuqiuyi
     * @date 2024/3/25 17:37
     */
    public Map<String, String> getGoodsMap(Set<String> skuCodes, Long supplierId) {
        try {
            ResultVO<Map<String, String>> result = stockManageRemoteApi.getGoodsMap(skuCodes, supplierId);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("invoke stockManageRemoteApi.getGoodsMap return fail code,param.skuCodes:{},param.supplierId{}，返回值为：{}", JSON.toJSONString(skuCodes), supplierId, JSONUtil.toJsonStr(result));
                throw new BusinessException("根据skuCode获取三方编码失败");
            }
            return result.getData();
        } catch (Exception e) {
            log.error("invoke stockManageRemoteApi.getGoodsMap an error occurred,param.skuCodes:{},param.supplierId{}", JSON.toJSONString(skuCodes), supplierId, e);
            throw e;
        }
    }
}
