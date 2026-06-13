package com.drstrong.health.datasync.service.hainanehp.mongo;


import com.drstrong.health.datasync.model.ehp.mongo.MedicalRecord;

import java.util.List;

public interface HaiNanMedicalRecordMongoService {

    void saveOrUpdateMedicalRecord(List<MedicalRecord> medicalRecords);
}
