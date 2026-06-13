package com.drstrong.health.assistant.performance.role.impl;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.feign.ICureFeignClient;
import com.drstrong.health.assistant.performance.role.BasePerformanceRole;
import com.drstrong.health.assistant.performance.role.IPerformanceRole;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Arrays;

/**
 * 预约单状态更新为待就诊/待开方/已完成/已取消
 */
@Component
@Slf4j
public class ReserveStatePerformanceRole extends BasePerformanceRole implements IPerformanceRole {

    @Resource
    private ICureFeignClient cureFeignClient;

    /**
     * 工单字段 orderNumber cure_reserve_information
     * ehp.cure_reserve_information.reserve_state
     * '预约状态 0：待确认 1：已完成  2：已取消 3：待就诊 4：待开方'
     */
    private Integer getReserveState(HealthExtraInfo info) {
        String reserveSn = info.getOrderNumber();
        log.info("【建管绩效】-【预约待接诊】-【有效工单判断】通过预约单号查询预约单状态 reserveSn:{}", reserveSn);
        Result<Integer> result = null;
        try {
            result = cureFeignClient.getReserveState(reserveSn);
        } catch (Exception e) {
            log.error("【建管绩效】-【预约待接诊】-【有效工单判断】通过预约单号查询预约单状态失败！！ reserveSn:{}", reserveSn);
            throw new BusinessException("通过预约单号查询预约单状态失败");
        }
        return result.getData();
    }

    @Override
    public boolean reachGoal(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return Arrays.asList(1,2,3,4).contains( getReserveState(info) );
    }
}
