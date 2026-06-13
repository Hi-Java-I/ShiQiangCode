package com.drstrong.health.user.service.mongo.ehp.impl;

import com.drstrong.health.user.dao.mongo.ehp.DrugRemindTriggerDao;
import com.drstrong.health.user.entity.mongo.ehp.DrugRemindTrigger;
import com.drstrong.health.user.entity.mongo.ehp.DrugRemindTrigger;
import com.drstrong.health.user.service.mongo.ehp.IDrugRemindTriggerService;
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
public class DrugRemindTriggerServiceImpl implements IDrugRemindTriggerService {

    @Autowired
    private DrugRemindTriggerDao drugRemindTriggerDao;

    @Autowired
    @Qualifier("ehpMongoTemplate")
    private MongoTemplate mongoTemplate;

    @Override
    public void initDrugRemindTriggerData(Map<Long, Long> doctorIdAndUcDoctorIdMap, Map<Long, Long> patientIdAndUcPatientIdMap) {
        final Sort sort = Sort.by("id");
        int page = 0;
        final int size = 5000;

        while (true) {
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<DrugRemindTrigger> drugRemindTriggers = drugRemindTriggerDao.findAll(pageable);
            List<DrugRemindTrigger> content = drugRemindTriggers.getContent();
            if (CollectionUtils.isEmpty(content)) {
                break;
            }

            for (DrugRemindTrigger drugRemindTrigger : content) {
                Long ucDoctorId = null;
                if (Objects.nonNull(drugRemindTrigger.getDoctorId())) {
                    ucDoctorId = doctorIdAndUcDoctorIdMap.get(drugRemindTrigger.getDoctorId());
                }
                Long ucPatientId = null;
                if (Objects.nonNull(drugRemindTrigger.getPatientId())) {
                    ucPatientId = patientIdAndUcPatientIdMap.get(drugRemindTrigger.getPatientId());
                }
                
                updateUcUserId(drugRemindTrigger, ucDoctorId, ucPatientId);
            }

            page++;
        }
    }

    private void updateUcUserId(DrugRemindTrigger drugRemindTrigger, Long ucDoctorId, Long ucPatientId) {
        if (Objects.equals(ucDoctorId, drugRemindTrigger.getUcDoctorId()) && Objects.equals(ucPatientId, drugRemindTrigger.getUcPatientId())) {
            return;
        }
        Update update = new Update();
        if (Objects.nonNull(ucDoctorId) && !Objects.equals(ucDoctorId, drugRemindTrigger.getUcDoctorId())) {
            update.set("ucDoctorId", ucDoctorId);
        }
        if (Objects.nonNull(ucPatientId) && !Objects.equals(ucPatientId, drugRemindTrigger.getUcPatientId())) {
            update.set("ucPatientId", ucPatientId);
        }
        Query query = new Query(Criteria.where("_id").is(drugRemindTrigger.getId()));

        UpdateResult result = mongoTemplate.updateMulti(query, update, DrugRemindTrigger.class);
        log.info("updateUcUserId count={}, query={}, update={}", result.getModifiedCount(), query, update);
    }

}
