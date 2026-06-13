package com.drstrong.health.user.service.mongo.ehp.impl;

import com.drstrong.health.user.dao.mongo.ehp.AssistDrugRemindDao;
import com.drstrong.health.user.entity.mongo.ehp.AssistDrugRemind;
import com.drstrong.health.user.service.mongo.ehp.IAssistDrugRemindService;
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
 * @description 用药提醒 服务实现
 * @createDate 2021/9/14 15:11
 */
@Service
@Slf4j
public class AssistDrugRemindServiceImpl implements IAssistDrugRemindService {

    @Autowired
    private AssistDrugRemindDao assistDrugRemindDao;

    @Autowired
    @Qualifier("ehpMongoTemplate")
    private MongoTemplate mongoTemplate;

    @Override
    public void initAssistDrugRemindData(Map<Long, Long> doctorIdAndUcDoctorIdMap, Map<Long, Long> patientIdAndUcPatientIdMap) {
        final Sort sort = Sort.by("id");
        int page = 0;
        final int size = 5000;

        while (true) {
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<AssistDrugRemind> assistDrugReminds = assistDrugRemindDao.findAll(pageable);
            List<AssistDrugRemind> content = assistDrugReminds.getContent();
            if (CollectionUtils.isEmpty(content)) {
                break;
            }

            for (AssistDrugRemind assistDrugRemind : content) {
                Long ucDoctorId = null;
                if (Objects.nonNull(assistDrugRemind.getDoctorId())) {
                    ucDoctorId = doctorIdAndUcDoctorIdMap.get(assistDrugRemind.getDoctorId());
                }
                Long ucPatientId = null;
                if (Objects.nonNull(assistDrugRemind.getPatientId())) {
                    ucPatientId = patientIdAndUcPatientIdMap.get(assistDrugRemind.getPatientId());
                }
                updateUcUserId(assistDrugRemind, ucDoctorId, ucPatientId);
            }

            page++;
        }
    }

    private void updateUcUserId(AssistDrugRemind assistDrugRemind, Long ucDoctorId, Long ucPatientId) {
        if (Objects.equals(ucDoctorId, assistDrugRemind.getUcDoctorId()) && Objects.equals(ucPatientId, assistDrugRemind.getUcPatientId())) {
            return;
        }
        Update update = new Update();
        if (Objects.nonNull(ucDoctorId) && !Objects.equals(ucDoctorId, assistDrugRemind.getUcDoctorId())) {
            update.set("ucDoctorId", ucDoctorId);
        }
        if (Objects.nonNull(ucPatientId) &&  !Objects.equals(ucPatientId, assistDrugRemind.getUcPatientId())) {
            update.set("ucPatientId", ucPatientId);
        }
        Query query = new Query(Criteria.where("_id").is(assistDrugRemind.getId()));

        UpdateResult result = mongoTemplate.updateMulti(query, update, AssistDrugRemind.class);
        log.info("updateUcUserId count={}, query={}, update={}", result.getModifiedCount(), query, update);
    }

}
