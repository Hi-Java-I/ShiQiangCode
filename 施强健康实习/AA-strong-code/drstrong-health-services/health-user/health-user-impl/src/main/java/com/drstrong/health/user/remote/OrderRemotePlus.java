package com.drstrong.health.user.remote;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.remote.api.order.OrderRemoteApi;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2025/4/27 17:29
 * @ClassName: OrderRemotePlus
 * @Description : order服务Feign封装
 */
@Component
@Slf4j
public class OrderRemotePlus {

    @Resource
    private OrderRemoteApi orderRemoteApi;

    public Map<Long, Long> getLastShippingIdByUcPatientIdList(List<Long> ucPatientIdList) {
        if (CollectionUtil.isEmpty(ucPatientIdList)) {
            return Maps.newHashMap();
        }
        try {
            log.info("invoke OrderRemotePlus.getLastShippingIdByUcPatientIdList() param:{}", ucPatientIdList);
            Result<Map<Long, Long>> result = orderRemoteApi.getLastShippingIdByUcPatientIdList(ucPatientIdList);
            log.info("invoke OrderRemotePlus.getLastShippingIdByUcPatientIdList() result:{}", result);
            if (ObjectUtil.isNotNull(result) && result.isSuccess() && CollectionUtil.isNotEmpty(result.getData())) {
                return result.getData();
            }
            return Maps.newHashMap();
        } catch (Exception e) {
            log.error("invoke OrderRemotePlus.getLastShippingIdByUcPatientIdList() an exception occurred !!!", e);
            return Maps.newHashMap();
        }
    }
}
