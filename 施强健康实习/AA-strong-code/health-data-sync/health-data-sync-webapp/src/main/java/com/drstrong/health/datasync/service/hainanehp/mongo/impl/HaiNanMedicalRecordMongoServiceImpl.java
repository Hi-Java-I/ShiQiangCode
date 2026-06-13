package com.drstrong.health.datasync.service.hainanehp.mongo.impl;

import com.drstrong.health.datasync.constants.constant.HaiNanDataConstant;
import com.drstrong.health.datasync.model.ehp.mongo.ChatRecord;
import com.drstrong.health.datasync.model.ehp.mongo.MedicalRecord;
import com.drstrong.health.datasync.service.hainanehp.mongo.HaiNanMedicalRecordMongoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class HaiNanMedicalRecordMongoServiceImpl implements HaiNanMedicalRecordMongoService {

    private static final String COLLECTION_EMR_MEDICAL_RECORD = "medical_record";

    @Autowired
    @Qualifier(HaiNanDataConstant.MongoDBTemplateConstant.HAI_NAN_MONGO_EMR_TEMPLATE)
    private MongoTemplate mongoTemplate;

    @Override
    public void saveOrUpdateMedicalRecord(List<MedicalRecord> medicalRecords) {
        for (MedicalRecord medicalRecord : medicalRecords) {
            mongoTemplate.save(medicalRecord, COLLECTION_EMR_MEDICAL_RECORD);
        }
    }
}
