package com.drstrong.health.assistant.performance.workorder.impl;

import cn.hutool.core.lang.Assert;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.query.WorkOrderInfoQueryReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.drstrong.health.assistant.entity.WorkPoint;
import com.drstrong.health.assistant.model.request.schedule.AddPointsByRecommendRequest;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.assistant.performance.workorder.BaseAbsWorkOrderPerformance;
import com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext;
import com.drstrong.health.common.enums.WorkOrderStateTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

@Slf4j
@Component
public class RecommendPerformanceImpl extends BaseAbsWorkOrderPerformance {
    @Resource
    private WorkOrderEventParent workOrderEventParent;

    @Override
    public Boolean isEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return Boolean.FALSE;
    }

    @Override
    public Integer getWorkOrderPoints(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return 0;
    }

    @Override
    public void addByRecommend(AddPointsByRecommendRequest request) {
        Assert.isTrue( Objects.nonNull(request)
                && Objects.nonNull(request.getUcDoctorAssistantId())
                && Objects.nonNull(request.getUcPatientId()), () -> new BusinessException("参数错误"));
        DaDoctorAssistantVO daDoctorAssistantVO = workOrderEventParent.getDoctorAssistantInfo(request.getUcDoctorAssistantId());
        Assert.isTrue(daDoctorAssistantVO!=null,()->new BusinessException("获取医生助手信息失败"));
        WorkOrderInfoQueryReq queryWorkOrderReq = new WorkOrderInfoQueryReq();
        queryWorkOrderReq.setBelongUserErpSn(daDoctorAssistantVO.getErpId());
        queryWorkOrderReq.setUcPatientId(request.getUcPatientId());
        queryWorkOrderReq.setStateList(Lists.newArrayList(WorkOrderStateTypeEnum.DOING.getCode()));
        queryWorkOrderReq.setType(WorkOrderType.DA_FOLLOW.getCode());
        List<WorkOrderInfoRespDto> workOrderInfoRespDtos;
        try {
            cn.strong.common.base.Result<List<WorkOrderInfoRespDto>> response = workOrderCenterFeignClient.queryWorkOrder(queryWorkOrderReq);
            workOrderInfoRespDtos = response.getData();
        } catch (Exception e) {
            throw new BusinessException("获取工单失败");
        }
        if (CollectionUtils.isEmpty(workOrderInfoRespDtos)) return;
        WorkOrderInfoRespDto workOrderInfoRespDto = workOrderInfoRespDtos.get(0);
        // 4、插入工单积分表
        WorkPoint workPoint = WorkPoint.builder()
                .ucDoctorAssistantId(request.getUcDoctorAssistantId())
                .workOrderId(workOrderInfoRespDto.getId())
                .pointsNum(workOrderPointsNum.firstRecomOfflineNum)
                .build();
        workPointService.save(workPoint);
        log.info("新增工单积分数据(首次线下处方) workPoint:{}", workPoint);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        WorkOrderPerformanceContext.register(WorkOrderPerformanceContext.RECOMMEND_IMPL, this);
    }
}
