package com.drstrong.health.datasync.dao.mongodb.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.StrFormatter;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.datasync.dao.mongodb.OrderInfoMongoDAO;
import com.drstrong.health.datasync.dao.mybatis.mall.order.LogisticsCompanyMapper;
import com.drstrong.health.datasync.dao.mybatis.mall.postsale.PostsaleOrderMapper;
import com.drstrong.health.order.model.entity.OrderInfoMongoDO;
import com.drstrong.health.datasync.model.mall.order.entity.*;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderDO;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderItemDO;
import com.drstrong.health.order.model.entity.OrderItemDO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * @author huangpeng
 * @description OrderInfoMongoDAOImpl
 * @since 2024/2/4
 */
@Slf4j
@Component
public class OrderInfoMongoDAOImpl implements OrderInfoMongoDAO {

    @Autowired
    @Qualifier("mongoMallOrderTemplate")
    protected MongoTemplate mongoTemplate;

    @Resource
    private PostsaleOrderMapper postsaleOrderMapper;

    @Resource
    private LogisticsCompanyMapper logisticsCompanyMapper;

    /**
     * 保存所有的mongo数据
     */
    @Override
    public void saveOrUpdateOrderMongo(OrderInfoMongoDO orderInfoMongoDO) {
        OrderInfoMongoDO dbMongoDO = findByOrderSn(orderInfoMongoDO.getOrderBaseInfo().getOrderSn());
        if (Objects.nonNull(dbMongoDO)) {
            Criteria criteria = Criteria.where("_id").is(dbMongoDO.getId());
            Update update = new Update().set("orderBaseInfo", orderInfoMongoDO.getOrderBaseInfo())
                    .set("orderItemList", orderInfoMongoDO.getOrderItemList())
                    .set("orderReceiverInfoMongo", orderInfoMongoDO.getOrderReceiverInfoMongo())
                    .set("logisticsOrderMongoDO", orderInfoMongoDO.getLogisticsOrderMongoDO())
                    .set("orderInvoiceMongoDOList", orderInfoMongoDO.getOrderInvoiceMongoDOList())
                    .set("postsaleMongoDOList", orderInfoMongoDO.getPostsaleMongoDOList())
                    .set("postsaleItemMongoDOList", orderInfoMongoDO.getPostsaleItemMongoDOList());
            mongoTemplate.updateFirst(Query.query(criteria), update, OrderInfoMongoDO.class);
        } else {
            save(orderInfoMongoDO);
        }
    }

    /**
     * 保存订单mongo数据
     *
     * @param omsOrderDO
     */
    @Override
    public void saveOrUpdateOrderMongoDO(OmsOrderDO omsOrderDO) {
        if (Objects.isNull(omsOrderDO) || Objects.isNull(omsOrderDO.getOrderSn())) {
            return;
        }
        OrderInfoMongoDO orderInfoMongoDO = this.findByOrderSn(omsOrderDO.getOrderSn());
        OrderInfoMongoDO.OrderMongoDO orderMongoDO = BeanUtil.copyProperties(omsOrderDO, OrderInfoMongoDO.OrderMongoDO.class);
        if (Objects.nonNull(orderInfoMongoDO)) {
            Criteria criteria = Criteria.where("orderBaseInfo.orderSn").is(omsOrderDO.getOrderSn()).and("orderBaseInfo.delFlag").is(Boolean.FALSE);
            Update update = new Update().set("orderBaseInfo", orderMongoDO);
            mongoTemplate.updateFirst(Query.query(criteria), update, OrderInfoMongoDO.class);
        } else {
            //新增
            OrderInfoMongoDO infoMongoDO = OrderInfoMongoDO.builder()
                    .delFlag(Boolean.FALSE)
                    .orderBaseInfo(orderMongoDO)
                    .build();
            save(infoMongoDO);
        }
    }

    private Criteria buildBaseOrderCriteria(String orderSn) {
        return Criteria.where("orderBaseInfo.orderSn").is(orderSn).and("delFlag").is(Boolean.FALSE);
    }

