package com.drstrong.health.cure.controller.task;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.cure.service.ICureConsultService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/2/19 16:32
 */
@RestController
@RequestMapping("/inner/timedTask/cure-order-pay-info")
@Slf4j
public class SyncCureOrderTaskController {

    @Autowired
    ICureConsultService iCureConsultService;

    @PostMapping("/compensate")
    @ApiOperation(value = "生成问诊记录", httpMethod = "POST")
    public Result<Void> syncConsultRecord(@RequestBody SyncCureOrderDateRange syncCureOrderDateRange) {
        iCureConsultService.syncConsultRecord(Optional.ofNullable(syncCureOrderDateRange).map(SyncCureOrderDateRange::getStartTime).orElse(null), Optional.ofNullable(syncCureOrderDateRange).map(SyncCureOrderDateRange::getEndTime).orElse(null));
        return Result.success();
    }
}
