package com.drstrong.health.assistant.feign.pro;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.common.base.Page;
import cn.strong.common.base.Result;
import cn.strong.letao.work.order.constants.TenantIdEnum;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.model.request.invalid.BizInvalidReq;
import cn.strong.letao.work.order.model.request.order.BatchBizSuspendReq;
import cn.strong.letao.work.order.model.request.order.BizSuspendReq;
import cn.strong.letao.work.order.model.request.order.BizUpdateReq;
import cn.strong.letao.work.order.model.request.query.*;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderProcessingLogRespDto;
import cn.strong.letao.work.order.model.response.workorder.*;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.feign.IWorkOrderCenterFeignClient;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
public class WorkOrderCenterFeignPlus {

    @Resource
    private IWorkOrderCenterFeignClient workOrderCenterFeignClient;

    @Value(value = "${pg.queryandexport.switch:false}")
    private boolean pgQueryAndExportSwitch;

    public List<WorkOrderInfoRespDto> queryWorkOrderByIds(List<Long> ids) {
        try {
            Result<List<WorkOrderInfoRespDto>> result = workOrderCenterFeignClient.queryWorkOrderByIds(ids);
            if (result != null && Objects.equals(result.getCode(), 200) && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[工单 服务调用异常:queryWorkOrderByIds]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<WorkOrderProcessResp> queryWorkOrderProcess(QueryWorkOrderProcessReq queryReq) {
        try {
            log.info("invoke queryWorkOrderProcess queryReq:{}", JSONObject.toJSONString(queryReq));
            Result<List<WorkOrderProcessResp>> result = workOrderCenterFeignClient.queryWorkOrderProcess(queryReq);
            if (result != null && Objects.equals(result.getCode(), 200) && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[工单 服务调用异常:queryWorkOrderByIds]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<GroupPendingNumRespDto> getGroupPendingNum(List<Long> ids) {
        try {
            GroupPendingNumQueryReq request = new GroupPendingNumQueryReq();
            request.setTenantId(TenantIdEnum.STRONG_HEALTH.getCode());
            request.setType(WorkOrderType.DA_FOLLOW.getCode());
            request.setBelongUserIds(ids);
            log.info("调用中台接口getGroupPendingNum入参为：{}", request);
            Result<List<GroupPendingNumRespDto>> result = workOrderCenterFeignClient.getGroupPendingNum(request);
            log.info("调用中台接口getGroupPendingNum出参为：{}", result);
            if (result != null && Objects.equals(result.getCode(), 200) && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[中台工单服务调用异常：getGroupPendingNum]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<GroupToBeAllocateNumRespDto> getGroupToBeAllocateNum(List<Integer> businessTypes) {
        try {
            GroupToBeAllocateNumQueryReq request = new GroupToBeAllocateNumQueryReq();
            request.setTenantId(TenantIdEnum.STRONG_HEALTH.getCode());
            request.setType(WorkOrderType.DA_FOLLOW.getCode());
            request.setBusinessTypes(businessTypes);
            log.info("调用中台接口getGroupToBeAllocateNum入参为：{}", request);
            Result<List<GroupToBeAllocateNumRespDto>> result = workOrderCenterFeignClient.getGroupToBeAllocateNum(request);
            log.info("调用中台接口getGroupToBeAllocateNum出参为：{}", result);
            if (result != null && Objects.equals(result.getCode(), 200) && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[中台工单服务调用异常：getGroupToBeAllocateNum]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<WorkOrderInfoResp> queryList(QueryWorkOrderListReq request) {
        try {
            request.setTenantId(TenantIdEnum.STRONG_HEALTH.getCode());
            request.setType(WorkOrderType.DA_FOLLOW.getCode());
            log.info("查询工单的参数为：{}", JSONUtil.toJsonStr(request));
            Result<List<WorkOrderInfoResp>> result = workOrderCenterFeignClient.queryList(request);
            if (result != null && Objects.equals(result.getCode(), 200) && CollectionUtils.isNotEmpty(result.getData())) {
                List<WorkOrderInfoResp> workOrderInfoRespList = result.getData();
                List<Long> workOrderIds = workOrderInfoRespList.stream().map(WorkOrderInfoResp::getId).collect(Collectors.toList());
                log.info("本次查询到的工单为：{}", JSONUtil.toJsonStr(workOrderIds));
                return workOrderInfoRespList;
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[中台工单服务调用异常：queryList]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<WorkOrderInfoResp> queryWorkOrderList(QueryWorkOrderListReq request) {
        try {
            request.setTenantId(TenantIdEnum.STRONG_HEALTH.getCode());
            log.info("调用中台接口 queryWorkOrderList 入参为：{}", request);
            Result<List<WorkOrderInfoResp>> result = workOrderCenterFeignClient.queryList(request);
            if (result != null && Objects.equals(result.getCode(), 200) && CollectionUtils.isNotEmpty(result.getData())) {
                List<Long> selectWorkOrderIds = result.getData().stream().map(WorkOrderInfoResp::getId).collect(Collectors.toList());
                log.info("调用中台接口 queryWorkOrderList 查询结果 selectWorkOrderIds.size={}, selectWorkOrderIds={}", selectWorkOrderIds.size(), selectWorkOrderIds);
                return result.getData();
            } else {
                log.info("调用中台接口 queryWorkOrderList 查询结果为空 result={}, request={}", result, request);
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[中台工单服务调用异常：queryWorkOrderList, request={}]", request, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public WorkOrderInfoResp queryById(Long workOrderId) {
        QueryWorkOrderListReq request = new QueryWorkOrderListReq();
        Set<Long> set = new HashSet<>();
        set.add(workOrderId);
        request.setIds(set);
        List<WorkOrderInfoResp> list = queryList(request);
        if (CollUtil.isNotEmpty(list)) {
            return list.get(0);
        } else {
            return null;
        }
    }

    public List<WorkOrderInfoRespDto> queryWorkOrder(WorkOrderInfoQueryReq request) {
        try {
            log.info("调用中台接口queryWorkOrder入参为：{}", request);  // 16:45:03.300	traceId
            Result<List<WorkOrderInfoRespDto>> result = workOrderCenterFeignClient.queryWorkOrder(request);
            log.info("调用中台接口queryWorkOrder出参为：{}", result);  // 16:45:03.417
            if (result != null && Objects.equals(result.getCode(), 200) && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[中台工单服务调用异常：queryList]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Page<WorkOrderInfoResp> queryPage(QueryWorkOrderPageReq request) {
        try {
            request.setTenantId(TenantIdEnum.STRONG_HEALTH.getCode());
            request.setType(WorkOrderType.DA_FOLLOW.getCode());
            log.info("调用中台接口queryPage入参为：{}", request);
            Result<Page<WorkOrderInfoResp>> result = workOrderCenterFeignClient.queryPage(request);
            log.info("调用中台接口queryPage出参为：{}", result);
            if (result != null && Objects.equals(result.getCode(), 200) && CollectionUtils.isNotEmpty(result.getData().getDataList())) {
                return result.getData();
            } else {
                return new Page<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[中台工单服务调用异常：queryPage]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public WorkOrderInfoRespDto queryWorkOrderById(Long workOrderId) {
        try {
            log.info("调用中台接口queryWorkOrderById入参为：{}", workOrderId);
            Result<WorkOrderInfoRespDto> result = workOrderCenterFeignClient.queryWorkOrderById(workOrderId);
            log.info("调用中台接口queryWorkOrderById出参为：{}", result);
            if (result != null && Objects.equals(result.getCode(), 200)) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[中台工单服务调用异常：queryWorkOrderById]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<WorkOrderInfoResp> getRelationWorkOrder(Long workOrderId) {
        try {
            log.info("调用中台接口getRelationWorkOrder入参为：{}", workOrderId);
            Result<List<WorkOrderInfoResp>> result = workOrderCenterFeignClient.getRelationWorkOrder(workOrderId);
            log.info("调用中台接口getRelationWorkOrder出参为：{}", result);
            if (result != null && Objects.equals(result.getCode(), 200)) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[中台工单服务调用异常：getRelationWorkOrder]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<String> queryErpSnsByAllocateTag(Integer allocateTag){
        try {
            log.info("调用中台接口queryErpSnsByAllocateTag入参为：{}", allocateTag);
            Result<List<String>> result = workOrderCenterFeignClient.queryErpSnsByAllocateTag(TenantIdEnum.STRONG_HEALTH.getCode(), allocateTag);
            log.info("调用中台接口queryErpSnsByAllocateTag出参为：{}", result);
            if (result != null && Objects.equals(result.getCode(), 200)) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[中台工单服务调用异常：queryErpSnsByAllocateTag]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Boolean hasWorkOrder(HasWorkOrderQueryReq req){
        try {
            log.info("调用中台接口hasWorkOrder入参为：{}", req);
            Result<Boolean> result = workOrderCenterFeignClient.hasWorkOrder(req);
            log.info("调用中台接口hasWorkOrder出参为：{}", result);
            if (result != null && Objects.equals(result.getCode(), 200)) {
                return result.getData();
            } else {
                return Boolean.TRUE;
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[中台工单服务调用异常：hasWorkOrder]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public void workOrderBizUpdateEvent(BizUpdateReq req){
        try {
            log.info("调用中台接口workOrderBizUpdateEvent入参为：{}", req);
            workOrderCenterFeignClient.workOrderBizUpdateEvent(req);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[中台工单服务调用异常：workOrderBizUpdateEvent]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public void workOrderBizSuspendEvent(BizSuspendReq req){
        try {
            log.info("工单挂起 调用中台接口bizSuspendEvent入参为：{}", req);
            workOrderCenterFeignClient.workOrderBizSuspendEvent(req);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[中台工单服务调用异常：bizSuspendEvent]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public void batchWorkOrderBizSuspendEvent(BatchBizSuspendReq req){
        try {
            log.info("批量工单挂起 调用中台接口batchBizSuspendEvent入参为：{}", req);
            workOrderCenterFeignClient.batchWorkOrderBizSuspendEvent(req);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[中台工单服务调用异常：batchBizSuspendEvent]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Long queryWorkOrderCount(QueryWorkOrderListReq req){
        try {
            log.info("工单挂起 调用中台接口queryWorkOrderCount入参为：{}", req);
            Result<Long> result = workOrderCenterFeignClient.queryWorkOrderCount(req);
            if (result != null && Objects.equals(result.getCode(), 200)) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("[中台工单服务调用异常：queryWorkOrderCount]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<Long> queryIdList(QueryWorkOrderListReq req){
        try {
            log.info("工单挂起 调用中台接口queryIdList入参为：{}", req);
            Result<List<Long>> result = workOrderCenterFeignClient.queryIdList(req);
            if (result != null && Objects.equals(result.getCode(), 200)) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[中台工单服务调用异常：queryIdList]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<Long> queryPostGreIdList(QueryWorkOrderListReq req){
        try {
            log.info("工单挂起 调用中台接口queryPostGreIdList入参为：{}", req);
            Result<List<Long>> result = workOrderCenterFeignClient.queryPostGreIdList(req);
            if (result != null && Objects.equals(result.getCode(), 200)) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[中台工单服务调用异常：queryPostGreIdList]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }


    public List<WorkOrderProcessingLogRespDto> queryWorkOrderProcessById(Long workOrderId) {
        return queryWorkOrderProcessById(workOrderId, false);
    }

    public List<WorkOrderProcessingLogRespDto> queryWorkOrderProcessById(Long workOrderId, Boolean hasAllLog){
        try {
            log.info("调用中台接口queryWorkOrderProcessById入参为：{}", workOrderId);
            Result<List<WorkOrderProcessingLogRespDto>> result = workOrderCenterFeignClient.queryWorkOrderProcessById(workOrderId, hasAllLog);
            log.info("调用中台接口queryWorkOrderProcessById出参为：{}", result);
            if (result != null && Objects.equals(result.getCode(), 200)) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[中台工单服务调用异常：queryWorkOrderProcessById]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<BizInvalidResp> invalidWorkOrderEvent(BizInvalidReq bizInvalidReq){
        try {
            log.info("调用中台接口invalidWorkOrderEvent 工单失效事件V2 入参为：{}", bizInvalidReq);
            Result<List<BizInvalidResp>> result = workOrderCenterFeignClient.invalidWorkOrderEvent(bizInvalidReq);
            log.info("调用中台接口 invalidWorkOrderEvent  commonInvalidWorkOrder 工单失效事件V2 出参为：{}", result);
            if (result != null && Objects.equals(result.getCode(), 200)) {
                List<Long> invalidSuccessWorkOrderIds = result.getData().stream().map(BizInvalidResp::getWorkOrderId).collect(Collectors.toList());
                log.info("commonInvalidWorkOrder invalidWorkOrderEvent 工单失效事件V2 处理结果, invalidSuccessWorkOrderSize={}, invalidSuccessWorkOrderIds={}", invalidSuccessWorkOrderIds.size(), invalidSuccessWorkOrderIds);
                return result.getData();
            } else {
                log.info("commonInvalidWorkOrder invalidWorkOrderEvent 工单失效事件V2 处理结果, invalidSuccessWorkOrderSize=0");
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[中台工单服务调用异常：invalidWorkOrderEvent]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<WorkOrderInfoRespDto> queryWorkOrderId(WorkOrderInfoQueryReq workOrderInfoQueryReq){
        try {
            log.info("调用中台接口queryWorkOrderId 获取工单ID入参为：{}", workOrderInfoQueryReq);
            Result<List<WorkOrderInfoRespDto>> result = workOrderCenterFeignClient.queryWorkOrderId(workOrderInfoQueryReq);
            log.info("调用中台接口 queryWorkOrderId  result获取工单ID出参为：{}", result);
            if (result != null && Objects.equals(result.getCode(), 200)) {
                return result.getData();
            } else {
                log.info("commonInvalidWorkOrder queryWorkOrderId获取工单ID处理结果, result=0");
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[中台工单服务调用异常：queryWorkOrderId]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

}
