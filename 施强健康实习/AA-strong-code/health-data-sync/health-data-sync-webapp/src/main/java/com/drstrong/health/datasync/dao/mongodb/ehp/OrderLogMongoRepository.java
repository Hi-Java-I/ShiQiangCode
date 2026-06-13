package com.drstrong.health.datasync.dao.mongodb.ehp;

import com.drstrong.health.datasync.model.ehp.mongo.OrderLogMongoDO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author huangpeng
 * @description MongoRepository
 * @since 2024/1/25
 */
@Repository
public class OrderLogMongoRepository {

    @Autowired
    @Qualifier("recordDataMongoTemplate")
    protected MongoTemplate mongoTemplate;

    public List<OrderLogMongoDO> listByOrderIdOrderByCreate(Long orderId) {
        Query query = new Query();
        query.addCriteria(Criteria.where("orderId").is(orderId));
        query.with(Sort.by(Sort.Direction.ASC, "createdAt"));
        return mongoTemplate.find(query, OrderLogMongoDO.class);
    }

    public OrderLogMongoDO queryByAfterOrderStatusLast(Long orderId, Integer oldOrderStatus) {
        Query query = new Query();
        query.addCriteria(Criteria.where("orderId").is(orderId)).addCriteria(Criteria.where("afterOrderStatus").is(oldOrderStatus))
                .with(Sort.by(Sort.Direction.DESC, "_id")).limit(1);
        return mongoTemplate.findOne(query, OrderLogMongoDO.class);
    }
}
