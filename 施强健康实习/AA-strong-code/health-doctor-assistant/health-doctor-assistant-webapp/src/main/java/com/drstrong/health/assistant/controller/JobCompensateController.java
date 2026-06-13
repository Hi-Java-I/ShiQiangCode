package com.drstrong.health.assistant.controller;

import com.drstrong.health.assistant.service.IWorkOrderTaskService;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/jobCompensate")
@Api(tags = "定时任务补偿专用")
@Slf4j
public class JobCompensateController {

    @Autowired
    private IWorkOrderTaskService workOrderTaskService;

    @PostMapping("/dealFollowupDateUnConfirmCreateEvent")
    @ApiOperation(value = "重跑复诊日期未确认工单生成逻辑")
    public Result<Void> dealFollowupDateUnConfirmCreateEvent(@RequestParam("localDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate localDate) {
        workOrderTaskService.followupDateUnConfirmCreateEvent(localDate);
        return Result.success();
    }

    @PostMapping("/dealFollowupTrackCreateEvent")
    @ApiOperation(value = "重跑复诊跟踪工单生成逻辑")
    public Result<Void> dealFollowupTrackCreateEvent(@RequestParam("localDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate localDate, @RequestParam(value = "ucDoctorIds", required = false) List<Long> ucDoctorIds) {
        workOrderTaskService.followupTrackCreateEvent(localDate, ucDoctorIds);
        return Result.success();
    }

}