    /**
     * 保存订单明细mongo数据
     *
     * @param omsOrderItemDO
     */
    @Override
    public void saveOrUpdateOrderItemMongoDO(OmsOrderItemDO omsOrderItemDO, String businessSn, Integer businessType) {
        if (Objects.isNull(omsOrderItemDO) || Objects.isNull(omsOrderItemDO.getOrderSn())) {
            return;
        }
        OrderInfoMongoDO orderInfoMongoDO = this.findByOrderSnIsNullThrowError(omsOrderItemDO.getOrderSn());
        // 存在更新,不存在新增
        List<OrderInfoMongoDO.OrderItemMongoDO> orderItemMongoDOList = orderInfoMongoDO.getOrderItemList();
        OrderInfoMongoDO.OrderItemMongoDO itemMongoDO = BeanUtil.copyProperties(omsOrderItemDO, OrderInfoMongoDO.OrderItemMongoDO.class, "labelDetail");
        List<OrderItemDO.SkuLabelInfo> labelDetailList = omsOrderItemDO.getLabelDetail();
        if (CollectionUtil.isNotEmpty(labelDetailList)) {
            itemMongoDO.setLabelDetail(labelDetailList);
        }
        itemMongoDO.setBusinessSn(businessSn);
        itemMongoDO.setBusinessType(businessType);
        if (CollectionUtil.isEmpty(orderItemMongoDOList)) {
            orderItemMongoDOList = Lists.newArrayList(itemMongoDO);
        } else {
            orderItemMongoDOList.removeIf(orderItemMongoDO -> Objects.equals(orderItemMongoDO.getId(), omsOrderItemDO.getId()));
            orderItemMongoDOList.add(itemMongoDO);
        }
        mongoTemplate.updateFirst(new Query(buildBaseOrderCriteria(omsOrderItemDO.getOrderSn())), new Update().set("orderItemList", orderItemMongoDOList), OrderInfoMongoDO.class);
    }

    /**
     * 保存订单收货mongo数据
     *
     * @param orderReceiverDO
     */
    @Override
    public void saveOrUpdateOrderReceiverMongoDO(OrderReceiverDO orderReceiverDO) {
        Update update = new Update().set("orderReceiverInfoMongo", BeanUtil.copyProperties(orderReceiverDO, OrderInfoMongoDO.OrderReceiverMongoDO.class));
        Query query = new Query(Criteria.where("orderBaseInfo.parentOrderSn").is(orderReceiverDO.getOrderSn()).and("delFlag").is(Boolean.FALSE));
        mongoTemplate.updateMulti(query, update, OrderInfoMongoDO.class);
    }

    /**
     * 保存订单发票mongo数据
     *
     * @param orderInvoiceDO
     */
    @Override
    public void saveOrUpdateOrderInvoiceMongoDO(OmsOrderInvoiceDO orderInvoiceDO) {
        OrderInfoMongoDO orderInfoMongoDO = this.findByOrderSnIsNullThrowError(orderInvoiceDO.getOrderSn());
        // 存在更新,不存在新增
        List<OrderInfoMongoDO.OrderInvoiceMongoDO> mongoDoOrderInvoiceMongoDOList = orderInfoMongoDO.getOrderInvoiceMongoDOList();
        OrderInfoMongoDO.OrderInvoiceMongoDO omsOrderItemPrescriptionMongoDO = BeanUtil.copyProperties(orderInvoiceDO, OrderInfoMongoDO.OrderInvoiceMongoDO.class);
        if (CollectionUtil.isEmpty(mongoDoOrderInvoiceMongoDOList)) {
            mongoDoOrderInvoiceMongoDOList = Lists.newArrayList(omsOrderItemPrescriptionMongoDO);
        } else {
            mongoDoOrderInvoiceMongoDOList.removeIf(orderInvoiceMongoDO -> Objects.equals(orderInvoiceMongoDO.getOrderSn(), orderInvoiceDO.getOrderSn()) &&
                    Objects.equals(orderInvoiceMongoDO.getInvoiceType(), orderInvoiceDO.getInvoiceType()) &&
                    Objects.equals(orderInvoiceMongoDO.getCreatedAt(), orderInvoiceDO.getCreatedAt()));
            mongoDoOrderInvoiceMongoDOList.add(omsOrderItemPrescriptionMongoDO);
        }
        mongoTemplate.updateFirst(new Query(buildBaseOrderCriteria(orderInvoiceDO.getOrderSn())), new Update().set("orderInvoiceMongoDOList", mongoDoOrderInvoiceMongoDOList), OrderInfoMongoDO.class);
    }

    /**
     * 保存订单物流mongo数据
     *
     * @param logisticsOrderDO
     */
    @Override
    public void saveOrUpdateLogisticsOrderMongoDO(LogisticsOrderDO logisticsOrderDO) {
        OrderInfoMongoDO.LogisticsOrderMongoDO logisticsOrderMongoDO = BeanUtil.copyProperties(logisticsOrderDO, OrderInfoMongoDO.LogisticsOrderMongoDO.class);
        LogisticsCompanyDO logisticsCompanyDO = logisticsCompanyMapper.selectById(logisticsOrderMongoDO.getLogisticsCompanyId());
        if (Objects.nonNull(logisticsCompanyDO)) {
            logisticsOrderMongoDO.setLogisticsCompanyName(logisticsCompanyDO.getName());
        }
        Update update = new Update().set("logisticsOrderMongoDO", logisticsOrderMongoDO);
        mongoTemplate.updateFirst(new Query(buildBaseOrderCriteria(logisticsOrderDO.getOrderSn())), update, OrderInfoMongoDO.class);
    }

