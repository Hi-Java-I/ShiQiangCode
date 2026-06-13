package com.drstrong.health.third.party.workorder.plus;

import cn.hutool.json.JSONUtil;
import cn.strong.common.base.Result;
import cn.strong.letao.work.order.model.request.query.WorkOrderInfoQueryReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.third.party.model.letao.request.SyncTaskStateRequest;
import com.drstrong.health.third.party.workorder.remote.WorkOrderCenterRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 工单中心api plus
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 13:54 2025/2/27
 * @description ：工单中心api plus
 */
@Slf4j
@Component
public class WorkOrderCenterRemoteApiPlus {

    @Resource
    private WorkOrderCenterRemoteApi workOrderCenterRemoteApi;

    public Object sendEventHandleAsync(JSONObject request) {
        try {
            Result result = workOrderCenterRemoteApi.sendEventHandleAsync(request);
            if (!result.getSuccess()) {
                log.error("调用工单事件(异步)接口异常，param:{},result:{}",request, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("调用工单事件(异步)接口成功，param:{},result:{}",request, result);
            return result.getData();
        }catch (Exception e) {
            log.error("调用工单事件(异步)接口异常，param:{},error:{}",request, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Object sendEventHandle(JSONObject request) {
        try {
            Result result = workOrderCenterRemoteApi.sendEventHandle(request);
            if (!result.getSuccess()) {
                log.error("调用工单事件接口异常，param:{},result:{}", request, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("调用工单事件接口成功，param:{},result:{}", request, result);
            return result.getData();
        } catch (Exception e) {
            log.error("调用工单事件接口异常，param:{},error:{}", request, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<WorkOrderInfoRespDto> queryWorkOrder(WorkOrderInfoQueryReq request) {
        try {
            Result<List<WorkOrderInfoRespDto>> result = workOrderCenterRemoteApi.queryWorkOrder(request);
            if (!result.getSuccess()) {
                log.error("查询工单列表接口异常，param:{},result:{}", request, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("查询工单列表接口成功，param:{},result:{}", request, result);
            return result.getData();
        } catch (Exception e) {
            log.error("查询工单列表接口异常，param:{},error:{}", request, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public WorkOrderInfoRespDto getWorkOrderById(Long id) {
        try {
            Result<WorkOrderInfoRespDto> result = workOrderCenterRemoteApi.queryWorkOrderById(id);
            if (!result.getSuccess()) {
                log.error("根据id获取工单接口异常，id:{}，result:{}", id, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("根据id获取工单接口成功，id:{},result:{}", id, result);
            return result.getData();
        } catch (Exception e) {
            log.error("根据id获取工单接口异常，id:{},error:{}", id, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<WorkOrderInfoRespDto> workOrderCenterRemoteApiPlus(List<Long> ids) {
        try {
            Result<List<WorkOrderInfoRespDto>> result = workOrderCenterRemoteApi.queryWorkOrderByIds(ids);
            if (!result.getSuccess()) {
                log.error("根据ids获取工单列表接口异常，ids:{}", ids);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("根据ids获取工单列表接口成功，ids:{},result:{}", ids, result);
            return result.getData();
        } catch (Exception e) {
            log.error("根据ids获取工单列表接口异常，ids:{},error:{}", ids, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    /**
     * 同步中台的待办状态
     *
     * @author liuqiuyi
     * @date 2025/5/10 17:21
     */
    public void syncTaskState(SyncTaskStateRequest syncTaskStateRequest) {
        log.info("同步中台待办状态，请求参数为：{}", JSONUtil.toJsonStr(syncTaskStateRequest));
        try {
            Result<Void> voidResult = workOrderCenterRemoteApi.syncTaskState(syncTaskStateRequest);
            if (Objects.isNull(voidResult) || !voidResult.getSuccess()) {
                log.error("同步中台待办状态,远程接口返回失败，返回值为:{}", JSONUtil.toJsonStr(voidResult));
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("同步中台待办状态出现错误，请求参数为：{}", JSONUtil.toJsonStr(syncTaskStateRequest), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
