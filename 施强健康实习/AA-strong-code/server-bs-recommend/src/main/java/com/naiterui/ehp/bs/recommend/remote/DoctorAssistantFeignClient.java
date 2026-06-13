package com.naiterui.ehp.bs.recommend.remote;

import com.drstrong.health.assistant.model.response.BacklogVO;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.QueryDoctorBacklogReq;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = ServiceNameConstants.DOCTOR_ASSISTANT)
@Component
public interface DoctorAssistantFeignClient {

    @PostMapping("/inner/doctor-assistant/doctor/bcaklog/list")
    @ApiOperation("医生待办列表")
    Result<List<BacklogVO>> doctorBacklogList(@RequestBody QueryDoctorBacklogReq queryDoctorBacklogReq);

    @PostMapping("/inner/doctor-assistant/doctor/bcaklog/page")
    @ApiOperation("医生待办列表(分页)")
    Result<PageResult<BacklogVO>> pageQueryDoctorBacklogInfo(@RequestBody QueryDoctorBacklogReq queryDoctorBacklogReq);

    @GetMapping("/inner/doctor-assistant/getNextBackLogInfo")
    @ApiOperation("获取下一个待办")
    Result<BacklogVO> getNextBackLogInfo(@RequestParam("bussinessType") Integer bussinessType, @RequestParam("previousBussinessId") Long previousBussinessId);
}

