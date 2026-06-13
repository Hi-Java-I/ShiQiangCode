package com.drstrong.health.order.dao.mongodb.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.common.base.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.order.constants.constant.OrderConstant;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.constants.enums.PayStatusEnum;
import com.drstrong.health.order.constants.enums.PayTypeEnum;
import com.drstrong.health.order.dao.mongodb.AbstractMongoBaseDao;
import com.drstrong.health.order.dao.mongodb.WholeOrderInfoMongoDAO;
import com.drstrong.health.order.dao.mybatis.OrderMapper;
import com.drstrong.health.order.model.dto.OrderStatusDTO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.WholeOrderInfoMongoDO;
import com.drstrong.health.order.model.request.OrderAgreementDetailRequest;
import com.drstrong.health.order.model.request.OrderAgreementInvoiceRequest;
import com.drstrong.health.order.model.request.OrderSearchRequest;
import com.drstrong.health.order.model.request.financial.FinancialRequest;
import com.drstrong.health.order.model.vo.OrderAgreementDetailVO;
import com.drstrong.health.order.model.vo.OrderAgreementInvoiceVO;
import com.google.common.collect.Lists;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.ProjectionOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.newAggregation;

/**
 * @ClassName: WholeOrderInfoMongoDaoImpl
 * @Author:fant
 * @Description: 订单全部信息mongodb逻辑处理
 * @Date:Create in 16:53 2021/12/19
 * @version: v1.0
 */
@Slf4j
@Component
public class WholeOrderInfoMongoDaoImpl extends AbstractMongoBaseDao implements WholeOrderInfoMongoDAO {

    @Autowired
    private OrderMapper orderMapper;


    @Override
    public void save(WholeOrderInfoMongoDO wholeOrderInfoMongoDO) {
        mongoTemplate.save(wholeOrderInfoMongoDO);
    }

    @Override
    public Page<WholeOrderInfoMongoDO> cmsPageQueryByCondition(OrderSearchRequest orderSearchRequest) {
        Page<WholeOrderInfoMongoDO> page = new Page<>();
        Query query = buildCmsQueryParam(orderSearchRequest);
        long totalSize = mongoTemplate.count(query, WholeOrderInfoMongoDO.class, "whole_order_info");
        query.with(Sort.by(Sort.Direction.DESC, "orderBaseInfo.createdAt"));
        query.skip((orderSearchRequest.getPageNo() - 1) * orderSearchRequest.getPageSize()).limit(orderSearchRequest.getPageSize());
        List<WholeOrderInfoMongoDO> resultList = mongoTemplate.find(query, WholeOrderInfoMongoDO.class, "whole_order_info");
        page.setTotalSize((int) totalSize);
        page.setDataList(resultList);
        return page;
    }

    @Override
    public List<WholeOrderInfoMongoDO> cmsQueryByCondition(OrderSearchRequest orderSearchRequest) {
        Query query = buildCmsQueryParam(orderSearchRequest);
        query.with(Sort.by(Sort.Direction.DESC, "orderBaseInfo.createdAt"));
        return mongoTemplate.find(query, WholeOrderInfoMongoDO.class, "whole_order_info");
    }

