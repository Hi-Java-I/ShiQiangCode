package com.drstrong.health.third.party.remote.api.workorder;

import cn.strong.letao.work.order.model.request.query.WorkOrderInfoQueryReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.letao.request.SyncTaskStateRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;

/**
 * 工单远程接口
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:48 2025/2/26
 * @description ：工单远程接口
 */
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/work-order")
public interface WorkOrderRemoteApi {

    /**
     * 工单事件（异步）
     * @param request
     * @return
     */
    @PostMapping(value = "/event/async")
    Result sendEventHandleAsync(@RequestBody JSONObject request);

    /**
     * 工单事件（同步）
     * @param request
     * @return
     */
    @PostMapping(value = "/event")
    Result sendEventHandle(@RequestBody JSONObject request);

    /**
     * 工单列表查询
     * @param request
     * @return
     */
    @PostMapping(value = "/query")
    Result<List<WorkOrderInfoRespDto>> queryWorkOrder(@RequestBody WorkOrderInfoQueryReq request);

    /**
     * 根据主键id查询工单信息
     * @param id
     * @return
     */
    @GetMapping(value = "/get-by-id")
    Result<WorkOrderInfoRespDto> getWorkOrderById(@RequestParam("id") Long id);

    /**
     * 根据主键ids查询工单信息
     * @param ids
     * @return
     */
    @PostMapping(value = "/get-by-ids")
    Result<List<WorkOrderInfoRespDto>> getWorkOrderByIds(@RequestBody List<Long> ids);

    /**
     * 同步中台的待办状态
     *
     * @author liuqiuyi
     * @date 2025/5/10 17:23
     */
    @PostMapping(value = "/task/syncStateCallback")
    Result<Void> syncTaskState(@RequestBody @Valid SyncTaskStateRequest syncTaskStateRequest);
}
