package com.drstrong.health.user.remote;

import com.drstrong.health.assistant.model.request.InvalidHealthTaskBacklogRequest;
import com.drstrong.health.user.feign.IDoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/4/8 14:14
 * @ClassName: DoctorAssistantRemotePlus
 * @Description : doctor-assistant远程调用接口封装
 */
@Component
@Slf4j
public class DoctorAssistantRemotePlus {

    @Resource
    private IDoctorAssistantFeignClient doctorAssistantFeignClient;

    public void invalidThirdPartyHealthTaskBacklogForCms(InvalidHealthTaskBacklogRequest request) {
        try {
            log.info("[doctor-assistant服务调用:invalidThirdPartyHealthTaskBacklogForCms] 入参 request:{}", request);
            doctorAssistantFeignClient.invalidThirdPartyHealthTaskBacklogForCms(request);
        } catch (Exception e) {
            log.error("[doctor-assistant服务调用异常:invalidThirdPartyHealthTaskBacklogForCms] e:", e);
        }
    }
}
