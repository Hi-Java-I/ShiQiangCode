package com.drstrong.health.user.service.mongo.ehpemr;

import java.util.Map;

/**
 * @author Mars
 * @description 患者病情 Service
 * @createDate 2021/9/14 15:11
 */
public interface IPatientDiseaseService {

    void initPatientDiseaseData(Map<Long, Long> doctorIdAndUcDoctorIdMap, Map<Long, Long> patientIdAndUcPatientIdMap);
}
