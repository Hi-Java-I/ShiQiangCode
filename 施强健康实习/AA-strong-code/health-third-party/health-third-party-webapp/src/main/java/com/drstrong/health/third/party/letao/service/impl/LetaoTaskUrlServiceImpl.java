package com.drstrong.health.third.party.letao.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.http.Method;
import cn.strong.letao.work.order.constants.SystemIdEnum;
import cn.strong.letao.work.order.model.dto.UrlContentDTO;
import cn.strong.letao.work.order.model.request.task.*;
import cn.strong.letao.work.order.model.response.task.SelectTaskResp;
import cn.strong.letao.work.order.model.response.task.TaskTypeConfigResp;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.enums.WorkOrderStateTypeEnum;
import com.drstrong.health.third.party.enums.LetaoBusinessCodeEnum;
import com.drstrong.health.third.party.letao.properties.LetaoProperties;
import com.drstrong.health.third.party.letao.properties.LetaoUrlProperties;
import com.drstrong.health.third.party.letao.remote.plus.TaskRemotePlusService;
import com.drstrong.health.third.party.letao.request.LeTaoResult;
import com.drstrong.health.third.party.letao.request.LetaoRquest;
import com.drstrong.health.third.party.letao.service.ILetaoTaskService;
import com.drstrong.health.third.party.letao.utils.LetaoRequestUtils;
import com.drstrong.health.third.party.model.letao.request.TaskCreateEventRequest;
import com.drstrong.health.third.party.model.letao.request.TaskDealEventRequest;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;


/**
 * @author zhaoyingjie@cnstrong.cn
 */
@Service
@Slf4j
public class LetaoTaskUrlServiceImpl implements ILetaoTaskService {

    @Resource
    private LetaoUrlProperties letaoUrlProperties;

    @Resource
    private LetaoProperties letaoProperties;

    @Resource
    private LetaoRequestUtils letaoRequestUtils;

    @Resource
    private TaskRemotePlusService taskRemotePlusService;

    @Override
    public Long create(TaskCreateEventRequest taskCreateEventRequest) {
        MultiValueMap<String, String> headers = getLetaoHeaders(taskCreateEventRequest.getOperatorId());
        TaskCreateEventReq taskCreateEventReq = BeanUtil.toBean(taskCreateEventRequest, TaskCreateEventReq.class);
        TaskTypeConfigResp taskTypeConfigResp = taskRemotePlusService.getTaskTypeId(headers, taskCreateEventRequest.getType(), taskCreateEventRequest.getTaskTypeCode(), taskCreateEventRequest.getAppTypeCode());
        taskCreateEventReq.setTaskTypeId(taskTypeConfigResp.getId());
        taskCreateEventReq.setState(WorkOrderStateTypeEnum.PENDING.getCode());
        taskCreateEventReq.setMsgTitle(LetaoBusinessCodeEnum.getDescriptionByValue(taskCreateEventRequest.getTaskTypeCode()));
        Map<String, String> urlParams = taskCreateEventRequest.getUrlParams();
        if (MapUtil.isNotEmpty(urlParams)) {
            List<UrlContentDTO> result = Lists.newArrayList();
            urlParams.keySet().forEach((key) -> {
                UrlContentDTO urlContentDTO = new UrlContentDTO();
                urlContentDTO.setKey(key);
                urlContentDTO.setValue(urlParams.get(key));
                result.add(urlContentDTO);
            });
            taskCreateEventReq.setUrlParams(result);
        }

        LetaoRquest letaoRquest = new LetaoRquest();
        letaoRquest.setUrl(letaoUrlProperties.getWorkOrderCreate());
        letaoRquest.setParams(BeanUtil.beanToMap(taskCreateEventReq));
        LeTaoResult<Long> execute = letaoRequestUtils.execute(letaoRquest, Long.class, Method.POST, headers);
        return Optional.ofNullable(execute).map(LeTaoResult::getData).orElse(null);
    }

