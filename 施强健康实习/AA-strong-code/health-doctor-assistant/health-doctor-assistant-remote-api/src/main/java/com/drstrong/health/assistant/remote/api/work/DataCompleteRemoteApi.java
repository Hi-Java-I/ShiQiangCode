package com.drstrong.health.assistant.remote.api.work;

import com.drstrong.health.assistant.model.dto.DataCompleteDTO;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(value = ServiceNameConstants.DOCTOR_ASSISTANT, path = "/inner/doctor-assistant/dataComplete")
public interface DataCompleteRemoteApi {

    @ApiOperation("新增/修改")
    @PostMapping("/saveOrUpdate")
    Result<Void> saveOrUpdate(@RequestBody DataCompleteDTO dataCompleteDTO);

}
