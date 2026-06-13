package com.drstrong.health.order.dao.mongodb.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.order.constants.enums.InvoiceStatusEnum;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.constants.enums.PayStatusEnum;
import com.drstrong.health.order.dao.mongodb.OrderInfoMongoDAO;
import com.drstrong.health.order.dao.mybatis.OrderMapper;
import com.drstrong.health.order.dao.mysql.LogisticsCompanyDO;
import com.drstrong.health.order.model.dto.PostSaleInfoDTO;
import com.drstrong.health.order.model.entity.OmsOrderSkuIncentivePolicyDO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderInfoMongoDO;
import com.drstrong.health.order.model.entity.OrderItemDO;
import com.drstrong.health.order.model.request.*;
import com.drstrong.health.order.model.vo.*;
import com.drstrong.health.order.service.ILogisticsCompanyService;
import com.google.common.collect.Lists;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author huangpeng
 * @description OrderInfoMongoDAOImpl
 * @since 2024/2/4
 */
@Slf4j
@Component
public class OrderInfoMongoDAOImpl implements OrderInfoMongoDAO {

    @Resource
    protected MongoTemplate mongoTemplate;

    @Resource
    private ILogisticsCompanyService logisticsCompanyService;

    @Resource
    private OrderMapper orderMapper;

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
            criteria.and("orderItemList.businessSn").in(prescriptionSnList);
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
            criteria.and("postsaleMongoDOList.refundAt").gte(orderAgreementDetailRequest.getOrderRefundStartAt()).lte(orderAgreementDetailRequest.getOrderRefundEndAt());
        }
        ProjectionOperation operation = Aggregation.project("orderBaseInfo.orderSn")
                .and("orderItemList.businessSn").as("prescriptionSn")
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
                .and("postsaleMongoDOList.returnPrice").as("returnAmount")
                .and("postsaleMongoDOList.refundAt").as("orderRefundAt")
                .and("orderBaseInfo.orderStatus").as("orderStatus")
                .and("orderBaseInfo.orderSubStatus").as("orderSubStatus")
                .and("postsaleMongoDOList.postsaleStatus").as("postsaleStatus")
                .and("postsaleMongoDOList.freightReturn").as("freightReturnAmount");
        Aggregation aggregation;
        Long totalcount = 0L;
        if (isPage) {
            AggregationOptions options = AggregationOptions.builder()
                    .allowDiskUse(true)  // 允许使用磁盘
                    .build();
            aggregation = Aggregation.newAggregation(
                    Aggregation.match(criteria),
                    Aggregation.unwind("orderBaseInfo"),
                    Aggregation.sort(Sort.Direction.DESC, "orderBaseInfo.createdAt"),
                    Aggregation.skip((orderAgreementDetailRequest.getPageNo() - 1) * orderAgreementDetailRequest.getPageSize()),
                    Aggregation.limit(orderAgreementDetailRequest.getPageSize()),
                    operation).withOptions(options);
            //查询总记录数
            Aggregation totalCountAggregation = Aggregation.newAggregation(
                    Aggregation.match(criteria),
                    Aggregation.unwind("orderBaseInfo"),
                    Aggregation.group().count().as("totalCount"));
            AggregationResults<OrderAgreementDetailVO> aggregationResults = mongoTemplate.aggregate(totalCountAggregation, "order_detail_info", OrderAgreementDetailVO.class);
            if (Objects.nonNull(aggregationResults) && Objects.nonNull(aggregationResults.getUniqueMappedResult())) {
                totalcount = aggregationResults.getUniqueMappedResult().getTotalCount();
            }
        } else {
            AggregationOptions options = AggregationOptions.builder()
                    .allowDiskUse(true)  // 允许使用磁盘
                    .build();
            aggregation = Aggregation.newAggregation(
                    Aggregation.match(criteria),
                    Aggregation.unwind("orderBaseInfo"),
                    Aggregation.sort(Sort.Direction.DESC, "orderBaseInfo.createdAt"),
                    operation).withOptions(options);
        }
        List<OrderAgreementDetailVO> orderAgreementDetailVOList = mongoTemplate.aggregate(aggregation, "order_detail_info", OrderAgreementDetailVO.class).getMappedResults();
        return Pair.of(orderAgreementDetailVOList, totalcount);
    }

    @Override
    public Pair<List<OrderDrugPurchaseDetailVO>, Long> queryOrderDrugPurchaseDetail(OrderDrugPurchaseDetailRequest orderDrugPurchaseDetailRequest, Boolean isPage) {
        Criteria criteria = Criteria.where("_id").exists(true);
        //所有有支付时间的销售订单
        criteria.and("orderBaseInfo.payStatus").gt(PayStatusEnum.NOT_PAID.getCode());
        if (StringUtil.isNotEmpty(orderDrugPurchaseDetailRequest.getOrderSn())) {
            criteria.and("orderBaseInfo.orderSn").is(orderDrugPurchaseDetailRequest.getOrderSn());
        }
        if (StringUtil.isNotEmpty(orderDrugPurchaseDetailRequest.getPayTransactionId())) {
            criteria.and("orderBaseInfo.payTransactionId").is(orderDrugPurchaseDetailRequest.getPayTransactionId());
        }
        if (Objects.nonNull(orderDrugPurchaseDetailRequest.getStoreId())) {
            criteria.and("orderBaseInfo.storeId").is(orderDrugPurchaseDetailRequest.getStoreId());
        }
        if (Objects.nonNull(orderDrugPurchaseDetailRequest.getSuppllierId())) {
            criteria.and("orderBaseInfo.supplierId").is(orderDrugPurchaseDetailRequest.getSuppllierId());
        }
        if (Objects.nonNull(orderDrugPurchaseDetailRequest.getPayChannelType())) {
            criteria.and("orderBaseInfo.payChannel").is(orderDrugPurchaseDetailRequest.getPayChannelType());
        }
        if (Objects.nonNull(orderDrugPurchaseDetailRequest.getOrderType())) {
            criteria.and("orderBaseInfo.orderType").is(orderDrugPurchaseDetailRequest.getOrderType());
        } else {
            criteria.and("orderBaseInfo.orderType").nin(Lists.newArrayList(OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode(), OrderTypeEnum.VIRTUAL_ORDER.getCode()));
        }
        if (Objects.nonNull(orderDrugPurchaseDetailRequest.getCreateStartTime()) && Objects.nonNull(orderDrugPurchaseDetailRequest.getCreateEndTime())) {
            criteria.and("orderBaseInfo.createdAt").gte(orderDrugPurchaseDetailRequest.getCreateStartTime()).lte(orderDrugPurchaseDetailRequest.getCreateEndTime());
        }
        if (Objects.nonNull(orderDrugPurchaseDetailRequest.getPayStartTime()) && Objects.nonNull(orderDrugPurchaseDetailRequest.getPayEndTime())) {
            criteria.and("orderBaseInfo.paymentTime").gte(orderDrugPurchaseDetailRequest.getPayStartTime()).lte(orderDrugPurchaseDetailRequest.getPayEndTime());
        }
        if (Objects.nonNull(orderDrugPurchaseDetailRequest.getDeliveryStartTime()) && Objects.nonNull(orderDrugPurchaseDetailRequest.getDeliveryEndTime())) {
            criteria.and("orderBaseInfo.deliveryTime").gte(orderDrugPurchaseDetailRequest.getDeliveryStartTime()).lte(orderDrugPurchaseDetailRequest.getDeliveryEndTime());
        }
        Criteria criteria1 = Criteria.where("_id").exists(true);
        if (StringUtil.isNotEmpty(orderDrugPurchaseDetailRequest.getSkuCode())) {
            criteria1.and("orderItemList.skuCode").is(orderDrugPurchaseDetailRequest.getSkuCode());
        }
        if (StringUtil.isNotEmpty(orderDrugPurchaseDetailRequest.getSkuName())) {
            criteria1.and("orderItemList.skuName").regex(orderDrugPurchaseDetailRequest.getSkuName());
        }
        if (Objects.nonNull(orderDrugPurchaseDetailRequest.getBackCategoryId())) {
            criteria1.and("orderItemList.productCategoryId").is(orderDrugPurchaseDetailRequest.getBackCategoryId());
        }
        if (CollectionUtil.isNotEmpty(orderDrugPurchaseDetailRequest.getDoctorIds())) {
            criteria1.and("orderItemList.doctorId").in(orderDrugPurchaseDetailRequest.getDoctorIds());
        }
        ProjectionOperation operation = Aggregation.project("orderBaseInfo.orderSn")
                .and("orderItemList.skuCode").as("skuCode")
                .and("orderItemList.skuName").as("skuName")
                .and("orderItemList.productCategoryId").as("backCategoryId")
                .and("orderBaseInfo.storeId").as("storeId")
                .and("orderBaseInfo.supplierId").as("supplierId")
                .and("orderBaseInfo.orderType").as("orderType")
                .and("orderItemList.productAmount").as("productAmount")
                .and("orderItemList.oneSkuPayAmount").as("oneSkuPayAmount")
                .and("orderItemList.medicineFee").as("medicineFee")
                .and("orderItemList.quantity").as("buyQuantity")
                .and("orderItemList.businessId").as("businessId")
                .and("orderItemList.payAmount").as("payTotalAmount")
                .and("orderBaseInfo.createdAt").as("orderCreatedTime")
                .and("orderBaseInfo.paymentTime").as("orderPayTime")
                .and("orderBaseInfo.payStatus").as("payStatus")
                .and("orderBaseInfo.payChannel").as("payChannelType")
                .and("orderBaseInfo.payTransactionId").as("payTransactionId")
                .and("orderInvoiceMongoDOList.invoiceNum").as("invoiceCode")
                .and("logisticsOrderMongoDO.deliveryId").as("deliveryId")
                .and("orderBaseInfo.deliveryTime").as("deliveryTime")
                .and("orderBaseInfo.orderStatus").as("orderStatus")
                .and("orderBaseInfo.orderSubStatus").as("orderSubStatus")
                .and("orderItemList.discountInfo").as("discountInfo")
                .and("orderItemList.doctorId").as("doctorId");
        Aggregation aggregation;
        Long totalcount = 0L;
        if (isPage) {
            AggregationOptions options = AggregationOptions.builder()
                    .allowDiskUse(true)  // 允许使用磁盘
                    .build();
            aggregation = Aggregation.newAggregation(
                    Aggregation.match(criteria),
                    Aggregation.unwind("orderBaseInfo"),
                    Aggregation.unwind("orderItemList"),
                    Aggregation.match(criteria1),
                    Aggregation.sort(Sort.Direction.DESC, "orderBaseInfo.createdAt"),
                    Aggregation.skip((orderDrugPurchaseDetailRequest.getPageNo() - 1) * orderDrugPurchaseDetailRequest.getPageSize()),
                    Aggregation.limit(orderDrugPurchaseDetailRequest.getPageSize()),
                    operation).withOptions(options);
            //查询总记录数
            Aggregation totalCountAggregation = Aggregation.newAggregation(
                    Aggregation.match(criteria),
                    Aggregation.unwind("orderBaseInfo"),
                    Aggregation.unwind("orderItemList"),
                    Aggregation.match(criteria1),
                    Aggregation.group().count().as("totalCount"));
            AggregationResults<OrderDrugPurchaseDetailVO> aggregationResults = mongoTemplate.aggregate(totalCountAggregation, "order_detail_info", OrderDrugPurchaseDetailVO.class);
            if (Objects.nonNull(aggregationResults) && Objects.nonNull(aggregationResults.getUniqueMappedResult())) {
                totalcount = aggregationResults.getUniqueMappedResult().getTotalCount();
            }
        } else {
            AggregationOptions options = AggregationOptions.builder()
                    .allowDiskUse(true)  // 允许使用磁盘
                    .build();
            aggregation = Aggregation.newAggregation(
                    Aggregation.match(criteria),
                    Aggregation.unwind("orderBaseInfo"),
                    Aggregation.unwind("orderItemList"),
                    Aggregation.match(criteria1),
                    Aggregation.sort(Sort.Direction.DESC, "orderBaseInfo.createdAt"),
                    operation).withOptions(options);
        }
        List<OrderDrugPurchaseDetailVO> orderAgreementDetailVOList = mongoTemplate.aggregate(aggregation, "order_detail_info", OrderDrugPurchaseDetailVO.class).getMappedResults();
        return Pair.of(orderAgreementDetailVOList, totalcount);
    }

    @Override
    public List<OrderInfoMongoDO> queryOrderDrugPostsaleDetail(OrderDrugPostsaleDetailRequest orderDrugPostsaleDetailRequest) {
        Criteria criteria = Criteria.where("_id").exists(Boolean.TRUE);
        if (StringUtil.isNotEmpty(orderDrugPostsaleDetailRequest.getPostsaleSn()) || (Objects.nonNull(orderDrugPostsaleDetailRequest.getCreateStartTime()) && Objects.nonNull(orderDrugPostsaleDetailRequest.getCreateEndTime())) ||
                (Objects.nonNull(orderDrugPostsaleDetailRequest.getRefundStartTime()) && Objects.nonNull(orderDrugPostsaleDetailRequest.getRefundEndTime())) ||
                (Objects.nonNull(orderDrugPostsaleDetailRequest.getReturnedStartTime()) && Objects.nonNull(orderDrugPostsaleDetailRequest.getReturnedEndTime()))) {
            Criteria cri = Criteria.where("id").exists(Boolean.TRUE);
            if (StringUtil.isNotEmpty(orderDrugPostsaleDetailRequest.getPostsaleSn())) {
                cri.and("postsaleSn").is(orderDrugPostsaleDetailRequest.getPostsaleSn());
            }
            if (Objects.nonNull(orderDrugPostsaleDetailRequest.getCreateStartTime()) && Objects.nonNull(orderDrugPostsaleDetailRequest.getCreateEndTime())) {
                cri.and("createdAt").gte(orderDrugPostsaleDetailRequest.getCreateStartTime()).lte(orderDrugPostsaleDetailRequest.getCreateEndTime());
            }
            if (Objects.nonNull(orderDrugPostsaleDetailRequest.getRefundStartTime()) && Objects.nonNull(orderDrugPostsaleDetailRequest.getRefundEndTime())) {
                cri.and("refundAt").gte(orderDrugPostsaleDetailRequest.getRefundStartTime()).lte(orderDrugPostsaleDetailRequest.getRefundEndTime());
            }
            if (Objects.nonNull(orderDrugPostsaleDetailRequest.getReturnedStartTime()) && Objects.nonNull(orderDrugPostsaleDetailRequest.getReturnedEndTime())) {
                cri.and("returnedAt").gte(orderDrugPostsaleDetailRequest.getReturnedStartTime()).lte(orderDrugPostsaleDetailRequest.getReturnedEndTime());
            }
            criteria.and("postsaleMongoDOList").exists(Boolean.TRUE).elemMatch(cri);
        } else {
            criteria.and("postsaleMongoDOList").exists(Boolean.TRUE);
        }
        if (StringUtil.isNotEmpty(orderDrugPostsaleDetailRequest.getSkuCode()) || StringUtil.isNotEmpty(orderDrugPostsaleDetailRequest.getSkuName())) {
            Criteria cri = Criteria.where("id").exists(Boolean.TRUE);
            if (StringUtil.isNotEmpty(orderDrugPostsaleDetailRequest.getSkuCode())) {
                cri.and("skuCode").is(orderDrugPostsaleDetailRequest.getSkuCode());
            }
            if (StringUtil.isNotEmpty(orderDrugPostsaleDetailRequest.getSkuName())) {
                cri.and("skuName").regex(orderDrugPostsaleDetailRequest.getSkuName());
            }
            criteria.and("postsaleItemMongoDOList").elemMatch(cri);
        }
        if (StringUtil.isNotEmpty(orderDrugPostsaleDetailRequest.getOrderSn())) {
            criteria.and("orderBaseInfo.orderSn").is(orderDrugPostsaleDetailRequest.getOrderSn());
        }
        if (StringUtil.isNotEmpty(orderDrugPostsaleDetailRequest.getPayTransactionId())) {
            criteria.and("orderBaseInfo.payTransactionId").is(orderDrugPostsaleDetailRequest.getPayTransactionId());
        }
        if (Objects.nonNull(orderDrugPostsaleDetailRequest.getStoreId())) {
            criteria.and("orderBaseInfo.storeId").is(orderDrugPostsaleDetailRequest.getStoreId());
        }
        if (Objects.nonNull(orderDrugPostsaleDetailRequest.getSuppllierId())) {
            criteria.and("orderBaseInfo.supplierId").is(orderDrugPostsaleDetailRequest.getSuppllierId());
        }
        if (Objects.nonNull(orderDrugPostsaleDetailRequest.getPayChannelType())) {
            criteria.and("orderBaseInfo.payChannel").is(orderDrugPostsaleDetailRequest.getPayChannelType());
        }
        if (Objects.nonNull(orderDrugPostsaleDetailRequest.getOrderType())) {
            criteria.and("orderBaseInfo.orderType").is(orderDrugPostsaleDetailRequest.getOrderType());
        } else {
            criteria.and("orderBaseInfo.orderType").nin(Lists.newArrayList(OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode(), OrderTypeEnum.VIRTUAL_ORDER.getCode()));
        }
        if (Objects.nonNull(orderDrugPostsaleDetailRequest.getBackCategoryId())) {
            criteria.and("orderItemList").elemMatch(Criteria.where("productCategoryId").is(orderDrugPostsaleDetailRequest.getBackCategoryId()));
        }
        if (Objects.nonNull(orderDrugPostsaleDetailRequest.getDeliveryStartTime()) && Objects.nonNull(orderDrugPostsaleDetailRequest.getDeliveryEndTime())) {
            criteria.and("orderBaseInfo.deliveryTime").gte(orderDrugPostsaleDetailRequest.getDeliveryStartTime()).lte(orderDrugPostsaleDetailRequest.getDeliveryEndTime());
        }
        if (CollectionUtil.isNotEmpty(orderDrugPostsaleDetailRequest.getDoctorIds())) {
            criteria.and("orderItemList.doctorId").in(orderDrugPostsaleDetailRequest.getDoctorIds());
        }
        return mongoTemplate.find(Query.query(criteria).with(Sort.by(Sort.Order.desc("postsaleMongoDOList.createdAt"))), OrderInfoMongoDO.class);
    }

    @Override
    public Pair<List<OrderFreightIncomeDetailVO>, Long> queryOrderFreightIncomeDetail(OrderFreightIncomeDetailRequest orderFreightIncomeDetailRequest, Boolean isPage) {
        Criteria criteria = Criteria.where("_id").exists(true)
                .and("orderBaseInfo.payStatus").gt(PayStatusEnum.NOT_PAID.getCode())
                .and("orderBaseInfo.deliveryAmount").gt(0);
        if (StringUtil.isNotEmpty(orderFreightIncomeDetailRequest.getOrderSn())) {
            criteria.and("orderBaseInfo.orderSn").is(orderFreightIncomeDetailRequest.getOrderSn());
        }
        if (StringUtil.isNotEmpty(orderFreightIncomeDetailRequest.getPayTransactionId())) {
            criteria.and("orderBaseInfo.payTransactionId").is(orderFreightIncomeDetailRequest.getPayTransactionId());
        }
        if (Objects.nonNull(orderFreightIncomeDetailRequest.getStoreId())) {
            criteria.and("orderBaseInfo.storeId").is(orderFreightIncomeDetailRequest.getStoreId());
        }
        if (Objects.nonNull(orderFreightIncomeDetailRequest.getSuppllierId())) {
            criteria.and("orderBaseInfo.supplierId").is(orderFreightIncomeDetailRequest.getSuppllierId());
        }
        if (Objects.nonNull(orderFreightIncomeDetailRequest.getPayChannelType())) {
            criteria.and("orderBaseInfo.payChannel").is(orderFreightIncomeDetailRequest.getPayChannelType());
        }
        if (Objects.nonNull(orderFreightIncomeDetailRequest.getOrderType())) {
            criteria.and("orderBaseInfo.orderType").is(orderFreightIncomeDetailRequest.getOrderType());
        } else {
            criteria.and("orderBaseInfo.orderType").nin(Lists.newArrayList(OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode(), OrderTypeEnum.VIRTUAL_ORDER.getCode()), OrderTypeEnum.PARENT_ORDER_TYPE.getCode());
        }
        if (Objects.nonNull(orderFreightIncomeDetailRequest.getCreateStartTime()) && Objects.nonNull(orderFreightIncomeDetailRequest.getCreateEndTime())) {
            criteria.and("orderBaseInfo.createdAt").gte(orderFreightIncomeDetailRequest.getCreateStartTime()).lte(orderFreightIncomeDetailRequest.getCreateEndTime());
        }
        if (Objects.nonNull(orderFreightIncomeDetailRequest.getPayStartTime()) && Objects.nonNull(orderFreightIncomeDetailRequest.getPayEndTime())) {
            criteria.and("orderBaseInfo.paymentTime").gte(orderFreightIncomeDetailRequest.getPayStartTime()).lte(orderFreightIncomeDetailRequest.getPayEndTime());
        }
        ProjectionOperation operation = Aggregation.project("orderBaseInfo.orderSn")
                .and("orderBaseInfo.storeId").as("storeId")
                .and("orderBaseInfo.supplierId").as("supplierId")
                .and("orderBaseInfo.orderType").as("orderType")
                .and("orderBaseInfo.deliveryAmount").as("freightAmount")
                .and("orderBaseInfo.createdAt").as("createdAt")
                .and("orderBaseInfo.payStatus").as("payStatus")
                .and("orderBaseInfo.paymentTime").as("payTime")
                .and("orderBaseInfo.payChannel").as("payChannelType")
                .and("orderBaseInfo.payTransactionId").as("payTransactionId")
                .and("orderBaseInfo.orderSubStatus").as("orderSubStatus");
        Aggregation aggregation;
        Long totalcount = 0L;
        if (isPage) {
            AggregationOptions options = AggregationOptions.builder()
                    .allowDiskUse(true)  // 允许使用磁盘
                    .build();
            aggregation = Aggregation.newAggregation(
                    Aggregation.match(criteria),
                    Aggregation.unwind("orderBaseInfo"),
                    Aggregation.sort(Sort.Direction.DESC, "orderBaseInfo.createdAt"),
                    Aggregation.skip((orderFreightIncomeDetailRequest.getPageNo() - 1) * orderFreightIncomeDetailRequest.getPageSize()),
                    Aggregation.limit(orderFreightIncomeDetailRequest.getPageSize()),
                    operation).withOptions(options);
            //查询总记录数
            Aggregation totalCountAggregation = Aggregation.newAggregation(
                    Aggregation.match(criteria),
                    Aggregation.unwind("orderBaseInfo"),
                    Aggregation.group().count().as("totalCount"));
            AggregationResults<OrderFreightIncomeDetailVO> aggregationResults = mongoTemplate.aggregate(totalCountAggregation, "order_detail_info", OrderFreightIncomeDetailVO.class);
            if (Objects.nonNull(aggregationResults) && Objects.nonNull(aggregationResults.getUniqueMappedResult())) {
                totalcount = aggregationResults.getUniqueMappedResult().getTotalCount();
            }
        } else {
            AggregationOptions options = AggregationOptions.builder()
                    .allowDiskUse(true)  // 允许使用磁盘
                    .build();
            aggregation = Aggregation.newAggregation(
                    Aggregation.match(criteria),
                    Aggregation.unwind("orderBaseInfo"),
                    Aggregation.sort(Sort.Direction.DESC, "orderBaseInfo.createdAt"),
                    operation).withOptions(options);
        }
        List<OrderFreightIncomeDetailVO> orderAgreementDetailVOList = mongoTemplate.aggregate(aggregation, "order_detail_info", OrderFreightIncomeDetailVO.class).getMappedResults();
        return Pair.of(orderAgreementDetailVOList, totalcount);
    }

    @Override
    public Pair<List<OrderFreightPostsaleDetailVO>, Long> queryOrderFreightPostsaleDetail(OrderFreightPostsaleDetailRequest orderFreightPostsaleDetailRequest, Boolean isPage) {
        Criteria criteria = Criteria.where("_id").exists(true)
                .and("postsaleMongoDOList").exists(true)
                .and("postsaleMongoDOList.freightShould").gt(0);
        if (StringUtil.isNotEmpty(orderFreightPostsaleDetailRequest.getPostsaleSn())) {
            criteria.and("postsaleMongoDOList.postsaleSn").is(orderFreightPostsaleDetailRequest.getPostsaleSn());
        }
        if (StringUtil.isNotEmpty(orderFreightPostsaleDetailRequest.getOrderSn())) {
            criteria.and("orderBaseInfo.orderSn").is(orderFreightPostsaleDetailRequest.getOrderSn());
        }
        if (StringUtil.isNotEmpty(orderFreightPostsaleDetailRequest.getPayTransactionId())) {
            criteria.and("orderBaseInfo.payTransactionId").is(orderFreightPostsaleDetailRequest.getPayTransactionId());
        }
        if (Objects.nonNull(orderFreightPostsaleDetailRequest.getStoreId())) {
            criteria.and("orderBaseInfo.storeId").is(orderFreightPostsaleDetailRequest.getStoreId());
        }
        if (Objects.nonNull(orderFreightPostsaleDetailRequest.getSuppllierId())) {
            criteria.and("orderBaseInfo.supplierId").is(orderFreightPostsaleDetailRequest.getSuppllierId());
        }
        if (Objects.nonNull(orderFreightPostsaleDetailRequest.getPayChannelType())) {
            criteria.and("orderBaseInfo.payChannel").is(orderFreightPostsaleDetailRequest.getPayChannelType());
        }
        if (Objects.nonNull(orderFreightPostsaleDetailRequest.getOrderType())) {
            criteria.and("orderBaseInfo.orderType").is(orderFreightPostsaleDetailRequest.getOrderType());
        } else {
            criteria.and("orderBaseInfo.orderType").nin(Lists.newArrayList(OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode(), OrderTypeEnum.VIRTUAL_ORDER.getCode()));
        }
        if (Objects.nonNull(orderFreightPostsaleDetailRequest.getCreateStartTime()) && Objects.nonNull(orderFreightPostsaleDetailRequest.getCreateEndTime())) {
            criteria.and("orderBaseInfo.createdAt").gte(orderFreightPostsaleDetailRequest.getCreateStartTime()).lte(orderFreightPostsaleDetailRequest.getCreateEndTime());
        }
        if (Objects.nonNull(orderFreightPostsaleDetailRequest.getPayStartTime()) && Objects.nonNull(orderFreightPostsaleDetailRequest.getPayEndTime())) {
            criteria.and("orderBaseInfo.paymentTime").gte(orderFreightPostsaleDetailRequest.getPayStartTime()).lte(orderFreightPostsaleDetailRequest.getPayEndTime());
        }
        if (Objects.nonNull(orderFreightPostsaleDetailRequest.getRefundStartTime()) && Objects.nonNull(orderFreightPostsaleDetailRequest.getRefundEndTime())) {
            criteria.and("postsaleMongoDOList.refundAt").gte(orderFreightPostsaleDetailRequest.getRefundStartTime()).lte(orderFreightPostsaleDetailRequest.getRefundEndTime());
        }
        ProjectionOperation operation = Aggregation.project("orderBaseInfo.orderSn")
                .and("postsaleMongoDOList.postsaleSn").as("postsaleSn")
                .and("orderBaseInfo.storeId").as("storeId")
                .and("orderBaseInfo.supplierId").as("supplierId")
                .and("orderBaseInfo.orderType").as("orderType")
                .and("postsaleMongoDOList.freightReal").as("freightPayAmount")
                .and("postsaleMongoDOList.freightShould").as("freightShouldReturnAmount")
                .and("postsaleMongoDOList.freightReturn").as("freightReturnAmount")
                .and("postsaleMongoDOList.createdAt").as("createdAt")
                .and("orderBaseInfo.payStatus").as("payStatus")
                .and("orderBaseInfo.paymentTime").as("payTime")
                .and("orderBaseInfo.payChannel").as("payChannelType")
                .and("orderBaseInfo.payTransactionId").as("payTransactionId")
                .and("postsaleMongoDOList.refundAt").as("refundAt")
                .and("postsaleMongoDOList.postsaleStatus").as("postsaleStatus");
        Aggregation aggregation;
        Long totalcount = 0L;
        if (isPage) {
            AggregationOptions options = AggregationOptions.builder()
                    .allowDiskUse(true)  // 允许使用磁盘
                    .build();
            aggregation = Aggregation.newAggregation(
                    Aggregation.unwind("postsaleMongoDOList"),
                    Aggregation.match(criteria),
                    Aggregation.sort(Sort.Direction.DESC, "postsaleMongoDOList.createdAt"),
                    Aggregation.skip((orderFreightPostsaleDetailRequest.getPageNo() - 1) * orderFreightPostsaleDetailRequest.getPageSize()),
                    Aggregation.limit(orderFreightPostsaleDetailRequest.getPageSize()),
                    operation).withOptions(options);
            //查询总记录数
            Aggregation totalCountAggregation = Aggregation.newAggregation(
                    Aggregation.unwind("postsaleMongoDOList"),
                    Aggregation.match(criteria),
                    Aggregation.group().count().as("totalCount"));
            AggregationResults<OrderFreightPostsaleDetailVO> aggregationResults = mongoTemplate.aggregate(totalCountAggregation, "order_detail_info", OrderFreightPostsaleDetailVO.class);
            if (Objects.nonNull(aggregationResults) && Objects.nonNull(aggregationResults.getUniqueMappedResult())) {
                totalcount = aggregationResults.getUniqueMappedResult().getTotalCount();
            }
        } else {
            AggregationOptions options = AggregationOptions.builder()
                    .allowDiskUse(true)  // 允许使用磁盘
                    .build();
            aggregation = Aggregation.newAggregation(
                    Aggregation.unwind("postsaleMongoDOList"),
                    Aggregation.match(criteria),
                    Aggregation.sort(Sort.Direction.DESC, "postsaleMongoDOList.createdAt"),
                    operation).withOptions(options);
        }
        List<OrderFreightPostsaleDetailVO> orderFreightPostsaleDetailVOS = mongoTemplate.aggregate(aggregation, "order_detail_info", OrderFreightPostsaleDetailVO.class).getMappedResults();
        return Pair.of(orderFreightPostsaleDetailVOS, totalcount);
    }


    /**
     * CMS订单列表查询
     *
     * @param cmsOrderRequest
     * @return
     */
    @Override
    public Pair<List<OrderBaseInfoVO>, Long> queryOrderInfo(CmsOrderRequest cmsOrderRequest, Boolean isPage) {
        Criteria criteria = Criteria.where("_id").exists(Boolean.TRUE);
        if (Objects.nonNull(cmsOrderRequest.getOrderCreateStartTime()) && Objects.nonNull(cmsOrderRequest.getOrderCreateEndTime())) {
            criteria.and("orderBaseInfo.createdAt").gte(cmsOrderRequest.getOrderCreateStartTime()).lte(cmsOrderRequest.getOrderCreateEndTime());
        }
        if (!StrUtil.hasBlank(cmsOrderRequest.getOrderSn())) {
            criteria.and("orderBaseInfo.orderSn").is(cmsOrderRequest.getOrderSn());
        }
        if (!StrUtil.hasBlank(cmsOrderRequest.getParentOrderSn())) {
            criteria.and("orderBaseInfo.parentOrderSn").is(cmsOrderRequest.getParentOrderSn());
        }
        if (Objects.nonNull(cmsOrderRequest.getUserId())) {
            criteria.and("orderBaseInfo.userId").is(cmsOrderRequest.getUserId());
        }
        if (!StrUtil.hasBlank(cmsOrderRequest.getReceiverName())) {
            Pattern pattern = Pattern.compile("^.*" + cmsOrderRequest.getReceiverName() + ".*$", Pattern.CASE_INSENSITIVE);
            criteria.and("orderReceiverInfoMongo.receiverName").regex(pattern);
        }
        if (!StrUtil.hasBlank(cmsOrderRequest.getUserPhone())) {
            criteria.and("orderReceiverInfoMongo.phone").is(cmsOrderRequest.getUserPhone());
        }
        if (Objects.nonNull(cmsOrderRequest.getStoreId())) {
            criteria.and("orderBaseInfo.storeId").is(cmsOrderRequest.getStoreId());
        }
        if (Objects.nonNull(cmsOrderRequest.getSupplierId())) {
            criteria.and("orderBaseInfo.supplierId").is(cmsOrderRequest.getSupplierId());
        }
        if (Objects.nonNull(cmsOrderRequest.getOrderType())) {
            criteria.and("orderBaseInfo.orderType").is(cmsOrderRequest.getOrderType());
        }
        if (CollectionUtil.isNotEmpty(cmsOrderRequest.getOrderTypeList())) {
            criteria.and("orderBaseInfo.orderType").in(cmsOrderRequest.getOrderTypeList());
        }
        if (!StrUtil.hasBlank(cmsOrderRequest.getPayTransactionId())) {
            criteria.and("orderBaseInfo.payTransactionId").is(cmsOrderRequest.getPayTransactionId());
        }
        if (Objects.nonNull(cmsOrderRequest.getOrderSubStatus())) {
            criteria.and("orderBaseInfo.orderSubStatus").in(cmsOrderRequest.getOrderSubStatusList());
        }
        if (Objects.nonNull(cmsOrderRequest.getInvoiceStatus())) {
            criteria.and("orderInvoiceMongoDOList.invoiceStatus").is(cmsOrderRequest.getInvoiceStatus());
        }
        if (Objects.nonNull(cmsOrderRequest.getBusinessId())) {
            criteria.and("orderItemList.businessId").is(cmsOrderRequest.getBusinessId());
        }
        if (Objects.nonNull(cmsOrderRequest.getPayStartTime()) && Objects.nonNull(cmsOrderRequest.getPayEndTime())) {
            criteria.and("orderBaseInfo.paymentTime").gte(cmsOrderRequest.getPayStartTime()).lte(cmsOrderRequest.getPayEndTime());
        }
        if (Objects.nonNull(cmsOrderRequest.getDeliveryStartTime()) && Objects.nonNull(cmsOrderRequest.getDeliveryEndTime())) {
            criteria.and("orderBaseInfo.deliveryTime").gte(cmsOrderRequest.getDeliveryStartTime()).lte(cmsOrderRequest.getDeliveryEndTime());
        }
        if (Objects.nonNull(cmsOrderRequest.getRefundStartTime()) && Objects.nonNull(cmsOrderRequest.getRefundEndTime())) {
            criteria.and("postsaleMongoDOList.refundAt").gte(cmsOrderRequest.getRefundStartTime()).lte(cmsOrderRequest.getRefundEndTime());
        }
        if (CollectionUtil.isNotEmpty(cmsOrderRequest.getDoctorIds())) {
            criteria.and("orderItemList.doctorId").in(cmsOrderRequest.getDoctorIds());
        }
        ProjectionOperation operation = Aggregation.project("orderBaseInfo.orderSn")
                .and("orderBaseInfo.parentOrderSn").as("parentOrderSn")
                .and("orderBaseInfo.orderType").as("orderType")
                .and("orderBaseInfo.storeId").as("storeId")
                .and("orderBaseInfo.supplierId").as("supplierId")
                .and("orderBaseInfo.orderStatus").as("orderStatus")
                .and("orderBaseInfo.orderSubStatus").as("orderSubStatus")
                .and("orderBaseInfo.payStatus").as("payStatus")
                .and("orderBaseInfo.userId").as("userId")
                .and("orderBaseInfo.payTransactionId").as("payTransactionId")
                .and("orderBaseInfo.payChannel").as("payChannel")
                .and("orderBaseInfo.payTotalAmount").as("payTotalAmount")
                .and("orderBaseInfo.deliveryAmount").as("deliveryAmount")
                .and("orderBaseInfo.productTotalAmount").as("productTotalAmount")
                .and("orderBaseInfo.originalTotalAmount").as("originalTotalAmount")
                .and("orderBaseInfo.paymentTime").as("paymentTime")
                .and("orderBaseInfo.deliveryTime").as("deliveryTime")
                .and("orderBaseInfo.createdAt").as("createdAt")
                .and("logisticsOrderMongoDO.deliveryId").as("deliveryId")
                .and("orderReceiverInfoMongo.receiverName").as("receiverName")
                .and("orderReceiverInfoMongo.phone").as("phone")
                .and("orderItemList.businessId").as("businessId")
                .and("orderInvoiceMongoDOList.invoiceStatus").as("invoiceStatus")
                .and("postsaleMongoDOList.postsaleStatus").as("postsaleStatus")
                .and("postsaleMongoDOList.returnPrice").as("returnPrice")
                .and("postsaleMongoDOList.refundAt").as("refundAt")
                .and("orderItemList.doctorId").as("doctorId");
        Aggregation aggregation;
        Long totalcount = 0L;
        if (isPage) {
            AggregationOptions options = AggregationOptions.builder()
                    .allowDiskUse(true)  // 允许使用磁盘
                    .build();
            aggregation = Aggregation.newAggregation(
                    Aggregation.match(criteria),
                    Aggregation.sort(Sort.Direction.DESC, "orderBaseInfo.createdAt"),
                    Aggregation.skip((cmsOrderRequest.getPageNo() - 1) * cmsOrderRequest.getPageSize()),
                    Aggregation.limit(cmsOrderRequest.getPageSize()),
                    operation).withOptions(options);
            //查询总记录数
            Aggregation totalCountAggregation = Aggregation.newAggregation(
                    Aggregation.match(criteria),
                    Aggregation.group().count().as("totalCount"));
            AggregationResults<OrderBaseInfoVO> aggregationResults = mongoTemplate.aggregate(totalCountAggregation, "order_detail_info", OrderBaseInfoVO.class);
            if (Objects.nonNull(aggregationResults) && Objects.nonNull(aggregationResults.getUniqueMappedResult())) {
                totalcount = aggregationResults.getUniqueMappedResult().getTotalCount();
            }
        } else {
            AggregationOptions options = AggregationOptions.builder()
                    .allowDiskUse(true)  // 允许使用磁盘
                    .build();
            aggregation = Aggregation.newAggregation(
                    Aggregation.match(criteria),
                    Aggregation.sort(Sort.Direction.DESC, "postsaleMongoDOList.createdAt"),
                    operation).withOptions(options);
        }
        List<OrderBaseInfoVO> orderBaseInfoVOList = mongoTemplate.aggregate(aggregation, "order_detail_info", OrderBaseInfoVO.class).getMappedResults();
        return Pair.of(orderBaseInfoVOList, totalcount);
    }

    /**
     * 修改订单mongo数据
     *
     * @param orderDO
     */
    @Override
    public void updateOrderMongoDO(OrderDO orderDO) {
        if (Objects.isNull(orderDO) || Objects.isNull(orderDO.getOrderSn())) {
            return;
        }
        OrderInfoMongoDO orderInfoMongoDO = this.findByOrderSn(orderDO.getOrderSn());
        if (Objects.isNull(orderInfoMongoDO)) {
            return;
        }
        OrderInfoMongoDO.OrderMongoDO orderMongoDO = BeanUtil.copyProperties(orderDO, OrderInfoMongoDO.OrderMongoDO.class);
        Criteria criteria = Criteria.where("orderBaseInfo.orderSn").is(orderDO.getOrderSn()).and("delFlag").is(Boolean.FALSE);
        Update update = new Update().set("orderBaseInfo", orderMongoDO);
        mongoTemplate.updateFirst(Query.query(criteria), update, OrderInfoMongoDO.class);
        log.info("updateOrderMongoDO success,omsOrderDO:{}", JSONObject.toJSONString(orderDO));
    }

    /**
     * 修改订单明细mongo数据
     *
     * @param orderItemDOList
     */
    @Override
    public void updateOrderItemMongoDO(List<OrderItemDO> orderItemDOList) {
        if (CollectionUtil.isEmpty(orderItemDOList)) {
            return;
        }
        Map<String, List<OrderItemDO>> orderSnAndOrderItemDOListMap = orderItemDOList.stream().collect(Collectors.groupingBy(OrderItemDO::getOrderSn));
        Set<String> orderSnList = orderSnAndOrderItemDOListMap.keySet();
        Map<String, List<OrderInfoMongoDO>> orderSnAndOrderInfoMongoDOMap = findByOrderSnList(orderSnList).stream().collect(Collectors.groupingBy(orderInfoMongoDO -> orderInfoMongoDO.getOrderBaseInfo().getOrderSn()));
        for (String orderSn : orderSnList) {
            List<OrderInfoMongoDO> orderInfoMongoDOList = orderSnAndOrderInfoMongoDOMap.get(orderSn);
            if (CollectionUtil.isEmpty(orderInfoMongoDOList)) {
                continue;
            }
            OrderInfoMongoDO orderInfoMongoDO = orderInfoMongoDOList.get(0);
            List<OrderItemDO> itemDOList = orderSnAndOrderItemDOListMap.get(orderSn);
            Criteria criteria = Criteria.where("orderBaseInfo.orderSn").is(orderSn).and("delFlag").is(Boolean.FALSE);
            List<OrderInfoMongoDO.OrderItemMongoDO> orderItemMongoDOList = orderInfoMongoDO.getOrderItemList();
            if (CollectionUtil.isNotEmpty(orderItemMongoDOList)) {
                orderItemMongoDOList = orderItemMongoDOList.stream().filter(s -> !itemDOList.stream().anyMatch(i -> s.getId().equals(i.getId()))).collect(Collectors.toList());
            }
            orderItemMongoDOList.addAll(BeanUtil.copyToList(itemDOList, OrderInfoMongoDO.OrderItemMongoDO.class));
            mongoTemplate.updateFirst(new Query(criteria), new Update().set("orderItemList", orderItemMongoDOList), OrderInfoMongoDO.class);
        }
        log.info("updateOrderItemMongoDO success,orderItemDOList:{}", JSONObject.toJSONString(orderItemDOList));
    }

    /**
     * 修改订单明细政策mongo数据
     *
     * @param omsOrderSkuIncentivePolicyDOList
     */
    @Override
    public void updateOrderSkuPolicyDO(List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyDOList) {
        if (CollectionUtil.isEmpty(omsOrderSkuIncentivePolicyDOList)) {
            return;
        }
        Map<String, List<OmsOrderSkuIncentivePolicyDO>> orderSnAndOrderSkuPolicyDOListMap = omsOrderSkuIncentivePolicyDOList.stream().collect(Collectors.groupingBy(OmsOrderSkuIncentivePolicyDO::getOrderSn));
        Set<String> orderSnList = orderSnAndOrderSkuPolicyDOListMap.keySet();
        Map<String, List<OrderInfoMongoDO>> orderSnAndOrderInfoMongoDOMap = findByOrderSnList(orderSnList).stream().collect(Collectors.groupingBy(orderInfoMongoDO -> orderInfoMongoDO.getOrderBaseInfo().getOrderSn()));
        for (String orderSn : orderSnList) {
            List<OrderInfoMongoDO> orderInfoMongoDOList = orderSnAndOrderInfoMongoDOMap.get(orderSn);
            if (CollectionUtil.isEmpty(orderInfoMongoDOList)) {
                continue;
            }
            OrderInfoMongoDO orderInfoMongoDO = orderInfoMongoDOList.get(0);
            if (CollectionUtil.isEmpty(orderInfoMongoDO.getOrderSkuIncentivePolicyMongoDOList())) {
                continue;
            }
            List<OmsOrderSkuIncentivePolicyDO> orderSkuIncentivePolicyDOList = orderSnAndOrderSkuPolicyDOListMap.get(orderSn);
            if (CollectionUtil.isEmpty(orderSkuIncentivePolicyDOList)) {
                continue;
            }
            Map<Long, OmsOrderSkuIncentivePolicyDO> incentivePolicyDOMap = orderSkuIncentivePolicyDOList.stream().collect(Collectors.toMap(OmsOrderSkuIncentivePolicyDO::getId, Function.identity()));
            List<OrderInfoMongoDO.OrderSkuIncentivePolicyMongoDO> orderSkuIncentivePolicyMongoDOList = orderInfoMongoDO.getOrderSkuIncentivePolicyMongoDOList();
            for (OrderInfoMongoDO.OrderSkuIncentivePolicyMongoDO orderSkuIncentivePolicyMongoDO : orderSkuIncentivePolicyMongoDOList) {
                OmsOrderSkuIncentivePolicyDO policyDO = incentivePolicyDOMap.get(orderSkuIncentivePolicyMongoDO.getId());
                if (Objects.isNull(policyDO) || StrUtil.isEmpty(policyDO.getReturnSaleFeeInfo())) {
                    continue;
                }
                orderSkuIncentivePolicyMongoDO.setReturnQuantity(policyDO.getQuantity());
                orderSkuIncentivePolicyMongoDO.setReturnPrice(policyDO.getReturnPrice());
                PostSaleInfoDTO postSaleInfoDTO = JSONObject.parseObject(policyDO.getReturnSaleFeeInfo(), PostSaleInfoDTO.class);
                orderSkuIncentivePolicyMongoDO.setMedicineRefund(postSaleInfoDTO.getMedicineFee());
                orderSkuIncentivePolicyMongoDO.setPloicyRefund(postSaleInfoDTO.getPolicyFee());
                orderSkuIncentivePolicyMongoDO.setServiceRoundOffRefund(postSaleInfoDTO.getServiceRoundOffFee());
                orderSkuIncentivePolicyMongoDO.setDoctorSelfSetRefund(postSaleInfoDTO.getDoctorSelfSetFee());
            }
            Criteria criteria = Criteria.where("orderBaseInfo.orderSn").is(orderSn).and("delFlag").is(Boolean.FALSE);
            mongoTemplate.updateFirst(new Query(criteria), new Update().set("orderSkuIncentivePolicyMongoDOList", orderSkuIncentivePolicyMongoDOList), OrderInfoMongoDO.class);
        }
        log.info("updateOrderSkuPolicyDO success,omsOrderSkuIncentivePolicyDOList:{}", JSONObject.toJSONString(omsOrderSkuIncentivePolicyDOList));
    }

    /**
     * 修改订单收货mongo数据
     *
     * @param orderReceiverMongoDO
     */
    @Override
    public void updateOrderReceiverMongoDO(OrderInfoMongoDO.OrderReceiverMongoDO orderReceiverMongoDO) {
        if (Objects.isNull(orderReceiverMongoDO)) {
            return;
        }
        OrderInfoMongoDO orderInfoMongoDO = this.findByParentOrderSn(orderReceiverMongoDO.getOrderSn());
        if (Objects.isNull(orderInfoMongoDO)) {
            return;
        }
        Criteria criteria = Criteria.where("orderBaseInfo.parentOrderSn").is(orderReceiverMongoDO.getOrderSn()).and("delFlag").is(Boolean.FALSE);
        Update update = new Update().set("orderReceiverInfoMongo", orderReceiverMongoDO);
        mongoTemplate.updateMulti(new Query(criteria), update, OrderInfoMongoDO.class);
        log.info("updateOrderReceiverMongoDO success,orderReceiverDO:{}", JSONObject.toJSONString(orderReceiverMongoDO));
    }

    /**
     * 修改订单发票mongo数据
     *
     * @param orderInvoiceMongoDO
     */
    @Override
    public void updateOrderInvoiceMongoDO(OrderInfoMongoDO.OrderInvoiceMongoDO orderInvoiceMongoDO) {
        if (Objects.isNull((orderInvoiceMongoDO))) {
            return;
        }
        OrderInfoMongoDO orderInfoMongoDO = this.findByOrderSn(orderInvoiceMongoDO.getOrderSn());
        if (Objects.isNull(orderInfoMongoDO)) {
            log.warn("订单mongo主表信息为空，不处理订单发票信息，订单编号：{}", orderInvoiceMongoDO.getOrderSn());
            return;
        }
        List<OrderInfoMongoDO.OrderInvoiceMongoDO> orderInvoiceMongoDOList = Optional.ofNullable(orderInfoMongoDO.getOrderInvoiceMongoDOList()).orElse(Lists.newArrayList());
        if (CollectionUtil.isNotEmpty(orderInvoiceMongoDOList)) {
            orderInvoiceMongoDOList = orderInvoiceMongoDOList.stream().filter(s -> !s.getId().equals(orderInvoiceMongoDO.getId())).collect(Collectors.toList());
        }
        // 如果开票成功，则修改时间即为开票时间
        if (InvoiceStatusEnum.INVOICE_SUCCESS.getCode().equals(orderInvoiceMongoDO.getInvoiceStatus())) {
            orderInvoiceMongoDO.setIssueTime(Date.from(orderInvoiceMongoDO.getChangedAt().atZone(ZoneId.systemDefault()).toInstant()));
        }
        orderInvoiceMongoDOList.add(orderInvoiceMongoDO);
        Criteria criteria = Criteria.where("orderBaseInfo.orderSn").is(orderInvoiceMongoDO.getOrderSn()).and("delFlag").is(Boolean.FALSE);
        mongoTemplate.updateFirst(new Query(criteria), new Update().set("orderInvoiceMongoDOList", orderInvoiceMongoDOList), OrderInfoMongoDO.class);
        log.info("updateOrderInvoiceMongoDO success,orderInvoiceMongoDO:{}", JSONObject.toJSONString(orderInvoiceMongoDO));
    }

    /**
     * 修改订单物流mongo数据
     *
     * @param logisticsOrderDO
     */
    @Override
    public void updateLogisticsOrderMongoDO(OrderInfoMongoDO.LogisticsOrderMongoDO logisticsOrderDO) {
        if (Objects.isNull(logisticsOrderDO)) {
            log.warn("订单物流信息为空，不处理");
            return;
        }
        OrderInfoMongoDO orderInfoMongoDO = this.findByOrderSn(logisticsOrderDO.getOrderSn());
        if (Objects.isNull(orderInfoMongoDO)) {
            log.warn("订单mongo主表信息为空，不处理订单物流信息，订单编号：{}", logisticsOrderDO.getOrderSn());
            return;
        }
        Criteria criteria = Criteria.where("orderBaseInfo.orderSn").is(logisticsOrderDO.getOrderSn()).and("delFlag").is(Boolean.FALSE);
        if (Objects.nonNull(logisticsOrderDO.getLogisticsCompanyId())) {
            LogisticsCompanyDO logisticsCompany = logisticsCompanyService.getLogisticsCompanyById(logisticsOrderDO.getLogisticsCompanyId());
            Optional.ofNullable(logisticsCompany).ifPresent(company -> logisticsOrderDO.setLogisticsCompanyName(company.getName()));
        }
        Update update = new Update().set("logisticsOrderMongoDO", logisticsOrderDO);
        mongoTemplate.updateFirst(new Query(criteria), update, OrderInfoMongoDO.class);
        log.info("updateLogisticsOrderMongoDO success,logisticsOrderDO:{}", JSONObject.toJSONString(logisticsOrderDO));
    }

    /**
     * 同步订单关联售后订单信息
     *
     * @param postsaleMongoDOList 同一订单的售后明细
     */
    @Override
    public void updatePostsaleMongoDO(List<OrderInfoMongoDO.PostsaleMongoDO> postsaleMongoDOList, String orderSn) {
        if (CollectionUtil.isEmpty(postsaleMongoDOList)) {
            return;
        }
        OrderInfoMongoDO orderInfoMongoDO = findByOrderSn(orderSn);
        if (Objects.isNull(orderInfoMongoDO)) {
            return;
        }
        List<OrderInfoMongoDO.PostsaleMongoDO> postsaleMongoDOS = Optional.ofNullable(orderInfoMongoDO.getPostsaleMongoDOList()).orElse(Lists.newArrayList());
        if (CollectionUtil.isNotEmpty(postsaleMongoDOS)) {
            postsaleMongoDOS = postsaleMongoDOS.stream().filter(s -> !postsaleMongoDOList.stream().anyMatch(i -> s.getId().equals(i.getId()))).collect(Collectors.toList());
        }
        postsaleMongoDOS.addAll(postsaleMongoDOList);
        Criteria criteria = Criteria.where("orderBaseInfo.orderSn").is(orderSn).and("delFlag").is(Boolean.FALSE);
        mongoTemplate.updateFirst(new Query(criteria), new Update().set("postsaleMongoDOList", postsaleMongoDOS), OrderInfoMongoDO.class);
        log.info("updatePostsaleMongoDO success,postsaleMongoDOList:{},orderSn:{}", JSONObject.toJSONString(postsaleMongoDOList), orderSn);
    }

    /**
     * 同步订单关联售后订单明细信息
     *
     * @param postsaleItemMongoDOList
     */
    @Override
    public void updatePostsaleItemMongoDO(List<OrderInfoMongoDO.PostsaleItemMongoDO> postsaleItemMongoDOList, String orderSn) {
        if (CollectionUtil.isEmpty(postsaleItemMongoDOList)) {
            return;
        }
        OrderInfoMongoDO orderInfoMongoDO = findByOrderSn(orderSn);
        if (Objects.isNull(orderInfoMongoDO)) {
            return;
        }
        List<OrderInfoMongoDO.PostsaleItemMongoDO> postsaleItemMongoDOS = Optional.ofNullable(orderInfoMongoDO.getPostsaleItemMongoDOList()).orElse(Lists.newArrayList());
        if (CollectionUtil.isNotEmpty(postsaleItemMongoDOS)) {
            postsaleItemMongoDOS = postsaleItemMongoDOS.stream().filter(s -> !postsaleItemMongoDOList.stream().anyMatch(i -> s.getId().equals(i.getId()))).collect(Collectors.toList());
        }
        postsaleItemMongoDOS.addAll(postsaleItemMongoDOList);
        Criteria criteria = Criteria.where("orderBaseInfo.orderSn").is(orderSn).and("delFlag").is(Boolean.FALSE);
        mongoTemplate.updateFirst(new Query(criteria), new Update().set("postsaleItemMongoDOList", postsaleItemMongoDOS), OrderInfoMongoDO.class);
        log.info("updatePostsaleItemMongoDO success,postsaleItemMongoDOList:{},orderSn:{}", JSONObject.toJSONString(postsaleItemMongoDOList), orderSn);
    }

    /**
     * 新增
     *
     * @param orderInfoMongoDO
     */
    @Override
    public void save(OrderInfoMongoDO orderInfoMongoDO) {
        mongoTemplate.save(orderInfoMongoDO);
    }

    /**
     * 批量新增
     *
     * @param orderInfoMongoDOList
     */
    @Override
    public void batchSave(List<OrderInfoMongoDO> orderInfoMongoDOList) {
        mongoTemplate.insertAll(orderInfoMongoDOList);
    }

    /**
     * 根据订单编号查询记录
     *
     * @param orderSn
     * @return
     */
    @Override
    public OrderInfoMongoDO findByOrderSn(String orderSn) {
        Criteria criteria = Criteria.where("orderBaseInfo.orderSn").is(orderSn).and("delFlag").is(Boolean.FALSE);
        return mongoTemplate.findOne(Query.query(criteria), OrderInfoMongoDO.class);
    }

    /**
     * 根据父订单编号查询记录
     *
     * @param parentOrderSn
     * @return
     */
    @Override
    public OrderInfoMongoDO findByParentOrderSn(String parentOrderSn) {
        Criteria criteria = Criteria.where("orderBaseInfo.parentOrderSn").is(parentOrderSn).and("delFlag").is(Boolean.FALSE);
        return mongoTemplate.findOne(Query.query(criteria), OrderInfoMongoDO.class);
    }

    /**
     * 根据订单编号查询记录
     *
     * @param orderSnList
     * @return
     */
    @Override
    public List<OrderInfoMongoDO> findByOrderSnList(Set<String> orderSnList) {
        Criteria criteria = Criteria.where("orderBaseInfo.orderSn").in(orderSnList).and("delFlag").is(Boolean.FALSE);
        return mongoTemplate.find(Query.query(criteria), OrderInfoMongoDO.class);
    }
}
