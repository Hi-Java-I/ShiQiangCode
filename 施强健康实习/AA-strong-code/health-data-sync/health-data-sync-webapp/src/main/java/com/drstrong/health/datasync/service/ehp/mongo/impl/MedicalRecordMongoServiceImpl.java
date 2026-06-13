package com.drstrong.health.datasync.service.ehp.mongo.impl;

import com.drstrong.health.datasync.constants.constant.HaiNanDataConstant;
import com.drstrong.health.datasync.model.ehp.mongo.MedicalRecord;
import com.drstrong.health.datasync.service.ehp.mongo.MedicalRecordMongoService;
import com.drstrong.health.datasync.utils.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class MedicalRecordMongoServiceImpl implements MedicalRecordMongoService {

    @Autowired
    @Qualifier(HaiNanDataConstant.MongoDBTemplateConstant.MONGO_EMR_TEMPLATE)
    private MongoTemplate mongoTemplate;

    @Override
    public List<MedicalRecord> queryMedicalRecordByDoctorIdAndPatientId(Long ucDoctorId, Long ucPatientId, Date startTime, Date endTime) {
        List<MedicalRecord> medicalRecords = mongoTemplate.find(Query.query(
                Criteria.where("ucDoctorId").is(ucDoctorId)
                        .and("ucPatientId").is(ucPatientId)
                        .and("caseType").is(4)
                        .and("createAt").gte(startTime).lte(endTime)
        ), MedicalRecord.class);
        return medicalRecords;
    }

    @Override
    public List<MedicalRecord> queryMedicalRecordByUcDoctorIds(List<Long> ucDoctorIds, Date startTime) {
        List<MedicalRecord> medicalRecords = mongoTemplate.find(Query.query(
                Criteria.where("ucDoctorId").in(ucDoctorIds).and("caseType").is(4).and("createAt").gte(startTime)), MedicalRecord.class);
        return medicalRecords;
    }
}
