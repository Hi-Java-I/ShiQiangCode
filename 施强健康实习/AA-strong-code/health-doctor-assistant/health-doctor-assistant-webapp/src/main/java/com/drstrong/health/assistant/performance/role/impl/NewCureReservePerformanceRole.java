package com.drstrong.health.assistant.performance.role.impl;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.feign.ICureFeignClient;
import com.drstrong.health.assistant.performance.role.BasePerformanceRole;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class NewCureReservePerformanceRole  extends BasePerformanceRole {

    @Resource
    private ICureFeignClient cureFeignClient;

    @Override
    public boolean reachGoal(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        Result<Integer> cureReserveResult = cureFeignClient.selectCureReserveCountByDateAndIdAndCreatTime(info.getUcPatientId()
                , LocalDateTimeUtil.of(workCompleteMsg.getDealTime())
                , LocalDateTimeUtil.of(workCompleteMsg.getCompleteTime()));
        if (cureReserveResult.getData() != null && cureReserveResult.getData() > 0) {
            log.info("工单{}：存在新增预约 cure_reserve_information",workCompleteMsg.getId());
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }
}
