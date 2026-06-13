package com.drstrong.health.datasync.service.ehp.mongo.impl;


import com.drstrong.health.datasync.constants.constant.HaiNanDataConstant;
import com.drstrong.health.datasync.model.ehp.mongo.ImGroup;
import com.drstrong.health.datasync.service.ehp.mongo.ImGroupMongoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ImGroupMongoServiceImpl implements ImGroupMongoService {

    @Autowired
    @Qualifier(HaiNanDataConstant.MongoDBTemplateConstant.MONGO_IM_TEMPLATE)
    private MongoTemplate mongoTemplate;

    @Override
    public ImGroup getGroupByOwnerAndBusinessId(Long owner, String groupBusinessId) {
        ImGroup info = mongoTemplate.findOne(Query.query(Criteria.where("owner").is(owner)
                .and("deleteFlag").ne(Boolean.TRUE)
                .and("groupBusinessId").is(groupBusinessId).and("groupType").is(HaiNanDataConstant.DOCTOR_TO_PATIENT_GROUP)), ImGroup.class);
        return info;
    }
}
