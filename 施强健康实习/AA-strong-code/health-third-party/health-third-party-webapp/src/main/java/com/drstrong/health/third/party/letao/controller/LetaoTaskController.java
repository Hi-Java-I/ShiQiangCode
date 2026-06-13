package com.drstrong.health.third.party.letao.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.strong.letao.work.order.model.request.task.SelectTaskListReq;
import cn.strong.letao.work.order.model.response.task.SelectTaskResp;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.letao.properties.LetaoProperties;
import com.drstrong.health.third.party.letao.request.LeTaoResult;
import com.drstrong.health.third.party.letao.service.ILetaoTaskService;
import com.drstrong.health.third.party.model.letao.request.TaskCreateEventRequest;
import com.drstrong.health.third.party.model.letao.request.TaskDealEventRequest;
import com.drstrong.health.third.party.model.letao.response.LetaoPropertiesResponse;
import com.drstrong.health.third.party.remote.api.letao.LetaoTaskRemoteApi;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/10 16:06
 */
@RestController
@RequestMapping("/inner/letao/api/task")
@Slf4j
public class LetaoTaskController implements LetaoTaskRemoteApi {

    @Resource(name = "letaoTaskServiceImpl")
    private ILetaoTaskService letaoTaskService;

    @Resource(name = "letaoTaskUrlServiceImpl")
    private ILetaoTaskService letaoTaskUrlService;

    @Resource
    private LetaoProperties letaoProperties;

    @Override
    public Result<Long> create(TaskCreateEventRequest taskCreateEventReq) {
        if (YesNoEnum.isYes(letaoProperties.getCloseSwitch())) {
            return Result.success(0L);
        }


        if (YesNoEnum.isYes(letaoProperties.getUseFeign())) {
            return Result.success(letaoTaskService.create(taskCreateEventReq));
        } else {
            return Result.success(letaoTaskUrlService.create(taskCreateEventReq));
        }
    }

    @Override
    public Result<Boolean> complete(TaskDealEventRequest taskDealEventRequest) {
        if (YesNoEnum.isYes(letaoProperties.getCloseSwitch())) {
            return Result.success(true);
        }

        if (YesNoEnum.isYes(letaoProperties.getUseFeign())) {
            return Result.success(letaoTaskService.complete(taskDealEventRequest));
        } else {
            return Result.success(letaoTaskUrlService.complete(taskDealEventRequest));
        }
    }

    @Override
    public Result<Boolean> deal(TaskDealEventRequest taskDealEventRequest) {
        if (YesNoEnum.isYes(letaoProperties.getCloseSwitch())) {
            return Result.success(true);
        }

        if (YesNoEnum.isYes(letaoProperties.getUseFeign())) {
            return Result.success(letaoTaskService.deal(taskDealEventRequest));
        } else {
            return Result.success(letaoTaskUrlService.deal(taskDealEventRequest));
        }
    }

    @Override
    public Result<Boolean> invalid(TaskDealEventRequest taskDealEventRequest) {
        if (YesNoEnum.isYes(letaoProperties.getCloseSwitch())) {
            return Result.success(true);
        }

        if (YesNoEnum.isYes(letaoProperties.getUseFeign())) {
            return Result.success(letaoTaskService.invalid(taskDealEventRequest));
        } else {
            return Result.success(letaoTaskUrlService.invalid(taskDealEventRequest));
        }
    }

    @Override
    public Result<Long> queryTaskIdByBizId(String bizId) {
        if (YesNoEnum.isYes(letaoProperties.getCloseSwitch())) {
            return Result.success(0L);
        }

        if (YesNoEnum.isYes(letaoProperties.getUseFeign())) {
            return Result.success(letaoTaskService.queryTaskIdByBizId(bizId));
        } else {
            return Result.success(letaoTaskUrlService.queryTaskIdByBizId(bizId));
        }
    }

    @Override
    public Result<LetaoPropertiesResponse> queryLetaoProperties() {
        return Result.success(BeanUtil.toBean(letaoProperties, LetaoPropertiesResponse.class));
    }

    @Override
    public Result<List<SelectTaskResp>> queryTaskList(SelectTaskListReq selectTaskListReq) {
        if (YesNoEnum.isYes(letaoProperties.getCloseSwitch())) {
            return Result.success(Lists.newArrayList());
        }

        if (YesNoEnum.isYes(letaoProperties.getUseFeign())) {
            return Result.success(letaoTaskService.queryTaskList(selectTaskListReq));
        } else {
            return Result.success(letaoTaskUrlService.queryTaskList(selectTaskListReq));
        }
    }

}
