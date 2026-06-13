package com.naiterui.ehp.bs.recommend.controller.tracking;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.eventtrace.model.event.content.PrescriptionActionEventContent;
import com.naiterui.ehp.bs.recommend.service.eventTrace.EventTraceService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;


/**
 * @author zhangzhenwu
 */
@Slf4j
@RestController
@RequestMapping("/event/trace")
public class EventTraceController {

    @Resource
    private EventTraceService eventTraceService;

    @ApiOperation("【医生端】医生开方行为埋点记录")
    @PostMapping("/prescription/action/record")
    public Result<Void> prescriptionActionRecord(@RequestBody PrescriptionActionEventContent actionEventContent) {
        eventTraceService.sendPrescriptionActionRecordMq(UserUtil.getUserId(), actionEventContent);
        return Result.success();
    }

    @ApiOperation("【医生端】医生开方行为埋点记录修复")
    @PostMapping("/prescription/action/record/repairData")
    public Result<Void> prescriptionActionRecordRepairData(@RequestBody List<String> parentSns) {
        eventTraceService.prescriptionActionRecordRepairData(parentSns);
        return Result.success();
    }

    @ApiOperation("【医生端】医生开方虚拟推荐方埋点记录修复")
    @PostMapping("/prescription/action/record/repairVirtualCombinationData")
    public Result<Void> prescriptionActionRecordRepairVirtualCombinationData(@RequestBody PrescriptionActionEventContent actionEventContent) {
        eventTraceService.prescriptionActionRecordRepairVirtualCombinationData(actionEventContent);
        return Result.success();
    }
}

