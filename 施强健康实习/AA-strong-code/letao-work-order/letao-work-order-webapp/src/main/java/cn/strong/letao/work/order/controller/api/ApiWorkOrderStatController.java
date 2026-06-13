package cn.strong.letao.work.order.controller.api;

import cn.strong.common.base.Result;
import cn.strong.letao.work.order.facade.UserSelectFacade;
import cn.strong.letao.work.order.facade.statistics.WorkOrderStatisticsFacade;
import cn.strong.letao.work.order.model.request.stat.WorkOrderDayWeekMonthStatQueryRequest;
import cn.strong.letao.work.order.vo.statistics.WorkOrderDayWeekMonthStatGroupVO;
import cn.strong.user.account.common.model.CommonUserInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author Mars
 * @date 2022/10/8 19:01
 */
@RestController
@RequestMapping("/api/work-order/stat")
@Api(tags = "工单统计-供茴茴调用")
@Slf4j
public class ApiWorkOrderStatController {

    @Resource
    private WorkOrderStatisticsFacade workOrderStatisticsFacade;

    @Resource
    private UserSelectFacade userSelectFacade;

    @PostMapping("/day-week-month/group-query")
    @ApiOperation("日周月统计数据分组查询")
    public Result<List<WorkOrderDayWeekMonthStatGroupVO>> dayWeekMonthGroupQuery(@Validated @RequestBody WorkOrderDayWeekMonthStatQueryRequest req) {
        return Result.ok(workOrderStatisticsFacade.dayWeekMonthGroupQuery(req));
    }

    @PostMapping("/userInfo")
    @ApiOperation("用户信息查询")
    public Result<CommonUserInfo> dayWeekMonthGroupQuery(@RequestParam String erpSn) {
        return Result.ok(userSelectFacade.selectUserInfoByErpStaffSn(erpSn));
    }

}
