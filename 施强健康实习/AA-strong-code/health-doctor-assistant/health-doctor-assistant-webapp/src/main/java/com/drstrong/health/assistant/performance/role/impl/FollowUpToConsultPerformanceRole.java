//package com.drstrong.health.assistant.performance.role.impl;
//
//import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
//import com.drstrong.health.assistant.feign.pro.CureFeignPlus;
//import com.drstrong.health.assistant.performance.role.BasePerformanceRole;
//import com.drstrong.health.common.constant.CureReserveConstant;
//import com.drstrong.health.common.mq.WorkCompleteMsg;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Component;
//
//import javax.annotation.Resource;
//import java.util.Objects;
//
///**
// * 确认复诊日期；
// */
//@Component
//@Slf4j
//public class FollowUpToConsultPerformanceRole extends BasePerformanceRole {
//
//    @Resource
//    private CureFeignPlus cureFeignPlus;
//
//    private Integer getReserveState(HealthExtraInfo info) {
//        Long cureReserveId = info.getCureReserveId();
//        log.info("【健管绩效】-【复诊日期不同意】-【有效工单判断】通过预约单id查询预约单状态 :{}", cureReserveId);
//        return cureFeignPlus.getReserveStateById(cureReserveId);
//    }
//
//    @Override
//    public boolean reachGoal(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
//        return Objects.equals(getReserveState(info), CureReserveConstant.RESERVE_STATE_TO_CONSULT);
//    }
//
//}
