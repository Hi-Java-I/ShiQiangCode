package com.drstrong.health.assistant.performance.role.impl;

import cn.hutool.core.collection.CollUtil;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.feign.pro.RecomFeignPlus;
import com.drstrong.health.assistant.performance.role.BasePerformanceRole;
import com.drstrong.health.common.dto.recommend.PrescriptionEffectivenessDTO;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import com.drstrong.health.common.request.PrescriptionEffectivenessRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;


/**
 * 判定处方
 */
@Component
@Slf4j
public class PrescriptionEffectivenessPerformanceRole extends BasePerformanceRole {

    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Override
    public boolean reachGoal(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        PrescriptionEffectivenessRequest request = new PrescriptionEffectivenessRequest();
        request.setRecommendSerialNumber(info.getSerialNumber());
        request.setFinalResultList(PrescriptionEffectivenessRequest.HAVE_FINAL_RESULT_LIST);
        List<PrescriptionEffectivenessDTO> list = recomFeignPlus.selectPrescriptionEffectivenessDTOByPrescriptionEffectivenessRequest(request);
        return CollUtil.isNotEmpty(list);
    }

}
