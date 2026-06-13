package com.drstrong.health.user.service.mongo.ehp.impl;

import com.drstrong.health.user.dao.mongo.ehp.AssistRevisitDao;
import com.drstrong.health.user.entity.mongo.ehp.AssistRevisit;
import com.drstrong.health.user.entity.mongo.ehp.AssistRevisit;
import com.drstrong.health.user.service.mongo.ehp.IAssistRevisitService;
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
 * @description 随访记录 服务实现
 * @createDate 2021/9/14 15:11
 */
@Service
@Slf4j
public class AssistRevisitServiceImpl implements IAssistRevisitService {

    @Autowired
    private AssistRevisitDao assistRevisitDao;

    @Autowired
    @Qualifier("ehpMongoTemplate")
    private MongoTemplate mongoTemplate;

    @Override
    public void initAssistRevisitData(Map<Long, Long> doctorIdAndUcDoctorIdMap, Map<Long, Long> patientIdAndUcPatientIdMap) {

        final Sort sort = Sort.by("id");
        int page = 0;
        final int size = 5000;

        while (true) {
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<AssistRevisit> assistRevisits = assistRevisitDao.findAll(pageable);
            List<AssistRevisit> content = assistRevisits.getContent();
            if (CollectionUtils.isEmpty(content)) {
                break;
            }

            for (AssistRevisit assistRevisit : content) {
                Long ucDoctorId = null;
                if (Objects.nonNull(assistRevisit.getDoctorId())) {
                    ucDoctorId = doctorIdAndUcDoctorIdMap.get(assistRevisit.getDoctorId());
                }
                Long ucPatientId = null;
                if (Objects.nonNull(assistRevisit.getPatientId())) {
                    ucPatientId = patientIdAndUcPatientIdMap.get(assistRevisit.getPatientId());
                }

                updateUcUserId(assistRevisit, ucDoctorId, ucPatientId);
            }

            page++;
        }
    }

    private void updateUcUserId(AssistRevisit assistRevisit, Long ucDoctorId, Long ucPatientId) {
        if (Objects.equals(ucDoctorId, assistRevisit.getUcDoctorId()) && Objects.equals(ucPatientId, assistRevisit.getUcPatientId())) {
            return;
        }
        Update update = new Update();
        if (Objects.nonNull(ucDoctorId) && !Objects.equals(ucDoctorId, assistRevisit.getUcDoctorId())) {
            update.set("ucDoctorId", ucDoctorId);
        }
        if (Objects.nonNull(ucPatientId) && !Objects.equals(ucPatientId, assistRevisit.getUcPatientId())) {
            update.set("ucPatientId", ucPatientId);
        }
        Query query = new Query(Criteria.where("_id").is(assistRevisit.getId()));

        UpdateResult result = mongoTemplate.updateMulti(query, update, AssistRevisit.class);
        log.info("updateUcUserId count={}, query={}, update={}", result.getModifiedCount(), query, update);
    }

}
