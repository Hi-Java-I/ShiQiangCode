package cn.strong.letao.work.order.controller;

import cn.strong.common.base.Page;
import cn.strong.common.base.Result;
import cn.strong.letao.work.order.facade.WorkOrderSelectFacade;
import cn.strong.letao.work.order.model.request.SelectWorkOrderListRequest;
import cn.strong.letao.work.order.model.response.SelectWorkOrderListResponse;
import cn.strong.letao.work.order.model.response.SelectWorkOrderResponse;
import cn.strong.model.auth.BaseUserInfo;
import cn.strong.user.auth.parser.annotation.CurrentUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;


/**
 * 私聊工单查询控制器
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/12 17:17.
 */
@RestController
@Api(tags = "工单查询-通用")
@RequestMapping("/auth/work-order")
public class WorkOrderSelectController {
    @Resource
    private WorkOrderSelectFacade workOrderSelectFacade;

    @GetMapping("/list")
    @ApiOperation("查询工单列表")
    public Result<Page<SelectWorkOrderListResponse>> selectWorkOrderList(SelectWorkOrderListRequest request, @ApiIgnore @CurrentUser BaseUserInfo userInfo) {
        return Result.ok(workOrderSelectFacade.selectWorkOrderPage(request, userInfo));
    }

    @ApiOperation("查询工单详情")
    @GetMapping
    public Result<SelectWorkOrderResponse> selectWorkOrderDetail(Long workOrderId,@ApiIgnore @CurrentUser BaseUserInfo userInfo) {
        return Result.ok(workOrderSelectFacade.selectWorkOrderDetail(workOrderId, userInfo));
    }

}
