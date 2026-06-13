package com.drstrong.health.order.dao.mongodb;

import com.drstrong.health.order.dao.mongodb.mongodo.LogisticsRouteOrderEntity;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author lsx
 * @projectName order
 * @desc TODO
 * @createTime 2022/03/15 09:55
 * @since TODO
 */
@Repository
public class ILogisticsRouteOrderMongoRepository {

    @Resource
    private MongoTemplate mongoTemplate;

    public LogisticsRouteOrderEntity getByOrderSnOrderByCreatedAtDesc(String orderSn){
        Query query = new Query();
        query.addCriteria(Criteria.where("orderSn").is(orderSn));
        return mongoTemplate.findOne(query, LogisticsRouteOrderEntity.class);
    }

    public List<LogisticsRouteOrderEntity> getByOrderSnListOrderByCreatedAtDesc(List<String> orderSnList){
        Query query = new Query();
        query.addCriteria(Criteria.where("orderSn").in(orderSnList));
        return mongoTemplate.find(query, LogisticsRouteOrderEntity.class);
    }


    public void upsert(LogisticsRouteOrderEntity logisticsRouteOrderEntity) {
        Query query = new Query();
        query.addCriteria(Criteria.where("orderId").is(logisticsRouteOrderEntity.getOrderId()));
        Update update = new Update();
        update.set("orderSn",logisticsRouteOrderEntity.getOrderSn())
                .set("createdBy",logisticsRouteOrderEntity.getCreatedBy())
                .set("changedAt",logisticsRouteOrderEntity.getChangedAt())
                .set("changedBy",logisticsRouteOrderEntity.getChangedBy())
                .set("orderRoutes",logisticsRouteOrderEntity.getOrderRoutes());
        mongoTemplate.upsert(query,update,LogisticsRouteOrderEntity.class);
    }

}
