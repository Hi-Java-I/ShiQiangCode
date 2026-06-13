package com.drstrong.health.assistant.performance.role.impl;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.feign.pro.RecomFeignPlus;
import com.drstrong.health.assistant.performance.role.BasePerformanceRole;
import com.drstrong.health.common.dto.recommend.MedicationRequireDTO;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import com.drstrong.health.common.request.WorkOrderPerformanceRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Component
@Slf4j
public class NewMedicationRequirePerformanceRole  extends BasePerformanceRole {

    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Override
    public boolean reachGoal(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        List<MedicationRequireDTO> requireDTOS = recomFeignPlus.selectMedicationRequireDTOByWorkOrderPerformanceRequest(buildWorkOrderPerformanceRequest(workCompleteMsg,info));
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(requireDTOS)) {
            log.info("工单{}：存在新增续方dr_medication_require :{}",workCompleteMsg.getId(), JSONObject.toJSONString(requireDTOS));
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    private static WorkOrderPerformanceRequest buildWorkOrderPerformanceRequest(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info){
        WorkOrderPerformanceRequest request = new WorkOrderPerformanceRequest();
        request.setUcDoctorId(info.getUcDoctorId());
        request.setUcPatientId(info.getUcPatientId());
        request.setTimeFrom(LocalDateTimeUtil.of(workCompleteMsg.getDealTime()));
        request.setTimeTo(LocalDateTimeUtil.of(workCompleteMsg.getCompleteTime()));
        return request;
    }

}
