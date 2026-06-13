package com.drstrong.health.assistant.remote.api.work;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(value = ServiceNameConstants.DOCTOR_ASSISTANT, path = "/inner/work-order-service-mapping/")
public interface WorkOrderServiceMappingRemoteApi {

    @ApiOperation("获取工单类型服务映射")
    @GetMapping("/byObjectAndProvider")
    Result<Map<String, List<Integer>>> getWorkOrderListByType();

}
