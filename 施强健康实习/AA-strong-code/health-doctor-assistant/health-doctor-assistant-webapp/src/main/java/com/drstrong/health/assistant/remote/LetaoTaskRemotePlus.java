package com.drstrong.health.assistant.remote;

import cn.hutool.core.util.StrUtil;
import cn.strong.letao.work.order.model.request.task.SelectTaskListReq;
import cn.strong.letao.work.order.model.response.task.SelectTaskResp;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.letao.request.TaskCreateEventRequest;
import com.drstrong.health.third.party.model.letao.request.TaskDealEventRequest;
import com.drstrong.health.third.party.remote.api.letao.LetaoTaskRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author huangpeng
 * @description LetaoTaskRemotePlus
 * @since 2024/4/15
 */
@Slf4j
@Component
public class LetaoTaskRemotePlus {

    @Resource
    private LetaoTaskRemoteApi letaoTaskRemoteApi;

    /**
     * 创建待办
     *
     * @param taskCreateEventReq
     * @return
     */
    public Long create(TaskCreateEventRequest taskCreateEventReq) {
        log.info("start invoke LetaoTaskRemotePlus.create,taskCreateEventReq:{}", JSONObject.toJSONString(taskCreateEventReq));
        Long result = null;
        try {
            Result<Long> resultVO = letaoTaskRemoteApi.create(taskCreateEventReq);
            if (Objects.nonNull(resultVO) && Objects.nonNull(resultVO.getData())) {
                result = resultVO.getData();
            }
            log.info("end invoke LetaoTaskRemotePlus.create,resultVO:{}", JSONObject.toJSONString(resultVO));
        } catch (Exception e) {
            log.error("invoke LetaoTaskRemotePlus.create error,taskCreateEventReq:{}", JSONObject.toJSONString(taskCreateEventReq), e);
        }
        return result;
    }

    /**
     * 完成待办
     *
     * @param workOrderId 工单ID
     * @return
     */
    public Boolean complete(String workOrderId) {
        log.info("start invoke LetaoTaskRemotePlus.complete,workOrderId:{}", workOrderId);
        Boolean result = Boolean.FALSE;
        if (StrUtil.isEmpty(workOrderId)) {
            return Boolean.TRUE;
        }
        try {
            Result<Long> taskIdResult = letaoTaskRemoteApi.queryTaskIdByBizId(workOrderId);
            log.info("invoke LetaoTaskRemotePlus.create.queryTaskIdByBizId,resultVO:{}", JSONObject.toJSONString(taskIdResult));
            if (Objects.nonNull(taskIdResult) && Objects.nonNull(taskIdResult.getData())) {
                TaskDealEventRequest taskDealEventRequest = new TaskDealEventRequest();
                taskDealEventRequest.setTaskId(taskIdResult.getData());
                taskDealEventRequest.setOperatorId(0L);
                Result<Boolean> resultVO = letaoTaskRemoteApi.complete(taskDealEventRequest);
                if (Objects.nonNull(resultVO) && Objects.nonNull(resultVO.getData())) {
                    result = resultVO.getData();
                }
                log.info("end invoke LetaoTaskRemotePlus.complete,resultVO:{}", JSONObject.toJSONString(resultVO));
            }
        } catch (Exception e) {
            log.error("invoke LetaoTaskRemotePlus.complete error,workOrderId:{}", workOrderId, e);
        }
        return result;
    }

    /**
     * 处理待办
     *
     * @param workOrderId 工单ID
     * @return
     */
    public Boolean deal(String workOrderId) {
        log.info("start invoke LetaoTaskRemotePlus.deal,workOrderId:{}", workOrderId);
        Boolean result = Boolean.FALSE;
        if (StrUtil.isEmpty(workOrderId)) {
            return Boolean.TRUE;
        }
        try {
            Result<Long> taskIdResult = letaoTaskRemoteApi.queryTaskIdByBizId(workOrderId);
            log.info("invoke LetaoTaskRemotePlus.deal.queryTaskIdByBizId,resultVO:{}", JSONObject.toJSONString(taskIdResult));
            if (Objects.nonNull(taskIdResult) && Objects.nonNull(taskIdResult.getData())) {
                TaskDealEventRequest taskDealEventRequest = new TaskDealEventRequest();
                taskDealEventRequest.setTaskId(taskIdResult.getData());
                taskDealEventRequest.setOperatorId(0L);
                Result<Boolean> resultVO = letaoTaskRemoteApi.deal(taskDealEventRequest);
                if (Objects.nonNull(resultVO) && Objects.nonNull(resultVO.getData())) {
                    result = resultVO.getData();
                }
                log.info("end invoke LetaoTaskRemotePlus.deal,resultVO:{}", JSONObject.toJSONString(resultVO));
            }
        } catch (Exception e) {
            log.error("invoke LetaoTaskRemotePlus.deal error,workOrderId:{}", workOrderId, e);
        }
        return result;
    }

