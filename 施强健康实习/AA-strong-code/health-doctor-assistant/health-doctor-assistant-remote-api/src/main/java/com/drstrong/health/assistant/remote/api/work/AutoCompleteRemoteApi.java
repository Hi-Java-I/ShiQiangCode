package com.drstrong.health.assistant.remote.api.work;

import com.drstrong.health.assistant.model.request.AllocateOneWorkOrderRequest;
import com.drstrong.health.assistant.model.request.EvaluationPushRequest;
import com.drstrong.health.assistant.model.request.HaveWorkRecordRequest;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.CommonResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(value = ServiceNameConstants.DOCTOR_ASSISTANT, path = "/inner/doctor-assistant/autoComplete")
public interface AutoCompleteRemoteApi {

    /**
     * 查询是否有工作痕迹
     *
     * @param request
     * @return
     */
    @PostMapping("/haveWorkRecord")
    CommonResponse<Boolean> haveWorkRecord(@RequestBody HaveWorkRecordRequest request);

    /**
     * 系统推送满意度卡片
     *
     * @param request
     * @return
     */
    @PostMapping("/evaluationPush")
    CommonResponse<Void> evaluationPush(@RequestBody EvaluationPushRequest request);


    /**
     * 重新分配一条工单
     *
     * @param request
     * @return
     */
    @PostMapping("/allocateOneWorkOrder")
    CommonResponse<Void> allocateOneWorkOrder(@RequestBody AllocateOneWorkOrderRequest request);
}
