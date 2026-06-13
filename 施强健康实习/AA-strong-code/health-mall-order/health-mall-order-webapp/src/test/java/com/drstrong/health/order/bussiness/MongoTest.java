package com.drstrong.health.order.bussiness;

import com.drstrong.health.order.constants.enums.InvoiceStatusEnum;
import com.drstrong.health.order.constants.enums.LogisticsStatusEnum;
import com.drstrong.health.order.dao.mongodb.WholeOrderInfoMongoDAO;
import com.drstrong.health.order.model.entity.WholeOrderInfoMongoDO;
import com.mongodb.client.result.DeleteResult;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.time.LocalDateTime;

/**
 * @author Mars
 * @description Mongo测试类
 * @createDate 2021/12/30 19:41
 */
@Slf4j
@SpringBootTest
class MongoTest {

    @Autowired
    private WholeOrderInfoMongoDAO wholeOrderInfoMongoDAO;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Test
    void testAdd() {
        WholeOrderInfoMongoDO wholeOrderInfoMongoDO = new WholeOrderInfoMongoDO();
        WholeOrderInfoMongoDO.OrderMongoDO orderBaseInfo = new WholeOrderInfoMongoDO.OrderMongoDO();
        orderBaseInfo.setOrderSn("888888");
        wholeOrderInfoMongoDO.setOrderBaseInfo(orderBaseInfo);
        wholeOrderInfoMongoDO.setDelFlag(false);

        wholeOrderInfoMongoDAO.save(wholeOrderInfoMongoDO);
    }

    @Test
    void testDelete() {
        Query query = new Query(Criteria
                .where("orderBaseInfo.orderSn").is("888888")
                .and("delFlag").is(false));
        DeleteResult deleteResult = mongoTemplate.remove(query, WholeOrderInfoMongoDO.class);
        System.out.println("deleteResult = " + deleteResult);
    }

    @Test
    void testQuery() {
        Query query = new Query(Criteria
                .where("orderBaseInfo.orderSn").is("2201081139020078572")
                .and("delFlag").is(false));
        WholeOrderInfoMongoDO wholeOrderInfoMongoDO = mongoTemplate.findOne(query, WholeOrderInfoMongoDO.class);
        System.out.println(wholeOrderInfoMongoDO);
    }

    @Test
    void testUpdate() {
        WholeOrderInfoMongoDO.LogisticsOrderMongoDO logisticsOrderMongoDO = new WholeOrderInfoMongoDO.LogisticsOrderMongoDO();
        logisticsOrderMongoDO.setOrderSn("888888");
        logisticsOrderMongoDO.setLogisticsCompanyId(1L);
        logisticsOrderMongoDO.setLogisticsCompanyName("顺丰");
        logisticsOrderMongoDO.setDeliveryId("99999");
        logisticsOrderMongoDO.setLogisticsStatus(LogisticsStatusEnum.NONE.getCode());
        logisticsOrderMongoDO.setRemark("这是备注");
        logisticsOrderMongoDO.setCreatedAt(LocalDateTime.now());
        logisticsOrderMongoDO.setCreatedBy("system");
        logisticsOrderMongoDO.setChangedAt(LocalDateTime.now());
        logisticsOrderMongoDO.setChangedBy("system");
        logisticsOrderMongoDO.setDelFlag(0);

        Criteria queryFilter = Criteria.where("orderBaseInfo.orderSn").is(logisticsOrderMongoDO.getOrderSn()).and("delFlag").is(false);
        Update update = Update.update("logisticsOrderMongoDO.orderSn", logisticsOrderMongoDO.getOrderSn())
                .set("logisticsOrderMongoDO.logisticsCompanyId", logisticsOrderMongoDO.getLogisticsCompanyId())
                .set("logisticsOrderMongoDO.logisticsCompanyName", logisticsOrderMongoDO.getLogisticsCompanyName())
                .set("logisticsOrderMongoDO.deliveryId", logisticsOrderMongoDO.getDeliveryId())
                .set("logisticsOrderMongoDO.routeStatus", logisticsOrderMongoDO.getRouteStatus())
                .set("logisticsOrderMongoDO.logisticsStatus", logisticsOrderMongoDO.getLogisticsStatus())
                .set("logisticsOrderMongoDO.remark", logisticsOrderMongoDO.getRemark())
                .set("logisticsOrderMongoDO.createdAt", logisticsOrderMongoDO.getCreatedAt())
                .set("logisticsOrderMongoDO.createdBy", logisticsOrderMongoDO.getCreatedBy())
                .set("logisticsOrderMongoDO.changedAt", logisticsOrderMongoDO.getChangedAt())
                .set("logisticsOrderMongoDO.changedBy", logisticsOrderMongoDO.getChangedBy())
                .set("logisticsOrderMongoDO.delFlag", logisticsOrderMongoDO.getDelFlag());

        long modifiedCount = mongoTemplate.updateMulti(Query.query(queryFilter), update, WholeOrderInfoMongoDO.class).getModifiedCount();
        System.out.println("modifiedCount = " + modifiedCount);

    }