    /**
     * 保存订单售后mongo数据
     *
     * @param postsaleOrderDO
     */
    @Override
    public void saveOrUpdatePostsaleMongoDO(PostsaleOrderDO postsaleOrderDO) {
        OrderInfoMongoDO orderInfoMongoDO = this.findByOrderSnIsNullThrowError(postsaleOrderDO.getOrderSn());
        // 存在更新,不存在新增
        List<OrderInfoMongoDO.PostsaleMongoDO> mongoDoPostsaleMongoDOList = orderInfoMongoDO.getPostsaleMongoDOList();
        OrderInfoMongoDO.PostsaleMongoDO postsaleMongoDO = BeanUtil.copyProperties(postsaleOrderDO, OrderInfoMongoDO.PostsaleMongoDO.class);
        if (CollectionUtil.isEmpty(mongoDoPostsaleMongoDOList)) {
            mongoDoPostsaleMongoDOList = Lists.newArrayList(postsaleMongoDO);
        } else {
            mongoDoPostsaleMongoDOList.removeIf(mongoDO -> Objects.equals(mongoDO.getPostsaleSn(), postsaleOrderDO.getPostsaleSn()));
            mongoDoPostsaleMongoDOList.add(postsaleMongoDO);
        }
        Update update = new Update().set("postsaleMongoDOList", mongoDoPostsaleMongoDOList);
        mongoTemplate.updateFirst(new Query(buildBaseOrderCriteria(postsaleOrderDO.getOrderSn())), update, OrderInfoMongoDO.class);
    }

    /**
     * 保存订单售后明细mongo数据
     *
     * @param postsaleOrderItemDO
     */
    @Override
    public void saveOrUpdatePostsaleItemMongoDO(PostsaleOrderItemDO postsaleOrderItemDO) {
        PostsaleOrderDO postsaleOrderDO = postsaleOrderMapper.selectById(postsaleOrderItemDO.getPostsaleId());
        OrderInfoMongoDO orderInfoMongoDO = this.findByOrderSnIsNullThrowError(postsaleOrderDO.getOrderSn());
        // 存在更新,不存在新增
        List<OrderInfoMongoDO.PostsaleItemMongoDO> mongoDoPostsaleItemMongoDOList = orderInfoMongoDO.getPostsaleItemMongoDOList();
        OrderInfoMongoDO.PostsaleItemMongoDO postsaleItemMongoDO = BeanUtil.copyProperties(postsaleOrderItemDO, OrderInfoMongoDO.PostsaleItemMongoDO.class);
        if (CollectionUtil.isEmpty(mongoDoPostsaleItemMongoDOList)) {
            mongoDoPostsaleItemMongoDOList = Lists.newArrayList(postsaleItemMongoDO);
        } else {
            mongoDoPostsaleItemMongoDOList.removeIf(mongoDO -> Objects.equals(mongoDO.getPostsaleSn(), postsaleOrderItemDO.getPostsaleSn()) &&
                    Objects.equals(mongoDO.getBusinessId(), postsaleOrderItemDO.getBusinessId()) &&
                    Objects.equals(mongoDO.getSkuCode(), postsaleOrderItemDO.getSkuCode()));
            mongoDoPostsaleItemMongoDOList.add(postsaleItemMongoDO);
        }
        Update update = new Update().set("postsaleItemMongoDOList", mongoDoPostsaleItemMongoDOList);
        mongoTemplate.updateFirst(new Query(buildBaseOrderCriteria(postsaleOrderDO.getOrderSn())), update, OrderInfoMongoDO.class);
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
     * 新增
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
     * 根据订单编号查询记录
     *
     * @param orderSn
     * @return
     */
    @Override
    public OrderInfoMongoDO findByOrderSnIsNullThrowError(String orderSn) {
        Criteria criteria = Criteria.where("orderBaseInfo.orderSn").is(orderSn).and("delFlag").is(Boolean.FALSE);
        OrderInfoMongoDO orderInfoMongoDO = mongoTemplate.findOne(Query.query(criteria), OrderInfoMongoDO.class);
        if (Objects.isNull(orderInfoMongoDO)) {
            throw new BusinessException(StrFormatter.format("当前订单主信息在mongo中未获取到,订单编号为:{}", orderSn));
        }
        return orderInfoMongoDO;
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
