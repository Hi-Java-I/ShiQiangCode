package com.drstrong.health.datasync.service.ehp.mongo;

import com.drstrong.health.datasync.model.ehp.mongo.MedicalRecord;

import java.util.Date;
import java.util.List;

public interface MedicalRecordMongoService {

    /**
     * 查询医患问诊时间内的病历
     * @param ucDoctorId
     * @param ucPatientId
     * @param startTime
     * @param endTime
     * @return
     */
    List<MedicalRecord> queryMedicalRecordByDoctorIdAndPatientId(Long ucDoctorId, Long ucPatientId, Date startTime, Date endTime);

    /**
     * 查询海南医生病历
     * @param ucDoctorIds
     */
    List<MedicalRecord> queryMedicalRecordByUcDoctorIds(List<Long> ucDoctorIds, Date startTime);
}