    @Test
    void testUpdateInvoice() {
        WholeOrderInfoMongoDO.OrderInvoiceMongoDO orderInvoiceMongoDO = new WholeOrderInfoMongoDO.OrderInvoiceMongoDO();

        orderInvoiceMongoDO.setOrderSn("2201071405010278572");
        orderInvoiceMongoDO.setUserId(0L);
        orderInvoiceMongoDO.setUserName("Mars");
        orderInvoiceMongoDO.setInvoiceStatus(InvoiceStatusEnum.INVOICE_SUCCESS.getCode());
        orderInvoiceMongoDO.setInvoiceCode("34576857473");
        orderInvoiceMongoDO.setInvoiceNum("34576857474");
        orderInvoiceMongoDO.setInvoiceSerialNum("34576857475");
        orderInvoiceMongoDO.setCreatedAt(LocalDateTime.now());
        orderInvoiceMongoDO.setChangedAt(LocalDateTime.now());



        Criteria queryFilter = Criteria.where("orderBaseInfo.orderSn").is(orderInvoiceMongoDO.getOrderSn()).and("delFlag").is(false);
        Update update = Update.update("orderInvoiceMongoDO.orderSn", orderInvoiceMongoDO.getOrderSn())
                .set("orderInvoiceMongoDO.userId", orderInvoiceMongoDO.getUserId())
                .set("orderInvoiceMongoDO.userName", orderInvoiceMongoDO.getUserName())
                .set("orderInvoiceMongoDO.buyerName", orderInvoiceMongoDO.getBuyerName())
                .set("orderInvoiceMongoDO.userPhone", orderInvoiceMongoDO.getUserPhone())
                .set("orderInvoiceMongoDO.invoiceType", orderInvoiceMongoDO.getInvoiceType())
                .set("orderInvoiceMongoDO.invoiceStatus", orderInvoiceMongoDO.getInvoiceStatus())
                .set("orderInvoiceMongoDO.invoiceTitle", orderInvoiceMongoDO.getInvoiceTitle())
                .set("orderInvoiceMongoDO.invoiceTaxNo", orderInvoiceMongoDO.getInvoiceTaxNo())
                .set("orderInvoiceMongoDO.buyerTel", orderInvoiceMongoDO.getBuyerTel())
                .set("orderInvoiceMongoDO.buyerAddress", orderInvoiceMongoDO.getBuyerAddress())
                .set("orderInvoiceMongoDO.buyerAccount", orderInvoiceMongoDO.getBuyerAccount())
                .set("orderInvoiceMongoDO.applyResultMsg", orderInvoiceMongoDO.getApplyResultMsg())
                .set("orderInvoiceMongoDO.resultMsg", orderInvoiceMongoDO.getResultMsg())
                .set("orderInvoiceMongoDO.applyUrl", orderInvoiceMongoDO.getApplyUrl())
                .set("orderInvoiceMongoDO.resultUrl", orderInvoiceMongoDO.getResultUrl())
                .set("orderInvoiceMongoDO.invoiceCode", orderInvoiceMongoDO.getInvoiceCode())
                .set("orderInvoiceMongoDO.invoiceNum", orderInvoiceMongoDO.getInvoiceNum())
                .set("orderInvoiceMongoDO.invoiceSerialNum", orderInvoiceMongoDO.getInvoiceSerialNum())
                .set("orderInvoiceMongoDO.invoiceFileUrl", orderInvoiceMongoDO.getInvoiceFileUrl())
                .set("orderInvoiceMongoDO.invoiceTime", orderInvoiceMongoDO.getInvoiceTime())
                .set("orderInvoiceMongoDO.createdAt", orderInvoiceMongoDO.getCreatedAt())
                .set("orderInvoiceMongoDO.createdBy", orderInvoiceMongoDO.getCreatedBy())
                .set("orderInvoiceMongoDO.changedAt", orderInvoiceMongoDO.getChangedAt())
                .set("orderInvoiceMongoDO.changedBy", orderInvoiceMongoDO.getChangedBy())
                .set("orderInvoiceMongoDO.delFlag", orderInvoiceMongoDO.getDelFlag());

        long modifiedCount = mongoTemplate.updateMulti(Query.query(queryFilter), update, WholeOrderInfoMongoDO.class).getModifiedCount();
        System.out.println("modifiedCount = " + modifiedCount);
    }

}