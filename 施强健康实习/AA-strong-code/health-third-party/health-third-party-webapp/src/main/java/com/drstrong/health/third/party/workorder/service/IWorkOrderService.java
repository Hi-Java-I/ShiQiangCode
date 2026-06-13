package com.drstrong.health.third.party.workorder.service;

import cn.strong.letao.work.order.model.request.query.WorkOrderInfoQueryReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.third.party.model.letao.request.SyncTaskStateRequest;

import java.util.List;

/**
 * 工单service
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 14:09 2025/2/26
 * @description ：工单service
 */
public interface IWorkOrderService {
    Object sendEventHandleAsync(JSONObject request);

    Object sendEventHandle(JSONObject request);

    List<WorkOrderInfoRespDto> queryWorkOrder(WorkOrderInfoQueryReq request);

    WorkOrderInfoRespDto getWorkOrderById(Long id);

    List<WorkOrderInfoRespDto> getWorkOrderByIds(List<Long> ids);

    /**
     * 同步中台的待办状态
     *
     * @author liuqiuyi
     * @date 2025/5/10 17:26
     */
    void syncTaskState(SyncTaskStateRequest syncTaskStateRequest);
}
