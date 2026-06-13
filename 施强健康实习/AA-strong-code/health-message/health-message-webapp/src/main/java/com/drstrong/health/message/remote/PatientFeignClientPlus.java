package com.drstrong.health.message.remote;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.message.fegin.IPatientFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/10/23 10:49
 */
@Slf4j
@Component
public class PatientFeignClientPlus {
    @Resource
    private IPatientFeignClient patientFeignClient;

    public String getByAppIdAndSecret(String appId, String appSecret) {
        try {
            Result<String> result = patientFeignClient.getByAppIdAndSecret(appId, appSecret);
            if (null != result && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[患者服务调用异常:patientFeignClient-getByAppIdAndSecret] appId:{}, appSecret:{} result:{}", appId, appSecret, result);
                return CharSequenceUtil.EMPTY;
            }
        } catch (Exception e) {
            log.error("[患者服务调用异常:patientFeignClient-getByAppIdAndSecret]", e);
            return CharSequenceUtil.EMPTY;
        }
    }
}
