package com.drstrong.health.user.service.mongo.ehpemr.impl;

import com.drstrong.health.user.dao.mongo.ehpemr.MedicalRecordDao;
import com.drstrong.health.user.entity.mongo.ehpemr.MedicalRecord;
import com.drstrong.health.user.service.mongo.ehpemr.IMedicalRecordService;
import com.mongodb.client.result.UpdateResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author Mars
 * @description 病历记录 服务实现
 * @createDate 2021/9/14 15:11
 */
@Service
@Slf4j
public class MedicalRecordServiceImpl implements IMedicalRecordService {

    @Autowired
    private MedicalRecordDao medicalRecordDao;

    @Autowired
    @Qualifier("ehpEmrMongoTemplate")
    private MongoTemplate mongoTemplate;

    @Override
    public void initMedicalRecordData(Map<Long, Long> doctorIdAndUcDoctorIdMap, Map<Long, Long> patientIdAndUcPatientIdMap) {
        final Sort sort = Sort.by("id");
        int page = 0;
        final int size = 5000;

        while (true) {
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<MedicalRecord> medicalRecords = medicalRecordDao.findAll(pageable);
            List<MedicalRecord> content = medicalRecords.getContent();
            if (CollectionUtils.isEmpty(content)) {
                break;
            }

            for (MedicalRecord medicalRecord : content) {
                Long ucDoctorId = null;
                if (Objects.nonNull(medicalRecord.getDoctorId())) {
                    ucDoctorId = doctorIdAndUcDoctorIdMap.get(medicalRecord.getDoctorId());
                }
                Long ucPatientId = null;
                if (Objects.nonNull(medicalRecord.getPatientId())) {
                    ucPatientId = patientIdAndUcPatientIdMap.get(medicalRecord.getPatientId());
                }

                updateUcUserId(medicalRecord, ucDoctorId, ucPatientId);
            }

            page++;
        }
    }

    private void updateUcUserId(MedicalRecord medicalRecord, Long ucDoctorId, Long ucPatientId) {
        if (Objects.equals(ucDoctorId, medicalRecord.getUcDoctorId()) && Objects.equals(ucPatientId, medicalRecord.getUcPatientId())) {
            return;
        }
        Update update = new Update();
        if (Objects.nonNull(ucDoctorId) && !Objects.equals(ucDoctorId, medicalRecord.getUcDoctorId())) {
            update.set("ucDoctorId", ucDoctorId);
        }
        if (Objects.nonNull(ucPatientId) && !Objects.equals(ucPatientId, medicalRecord.getUcPatientId())) {
            update.set("ucPatientId", ucPatientId);
        }
        Query query = new Query(Criteria.where("_id").is(medicalRecord.getId()));

        UpdateResult result = mongoTemplate.updateMulti(query, update, MedicalRecord.class);
        log.info("updateUcUserId count={}, query={}, update={}", result.getModifiedCount(), query, update);
    }

}
