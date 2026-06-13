package com.drstrong.health.third.party.workorder.remote;

/**
 * 工单中心 remote api
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 14:40 2025/2/26
 * @description ：工单中心 remote api
 */

import cn.strong.common.base.Result;
import cn.strong.letao.work.order.model.request.query.WorkOrderInfoQueryReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.third.party.model.letao.request.SyncTaskStateRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "${letao.work.order.feign.client.service-name:letao-work-order}", url = "${letao.work.order.feign.client.url:}")
public interface WorkOrderCenterRemoteApi {

    /**
     * 工单事件(异步)
     *
     * @param request
     * @return
     */
    @PostMapping(value = "/api/workOrder/event/async")
    Result sendEventHandleAsync(@RequestBody JSONObject request);

    /**
     * 工单事件(同步)
     *
     * @param request
     * @return
     */
    @PostMapping(value = "/api/workOrder/event")
    Result sendEventHandle(@RequestBody JSONObject request);

    /**
     * 条件查询--工单列表
     * @param req
     * @return
     */
    @PostMapping(value = "/workOrder/query")
    Result<List<WorkOrderInfoRespDto>> queryWorkOrder(@RequestBody WorkOrderInfoQueryReq req);

    /**
     * 工单详情
     *
     * @param id
     * @return
     */
    @GetMapping(value = "/workOrder/query/queryById")
    Result<WorkOrderInfoRespDto> queryWorkOrderById(@RequestParam("id") Long id);

    /**
     * 工单详情批量版
     * @param id
     * @return
     */
    @PostMapping(value = "/workOrder/query/queryByIds")
    Result<List<WorkOrderInfoRespDto>> queryWorkOrderByIds(@RequestBody List<Long> id);

    /**
     * 同步中台的待办状态
     *
     * @author liuqiuyi
     * @date 2025/5/10 17:20
     */
    @PostMapping(value = "/api/task/syncStateCallback")
    Result<Void> syncTaskState(@RequestBody SyncTaskStateRequest syncTaskStateRequest);
}
