package com.drstrong.health.assistant.remote.api.work;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.mq.workOrder.business.invalid.BizInvalidCommonMqMsg;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(value = ServiceNameConstants.DOCTOR_ASSISTANT, path = "/inner/doctor-assistant")
public interface InvalidWorkOrderRemoteApi {

    /**
     * 工单失效事件V2 不是自动完成事件  需要处理埋点
     * @since 健管数据赋能一期  2024-8-14
     * @param message
     */
    @PostMapping(value = "/commonInvalidWorkOrderV2")
    CommonResponse<Void> commonInvalidWorkOrderV2(@RequestBody BizInvalidCommonMqMsg message);
}
