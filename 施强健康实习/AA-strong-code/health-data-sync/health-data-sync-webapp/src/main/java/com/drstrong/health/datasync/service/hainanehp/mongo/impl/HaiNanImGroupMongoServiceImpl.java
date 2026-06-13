package com.drstrong.health.datasync.service.hainanehp.mongo.impl;


import com.drstrong.health.datasync.constants.constant.HaiNanDataConstant;
import com.drstrong.health.datasync.model.hainanehp.mongo.HaiNanImGroup;
import com.drstrong.health.datasync.service.hainanehp.mongo.HaiNanImGroupMongoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class HaiNanImGroupMongoServiceImpl implements HaiNanImGroupMongoService {

    private static final String COLLECTION_IM_GROUP = "im_group";

    @Autowired
    @Qualifier(HaiNanDataConstant.MongoDBTemplateConstant.HAI_NAN_MONGO_IM_TEMPLATE)
    private MongoTemplate mongoTemplate;

    @Override
    public void saveOrUpdateImGroup(HaiNanImGroup imGroup) {
        mongoTemplate.save(imGroup, COLLECTION_IM_GROUP);
    }
}
