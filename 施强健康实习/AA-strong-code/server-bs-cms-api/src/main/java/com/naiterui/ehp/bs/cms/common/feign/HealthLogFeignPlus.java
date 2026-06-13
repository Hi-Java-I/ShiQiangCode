package com.naiterui.ehp.bs.cms.common.feign;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.log.api.LogFacade;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @Author: zsy
 * @Date: 2025/5/9 09:59
 */
@Component
@Slf4j
public class HealthLogFeignPlus {

    @Resource
    private LogFacade logFacade;

    public void isAllReadByBusinessId(String source, String businessId) {
        try {
            Result<Void> result = logFacade.isAllReadByBusinessId(source, businessId);
            if (result != null && result.isSuccess()) {
                return;
            }
            log.warn("HealthLogFeignPlus.isAllReadByBusinessId,source:{},businessId:{}，result：{}", source, businessId, JSONObject.toJSONString(result));
        } catch (Exception e) {
            log.error("HealthLogFeignPlus.isAllReadByBusinessId,source:{},businessId:{}", source, businessId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

}
