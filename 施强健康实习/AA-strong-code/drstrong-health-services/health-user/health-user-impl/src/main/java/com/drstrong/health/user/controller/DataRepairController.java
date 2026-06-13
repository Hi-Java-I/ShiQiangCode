package com.drstrong.health.user.controller;


import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.service.activity.IActivityProjectRecordService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/inner/data/repair")
public class DataRepairController {

    @Resource
    private IActivityProjectRecordService activityProjectRecordService;

    @PostMapping("/scaleResult/init")
    public Result<Void> scaleResultInit(@RequestBody List<Long> scaleResultIds) {
        activityProjectRecordService.scaleResultInit(scaleResultIds);
        return Result.success();
    }

    @PostMapping("/scaleResult/recommendDoctor/init")
    public Result<Void> scaleResultRecommendDoctorInit(@RequestBody List<Long> scaleResultIds) {
        activityProjectRecordService.scaleResultRecommendDoctorInit(scaleResultIds);
        return Result.success();
    }
}