    private Query buildCmsQueryParam(OrderSearchRequest orderSearchRequest) {
        Query query = new Query();

        Criteria questionFilter = new Criteria();
        List<Criteria> criteriaList = Lists.newArrayListWithCapacity(10);
        criteriaList.add(Criteria.where("orderBaseInfo.createdAt").gte(orderSearchRequest.getOrderCreateStartTime()));
        criteriaList.add(Criteria.where("orderBaseInfo.createdAt").lte(orderSearchRequest.getOrderCreateEndTime()));

        query.addCriteria(Criteria.where("delFlag").is(false));
        Optional.ofNullable(orderSearchRequest.getOrderSn()).ifPresent(orderSn -> {
            query.addCriteria(Criteria.where("orderBaseInfo.orderSn").is(orderSn));
        });
        Optional.ofNullable(orderSearchRequest.getUserId()).ifPresent(userId -> {
            query.addCriteria(Criteria.where("orderBaseInfo.userId").is(userId));
        });
        Optional.ofNullable(orderSearchRequest.getReceiverName()).ifPresent(receiverName -> {
            Pattern pattern = Pattern.compile("^.*" + receiverName + ".*$", Pattern.CASE_INSENSITIVE);
            query.addCriteria(Criteria.where("orderReceiverInfoMongo.receiverName").regex(pattern));
        });
        Optional.ofNullable(orderSearchRequest.getUserPhone()).ifPresent(userPhone -> {
            query.addCriteria(Criteria.where("orderReceiverInfoMongo.phone").is(userPhone));
        });
        Optional.ofNullable(orderSearchRequest.getStoreId()).ifPresent(storeId -> {
            query.addCriteria(Criteria.where("orderBaseInfo.storeId").is(storeId));
        });
        Optional.ofNullable(orderSearchRequest.getSupplierId()).ifPresent(supplierId -> {
            query.addCriteria(Criteria.where("orderBaseInfo.supplierId").is(supplierId));
        });
        Optional.ofNullable(orderSearchRequest.getOrderType()).ifPresent(orderType -> {
            query.addCriteria(Criteria.where("orderBaseInfo.orderType").is(orderType));
        });
        Optional.ofNullable(orderSearchRequest.getOrderTypeList()).ifPresent(orderTypeList -> {
            query.addCriteria(Criteria.where("orderBaseInfo.orderType").in(orderTypeList));
        });
        Optional.ofNullable(orderSearchRequest.getPayTransactionId()).ifPresent(payTransactionId -> {
            query.addCriteria(Criteria.where("orderBaseInfo.payTransactionId").is(payTransactionId));
        });
        if (CollectionUtils.isNotEmpty(orderSearchRequest.getOrderSubStatusList())) {
            query.addCriteria(Criteria.where("orderBaseInfo.orderSubStatus").in(orderSearchRequest.getOrderSubStatusList()));
        } else {
            Optional.ofNullable(orderSearchRequest.getOrderSubStatus()).ifPresent(orderSubStatus -> {
                query.addCriteria(Criteria.where("orderBaseInfo.orderSubStatus").is(orderSubStatus));
            });
        }
        Optional.ofNullable(orderSearchRequest.getInvoiceStatus()).ifPresent(invoiceStatus -> {
            query.addCriteria(Criteria.where("orderInvoiceMongoDO.invoiceStatus").is(invoiceStatus));
        });
        Optional.ofNullable(orderSearchRequest.getBusinessId()).ifPresent(businessId -> {
            query.addCriteria(Criteria.where("orderItemList.businessId").is(businessId));
        });
        if (null != orderSearchRequest.getPayStartTime() && null != orderSearchRequest.getPayEndTime()) {
            criteriaList.add(Criteria.where("orderBaseInfo.paymentTime").gte(orderSearchRequest.getPayStartTime()));
            criteriaList.add(Criteria.where("orderBaseInfo.paymentTime").lte(orderSearchRequest.getPayEndTime()));
        }
        if (null != orderSearchRequest.getDeliveryStartTime() && null != orderSearchRequest.getDeliveryEndTime()) {
            criteriaList.add(Criteria.where("orderBaseInfo.deliveryTime").gte(orderSearchRequest.getDeliveryStartTime()));
            criteriaList.add(Criteria.where("orderBaseInfo.deliveryTime").lte(orderSearchRequest.getDeliveryEndTime()));
        }
        if (null != orderSearchRequest.getRefundStartTime() && null != orderSearchRequest.getRefundEndTime()) {
            criteriaList.add(Criteria.where("postsaleMongoDO.refundAt").gte(orderSearchRequest.getRefundStartTime()));
            criteriaList.add(Criteria.where("postsaleMongoDO.refundAt").lte(orderSearchRequest.getRefundEndTime()));
        }
        questionFilter.andOperator(criteriaList.toArray(new Criteria[0]));
        query.addCriteria(questionFilter);

        return query;
    }

    /**
     * 根据订单编号查询cms订单明细数据
     *
     * @param orderSn
     * @return
     */
    @Override
    public WholeOrderInfoMongoDO findByOrderSn(String orderSn) {
        Criteria questionFilter = Criteria.where("orderBaseInfo.orderSn").is(orderSn).and("delFlag").is(false);
        WholeOrderInfoMongoDO wholeOrderInfoMongoDO = mongoTemplate.findOne(Query.query(questionFilter), WholeOrderInfoMongoDO.class);
        return wholeOrderInfoMongoDO;
    }

