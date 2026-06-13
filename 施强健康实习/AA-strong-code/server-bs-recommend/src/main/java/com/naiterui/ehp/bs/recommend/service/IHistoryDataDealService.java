package com.naiterui.ehp.bs.recommend.service;

import com.drstrong.health.common.mq.MedicationPlanMqMsg;
import com.naiterui.ehp.bp.domain.medicationPlan.PatientMedicationSchedule;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author liping
 * @since 2023/7/4
 */
public interface IHistoryDataDealService {

    /**
     * 签收生成用药计划
     * @param medicationPlanMqMsg
     */
    void signForGenerateMedicationPlan(MedicationPlanMqMsg medicationPlanMqMsg);

    List<PatientMedicationSchedule> selectByTime(LocalDateTime timeFrom, LocalDateTime timeTo);

    /**
     * 脏数据处理
     * @param schedule
     */
    void changeBdReminder(PatientMedicationSchedule schedule);

    /**
     * 新增线下病历生成用药计划
     * @param medicationPlanMqMsg
     */
    void addOfflineCaseGenerateMedicationPlan(MedicationPlanMqMsg medicationPlanMqMsg);


    /**
     * 修复日程数据
     */
    void changeBdReminder(LocalDateTime timeFrom , LocalDateTime timeTo);

}
