package com.drstrong.health.user.feign;

import com.drstrong.health.assistant.model.request.InvalidHealthTaskBacklogRequest;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/4/8 14:13
 * @ClassName: IDoctorAssistantFeignClient
 * @Description : doctor-assistant服务的远程接口
 */
@FeignClient(name = ServiceNameConstants.DOCTOR_ASSISTANT)
public interface IDoctorAssistantFeignClient {

    /**
     * 失效三方调用健康接口生成的医生待办（CMS端待办开关）
     */
    @PostMapping("/backlog/doctor/invalidThirdPartyHealthTaskBacklogForCMS")
    Result<Void> invalidThirdPartyHealthTaskBacklogForCms(@RequestBody InvalidHealthTaskBacklogRequest request);
}