    @Override
    public List<WholeOrderInfoMongoDO> listByBusinessIds(Set<Long> businessIds) {
        if (CollectionUtils.isEmpty(businessIds)) {
            return Lists.newArrayList();
        }
        Criteria questionFilter = Criteria.where("orderItemList.businessId").in(businessIds).and("delFlag").is(false);
        Query query = Query.query(questionFilter);
        query.fields()
                .include("orderBaseInfo.orderType").include("orderBaseInfo.orderSn")
                .include("orderBaseInfo.orderStatus").include("orderBaseInfo.orderSubStatus")
                .include("orderBaseInfo.createdAt").include("orderBaseInfo.paymentTime")
                .include("orderBaseInfo.reviewContent")
                .include("logisticsOrderMongoDO.logisticsCompanyId").include("logisticsOrderMongoDO.logisticsCompanyName")
                .include("logisticsOrderMongoDO.deliveryId")
                .include("logisticsOrderMongoDO.routeStatus").include("orderItemList");
        return mongoTemplate.find(query, WholeOrderInfoMongoDO.class);
    }

    @Override
    public Long updateByOrderStatusDTO(OrderStatusDTO source) {
        if (null == source) {
            return 0L;
        }
        Criteria queryFilter = null;
        if (source.getOrderSns().size() == 1) {
            queryFilter = Criteria.where("orderBaseInfo.orderSn").is(source.getOrderSns().get(0)).and("delFlag").is(false);
        } else {
            queryFilter = Criteria.where("orderBaseInfo.orderSn").in(source.getOrderSns()).and("delFlag").is(false);
        }
        Update update = new Update();
        if (null != source.getReviewContent()) {
            update = update.set("orderBaseInfo.reviewContent", source.getReviewContent());
        }
        if (null != source.getAfterOrderParentStatus()) {
            update = update.set("orderBaseInfo.orderStatus", source.getAfterOrderParentStatus().getCode());
        }
        if (null != source.getAfterOrderSubStatus()) {
            update = update.set("orderBaseInfo.orderSubStatus", source.getAfterOrderSubStatus().getCode());
        }
        if (null != source.getPayMessage()) {
            if (Objects.nonNull(source.getOrderPayStatus())) {
                update = update.set("orderBaseInfo.payStatus", source.getOrderPayStatus());
            }
            if (OrderConstant.PAY_SUCCEED.equals(source.getPayMessage().getPayStatus())) {
                update = update.set("orderBaseInfo.payTransactionId", source.getPayMessage().getTransactionId()).set("orderBaseInfo.paymentTime", source.getChangedAt()).set("orderBaseInfo.payChannel", source.getPayMessage().getPayWay()).set("orderBaseInfo.paymentTime", source.getChangedAt()).set("orderBaseInfo.payType", PayTypeEnum.getPayTypeByPayChannel(source.getPayMessage().getPayWay()).getCode());
            }
        }
        if (null != source.getChangedAt()) {
            update = update.set("orderBaseInfo.changeAt", source.getChangedAt());
        }
        if (null != source.getChangedBy()) {
            update = update.set("orderBaseInfo.changeBy", source.getChangedBy());
        }

        if (null != source.getDeliveryTime()) {
            update.set("orderBaseInfo.deliveryTime", source.getDeliveryTime());
        }
        if (null != source.getReceiverTime()) {
            update.set("orderBaseInfo.receiverTime", source.getReceiverTime());
        }
        if (null != source.getCompletedTime()) {
            update.set("orderBaseInfo.completedTime", source.getCompletedTime());
        }
        // 判断一下是否有update条件，如果没有任何update条件，则不能更新，否则会将整个mongo的数据更新为空
        Document updateObject = update.getUpdateObject();
        if (updateObject.isEmpty()) {
            log.warn("未找到任何需要更新的字段，不能更新mongo，当前的参数为：{}", JSONUtil.toJsonStr(source));
            return 0L;
        }
        return mongoTemplate.updateMulti(Query.query(queryFilter), update, WholeOrderInfoMongoDO.class).getModifiedCount();
    }

    @Override
    public Long updateByLogisticsOrderMongoDO(WholeOrderInfoMongoDO.LogisticsOrderMongoDO logisticsOrderMongoDO) {
        if (Objects.isNull(logisticsOrderMongoDO)) {
            return 0L;
        }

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

        return mongoTemplate.updateMulti(Query.query(queryFilter), update, WholeOrderInfoMongoDO.class).getModifiedCount();
    }

    @Override
    public Long updateByOrderInvoiceMongoDO(WholeOrderInfoMongoDO.OrderInvoiceMongoDO orderInvoiceMongoDO) {
        if (Objects.isNull(orderInvoiceMongoDO)) {
            return 0L;
        }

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

        return mongoTemplate.updateMulti(Query.query(queryFilter), update, WholeOrderInfoMongoDO.class).getModifiedCount();
    }

