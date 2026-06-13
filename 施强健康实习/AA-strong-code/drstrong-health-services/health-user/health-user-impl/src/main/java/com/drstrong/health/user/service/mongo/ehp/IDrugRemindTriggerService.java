package com.drstrong.health.user.service.mongo.ehp;

import java.util.Map;

/**
 * @author Mars
 * @description 用药提醒的定时任务 Service
 * @createDate 2021/9/14 15:11
 */
public interface IDrugRemindTriggerService {

    void initDrugRemindTriggerData(Map<Long, Long> doctorIdAndUcDoctorIdMap, Map<Long, Long> patientIdAndUcPatientIdMap);
}
