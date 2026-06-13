package com.drstrong.health.assistant.service;

import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.drstrong.health.assistant.model.SubTaskRecordVO;
import com.drstrong.health.assistant.model.request.subTask.CompleteSubTaskRequest;
import com.drstrong.health.assistant.model.request.subTask.SubTaskUpdateRequest;
import com.drstrong.health.assistant.model.response.subTask.AdSubTaskRecordResponse;
import com.drstrong.health.assistant.model.response.subTask.ReserveSubTaskQueryListResponse;
import com.drstrong.health.assistant.model.response.subTask.WorkOrderSubTaskQueryListResponse;

import java.util.List;
import java.util.Map;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/7/2
 */
public interface ISubTaskService {

    ReserveSubTaskQueryListResponse reserveSubTaskQueryList(Long workOrderId, String subTaskBusinessType);

    void handleSubTask(SubTaskUpdateRequest subTaskUpdateRequest);

    void batchCompleteSubTask(List<CompleteSubTaskRequest> completeSubTaskListRequest);

    List<AdSubTaskRecordResponse> getTaskIdByBusinessId(String businessId, boolean isParent, String subTaskBusinessType);

    void updateStatusSubTaskByWorkOrderId(Long workOrderId, Integer taskStatus, String subTaskBusinessType);

    List<WorkOrderSubTaskQueryListResponse> workOrderSubTaskQueryList(Long workOrderId, String subTaskBusinessType);

    void dealSubTaskData(String subTaskBusinessType);

    String querySubTaskStatusById(Long taskId);

    void updateSubTaskStatusByWorkOrderId(Long workOrderId, Integer taskStatus, String subTaskBusinessType);

    Integer getFollowUpAppointmentConfirm(List<Long> confirmIds);

    List<AdSubTaskRecordResponse> getFollowUpAppointmentConfirmedPatients(List<Long> confirmIds);

    Map<Long, Integer> batchFollowUpAppointmentConfirm(Map<Long, List<Long>> doctorIdToAppointmentIdsMap);

    List<SubTaskRecordVO> getSubTaskRecordVOList(Long workOrderId);

    List<AdSubTaskRecordResponse> queryAdSubTaskRecordList(Long workOrderId);

    Map<Long, Long> batchQueryWorkOrderIdBySubTaskIds(List<Long> subTaskIds);
    List<AdSubTaskRecordResponse> getAdSubTaskRecordsByReserveIds(List<Long> reserveIds);

    List<WorkOrderInfoRespDto> getAdSubTaskRecordsByWorkIds(List<Long> reserveIds);
}
