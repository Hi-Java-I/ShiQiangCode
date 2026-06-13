package com.drstrong.health.assistant.service.toDoWork;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.apache.commons.lang3.tuple.Pair;

/**
 * @author huangpeng
 * @description ToDoWorkStrategyService
 * @since 2024/4/15
 */

public interface ToDoWorkStrategyService {

    void create(WorkOrderEventRequest request, JSONObject jsonObject, String workOrderId) throws Exception;

    Long getBsUserInfoVO(WorkOrderEventRequest request);

    void deal(String workOrderId);

    void complete(String workOrderId);

    void invalid(String workOrderId);
}
