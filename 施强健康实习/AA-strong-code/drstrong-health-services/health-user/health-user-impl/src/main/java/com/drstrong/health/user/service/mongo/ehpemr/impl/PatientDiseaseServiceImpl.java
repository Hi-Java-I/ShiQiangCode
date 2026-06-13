package com.drstrong.health.user.service.mongo.ehpemr.impl;

import com.drstrong.health.user.dao.mongo.ehpemr.PatientDiseaseDao;
import com.drstrong.health.user.entity.mongo.ehpemr.PatientDisease;
import com.drstrong.health.user.entity.mongo.ehpemr.PatientDisease;
import com.drstrong.health.user.service.mongo.ehpemr.IPatientDiseaseService;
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
 * @description 患者病情 服务实现
 * @createDate 2021/9/14 15:11
 */
@Service
@Slf4j
public class PatientDiseaseServiceImpl implements IPatientDiseaseService {

    @Autowired
    private PatientDiseaseDao patientDiseaseDao;

    @Autowired
    @Qualifier("ehpEmrMongoTemplate")
    private MongoTemplate mongoTemplate;

    @Override
    public void initPatientDiseaseData(Map<Long, Long> doctorIdAndUcDoctorIdMap, Map<Long, Long> patientIdAndUcPatientIdMap) {
        final Sort sort = Sort.by("id");
        int page = 0;
        final int size = 5000;

        while (true) {
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<PatientDisease> patientDiseases = patientDiseaseDao.findAll(pageable);
            List<PatientDisease> content = patientDiseases.getContent();
            if (CollectionUtils.isEmpty(content)) {
                break;
            }

            for (PatientDisease patientDisease : content) {
                Long ucDoctorId = null;
                if (Objects.nonNull(patientDisease.getDoctorId())) {
                    ucDoctorId = doctorIdAndUcDoctorIdMap.get(patientDisease.getDoctorId());
                }
                Long ucPatientId = null;
                if (Objects.nonNull(patientDisease.getPatientId())) {
                    ucPatientId = patientIdAndUcPatientIdMap.get(patientDisease.getPatientId());
                }

                updateUcUserId(patientDisease, ucDoctorId, ucPatientId);
            }

            page++;
        }
    }

    private void updateUcUserId(PatientDisease patientDisease, Long ucDoctorId, Long ucPatientId) {
        if (Objects.equals(ucDoctorId, patientDisease.getUcDoctorId()) && Objects.equals(ucPatientId, patientDisease.getUcPatientId())) {
            return;
        }
        Update update = new Update();
        if (Objects.nonNull(ucDoctorId) && !Objects.equals(ucDoctorId, patientDisease.getUcDoctorId())) {
            update.set("ucDoctorId", ucDoctorId);
        }
        if (Objects.nonNull(ucPatientId) && !Objects.equals(ucPatientId, patientDisease.getUcPatientId())) {
            update.set("ucPatientId", ucPatientId);
        }
        Query query = new Query(Criteria.where("_id").is(patientDisease.getId()));

        UpdateResult result = mongoTemplate.updateMulti(query, update, PatientDisease.class);
        log.info("updateUcUserId count={}, query={}, update={}", result.getModifiedCount(), query, update);
    }

}
