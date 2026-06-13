package com.drstrong.health.user.service.mongo.ehp;

import java.util.Map;

/**
 * @author Mars
 * @description 随访记录 Service
 * @createDate 2021/9/14 15:11
 */
public interface IAssistRevisitService {

    void initAssistRevisitData(Map<Long, Long> doctorIdAndUcDoctorIdMap, Map<Long, Long> patientIdAndUcPatientIdMap);
}
