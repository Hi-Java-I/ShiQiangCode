package com.drstrong.health.user.service.mongo.ehpemr.impl;

import com.drstrong.health.user.dao.mongo.ehpemr.MedicalRecordScreenDao;
import com.drstrong.health.user.entity.mongo.ehpemr.MedicalRecord;
import com.drstrong.health.user.entity.mongo.ehpemr.MedicalRecordScreen;
import com.drstrong.health.user.service.mongo.ehpemr.IMedicalRecordScreenService;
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
public class MedicalRecordScreenServiceImpl implements IMedicalRecordScreenService {

    @Autowired
    private MedicalRecordScreenDao medicalRecordScreenDao;

    @Autowired
    @Qualifier("ehpEmrMongoTemplate")
    private MongoTemplate mongoTemplate;

    @Override
    public void initMedicalRecordScreenData(Map<Long, Long> doctorIdAndUcDoctorIdMap, Map<Long, Long> patientIdAndUcPatientIdMap) {

        final Sort sort = Sort.by("id");
        int page = 0;
        final int size = 5000;

        while (true) {
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<MedicalRecordScreen> medicalRecordScreens = medicalRecordScreenDao.findAll(pageable);
            List<MedicalRecordScreen> content = medicalRecordScreens.getContent();
            if (CollectionUtils.isEmpty(content)) {
                break;
            }

            for (MedicalRecordScreen medicalRecordScreen : content) {
                Long ucDoctorId = null;
                if (Objects.nonNull(medicalRecordScreen.getDoctorId())) {
                    ucDoctorId = doctorIdAndUcDoctorIdMap.get(medicalRecordScreen.getDoctorId());
                }
                Long ucPatientId = null;
                if (Objects.nonNull(medicalRecordScreen.getPatientId())) {
                    ucPatientId = patientIdAndUcPatientIdMap.get(medicalRecordScreen.getPatientId());
                }

                updateUcUserId(medicalRecordScreen, ucDoctorId, ucPatientId);
            }

            page++;
        }
    }

    private void updateUcUserId(MedicalRecordScreen medicalRecordScreen, Long ucDoctorId, Long ucPatientId) {
        if (Objects.equals(ucDoctorId, medicalRecordScreen.getUcDoctorId()) && Objects.equals(ucPatientId, medicalRecordScreen.getUcPatientId())) {
            return;
        }
        Update update = new Update();
        if (Objects.nonNull(ucDoctorId) && !Objects.equals(ucDoctorId, medicalRecordScreen.getUcDoctorId())) {
            update.set("ucDoctorId", ucDoctorId);
        }
        if (Objects.nonNull(ucPatientId) && !Objects.equals(ucPatientId, medicalRecordScreen.getUcPatientId())) {
            update.set("ucPatientId", ucPatientId);
        }
        Query query = new Query(Criteria.where("_id").is(medicalRecordScreen.getId()));

        UpdateResult result = mongoTemplate.updateMulti(query, update, MedicalRecordScreen.class);
        log.info("updateUcUserId count={}, query={}, update={}", result.getModifiedCount(), query, update);
    }

}
