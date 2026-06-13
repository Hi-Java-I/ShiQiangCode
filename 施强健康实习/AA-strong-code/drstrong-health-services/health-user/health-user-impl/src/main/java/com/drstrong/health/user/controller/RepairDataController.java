package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.service.activity.IActivityProjectRecordService;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @Author Zan
 * @Create 2025/8/27 9:19
 * @ClassName: RepairDataController
 * @Description : 修复数据接口Controller
 */
@RestController
@RequestMapping("/repair/data")
public class RepairDataController {

    @Resource
    private IActivityProjectRecordService activityProjectRecordService;

    @GetMapping("/repairScaleEvaluationBacklog")
    @ApiOperation("修复患者量表测评待办信息")
    public Result<Void> repairScaleEvaluationBacklog(@RequestParam(value = "ucUserId", required = false) Long ucUserId) {
        activityProjectRecordService.repairScaleEvaluationBacklog(ucUserId);
        return Result.success();
    }
}
