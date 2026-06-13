package com.drstrong.health.im.feign.plus;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.im.domain.vo.AssistantDoctorResponse;
import com.drstrong.health.im.feign.AdAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @author liuqiuyi
 * @date 2025/8/21 14:54
 */
@Slf4j
@Component
public class AdAssistantFeignClientPlus {

    @Resource
    AdAssistantFeignClient adAssistantFeignClient;

    public AssistantDoctorResponse findBusinessByUcDoctorId(Long ucDoctorId) {
        if (Objects.isNull(ucDoctorId)) {
            return null;
        }
        log.info("根据医生ucId获取绑定的BDId,参数为:{}", ucDoctorId);
        try {
            Result<AssistantDoctorResponse> doctorResponseResult = adAssistantFeignClient.findBusinessByUcDoctorId(ucDoctorId);
            if (Objects.isNull(doctorResponseResult) || !doctorResponseResult.isSuccess()) {
                log.error("根据医生ucId获取绑定的BDId,接口返回异常，返回值为:{}", JSONUtil.toJsonStr(doctorResponseResult));
                return null;
            }
            return doctorResponseResult.getData();
        } catch (Exception e) {
            log.error("根据医生ucId获取绑定的BDId异常", e);
        }
        return null;
    }
}