    @Override
    public Long updateByOrderAddressMongoDO(WholeOrderInfoMongoDO.OrderReceiverMongoDO orderReceiverMongoDO) {
        if (Objects.isNull(orderReceiverMongoDO)) {
            return 0L;
        }
        Criteria queryFilter = Criteria.where("orderBaseInfo.parentOrderSn").is(orderReceiverMongoDO.getOrderSn()).and("delFlag").is(false);
        Update update = Update.update("orderReceiverInfoMongo.orderSn", orderReceiverMongoDO.getOrderSn())
                .set("orderReceiverInfoMongo.shippingInfoId", orderReceiverMongoDO.getShippingInfoId())
                .set("orderReceiverInfoMongo.orderType", orderReceiverMongoDO.getOrderType())
                .set("orderReceiverInfoMongo.receiverName", orderReceiverMongoDO.getReceiverName())
                .set("orderReceiverInfoMongo.phone", orderReceiverMongoDO.getPhone())
                .set("orderReceiverInfoMongo.postCode", orderReceiverMongoDO.getPostCode())
                .set("orderReceiverInfoMongo.province", orderReceiverMongoDO.getProvince())
                .set("orderReceiverInfoMongo.cityId", orderReceiverMongoDO.getCityId())
                .set("orderReceiverInfoMongo.city", orderReceiverMongoDO.getCity())
                .set("orderReceiverInfoMongo.county", orderReceiverMongoDO.getCounty())
                .set("orderReceiverInfoMongo.detailAddress", orderReceiverMongoDO.getDetailAddress())
                .set("orderReceiverInfoMongo.fullAddress", orderReceiverMongoDO.getFullAddress())
                .set("orderReceiverInfoMongo.createdAt", orderReceiverMongoDO.getCreatedAt())
                .set("orderReceiverInfoMongo.createdBy", orderReceiverMongoDO.getCreatedBy())
                .set("orderReceiverInfoMongo.changedAt", orderReceiverMongoDO.getChangedAt())
                .set("orderReceiverInfoMongo.changedBy", orderReceiverMongoDO.getChangedBy())
                .set("orderReceiverInfoMongo.delFlag", orderReceiverMongoDO.getDelFlag());

        return mongoTemplate.updateMulti(Query.query(queryFilter), update, WholeOrderInfoMongoDO.class).getModifiedCount();
    }

    @Override
    public Long updatePostsaleMongoDOByOrderSn(WholeOrderInfoMongoDO.PostsaleMongoDO postsaleMongoDO, String orderSn) {
        if (Objects.isNull(postsaleMongoDO)) {
            return 0L;
        }
        Criteria queryFilter = Criteria.where("orderBaseInfo.orderSn").is(orderSn).and("delFlag").is(false);
        Update update = Update
                .update("postsaleMongoDO.postsaleSn", postsaleMongoDO.getPostsaleSn())
                .set("postsaleMongoDO.returnPrice", postsaleMongoDO.getReturnPrice())
                .set("postsaleMongoDO.returnShould", postsaleMongoDO.getReturnShould())
                .set("postsaleMongoDO.freightReturn", postsaleMongoDO.getFreightReturn())
                .set("postsaleMongoDO.freightShould", postsaleMongoDO.getFreightShould())
                .set("postsaleMongoDO.postsaleStatus", postsaleMongoDO.getPostsaleStatus())
                .set("postsaleMongoDO.postsaleType", postsaleMongoDO.getPostsaleType())
                .set("postsaleMongoDO.refundAt", postsaleMongoDO.getRefundAt())
                .set("postsaleMongoDO.returnedAt", postsaleMongoDO.getReturnedAt())
                .set("postsaleMongoDO.refundMethod", postsaleMongoDO.getRefundMethod())
                .set("postsaleMongoDO.handleUserName", postsaleMongoDO.getHandleUserName())
                .set("postsaleMongoDO.startReason", postsaleMongoDO.getStartReason())
                .set("postsaleMongoDO.cancelReason", postsaleMongoDO.getCancelReason())
                .set("postsaleMongoDO.receiver", postsaleMongoDO.getReceiver())
                .set("postsaleMongoDO.phone", postsaleMongoDO.getPhone())
                .set("postsaleMongoDO.returnQuantityChanged", postsaleMongoDO.getReturnQuantityChanged());
        return mongoTemplate.updateMulti(Query.query(queryFilter), update, WholeOrderInfoMongoDO.class).getModifiedCount();
    }


