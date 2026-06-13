package com.drstrong.health.order.dao.mongodb;

import com.drstrong.health.order.dao.mongodb.mongodo.InvoiceDetailMongoDO;

/**
 * @ClassName: InvoiceDetailMongoDAO
 * @Author:qiaojie
 * @Description: 保存订单发票明细记录
 */
public interface InvoiceDetailMongoDAO {

    void upsert(InvoiceDetailMongoDO invoiceDetailMongoDO);

    InvoiceDetailMongoDO getByOrderNo(String orderNo);

}
