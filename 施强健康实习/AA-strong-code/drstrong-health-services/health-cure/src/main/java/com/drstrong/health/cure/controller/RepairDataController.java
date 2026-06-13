package com.drstrong.health.cure.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.cure.service.ICureReserveOrderService;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @Author Zan
 * @Create 2025/8/26 14:16
 * @ClassName: RepairDataController
 * @Description : 修复数据接口Controller
 */
@RestController
@RequestMapping("/repair/data")
public class RepairDataController {

    @Resource
    private ICureReserveOrderService cureReserveOrderService;

    @GetMapping("/repairCureReserveBacklog")
    @ApiOperation("修复患者复诊预约待办信息")
    public Result<Void> repairCureReserveBacklog(@RequestParam(value = "ucUserId", required = false) Long ucUserId,
                                                 @RequestParam(value = "reserveDate") String reserveDate) {
        cureReserveOrderService.repairCureReserveBacklog(ucUserId, reserveDate);
        return Result.success();
    }

    @GetMapping("/repairCureRemindBacklog")
    @ApiOperation("修复患者复诊提醒待办信息")
    public Result<Void> repairCureRemindBacklog(@RequestParam(value = "ucUserId", required = false) Long ucUserId) {
        cureReserveOrderService.repairCureRemindBacklog(ucUserId);
        return Result.success();
    }
}
