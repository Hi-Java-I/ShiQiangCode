package com.drstrong.health.im.remote;

import cn.strong.common.base.Result;
import cn.strong.process.api.feign.platform.PscPlatformServiceRemoteApi;
import cn.strong.process.common.request.PscPlatformServicedRequest;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/20
 */
@Slf4j
@Component
public class DoctorCenterRemotePlus {

    @Resource
    PscPlatformServiceRemoteApi pscPlatformServiceRemoteApi;

    public Long add(PscPlatformServicedRequest platformServicedRequest) {
        try {
            Result<Long> result = pscPlatformServiceRemoteApi.add(platformServicedRequest);
            if (result.getSuccess()) {
                return result.getData();
            } else {
                log.error("[DOCTOR_CENTER服务调用异常:pscPlatformServiceRemoteApi-add] platformServicedRequest :{},result:{}", platformServicedRequest, result.getMessage());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[DOCTOR_CENTER服务调用异常:pscPlatformServiceRemoteApi-add] platformServicedRequest :{}", platformServicedRequest, e);
            throw new BusinessException(e.getMessage());
        }
    }

}