    @Override
    public Boolean complete(TaskDealEventRequest taskDealEventRequest) {
        MultiValueMap<String, String> headers = getLetaoHeaders(taskDealEventRequest.getOperatorId());

        TaskCompleteEventReq taskCompleteEventReq = BeanUtil.toBean(taskDealEventRequest, TaskCompleteEventReq.class);
        LetaoRquest letaoRquest = new LetaoRquest();
        letaoRquest.setUrl(letaoUrlProperties.getWorkOrderComplete());
        letaoRquest.setParams(BeanUtil.beanToMap(taskCompleteEventReq));
        LeTaoResult<Boolean> execute = letaoRequestUtils.execute(letaoRquest, Boolean.class, Method.POST, headers);
        return Optional.ofNullable(execute).map(LeTaoResult::getData).orElse(null);
    }

    @Override
    public Boolean deal(TaskDealEventRequest taskDealEventRequest) {
        MultiValueMap<String, String> headers = getLetaoHeaders(taskDealEventRequest.getOperatorId());
        TaskDealEventReq taskDealEventReq = BeanUtil.toBean(taskDealEventRequest, TaskDealEventReq.class);
        LetaoRquest letaoRquest = new LetaoRquest();
        letaoRquest.setUrl(letaoUrlProperties.getWorkOrderDeal());
        letaoRquest.setParams(BeanUtil.beanToMap(taskDealEventReq));
        LeTaoResult<Boolean> execute = letaoRequestUtils.execute(letaoRquest, Boolean.class, Method.POST, headers);
        return Optional.ofNullable(execute).map(LeTaoResult::getData).orElse(null);
    }

    @Override
    public Boolean invalid(TaskDealEventRequest taskDealEventRequest) {
        MultiValueMap<String, String> headers = getLetaoHeaders(taskDealEventRequest.getOperatorId());
        TaskInvalidEventReq taskInvalidEventReq = BeanUtil.toBean(taskDealEventRequest, TaskInvalidEventReq.class);
        LetaoRquest letaoRquest = new LetaoRquest();
        letaoRquest.setUrl(letaoUrlProperties.getWorkOrderInvalid());
        letaoRquest.setParams(BeanUtil.beanToMap(taskInvalidEventReq));
        LeTaoResult<Boolean> execute = letaoRequestUtils.execute(letaoRquest, Boolean.class, Method.POST, headers);
        return Optional.ofNullable(execute).map(LeTaoResult::getData).orElse(null);
    }

    @Override
    public Long queryTaskIdByBizId(String bizId) {
        Ensure.that(bizId).isNotNullOrEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        SelectTaskListReq selectTaskListReq = new SelectTaskListReq();
        selectTaskListReq.setBizId(bizId);
        selectTaskListReq.setLimit(1);
        List<SelectTaskResp> selectTaskResps = queryTaskList(selectTaskListReq);
        if (CollUtil.isNotEmpty(selectTaskResps)) {
            return selectTaskResps.get(0).getTaskId();
        }
        return null;
    }

    @Override
    public List<SelectTaskResp> queryTaskList(SelectTaskListReq selectTaskListReq) {
        MultiValueMap<String, String> headers = getLetaoHeaders();
        LetaoRquest letaoRquest = new LetaoRquest();
        letaoRquest.setUrl(letaoUrlProperties.getWorkOrderQueryTaskList());
        letaoRquest.setParams(BeanUtil.beanToMap(selectTaskListReq));
        LeTaoResult<SelectTaskResp> execute = letaoRequestUtils.execute(letaoRquest, SelectTaskResp.class, Method.POST, headers);
        return Optional.ofNullable(execute).map(LeTaoResult::getDataList).orElse(null);
    }


    public MultiValueMap<String, String> getLetaoHeaders() {
        return getLetaoHeaders(null);
    }

    public MultiValueMap<String, String> getLetaoHeaders(Long operatorId) {
        HttpHeaders httpHeaders = new HttpHeaders();
        if (null != operatorId) {
            httpHeaders.put("operator-id", Collections.singletonList(String.valueOf(operatorId)));
        } else {
            httpHeaders.put("operator-id", Collections.singletonList("0"));
        }

        httpHeaders.put("org-root-id", Collections.singletonList(String.valueOf(letaoProperties.getOrgRootId())));
        httpHeaders.put("system-id", Collections.singletonList(String.valueOf(SystemIdEnum.STRONG_HEALTH_BD_WORKBENCH.getCode())));
        return httpHeaders;
    }
}
