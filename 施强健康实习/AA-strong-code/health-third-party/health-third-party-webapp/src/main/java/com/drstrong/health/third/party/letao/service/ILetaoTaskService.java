package com.drstrong.health.third.party.letao.service;

import cn.strong.letao.work.order.model.request.task.SelectTaskListReq;
import cn.strong.letao.work.order.model.response.task.SelectTaskResp;
import com.drstrong.health.third.party.model.letao.request.TaskCreateEventRequest;
import com.drstrong.health.third.party.model.letao.request.TaskDealEventRequest;

import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/11 17:50
 */
public interface ILetaoTaskService {
    Long create(TaskCreateEventRequest taskCreateEventReq);

    Boolean complete(TaskDealEventRequest taskDealEventRequest);

    Boolean deal(TaskDealEventRequest taskDealEventRequest);

    Boolean invalid(TaskDealEventRequest taskDealEventRequest);

    Long queryTaskIdByBizId(String bizId);

    List<SelectTaskResp> queryTaskList(SelectTaskListReq selectTaskListReq);
}
