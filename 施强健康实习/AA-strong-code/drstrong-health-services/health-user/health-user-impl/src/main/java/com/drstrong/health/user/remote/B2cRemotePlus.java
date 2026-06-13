package com.drstrong.health.user.remote;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.BdShippingInfoParamVO;
import com.drstrong.health.user.feign.B2cFeignClient;
import com.drstrong.health.user.vo.ShippingInfoVO;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2025/4/27 17:01
 * @ClassName: B2cRemotePlus
 * @Description : b2c远程服务Feign封装
 */
@Component
@Slf4j
public class B2cRemotePlus {

    @Resource
    private B2cFeignClient b2cFeignClient;

    public Map<Long, List<ShippingInfoVO>> getPatientAddressMap(List<Long> ucPatientIdList) {
        if (CollectionUtil.isEmpty(ucPatientIdList)) {
            return Maps.newHashMap();
        }
        try {
            log.info("invoke B2cRemotePlus.getPatientAddressMap() param:{}", ucPatientIdList);
            Result<Map<Long, List<ShippingInfoVO>>> result = b2cFeignClient.getPatientAddressMap(ucPatientIdList);
            log.info("invoke B2cRemotePlus.getPatientAddressMap() result:{}", result);
            if (ObjectUtil.isNotNull(result) && result.isSuccess() && CollectionUtil.isNotEmpty(result.getData())) {
                return result.getData();
            }
            return Maps.newHashMap();
        } catch (Exception e) {
            log.error("invoke B2cRemotePlus.getPatientAddressMap() an exception occurred !!!", e);
            return Maps.newHashMap();
        }
    }

    public void saveShippingInfo(BdShippingInfoParamVO newAddress) {
        log.info("invoke B2cRemotePlus.saveShippingInfo newAddress:{}", JSONObject.toJSONString(newAddress));
        try {
            Result<Void> result = b2cFeignClient.saveShippingInfo(newAddress);
            if (!result.isSuccess()) {
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("invoke B2cRemotePlus.saveShippingInfo an exception occurred !!!", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
