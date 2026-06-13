package com.drstrong.health.third.party.letao.remote.plus;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.map.MapUtil;
import cn.strong.common.base.Result;
import cn.strong.letao.work.order.constants.SystemIdEnum;
import cn.strong.letao.work.order.model.dto.UrlContentDTO;
import cn.strong.letao.work.order.model.request.task.*;
import cn.strong.letao.work.order.model.response.task.SelectTaskResp;
import cn.strong.letao.work.order.model.response.task.TaskTypeConfigResp;
import com.drstrong.health.common.enums.WorkOrderStateTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.third.party.enums.LeotaoAppTypeEnum;
import com.drstrong.health.third.party.enums.LetaoBusinessCodeEnum;
import com.drstrong.health.third.party.letao.properties.LetaoProperties;
import com.drstrong.health.third.party.letao.remote.LetaoTaskFeignClient;
import com.drstrong.health.third.party.model.letao.request.TaskCreateEventRequest;
import com.drstrong.health.third.party.model.letao.request.TaskDealEventRequest;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.MultiValueMap;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/10 16:51
 */

@Service
@Slf4j
public class TaskRemotePlusService {
    @Resource
    private LetaoTaskFeignClient letaoTaskFeignClient;

    @Resource
    private LetaoProperties letaoProperties;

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

    public List<SelectTaskResp> queryTaskList(SelectTaskListReq selectTaskListReq) {
        MultiValueMap<String, String> headers = getLetaoHeaders();

        try {
            log.info("请求乐桃查询任务接口 headers:{}, params:{}", headers, selectTaskListReq);
            Result<List<SelectTaskResp>> result = letaoTaskFeignClient.queryTaskList(selectTaskListReq, headers);
            if (Boolean.TRUE.equals(result.getSuccess())) {
                log.info("请求乐桃查询任务接口结果 headers:{}, params:{}, result:{}", headers, selectTaskListReq, result);
                return result.getData();
            } else {
                log.error("请求乐桃查询任务接口 headers:{}, params:{}, result:{}", headers, selectTaskListReq, result);
            }
        } catch (Exception e) {
            log.error("请求乐桃创建任务接口失败 headers:{}, params:{}", headers, selectTaskListReq, e);
        }
        return null;
    }

    public Long create(TaskCreateEventRequest taskCreateEventRequest) {
        MultiValueMap<String, String> headers = getLetaoHeaders(taskCreateEventRequest.getOperatorId());
        try {
            log.info("请求乐桃创建任务接口 headers:{}, params:{}", headers, taskCreateEventRequest);
            TaskCreateEventReq taskCreateEventReq = BeanUtil.toBean(taskCreateEventRequest, TaskCreateEventReq.class);

            TaskTypeConfigResp taskTypeConfigResp = getTaskTypeId(headers, taskCreateEventRequest.getType(), taskCreateEventRequest.getTaskTypeCode(), taskCreateEventRequest.getAppTypeCode());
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


            Result<Long> result = letaoTaskFeignClient.create(headers, taskCreateEventReq);
            if (Boolean.TRUE.equals(result.getSuccess())) {
                log.info("请求乐桃创建任务接口成功 headers:{}, params:{}, result:{}", headers, taskCreateEventReq, result);
                return result.getData();
            } else {
                log.error("请求乐桃创建任务接口失败 headers:{}, params:{}, result:{}", headers, taskCreateEventReq, result);
            }
        } catch (Exception e) {
            log.error("请求乐桃创建任务接口失败 headers:{}, params:{}", headers, taskCreateEventRequest, e);
        }
        return null;
    }