    /**
     * 失效待办
     *
     * @param workOrderId 工单ID
     * @return
     */
    public Boolean invalid(String workOrderId) {
        log.info("start invoke LetaoTaskRemotePlus.invalid,workOrderId:{}", workOrderId);
        Boolean result = Boolean.FALSE;
        if (StrUtil.isEmpty(workOrderId)) {
            return Boolean.TRUE;
        }
        try {
            Result<Long> taskIdResult = letaoTaskRemoteApi.queryTaskIdByBizId(workOrderId);
            log.info("invoke LetaoTaskRemotePlus.invalid.queryTaskIdByBizId,resultVO:{}", JSONObject.toJSONString(taskIdResult));
            if (Objects.nonNull(taskIdResult) && Objects.nonNull(taskIdResult.getData())) {
                TaskDealEventRequest taskDealEventRequest = new TaskDealEventRequest();
                taskDealEventRequest.setTaskId(taskIdResult.getData());
                taskDealEventRequest.setOperatorId(0L);
                Result<Boolean> resultVO = letaoTaskRemoteApi.invalid(taskDealEventRequest);
                if (Objects.nonNull(resultVO) && Objects.nonNull(resultVO.getData())) {
                    result = resultVO.getData();
                }
                log.info("end invoke LetaoTaskRemotePlus.invalid,resultVO:{}", JSONObject.toJSONString(resultVO));
            }
        } catch (Exception e) {
            log.error("invoke LetaoTaskRemotePlus.invalid error,workOrderId:{}", workOrderId, e);
        }
        return result;
    }


    /**
     * 查询待办
     *
     * @param workOrderId 工单ID
     * @return
     */
    public Long queryTaskIdByWorkId(String workOrderId) {
        log.info("start queryTaskIdByWorkId LetaoTaskRemotePlus,workOrderId:{}", workOrderId);
        try {
            Result<Long> taskIdResult = letaoTaskRemoteApi.queryTaskIdByBizId(workOrderId);
            log.info("end queryTaskIdByWorkId LetaoTaskRemotePlus,taskIdResult:{}", JSONObject.toJSONString(taskIdResult));
            if (taskIdResult.isSuccess()) {
                return taskIdResult.getData();
            }
        } catch (Exception e) {
            log.error("queryTaskIdByWorkId LetaoTaskRemotePlus error,workOrderId:{}", workOrderId, e);
        }
        return null;

    }

    /**
     * 查询待办列表
     *
     * @param selectTaskListReq 查询条件
     * @return
     */
    public List<SelectTaskResp> queryTaskIdByTaskListReq(SelectTaskListReq selectTaskListReq) {
        log.info("start queryTaskIdByTaskListReq LetaoTaskRemotePlus,selectTaskListReq:{}", selectTaskListReq);
        try {
            Result<List<SelectTaskResp>> listResult = letaoTaskRemoteApi.queryTaskList(selectTaskListReq);
            log.info("end queryTaskIdByTaskListReq LetaoTaskRemotePlus,taskIdResult:{}", JSONObject.toJSONString(listResult));
            if (listResult.isSuccess()&& CollectionUtils.isNotEmpty(listResult.getData())) {
                return listResult.getData();
            }
        } catch (Exception e) {
            log.error("queryTaskIdByTaskListReq LetaoTaskRemotePlus error,selectTaskListReq:{}", selectTaskListReq, e);
        }
        return new ArrayList<>();

    }
}
