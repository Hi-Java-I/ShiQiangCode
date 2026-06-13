package com.drstrong.health.user.service.mongo.ehpemr;

import java.util.Map;

/**
 * @author Mars
 * @description 病历记录 Service
 * @createDate 2021/9/14 15:11
 */
public interface IMedicalRecordService {

    void initMedicalRecordData(Map<Long, Long> doctorIdAndUcDoctorIdMap, Map<Long, Long> patientIdAndUcPatientIdMap);
}