    @Override
    public Long updatePostsaleItemMongoDOByOrderSn(List<WholeOrderInfoMongoDO.PostsaleItemMongoDO> itemMongoDOS, String orderSn) {
        Query query = new Query();
        query.addCriteria(Criteria.where("orderBaseInfo.orderSn").in(orderSn));
        query.addCriteria(Criteria.where("orderBaseInfo.orderSn").is(orderSn).and("delFlag").is(false));
        Update update = Update
                .update("postsaleItemMongoDOList", itemMongoDOS);
        return mongoTemplate.updateMulti(query, update, WholeOrderInfoMongoDO.class).getModifiedCount();
    }

    private Aggregation getAggregation(List<AggregationOperation> operationList) {
        AggregationOperation[] operation = new AggregationOperation[operationList.size()];
        operationList.toArray(operation);
        return newAggregation(operation);
    }

    @Override
    public PageResult<WholeOrderInfoMongoDO> buyItemPage(FinancialRequest request) {
        return null;
    }

    /**
     * @author liuqiuyi
     * @date 2022/10/26 09:35
     */
    @Override
    public List<WholeOrderInfoMongoDO> queryDeliveryTimeIsNull() {
        Query query = new Query()
                .addCriteria(Criteria.where("orderBaseInfo.deliveryTime").exists(false))
                .addCriteria(Criteria.where("logisticsOrderMongoDO.deliveryId").exists(true));

        query.fields()
                .include("orderBaseInfo.orderSn");

        return mongoTemplate.find(query, WholeOrderInfoMongoDO.class);
    }

    @Override
    public Long updateDeliveryTime(String orderSn, LocalDateTime deliveryTime) {
        if (StringUtils.isBlank(orderSn) || Objects.isNull(deliveryTime)) {
            return 0L;
        }
        Query query = new Query().addCriteria(Criteria.where("orderBaseInfo.orderSn").is(orderSn));

        Update update = Update.update("orderBaseInfo.deliveryTime", deliveryTime);

        return mongoTemplate.updateMulti(query, update, WholeOrderInfoMongoDO.class).getModifiedCount();

    }

    private Query buyFinancialRequest(FinancialRequest request) {
        Query query = new Query();
        Criteria questionFilter = new Criteria();
        List<Criteria> criteriaList = Lists.newArrayListWithCapacity(10);
        criteriaList.add(Criteria.where("orderBaseInfo.createdAt").gte(request.getOrderCreateStartTime()));
        criteriaList.add(Criteria.where("orderBaseInfo.createdAt").lte(request.getOrderCreateEndTime()));

        query.addCriteria(Criteria.where("delFlag").is(false));
        Optional.ofNullable(request.getOrderSn()).ifPresent(orderSn -> {
            query.addCriteria(Criteria.where("orderBaseInfo.orderSn").is(orderSn));
        });
        Optional.ofNullable(request.getSkuCode()).ifPresent(skuCode -> {
            //TODO
            query.addCriteria(Criteria.where("orderItemList").elemMatch(Criteria.where("skuCode").is(skuCode)));
        });
        Optional.ofNullable(request.getSkuName()).ifPresent(skuName -> {
            //TODO
            Pattern pattern = Pattern.compile("^.*" + skuName + ".*$", Pattern.CASE_INSENSITIVE);
            query.addCriteria(Criteria.where("orderItemList").elemMatch(Criteria.where("skuName").regex(pattern)));
        });
        Optional.ofNullable(request.getPayTransactionId()).ifPresent(payTransactionId -> {
            query.addCriteria(Criteria.where("orderBaseInfo.payTransactionId").is(payTransactionId));
        });
        Optional.ofNullable(request.getStoreId()).ifPresent(storeId -> {
            query.addCriteria(Criteria.where("orderBaseInfo.storeId").is(storeId));
        });
        Optional.ofNullable(request.getSupplierId()).ifPresent(supplierId -> {
            query.addCriteria(Criteria.where("orderBaseInfo.supplierId").is(supplierId));
        });
        Optional.ofNullable(request.getPayChannel()).ifPresent(payChannel -> {
            query.addCriteria(Criteria.where("orderBaseInfo.payChannel").is(payChannel));
        });
        if (null != request.getPayStartTime() && null != request.getPayEndTime()) {
            criteriaList.add(Criteria.where("orderBaseInfo.paymentTime").gte(request.getPayStartTime()));
            criteriaList.add(Criteria.where("orderBaseInfo.paymentTime").lte(request.getPayEndTime()));
        }
        if (null != request.getDeliveryStartTime() && null != request.getDeliveryEndTime()) {
            criteriaList.add(Criteria.where("orderBaseInfo.deliveryTime").gte(request.getDeliveryStartTime()));
            criteriaList.add(Criteria.where("orderBaseInfo.deliveryTime").lte(request.getDeliveryEndTime()));
        }
        questionFilter.andOperator(criteriaList.toArray(new Criteria[0]));
        query.addCriteria(questionFilter);

        return query;
    }

