package com.drstrong.health.assistant.performance.role.impl;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.feign.pro.CureFeignPlus;
import com.drstrong.health.assistant.performance.role.BasePerformanceRole;
import com.drstrong.health.common.constant.CureReserveConstant;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import com.drstrong.health.common.request.cure.CureReserveOrderNewRequest;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Arrays;

/**
 * 复诊跟踪
 */
@Component
@Slf4j
public class FollowUpTrackPerformanceRole extends BasePerformanceRole {

    @Resource
    private CureFeignPlus cureFeignPlus;

    @Override
    public boolean reachGoal(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return daHandled(workCompleteMsg, info) || newReserve(workCompleteMsg, info);

    }

    private boolean daHandled(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        Long cureReserveId = info.getCureReserveId();
        CureReserveInfoResponse response = cureFeignPlus.baseDetail(cureReserveId);
        // 状态为已完成时  返回true
        if (response.getReserveState().equals(CureReserveConstant.RESERVE_STATE_CONSULTED)) {
            log.info("【健管绩效】-【复诊跟踪】-原预约单处理判断 状态为已完成 返回true :workCompleteMsgId={}, HealthExtraInfo={}, result={}", workCompleteMsg, info, response);
            return Boolean.TRUE;
        }
        // 状态为待就诊时 且是健管协助同意 返回true
        if (response.getReserveState().equals(CureReserveConstant.RESERVE_STATE_TO_CONSULT)
                && CureReserveConstant.CONFIRM_TYPE_HELP_AGREE.equals(response.getDoctorConfirmType())
                && CureReserveConstant.CONFIRM_TYPE_HELP_AGREE.equals(response.getPatientConfirmType())) {
            log.info("【健管绩效】-【复诊跟踪】-原预约单处理判断 状态为待就诊时 且是健管协助同意 返回true :workCompleteMsgId={}, HealthExtraInfo={}, result={}", workCompleteMsg, info, response);

            return Boolean.TRUE;
        }
        log.info("【健管绩效】-【复诊跟踪】-原预约单处理判断 返回false :workCompleteMsgId={}, HealthExtraInfo={}, result={}", workCompleteMsg, info, response);
        return Boolean.FALSE;
    }


    private boolean newReserve(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        // 查询医患及工单处理期间创建的待就诊或者已完成的复诊预约单  存在则true
        CureReserveOrderNewRequest request = new CureReserveOrderNewRequest()
                .setUcDoctorId(info.getUcDoctorId()).setUcPatientId(info.getUcPatientId())
                .setCreatedAtFrom(workCompleteMsg.getDealTime()).setCreatedAtTo(workCompleteMsg.getCompleteTime())
                .setReserveStateList(Arrays.asList(CureReserveConstant.RESERVE_STATE_TO_CONSULT, CureReserveConstant.RESERVE_STATE_CONSULTED))
                .setPage(CureReserveOrderNewRequest.DEFAULT_PAGE).setPageSize(CureReserveOrderNewRequest.DEFAULT_PAGE);

        PageResult<CureReserveInfoResponse> result = cureFeignPlus.reserveList(request);
        if (result != null && result.getTotalCount() > 0) {
            log.info("【健管绩效】-【复诊跟踪】-存在新增待就诊复诊预约单 状态为待就诊或已完成 返回true :workCompleteMsgId={}, HealthExtraInfo={}, result={}", workCompleteMsg, info, result);
            return Boolean.TRUE;
        }
        log.info("【健管绩效】-【复诊跟踪】-不存在新增待就诊复诊预约单 状态为待就诊或已完成 返回false :workCompleteMsgId={}, HealthExtraInfo={}, result={}", workCompleteMsg, info, result);
        return Boolean.FALSE;
    }

}
