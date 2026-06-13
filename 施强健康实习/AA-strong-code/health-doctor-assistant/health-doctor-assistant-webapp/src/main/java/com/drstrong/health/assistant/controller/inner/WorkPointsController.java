package com.drstrong.health.assistant.controller.inner;

import cn.strong.letao.work.order.model.request.query.WorkOrderInfoQueryReq;
import com.drstrong.health.assistant.model.request.schedule.AddPointsByRecommendRequest;
import com.drstrong.health.assistant.model.response.PerformanceResponse;
import com.drstrong.health.assistant.performance.workorder.BaseAbsWorkOrderPerformance;
import com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/inner/doctor-assistant/workPoints")
@Slf4j
public class WorkPointsController   {

    @ApiOperation(value = "首次线下处方新增积分")
    @PostMapping("/addPointsByOfflineRecommend")
    public CommonResponse<Void> addPointsByOfflineRecommend(@RequestBody AddPointsByRecommendRequest request) {
        log.info("首次线下处方新增积分 AddPointsByRecommendRequest:{}",request);
        BaseAbsWorkOrderPerformance baseAbsWorkOrderPerformance = WorkOrderPerformanceContext.getStrategy(WorkOrderPerformanceContext.RECOMMEND_IMPL);
        baseAbsWorkOrderPerformance.addByRecommend(request);
        return CommonResponse.success();
    }


}
