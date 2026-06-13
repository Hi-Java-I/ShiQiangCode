package com.drstrong.health.order.dao.mongodb.impl;

import com.drstrong.health.order.dao.mongodb.AbstractMongoBaseDao;
import com.drstrong.health.order.dao.mongodb.InvoiceDetailMongoDAO;
import com.drstrong.health.order.dao.mongodb.mongodo.InvoiceDetailMongoDO;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

/**
 * @ClassName: InvoiceDetailMongoDaoImpl
 * @Author:qiaojie
 * @Description: 保存订单发票明细记录
 */
@Component
public class InvoiceDetailMongoDaoImpl extends AbstractMongoBaseDao implements InvoiceDetailMongoDAO {


    @Override
    public void upsert(InvoiceDetailMongoDO invoiceDetailMongoDO) {
        Query query = new Query();
        query.addCriteria(Criteria.where("orderNo").is(invoiceDetailMongoDO.getOrderNo()));
        Update update = new Update();
        update.set("details", invoiceDetailMongoDO.getDetails());
        mongoTemplate.upsert(query, update, InvoiceDetailMongoDO.class);
    }
    @Override
    public InvoiceDetailMongoDO getByOrderNo(String orderNo) {
        Query query = new Query();
        query.addCriteria(Criteria.where("orderNo").is(orderNo));
        return mongoTemplate.findOne(query, InvoiceDetailMongoDO.class);
    }
}
