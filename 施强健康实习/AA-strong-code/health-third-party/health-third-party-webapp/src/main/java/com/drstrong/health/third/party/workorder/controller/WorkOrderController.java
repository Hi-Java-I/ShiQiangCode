package com.drstrong.health.third.party.workorder.controller;

import cn.strong.letao.work.order.model.request.query.WorkOrderInfoQueryReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.letao.request.SyncTaskStateRequest;
import com.drstrong.health.third.party.remote.api.workorder.WorkOrderRemoteApi;
import com.drstrong.health.third.party.workorder.service.IWorkOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 工单服务
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:47 2025/2/26
 * @description ：工单服务
 */
@RestController
@RequestMapping("/work-order")
@Slf4j
@Validated
public class WorkOrderController implements WorkOrderRemoteApi {

    @Resource
    private IWorkOrderService workOrderService;


    @Override
    public Result sendEventHandleAsync(JSONObject request) {
        return Result.success(workOrderService.sendEventHandleAsync(request));
    }

    @Override
    public Result sendEventHandle(JSONObject request) {
        return Result.success(workOrderService.sendEventHandle(request));
    }

    @Override
    public Result<List<WorkOrderInfoRespDto>> queryWorkOrder(WorkOrderInfoQueryReq request) {
        return Result.success(workOrderService.queryWorkOrder(request));
    }

    @Override
    public Result<WorkOrderInfoRespDto> getWorkOrderById(Long id) {
        return Result.success(workOrderService.getWorkOrderById(id));
    }

    @Override
    public Result<List<WorkOrderInfoRespDto>> getWorkOrderByIds(List<Long> ids) {
        return Result.success(workOrderService.getWorkOrderByIds(ids));
    }

    @Override
    public Result<Void> syncTaskState(@Valid SyncTaskStateRequest syncTaskStateRequest) {
        workOrderService.syncTaskState(syncTaskStateRequest);
        return Result.success();
    }
}
