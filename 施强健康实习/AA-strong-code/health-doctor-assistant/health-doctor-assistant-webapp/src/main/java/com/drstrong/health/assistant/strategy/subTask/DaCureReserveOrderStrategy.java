package com.drstrong.health.assistant.strategy.subTask;

import com.drstrong.health.assistant.enums.SubTaskBusinessTypeEnum;
import com.drstrong.health.assistant.model.SubTaskRecordVO;
import com.drstrong.health.assistant.model.request.subTask.SubTaskUpdateRequest;
import com.drstrong.health.assistant.model.response.subTask.ReserveSubTaskQueryListResponse;
import com.drstrong.health.assistant.model.response.subTask.WorkOrderSubTaskQueryListResponse;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/6/12
 */
@Slf4j
@Service
public class DaCureReserveOrderStrategy extends SubTaskStrategy {

    @Resource
    BdCureReserveOrderStrategy bdCureReserveOrderStrategy;

    @Override
    public SubTaskBusinessTypeEnum getSubTaskBusinessTypeEnum() {
        return SubTaskBusinessTypeEnum.DA_CURE_RESERVE_ORDER;
    }

    @Override
    public ReserveSubTaskQueryListResponse reserveSubTaskQueryList(Long workOrderId) {
        return bdCureReserveOrderStrategy.reserveSubTaskQueryList(workOrderId);
    }

    @Override
    public void handleSubTask(SubTaskUpdateRequest subTaskUpdateRequest) {
        bdCureReserveOrderStrategy.handleSubTask(subTaskUpdateRequest);
    }

    @Override
    public List<WorkOrderSubTaskQueryListResponse> workOrderSubTaskQueryList(Long workOrderId) {
        return bdCureReserveOrderStrategy.workOrderSubTaskQueryList(workOrderId);
    }

    @Override
    public void dealSubTaskData() {
        bdCureReserveOrderStrategy.dealSubTaskData();
    }

    @Override
    public List<SubTaskRecordVO> getSubTaskRecordVOList(Long workOrderId) {
        return Lists.newArrayList();
    }
}