    public Boolean complete(TaskDealEventRequest taskDealEventRequest) {
        MultiValueMap<String, String> headers = getLetaoHeaders(taskDealEventRequest.getOperatorId());
        try {
            log.info("请求乐桃完成任务接口 headers:{}, params:{}", headers, taskDealEventRequest);
            TaskCompleteEventReq taskCompleteEventReq = BeanUtil.toBean(taskDealEventRequest, TaskCompleteEventReq.class);
            Result<Boolean> result = letaoTaskFeignClient.complete(headers, taskCompleteEventReq);
            if (Boolean.TRUE.equals(result.getSuccess())) {
                log.info("请求乐桃完成任务接口成功 headers:{}, params:{}, result:{}", headers, taskCompleteEventReq, result);
                return result.getData();
            } else {
                log.error("请求乐桃完成任务接口失败 headers:{}, params:{}, result:{}", headers, taskCompleteEventReq, result);
            }
        } catch (Exception e) {
            log.error("请求乐桃完成任务接口失败 headers:{}, params:{}", headers, taskDealEventRequest, e);
        }
        return null;
    }

    public Boolean invalid(TaskDealEventRequest taskDealEventRequest) {
        MultiValueMap<String, String> headers = getLetaoHeaders(taskDealEventRequest.getOperatorId());
        try {
            log.info("请求乐桃失效任务接口 headers:{}, params:{}", headers, taskDealEventRequest);
            TaskInvalidEventReq taskInvalidEventReq = BeanUtil.toBean(taskDealEventRequest, TaskInvalidEventReq.class);
            Result<Boolean> result = letaoTaskFeignClient.invalid(headers, taskInvalidEventReq);
            if (Boolean.TRUE.equals(result.getSuccess())) {
                log.info("请求乐桃失效任务接口 headers:{}, params:{}, result:{}", headers, taskDealEventRequest, result);
                return result.getData();
            } else {
                log.error("请求乐桃失效任务接口 headers:{}, params:{}, result:{}", headers, taskDealEventRequest, result);
            }
        } catch (Exception e) {
            log.error("请求乐桃失效任务接口 headers:{}, params:{}", headers, taskDealEventRequest, e);
        }
        return null;
    }

    public Boolean deal(TaskDealEventRequest taskDealEventRequest) {
        MultiValueMap<String, String> headers = getLetaoHeaders(taskDealEventRequest.getOperatorId());
        try {
            log.info("请求乐桃处理任务接口 headers:{}, params:{}", headers, taskDealEventRequest);
            TaskDealEventReq taskDealEventReq = BeanUtil.toBean(taskDealEventRequest, TaskDealEventReq.class);
            Result<Boolean> result = letaoTaskFeignClient.deal(headers, taskDealEventReq);
            if (Boolean.TRUE.equals(result.getSuccess())) {
                log.info("请求乐桃处理任务接口 headers:{}, params:{}, result:{}", headers, taskDealEventRequest, result);
                return result.getData();
            } else {
                log.error("请求乐桃处理任务接口 headers:{}, params:{}, result:{}", headers, taskDealEventRequest, result);
            }
        } catch (Exception e) {
            log.error("请求乐桃处理任务接口 headers:{}, params:{}", headers, taskDealEventRequest, e);
        }
        return null;
    }

    /**
     * 获取任务配置id
     *
     * @param headers
     * @param type
     * @param letaoBusinessCode
     * @return
     */
    public TaskTypeConfigResp getTaskTypeId(MultiValueMap<String, String> headers, Integer type, String letaoBusinessCode, Integer appTypeCode) {
        TaskTypeQueryRequest taskTypeQueryRequest = new TaskTypeQueryRequest();
        taskTypeQueryRequest.setAppId(letaoProperties.getAppId());
        taskTypeQueryRequest.setTagType(type);
        taskTypeQueryRequest.setBusinessCode(letaoBusinessCode);
        Result<List<TaskTypeConfigResp>> taskResult = letaoTaskFeignClient.configList(headers, taskTypeQueryRequest);
        List<TaskTypeConfigResp> taskTypeConfigRespList = taskResult.getData();
        if (CollectionUtils.isEmpty(taskTypeConfigRespList)) {
            log.error("该机构下未配置该任务类型, appId={}, tagType={}, businessCode={}", letaoProperties.getAppId(), type, letaoBusinessCode);
            throw new BusinessException("未查询到对应的待办");
        }
        return taskTypeConfigRespList.get(0);
    }
}
