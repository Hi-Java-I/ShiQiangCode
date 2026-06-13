package com.drstrong.health.third.party.workorder.service.impl;

import cn.strong.letao.work.order.model.request.query.WorkOrderInfoQueryReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.third.party.model.letao.request.SyncTaskStateRequest;
import com.drstrong.health.third.party.workorder.plus.WorkOrderCenterRemoteApiPlus;
import com.drstrong.health.third.party.workorder.service.IWorkOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 工单 service impl
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 14:26 2025/2/26
 * @description ：工单 service impl
 */
@Service
@Slf4j
public class WorkOrderServiceImpl implements IWorkOrderService {

    @Resource
    private WorkOrderCenterRemoteApiPlus workOrderCenterRemoteApiPlus;


    @Override
    public Object sendEventHandleAsync(JSONObject request) {
        return workOrderCenterRemoteApiPlus.sendEventHandleAsync(request);
    }

    @Override
    public Object sendEventHandle(JSONObject request) {
        return workOrderCenterRemoteApiPlus.sendEventHandle(request);
    }

    @Override
    public List<WorkOrderInfoRespDto> queryWorkOrder(WorkOrderInfoQueryReq request) {
        return workOrderCenterRemoteApiPlus.queryWorkOrder(request);
    }

    @Override
    public WorkOrderInfoRespDto getWorkOrderById(Long id) {
        return workOrderCenterRemoteApiPlus.getWorkOrderById(id);
    }

    @Override
    public List<WorkOrderInfoRespDto> getWorkOrderByIds(List<Long> ids) {
        return workOrderCenterRemoteApiPlus.workOrderCenterRemoteApiPlus(ids);
    }

    /**
     * 同步中台的待办状态
     *
     * @param syncTaskStateRequest
     * @author liuqiuyi
     * @date 2025/5/10 17:26
     */
    @Override
    public void syncTaskState(SyncTaskStateRequest syncTaskStateRequest) {
        workOrderCenterRemoteApiPlus.syncTaskState(syncTaskStateRequest);
    }
}
