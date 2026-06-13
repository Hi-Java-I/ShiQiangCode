package com.drstrong.health.assistant.performance.role.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.feign.pro.RecomFeignPlus;
import com.drstrong.health.assistant.performance.role.BasePerformanceRole;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * 新的已购处方
 */
@Component
@Slf4j
public class RecommendNewAndBuyPerformanceRole  extends BasePerformanceRole {
    @Resource
    private RecomFeignPlus recomFeignPlus;
    @Override
    public boolean reachGoal(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        List<MedicationRecommendDTO> recomVOList = recomFeignPlus.getRecomDTOByUcDoctorIdAndUcPatientIdAndTime(info.getUcDoctorId(),info.getUcPatientId(), LocalDateTimeUtil.of(workCompleteMsg.getDealTime()),LocalDateTimeUtil.of(workCompleteMsg.getCompleteTime()));
        super.saveLog(workCompleteMsg,info,recomVOList);
        return CollectionUtil.isNotEmpty(recomVOList.stream()
                .filter(i->MedicationRecommendDTO.STATUS_BUY_SET.contains(i.getStatus()) && !Objects.equals(MedicationRecommendDTO.REFUND_STATUS_ALL,i.getRefundStatus()))
                .collect(Collectors.toList())
        );
    }
}