    /**
     * CMS财务协定方明细查询
     *
     * @param orderAgreementDetailRequest
     * @param prescriptionSnList
     * @param isPage
     * @return
     */
    @Override
    public Pair<List<OrderAgreementDetailVO>, Long> queryOrderAgreement(OrderAgreementDetailRequest orderAgreementDetailRequest, List<String> prescriptionSnList, Boolean isPage) {
        Criteria criteria = Criteria.where("_id").exists(true);
        //订单类型为协定方且已支付
        criteria.and("orderBaseInfo.orderType").is(OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode());
        criteria.and("orderBaseInfo.payStatus").gt(PayStatusEnum.NOT_PAID.getCode());
        criteria.and("delFlag").is(false);
        if (StringUtil.isNotEmpty(orderAgreementDetailRequest.getOrderSn()) && Objects.nonNull(orderAgreementDetailRequest.getDoctorId())) {
            List<String> orderSnList = orderMapper.getOrderSnListByDoctorId(orderAgreementDetailRequest.getDoctorId());
            if (!orderSnList.contains(orderAgreementDetailRequest.getOrderSn())) {
                return Pair.of(Lists.newArrayList(), 0L);
            }
            criteria.and("orderBaseInfo.orderSn").is(orderAgreementDetailRequest.getOrderSn());
        } else if (StringUtil.isNotEmpty(orderAgreementDetailRequest.getOrderSn()) && Objects.isNull(orderAgreementDetailRequest.getDoctorId())) {
            criteria.and("orderBaseInfo.orderSn").is(orderAgreementDetailRequest.getOrderSn());
        } else if (StringUtil.isEmpty(orderAgreementDetailRequest.getOrderSn()) && Objects.nonNull(orderAgreementDetailRequest.getDoctorId())) {
            List<String> orderSnList = orderMapper.getOrderSnListByDoctorId(orderAgreementDetailRequest.getDoctorId());
            criteria.and("orderBaseInfo.orderSn").in(orderSnList);
        }
        if (CollectionUtil.isNotEmpty(prescriptionSnList) || StringUtil.isNotEmpty(orderAgreementDetailRequest.getPrescriptionSn())) {
            if (StringUtil.isNotEmpty(orderAgreementDetailRequest.getPrescriptionSn())) {
                prescriptionSnList.add(orderAgreementDetailRequest.getPrescriptionSn());
            }
            criteria.and("orderItemList.prescriptionSn").in(prescriptionSnList);
        }
        if (Objects.nonNull(orderAgreementDetailRequest.getStoreId())) {
            criteria.and("orderBaseInfo.storeId").is(orderAgreementDetailRequest.getStoreId());
        }
        if (Objects.nonNull(orderAgreementDetailRequest.getSupplierId())) {
            criteria.and("orderBaseInfo.supplierId").is(orderAgreementDetailRequest.getSupplierId());
        }
        if (Objects.nonNull(orderAgreementDetailRequest.getOrderCreateStartAt()) && Objects.nonNull(orderAgreementDetailRequest.getOrderCreateEndAt())) {
            //订单创建时间范围查询
            criteria.and("orderBaseInfo.createdAt").gte(orderAgreementDetailRequest.getOrderCreateStartAt()).lte(orderAgreementDetailRequest.getOrderCreateEndAt());
        }
        if (Objects.nonNull(orderAgreementDetailRequest.getOrderPayStartAt()) && Objects.nonNull(orderAgreementDetailRequest.getOrderPayEndAt())) {
            //订单支付时间范围查询
            criteria.and("orderBaseInfo.paymentTime").gte(orderAgreementDetailRequest.getOrderPayStartAt()).lte(orderAgreementDetailRequest.getOrderPayEndAt());
        }
        if (Objects.nonNull(orderAgreementDetailRequest.getOrderDeliveryStartAt()) && Objects.nonNull(orderAgreementDetailRequest.getOrderDeliveryEndAt())) {
            //订单发货时间范围查询
            criteria.and("orderBaseInfo.deliveryTime").gte(orderAgreementDetailRequest.getOrderDeliveryStartAt()).lte(orderAgreementDetailRequest.getOrderDeliveryEndAt());
        }
        if (Objects.nonNull(orderAgreementDetailRequest.getOrderRefundStartAt()) && Objects.nonNull(orderAgreementDetailRequest.getOrderRefundEndAt())) {
            //订单退款时间范围查询
            criteria.and("postsaleMongoDO.refundAt").gte(orderAgreementDetailRequest.getOrderRefundStartAt()).lte(orderAgreementDetailRequest.getOrderRefundEndAt());
        }
        ProjectionOperation operation = Aggregation.project("orderBaseInfo.orderSn")
                .and("orderItemList.prescriptionSn").as("prescriptionSn")
                .and("orderBaseInfo.storeId").as("storeId")
                .and("orderBaseInfo.supplierId").as("supplierId")
                .and("orderBaseInfo.productTotalAmount").as("totalAmount")
                .and("orderBaseInfo.deliveryAmount").as("deliveryAmount")
                .and("orderBaseInfo.payTotalAmount").as("payAmount")
                .and("orderBaseInfo.createdAt").as("orderCreateAt")
                .and("orderBaseInfo.payChannel").as("payChannel")
                .and("orderBaseInfo.payTransactionId").as("payTransactionId")
                .and("orderBaseInfo.paymentTime").as("orderPayAt")
                .and("orderBaseInfo.deliveryTime").as("orderDeliveryAt")
                .and("postsaleMongoDO.returnPrice").as("returnAmount")
                .and("postsaleMongoDO.refundAt").as("orderRefundAt")
                .and("orderBaseInfo.orderStatus").as("orderStatus")
                .and("orderBaseInfo.orderSubStatus").as("orderSubStatus")
                .and("postsaleMongoDO.postsaleStatus").as("postsaleStatus");
        Aggregation aggregation;
        Long totalcount = 0L;
        if (isPage) {
            aggregation = Aggregation.newAggregation(
                    Aggregation.unwind("orderBaseInfo"),
                    Aggregation.match(criteria),
                    Aggregation.sort(Sort.Direction.DESC, "orderBaseInfo.createdAt"),
                    Aggregation.skip((orderAgreementDetailRequest.getPageNo() - 1) * orderAgreementDetailRequest.getPageSize()),
                    Aggregation.limit(orderAgreementDetailRequest.getPageSize()),
                    operation);
            //查询总记录数
            Aggregation totalCountAggregation = Aggregation.newAggregation(
                    Aggregation.unwind("orderBaseInfo"),
                    Aggregation.match(criteria),
                    Aggregation.group().count().as("totalCount"));
            AggregationResults<OrderAgreementDetailVO> aggregationResults = mongoTemplate.aggregate(totalCountAggregation, "whole_order_info", OrderAgreementDetailVO.class);
            if (Objects.nonNull(aggregationResults) && Objects.nonNull(aggregationResults.getUniqueMappedResult())) {
                totalcount = aggregationResults.getUniqueMappedResult().getTotalCount();
            }
        } else {
            aggregation = Aggregation.newAggregation(
                    Aggregation.unwind("orderBaseInfo"),
                    Aggregation.match(criteria),
                    Aggregation.sort(Sort.Direction.DESC, "orderBaseInfo.createdAt"),
                    operation);
        }
        List<OrderAgreementDetailVO> orderAgreementDetailVOList = mongoTemplate.aggregate(aggregation, "whole_order_info", OrderAgreementDetailVO.class).getMappedResults();
        return Pair.of(orderAgreementDetailVOList, totalcount);
    }


