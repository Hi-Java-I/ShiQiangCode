package cn.strong.letao.work.order.controller;

import cn.strong.common.base.Result;
import cn.strong.letao.work.order.facade.WorkOrderSelectFacade;
import cn.strong.letao.work.order.facade.WorkOrderStatFacade;
import cn.strong.letao.work.order.model.response.BdManagerDeptWorkStatResponse;
import cn.strong.letao.work.order.model.response.BdWorkOrderStatResponse;
import cn.strong.letao.work.order.model.response.WorkOrderNumStatResponse;
import cn.strong.model.auth.BaseUserInfo;
import cn.strong.user.auth.parser.annotation.CurrentUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;

/**
 * 工单统计查询控制器
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/12 17:55.
 */
@RestController
@RequestMapping("/auth/work-order/stat")
@Api(tags = "工单统计")
public class WorkOrderStatController {

    @Resource
    private WorkOrderStatFacade workOrderStatFacade;
    @Resource
    private WorkOrderSelectFacade workOrderSelectFacade;

    @GetMapping("/bd-manager/department")
    @ApiImplicitParams(
            @ApiImplicitParam(name = "type", value = "时间段类型，1:今日;2:本周;3:本月;", required = true, dataType = "Integer")
    )
    @ApiOperation("BD管理查询部门工单统计")
    public Result<BdManagerDeptWorkStatResponse> statBdManagerWorkOrder(Integer type, @ApiIgnore @CurrentUser BaseUserInfo userInfo) {
        return workOrderStatFacade.statBdManagerWorkOrder(type, userInfo);
    }

    @GetMapping("/bd")
    @ApiImplicitParams(
            @ApiImplicitParam(name = "type", value = "时间段类型，1:今日;2:本周;3:本月;", required = true, dataType = "Integer")
    )
    @ApiOperation("BD查询工单统计")
    public Result<BdWorkOrderStatResponse> statBdWorkOrder(Integer type, @ApiIgnore @CurrentUser BaseUserInfo userInfo) {
        return workOrderStatFacade.statBdWorkOrder(type, userInfo);
    }

    @GetMapping("/nums")
    @ApiOperation("工单数量统计")
    public Result<WorkOrderNumStatResponse> statWorkOrderNums(@ApiIgnore @CurrentUser BaseUserInfo userInfo) {
        return Result.ok(workOrderSelectFacade.statWorkOrderNums(userInfo));
    }

}
