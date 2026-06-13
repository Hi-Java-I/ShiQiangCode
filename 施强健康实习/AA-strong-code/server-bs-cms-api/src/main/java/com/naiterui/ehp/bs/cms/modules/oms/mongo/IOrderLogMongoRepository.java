package com.naiterui.ehp.bs.cms.modules.oms.mongo;

import com.naiterui.ehp.bs.cms.modules.oms.entity.mongo.OrderLogEntity;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author lsx
 * @projectName bs-b2c
 * @desc TODO
 * @createTime 2022/03/15 09:58
 * @since TODO
 */
@Repository
public class IOrderLogMongoRepository {

    @Resource
    private MongoTemplate mongoTemplate;


    public List<OrderLogEntity> findByOrderId(Long orderId) {
        Query query = new Query();
        query.addCriteria(Criteria.where("orderId").is(orderId));
        return mongoTemplate.find(query,OrderLogEntity.class);
    }
}