    /**
     * CMS财务协定方发票查询
     *
     * @param orderAgreementInvoiceRequest
     * @param prescriptionSnList
     * @param isPage
     * @return
     */
    @Override
    public Pair<List<OrderAgreementInvoiceVO>, Long> queryOrderAgreementInvoice(OrderAgreementInvoiceRequest orderAgreementInvoiceRequest, List<String> prescriptionSnList, Boolean isPage) {
        Criteria criteria = Criteria.where("_id").exists(true);
        //订单类型为协定方
        criteria.and("orderBaseInfo.orderType").is(OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode());
        criteria.and("delFlag").is(false);
        if (StringUtil.isNotEmpty(orderAgreementInvoiceRequest.getInvoiceSn())) {
            criteria.and("orderInvoiceMongoDO.invoiceNum").is(orderAgreementInvoiceRequest.getInvoiceSn());
        }
        if (StringUtil.isNotEmpty(orderAgreementInvoiceRequest.getOrderSn())) {
            criteria.and("orderBaseInfo.orderSn").is(orderAgreementInvoiceRequest.getOrderSn());
        }
        if (Objects.nonNull(orderAgreementInvoiceRequest.getStoreId())) {
            criteria.and("orderBaseInfo.storeId").is(orderAgreementInvoiceRequest.getStoreId());
        }
        if (Objects.nonNull(orderAgreementInvoiceRequest.getSupplierId())) {
            criteria.and("orderBaseInfo.supplierId").is(orderAgreementInvoiceRequest.getSupplierId());
        }
        if (Objects.nonNull(orderAgreementInvoiceRequest.getInvoiceType())) {
            criteria.and("orderInvoiceMongoDO.invoiceType").is(orderAgreementInvoiceRequest.getInvoiceType());
        }
        if (Objects.nonNull(orderAgreementInvoiceRequest.getInvoiceStatus())) {
            criteria.and("orderInvoiceMongoDO.invoiceStatus").is(orderAgreementInvoiceRequest.getInvoiceStatus());
        }
        if (CollectionUtil.isNotEmpty(prescriptionSnList)) {
            criteria.and("orderItemList.prescriptionSn").in(prescriptionSnList);
        }
        if (Objects.nonNull(orderAgreementInvoiceRequest.getOrderCreateStartAt()) && Objects.nonNull(orderAgreementInvoiceRequest.getOrderCreateEndAt())) {
            //订单创建时间范围查询
            criteria.and("createdAt").gte(orderAgreementInvoiceRequest.getOrderCreateStartAt()).lte(orderAgreementInvoiceRequest.getOrderCreateEndAt());
        }
        if (Objects.nonNull(orderAgreementInvoiceRequest.getOrderInvoiceStartAt()) && Objects.nonNull(orderAgreementInvoiceRequest.getOrderInvoiceEndAt())) {
            //开票申请时间范围查询
            criteria.and("orderInvoiceMongoDO.createdAt").gte(orderAgreementInvoiceRequest.getOrderInvoiceStartAt()).lte(orderAgreementInvoiceRequest.getOrderInvoiceEndAt());
        }
        ProjectionOperation operation = Aggregation.project("orderBaseInfo.orderSn")
                .and("orderInvoiceMongoDO.invoiceNum").as("invoiceSn")
                .and("orderBaseInfo.storeId").as("storeId")
                .and("orderBaseInfo.supplierId").as("supplierId")
                .and("createdAt").as("orderCreateAt")
                .and("orderInvoiceMongoDO.invoiceType").as("invoiceType")
                .and("orderInvoiceMongoDO.invoiceStatus").as("invoiceStatus")
                .and("orderInvoiceMongoDO.createdAt").as("invoiceCreateAt")
                .and("orderItemList.prescriptionSn").as("prescriptionSn");
        Aggregation aggregation;
        Long totalcount = 0L;
        if (isPage) {
            aggregation = Aggregation.newAggregation(
                    Aggregation.unwind("orderInvoiceMongoDO"),
                    Aggregation.unwind("orderBaseInfo"),
                    Aggregation.match(criteria),
                    Aggregation.sort(Sort.Direction.DESC, "createdAt"),
                    Aggregation.skip((orderAgreementInvoiceRequest.getPageNo() - 1) * orderAgreementInvoiceRequest.getPageSize()),
                    Aggregation.limit(orderAgreementInvoiceRequest.getPageSize()), operation);
            //查询总记录数
            Aggregation totalCountAggregation = Aggregation.newAggregation(
                    Aggregation.unwind("orderInvoiceMongoDO"),
                    Aggregation.unwind("orderBaseInfo"),
                    Aggregation.match(criteria),
                    Aggregation.group().count().as("totalCount"));
            AggregationResults<OrderAgreementInvoiceVO> aggregationResults = mongoTemplate.aggregate(totalCountAggregation, "whole_order_info", OrderAgreementInvoiceVO.class);
            totalcount = aggregationResults.getUniqueMappedResult().getTotalCount();
        } else {
            aggregation = Aggregation.newAggregation(
                    Aggregation.unwind("orderInvoiceMongoDO"),
                    Aggregation.unwind("orderBaseInfo"),
                    Aggregation.match(criteria),
                    Aggregation.sort(Sort.Direction.DESC, "createdAt"),
                    operation);
        }
        List<OrderAgreementInvoiceVO> orderAgreementInvoiceVOList = mongoTemplate.aggregate(aggregation, "whole_order_info", OrderAgreementInvoiceVO.class).getMappedResults();
        return Pair.of(orderAgreementInvoiceVOList, totalcount);
    }

}
