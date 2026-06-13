package com.drstrong.health.assistant.performance.workorder;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.common.base.Result;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.query.WorkOrderInfoQueryReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.model.response.PerformanceResponse;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

@Component("backWorkOrderPerformance")
@Slf4j
public  class BackWorkOrderPerformance extends BaseAbsWorkOrderPerformance{

    public List<PerformanceResponse> backChangeEffectiveAndPoints(WorkOrderInfoQueryReq request, Integer isUpdateEffective, Integer isUpdatePoints) {
        List<PerformanceResponse> performanceResponseList = new ArrayList<>();
        List<WorkOrderInfoRespDto> workOrderInfoRespDtos = getWorkOrderInfoRespDtos(request);
        if (CollectionUtils.isEmpty(workOrderInfoRespDtos)) return performanceResponseList;
        List<WorkCompleteMsg> workCompleteMsgList = new ArrayList<>();
        Map<String, Long> erpUcIdMap = getDoctorAssistantUcUserIdMapByErpList(workOrderInfoRespDtos);
        // 构建完成工单处理事件
        for (WorkOrderInfoRespDto i : workOrderInfoRespDtos) {
            WorkCompleteMsg message = getWorkCompleteMsg(erpUcIdMap, i);
            if (message == null) continue;
            workCompleteMsgList.add(message);
        }

        for (WorkCompleteMsg message : workCompleteMsgList) {
            try {
                log.info("开始修数据 message:{}", message);
                BaseAbsWorkOrderPerformance manage = WorkOrderPerformanceContext.getStrategy(message.getBusinessType());
                if (manage == null) continue;
                HealthExtraInfo info = JSON.parseObject(message.getExtraInfo(), HealthExtraInfo.class);
                postWorkCompleteMsg(message,info);
                Boolean isEffectiveWork = manage.isEffectiveWork(message, info);
                Integer point = manage.getWorkOrderPoints(message, info);
                if (Objects.equals(isUpdateEffective, 1)) {
                    effectiveWorkService.updateEffectiveWork(message, info, isEffectiveWork);
                }
                if (Objects.equals(isUpdatePoints, 1)) {
                    workPointService.updatePointsWithUpdateEffectiveWork(message, info, isEffectiveWork, point);
                }
                // 构建返回数据
                PerformanceResponse performanceResponse = new PerformanceResponse();
                performanceResponse.setWorkOrderId(message.getId());
                performanceResponse.setEffective(Boolean.TRUE.equals(isEffectiveWork) ? 1 : 0);
                performanceResponse.setPoints(point);
                performanceResponseList.add(performanceResponse);
            }catch (Exception e){
                e.printStackTrace();
                log.error("修复数据失败 id:{}",message.getId());
            }
        }
        return performanceResponseList;
    }

    /**
     * 查询中台工单
     */
    private List<WorkOrderInfoRespDto> getWorkOrderInfoRespDtos(WorkOrderInfoQueryReq request) {
        request.setStateList(Collections.singletonList(200));
        log.info("健康管绩效有效判定后门接口 request:{}", request);
        Result<List<WorkOrderInfoRespDto>> response = workOrderCenterFeignClient.queryWorkOrder(request);
        List<WorkOrderInfoRespDto> workOrderInfoRespDtos = response.getData();
        log.info("健康管绩效有效判定后门接口-查询结果 workOrderInfoRespDtos:{}", workOrderInfoRespDtos);
        return workOrderInfoRespDtos;
    }

    /**
     * 构建绩效msg
     */
    private static WorkCompleteMsg getWorkCompleteMsg(Map<String, Long> erpUcIdMap, WorkOrderInfoRespDto i) {
        WorkCompleteMsg message = BeanUtil.copyProperties(i, WorkCompleteMsg.class);
        message.setStartTime(DateUtils.localDateTimeToDate(i.getStartTime()));
        message.setTimeoutTime(DateUtils.localDateTimeToDate(i.getTimeoutTime()));
        message.setDealTime(DateUtils.localDateTimeToDate(i.getDealTime()));
        message.setCreatedOn(DateUtils.localDateTimeToDate(i.getCreatedOn()));
        message.setModifiedOn(DateUtils.localDateTimeToDate(i.getModifiedOn()));
        // 赋值完成时间为当前时间
        message.setCompleteTime(DateUtils.localDateTimeToDate(i.getCompleteTime()));
        Object erpSn = JSONUtil.getByPath(JSONUtil.parse(i.getExtraInfo()), "erpSn");
        if (Objects.isNull(erpSn)) {
            log.error("获取医生助手ucId失败 :{}", i);
            return null;
        }
        // 赋值完成医生助手UCID
        message.setUcCompleteDoctorAssistantId(erpUcIdMap.get(String.valueOf(erpSn)));
        return message;
    }

    /**
     * 获取健管信息
     */
    private Map<String, Long> getDoctorAssistantUcUserIdMapByErpList(List<WorkOrderInfoRespDto> workOrderInfoRespDtos) {
        List<String> erpSnSet = workOrderInfoRespDtos.stream().map(i -> {
            Object ucUserIdObj = JSONUtil.getByPath(JSONUtil.parse(i.getExtraInfo()), "erpSn");
            return Objects.isNull(ucUserIdObj) ? null : (String) ucUserIdObj;
        }).filter(i -> !StringUtils.isBlank(i)).collect(Collectors.toList());
        log.info("健康管绩效有效判定后门接口-erpSnSet:{}", erpSnSet);
        List<DaDoctorAssistantVO> daDoctorAssistantVOList = workOrderEventParent.selectByErpIdList(erpSnSet);
        return daDoctorAssistantVOList.stream().collect(Collectors.toMap(DaDoctorAssistantVO::getErpId, DaDoctorAssistantVO::getUcUserId));
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        WorkOrderPerformanceContext.register("backWorkOrderPerformance", this);
    }

    @Override
    public Boolean isEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return null;
    }

    @Override
    public Integer getWorkOrderPoints(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return null;
    }
}
