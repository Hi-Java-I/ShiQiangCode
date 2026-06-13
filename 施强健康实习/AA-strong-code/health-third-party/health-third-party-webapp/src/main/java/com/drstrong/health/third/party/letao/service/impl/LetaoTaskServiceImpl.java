package com.drstrong.health.third.party.letao.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.strong.letao.work.order.model.request.task.SelectTaskListReq;
import cn.strong.letao.work.order.model.response.task.SelectTaskResp;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.third.party.letao.remote.plus.TaskRemotePlusService;
import com.drstrong.health.third.party.letao.service.ILetaoTaskService;
import com.drstrong.health.third.party.model.letao.request.TaskCreateEventRequest;
import com.drstrong.health.third.party.model.letao.request.TaskDealEventRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/11 17:50
 */
@Slf4j
@Service
public class LetaoTaskServiceImpl implements ILetaoTaskService {
    @Resource
    private TaskRemotePlusService taskRemotePlusService;

    @Override
    public Long create(TaskCreateEventRequest taskCreateEventReq) {
        Ensure.that(taskCreateEventReq).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return taskRemotePlusService.create(taskCreateEventReq);
    }

    @Override
    public Boolean complete(TaskDealEventRequest taskDealEventRequest) {
        Ensure.that(taskDealEventRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return taskRemotePlusService.complete(taskDealEventRequest);
    }

    @Override
    public Boolean deal(TaskDealEventRequest taskDealEventRequest) {
        Ensure.that(taskDealEventRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return taskRemotePlusService.deal(taskDealEventRequest);
    }

    @Override
    public Boolean invalid(TaskDealEventRequest taskDealEventRequest) {
        Ensure.that(taskDealEventRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return taskRemotePlusService.invalid(taskDealEventRequest);
    }

    @Override
    public Long queryTaskIdByBizId(String bizId) {
        Ensure.that(bizId).isNotNullOrEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        SelectTaskListReq selectTaskListReq = new SelectTaskListReq();
        selectTaskListReq.setBizId(bizId);
        selectTaskListReq.setLimit(1);
        List<SelectTaskResp> selectTaskResps = taskRemotePlusService.queryTaskList(selectTaskListReq);
        if (CollUtil.isNotEmpty(selectTaskResps)) {
            return selectTaskResps.get(0).getTaskId();
        }
        return null;
    }

    @Override
    public List<SelectTaskResp> queryTaskList(SelectTaskListReq selectTaskListReq) {
        Ensure.that(selectTaskListReq).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return taskRemotePlusService.queryTaskList(selectTaskListReq);
    }
}
