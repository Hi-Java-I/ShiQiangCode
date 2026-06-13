package com.drstrong.health.assistant.remote.api.schedule;


import com.drstrong.health.assistant.model.response.schedule.WorkScheduleVO;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = ServiceNameConstants.DOCTOR_ASSISTANT, path = "/work-schedule")
public interface WorkScheduleServiceApi {
    /**
     * 根据唯一码查询日程
     *
     * @return {@link Result}<{@link PageResult}<{@link WorkScheduleVO}>>
     */
    @GetMapping("/doctor/selectByBusinessTypeAndId")
    @ApiOperation(value = "根据唯一码查询日程")
    Result<WorkScheduleVO> selectByBusinessTypeAndId(@RequestParam("businessType") Integer businessType,@RequestParam("businessId") String businessId);

}
