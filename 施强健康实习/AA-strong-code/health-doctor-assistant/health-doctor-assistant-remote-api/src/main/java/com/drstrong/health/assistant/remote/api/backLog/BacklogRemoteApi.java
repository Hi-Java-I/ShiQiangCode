package com.drstrong.health.assistant.remote.api.backLog;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/7/5
 */
@FeignClient(value = ServiceNameConstants.DOCTOR_ASSISTANT, path = "/inner/backlog")
public interface BacklogRemoteApi {

    @GetMapping("/doctor/close")
    @ApiOperation(value = "完成医生待办")
    Result<Void> closeBacklog(@RequestParam("backlogId") Long backlogId);

}
