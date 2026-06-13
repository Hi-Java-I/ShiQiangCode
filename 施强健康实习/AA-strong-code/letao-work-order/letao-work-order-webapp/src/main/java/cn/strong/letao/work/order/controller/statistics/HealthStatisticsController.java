package cn.strong.letao.work.order.controller.statistics;

import cn.strong.common.base.Result;
import cn.strong.letao.work.order.facade.statistics.WorkOrderStatisticsFacade;
import cn.strong.letao.work.order.model.request.stat.HealthDeptWorkOrderStatReq;
import cn.strong.letao.work.order.model.response.statistics.WorkOrderBusinessTypeStatResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 提供给健康统计接口
 * @author wangjie
 * 2023/3/29 16:55
 */
@RestController
@RequestMapping("/work-order/statistics")
@Api(tags = "健康部门工单统计")
public class HealthStatisticsController {

    @Resource
    private WorkOrderStatisticsFacade workOrderStatisticsFacade;

    @PostMapping("/deptWorkOrder")
    @ApiOperation("健康部门工单统计")
    public Result<WorkOrderBusinessTypeStatResp> getDeptWorkOrderStat(@RequestBody HealthDeptWorkOrderStatReq healthDeptWorkOrderStatReq) {
        return Result.ok(workOrderStatisticsFacade.getDeptWorkOrderStatistics(healthDeptWorkOrderStatReq));
    }
}
