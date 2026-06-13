package cn.strong.letao.work.order.controller.api;

import cn.strong.common.base.Page;
import cn.strong.common.base.Result;
import cn.strong.letao.work.order.facade.WorkOrderQueryFacade;
import cn.strong.letao.work.order.model.request.query.*;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import cn.strong.letao.work.order.model.response.workorder.GroupPendingNumRespDto;
import cn.strong.letao.work.order.model.response.workorder.GroupToBeAllocateNumRespDto;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderProcessResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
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
@RequestMapping("/api/work-order/query")
@Api(tags = "标准化工单查询API")
@Slf4j
public class ApiWorkOrderQueryController {

    @Resource
    private WorkOrderQueryFacade workOrderQueryFacade;

    @ApiOperation("判断某个人是否有工单")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "belongUserId", value = "工单所属人id", required = true, dataTypeClass = Long.class),
            @ApiImplicitParam(name = "state", value = "工单状态", required = true, dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "type", value = "工单类型", dataTypeClass = Integer.class)
    })
    @PostMapping("/hasWorkOrder")
    public Result<Boolean> hasWorkOrder(@Validated @RequestBody HasWorkOrderQueryReq queryReq) {
        return Result.ok(workOrderQueryFacade.hasWorkOrder(queryReq));
    }

    @ApiOperation("分组查询健管对应的待处理工单数")
    @PostMapping("/groupPendingNum")
    public Result<List<GroupPendingNumRespDto>> getGroupPendingNum(@Validated @RequestBody GroupPendingNumQueryReq queryReq) {
        return Result.ok(workOrderQueryFacade.getGroupPendingNum(queryReq));
    }

    @ApiOperation("分组查询各业务类型对应的待分配工单数")
    @PostMapping("/groupToBeAllocateNum")
    public Result<List<GroupToBeAllocateNumRespDto>> getGroupToBeAllocateNum(@Validated @RequestBody GroupToBeAllocateNumQueryReq queryReq) {
        return Result.ok(workOrderQueryFacade.getGroupToBeAllocateNum(queryReq));
    }

    @ApiOperation("根据工单id查询工单")
    @PostMapping("/get")
    public Result<WorkOrderInfoResp> getById(@RequestParam("id") Long id) {
        return Result.ok(workOrderQueryFacade.getById(id));
    }

    @ApiOperation("根据工单id查询关联工单")
    @PostMapping("/getRelationWorkOrder")
    public Result<List<WorkOrderInfoResp>> getRelationWorkOrder(@RequestParam("id") Long id) {
        return Result.ok(workOrderQueryFacade.getRelationWorkOrder(id));
    }

    @ApiOperation("查询工单列表")
    @PostMapping("/list")
    public Result<List<WorkOrderInfoResp>> queryList(@Validated @RequestBody QueryWorkOrderListReq queryReq) {
        return Result.ok(workOrderQueryFacade.queryList(queryReq));
    }

    @ApiOperation("查询工单ID列表")
    @PostMapping("/idList")
    public Result<List<Long>> queryIdList(@Validated @RequestBody QueryWorkOrderListReq queryReq) {
        return Result.ok(workOrderQueryFacade.queryIdList(queryReq));
    }

    @ApiOperation("查询工单数量")
    @PostMapping("/count")
    public Result<Long> queryCount(@Validated @RequestBody QueryWorkOrderListReq queryReq) {
        return Result.ok(workOrderQueryFacade.queryCount(queryReq));
    }

    @ApiOperation("查询工单分页")
    @PostMapping("/page")
    public Result<Page<WorkOrderInfoResp>> queryPage(@Validated @RequestBody QueryWorkOrderPageReq queryReq) {
        return Result.ok(workOrderQueryFacade.queryPage(queryReq));
    }

    @ApiOperation("查询工单列表（pg方式）")
    @PostMapping("/pgList")
    public Result<List<WorkOrderInfoResp>> queryPostGreList(@Validated @RequestBody QueryWorkOrderListReq queryReq) {
        return Result.ok(workOrderQueryFacade.queryPostGreList(queryReq));
    }

    @ApiOperation("查询工单ID列表（pg方式）")
    @PostMapping("/pgIdList")
    public Result<List<Long>> queryPostGreIdList(@Validated @RequestBody QueryWorkOrderListReq queryReq) {
        return Result.ok(workOrderQueryFacade.queryPostGreIdList(queryReq));
    }

    @ApiOperation("查询工单数量（pg方式）")
    @PostMapping("/pgCount")
    public Result<Long> queryPostGreCount(@Validated @RequestBody QueryWorkOrderListReq queryReq) {
        return Result.ok(workOrderQueryFacade.queryPostGreCount(queryReq));
    }

    @ApiOperation("查询工单分页（pg方式）")
    @PostMapping("/pgPage")
    public Result<Page<WorkOrderInfoResp>> queryPostGrePage(@Validated @RequestBody QueryWorkOrderPageReq queryReq) {
        return Result.ok(workOrderQueryFacade.queryPostGrePage(queryReq));
    }

    @ApiOperation("根据工单id查询处理过程")
    @PostMapping("/queryWorkOrderProcess")
    public Result<List<WorkOrderProcessResp>> queryWorkOrderProcess(@Validated @RequestBody QueryWorkOrderProcessReq queryReq) {
        return Result.ok(workOrderQueryFacade.queryWorkOrderProcess(queryReq));
    }

    @ApiOperation("分页查询BD工单")
    @PostMapping("/queryBd/page")
    public Result<Page<WorkOrderInfoRespDto>> queryBdWorkOrderPage(@RequestBody QueryBdWorkOrderPageReq queryReq) {
        return Result.ok(workOrderQueryFacade.queryBdWorkOrderPage(queryReq));
    }

}
