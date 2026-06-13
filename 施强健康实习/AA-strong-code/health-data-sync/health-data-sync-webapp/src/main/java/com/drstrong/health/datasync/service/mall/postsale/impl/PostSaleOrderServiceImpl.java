package com.drstrong.health.datasync.service.mall.postsale.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Pair;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.dao.mongodb.OrderInfoMongoDAO;
import com.drstrong.health.datasync.dao.mybatis.ehp.PostSaleItemMapper;
import com.drstrong.health.datasync.dao.mybatis.ehp.PostSaleMapper;
import com.drstrong.health.datasync.dao.mybatis.ehp.ServiceRefundInfoMapper;
import com.drstrong.health.datasync.dao.mybatis.mall.payment.PaymentRefundInfoDOMapper;
import com.drstrong.health.datasync.dao.mybatis.mall.postsale.PostsaleOrderMapper;
import com.drstrong.health.datasync.model.ehp.entity.PostSale;
import com.drstrong.health.datasync.model.ehp.entity.PostSaleItem;
import com.drstrong.health.datasync.model.ehp.entity.ServiceRefundInfo;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderDO;
import com.drstrong.health.datasync.model.mall.order.entity.OrderCombineDO;
import com.drstrong.health.datasync.model.mall.payment.PaymentRefundInfoDO;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderDO;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderRecordDO;
import com.drstrong.health.datasync.service.cms.impl.CmsUserServiceImpl;
import com.drstrong.health.datasync.service.mall.common.IncrementPrimaryKeyService;
import com.drstrong.health.datasync.service.mall.order.IOmsOrderService;
import com.drstrong.health.datasync.service.mall.order.OrderCombineService;
import com.drstrong.health.datasync.service.mall.postsale.PostSaleOrderService;
import com.drstrong.health.datasync.service.mall.postsale.PostsaleOrderRecordService;
import com.drstrong.health.datasync.utils.RedisKeyUtils;
import com.drstrong.health.product.model.enums.DelFlagEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.klock.annotation.Dlock;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * @author huangpeng
 * @description PostSaleOrderServiceImpl
 * @since 2024/1/18
 */
@Slf4j
@Service
@DS(DsName.MALL_POSTSALE)
public class PostSaleOrderServiceImpl extends ServiceImpl<PostsaleOrderMapper, PostsaleOrderDO> implements PostSaleOrderService {

    @Resource
    private DataSourceTransactionManager dataSourceTransactionManager;

    @Resource
    private PostSaleOrderService postSaleOrderService;

    @Resource
    private PostSaleMapper postSaleMapper;

    @Resource
    private TransactionDefinition transactionDefinition;

    @Resource
    private IOmsOrderService iOmsOrderService;

    @Resource
    private OrderCombineService orderCombineService;

    @Resource
    private PostsaleOrderRecordService postsaleOrderRecordService;

    @Resource
    private OrderInfoMongoDAO orderInfoMongoDAO;

    @Resource
    private IncrementPrimaryKeyService incrementPrimaryKeyService;

    @Resource
    private PostSaleItemMapper postSaleItemMapper;

    @Resource
    private ServiceRefundInfoMapper serviceRefundInfoMapper;

    @Resource
    private PaymentRefundInfoDOMapper paymentRefundInfoDOMapper;

    @Resource
    private CmsUserServiceImpl cmsUserService;

    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 获取数据迁移表主键自增ID
     *
     * @return
     */
    @Override
    public Long getIncrementValue() {
        return incrementPrimaryKeyService.getNextIdByTableName("mall_postsale_order");
    }

    /**
     * 新增/保存售后订单数据
     *
     * @param postsaleOrder
     * @param postsaleSn
     */
    @Override
    @Dlock(prefix = RedisKeyUtils.MALL_POSTSALE_ORDER_LOCK, name = "#postsaleSn", waitTime = 2, leaseTime = 3)
    public void saveOrUpdatePostSaleOrder(PostsaleOrderDO postsaleOrder, String postsaleSn, PostsaleOrderRecordDO postsaleOrderRecord) {
        TransactionStatus transactionStatus = dataSourceTransactionManager.getTransaction(transactionDefinition);
        try {
            PostsaleOrderDO saleOrder = getByPostsaleSn(postsaleSn);
            if (Objects.isNull(saleOrder)) {
                postsaleOrder.setId(getIncrementValue());
                baseMapper.insert(postsaleOrder);
            } else {
                postsaleOrder.setId(saleOrder.getId());
                baseMapper.updateById(postsaleOrder);
            }
            //mongo记录
            orderInfoMongoDAO.saveOrUpdatePostsaleMongoDO(postsaleOrder);
            //新增--同步售后原因记录
            postsaleOrderRecord.setPostsaleId(postsaleOrder.getId());
            postsaleOrderRecordService.noLockSaveOrUpdatePostsaleOrderRecordInfo(postsaleOrderRecord, postsaleOrderRecord.getPostsaleSn());
        } catch (Exception e) {
            dataSourceTransactionManager.rollback(transactionStatus);
            log.error("保存或更新mall_postsale_order数据失败,手动回滚事务!参数为:{},异常信息为:", JSONUtil.toJsonStr(postsaleOrder), e);
            return;
        }
        dataSourceTransactionManager.commit(transactionStatus);
    }

    /**
     * 同步售后数据
     *
     * @param postSaleId
     */
    @Override
    public void syncPostSaleOrderInfo(Long postSaleId) {
        //获取最新数据
        PostSale postSale = postSaleMapper.selectById(postSaleId);
        if (ObjectUtil.isNull(postSale)) {
            log.error("保存mall_postsale_order数据失败,老数据库中未查到相关信息,PostSaleId为:{}", postSaleId);
            return;
        }
        OmsOrderDO omsOrderDO = iOmsOrderService.getOmsOrderDoByOrderSn(postSale.getOrderSn());
        if (ObjectUtil.isNull(omsOrderDO)) {
            log.error("根据订单编号未查询到最新的订单信息，老订单编号为：{}", postSale.getOrderSn());
            return;
        }
        Pair<PostsaleOrderDO, PostsaleOrderRecordDO> pair = buildDataInfo(postSale, omsOrderDO);
        PostsaleOrderDO postsaleOrderDO = pair.getKey();
        PostsaleOrderRecordDO postsaleOrderRecord = pair.getValue();
        postSaleOrderService.saveOrUpdatePostSaleOrder(postsaleOrderDO, postsaleOrderDO.getPostsaleSn(), postsaleOrderRecord);
    }

    /**
     * 构建数据
     *
     * @param postSale
     * @return
     */
    public Pair<PostsaleOrderDO, PostsaleOrderRecordDO> buildDataInfo(PostSale postSale, OmsOrderDO omsOrderDO) {
        PostsaleOrderDO postsaleOrder = new PostsaleOrderDO();
        //虚拟父订单信息
        OrderCombineDO orderCombineDO = orderCombineService.getByB2COrderSn(omsOrderDO.getParentOrderSn());
        if (Objects.isNull(orderCombineDO)) {
            orderCombineDO = orderCombineService.getByB2COrderSn(omsOrderDO.getOrderSn());
        }
        postsaleOrder.setESalesId(postSale.getId());
        postsaleOrder.setPostsaleSn(postSale.getSalesSn());
        postsaleOrder.setOrderSn(postSale.getOrderSn());
        postsaleOrder.setPostsaleType(postSale.getSalesType());
        postsaleOrder.setPostsaleStatus(postSale.getSalesStatus());
        if (postSale.getSalesStatus() == 5) {
            postsaleOrder.setPostsaleStatus(2);
        }
        postsaleOrder.setReturnPrice(postSale.getSalesPay());
        postsaleOrder.setReturnShould(postSale.getShouldRefund());
        postsaleOrder.setReturnedAt(Objects.nonNull(postSale.getReturnedAt()) ? LocalDateTime.parse(postSale.getReturnedAt(), formatter) : null);
        postsaleOrder.setOrderType(postSale.getRecomType());
        postsaleOrder.setCreatedAt(DateUtils.dateToLocalDateTime(postSale.getCreatedAt()));
        postsaleOrder.setCreatedBy(cmsUserService.getUserIdByCmsName(postSale.getCreatedBy()));
        postsaleOrder.setChangedAt(DateUtils.dateToLocalDateTime(postSale.getChangedAt()));
        postsaleOrder.setChangedBy(cmsUserService.getUserIdByCmsName(postSale.getChangedBy()));
        postsaleOrder.setSupplierId(omsOrderDO.getSupplierId());
        postsaleOrder.setFreightReturn(postSale.getFreight());
        postsaleOrder.setReceiver(postSale.getReceiver());
        postsaleOrder.setPhone(postSale.getPhone());
        postsaleOrder.setDelFlag(postSale.getIsDeleted());
        postsaleOrder.setRefundAt(Objects.nonNull(orderCombineDO) ? getRefundAt(postSale.getRefundAt(), orderCombineDO.getOrderSn(), postSale.getOrderSn()) : null);
        if (postsaleOrder.getPostsaleStatus() == 2 || postsaleOrder.getPostsaleStatus() == 4) {
            //退款单号
            postsaleOrder.setRefundTransactionId(getRefundTransactionId(Objects.isNull(orderCombineDO) ? null : orderCombineDO.getOrderSn(), postSale.getOrderSn()));
        }
        postsaleOrder.setRefundMethod(postSale.getRefundMethod());
        postsaleOrder.setStartReason(postSale.getSalesSelection().longValue());
        postsaleOrder.setFreightShould(postSale.getShouldRefundFreight());
        postsaleOrder.setCombineOrderSn(ObjectUtil.isNotNull(orderCombineDO) ? orderCombineDO.getOrderSn() : null);
        postsaleOrder.setParentOrderSn(omsOrderDO.getParentOrderSn());
        postsaleOrder.setOrderSubStatus(omsOrderDO.getOrderSubStatus());
        postsaleOrder.setFreightReal(omsOrderDO.getDeliveryAmount());
        //老架构未设置取消售后原因信息
        postsaleOrder.setCancelReason(0L);
        List<PostSaleItem> postSaleItemList = postSaleItemMapper.selectList(new LambdaQueryWrapper<PostSaleItem>().eq(PostSaleItem::getSalesId, postSale.getId()));
        postsaleOrder.setZbCallbackConfirmFlag(Objects.isNull(postSale.getConfirmStatus()) || postSale.getConfirmStatus() == 1 ? 0 : 1);
        if (postsaleOrder.getZbCallbackConfirmFlag() == 1) {
            if (CollectionUtil.isNotEmpty(postSaleItemList)) {
                BigDecimal countOk = postSaleItemList.stream().map(PostSaleItem::getCountOk).reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal returnQuantity = postSaleItemList.stream().map(PostSaleItem::getReturnQuantity).reduce(BigDecimal.ZERO, BigDecimal::add);
                if (countOk.compareTo(returnQuantity) == 0) {
                    postsaleOrder.setReturnQuantityChanged(0);
                } else {
                    postsaleOrder.setReturnQuantityChanged(1);
                }
            }
        }
        postsaleOrder.setHandleUserName(postSale.getCreatedBy());
        postsaleOrder.setStoreId(omsOrderDO.getStoreId());
        postsaleOrder.setPayType(omsOrderDO.getPayType());
        postsaleOrder.setPayTransactionId(omsOrderDO.getPayTransactionId());
        postsaleOrder.setPayChannel(omsOrderDO.getPayChannel());
        // 售后原因
        PostsaleOrderRecordDO postSaleRecord = PostsaleOrderRecordDO.builder()
                .recordType(1)
                .postsaleReasonId(postSale.getSalesSelection().longValue())
                .postsaleSn(postsaleOrder.getPostsaleSn())
                .remark(postSale.getSalesReason())
                .createdAt(postsaleOrder.getCreatedAt())
                .createdBy(postsaleOrder.getCreatedBy())
                .changedAt(postsaleOrder.getChangedAt())
                .changedBy(postsaleOrder.getChangedBy())
                .build();
        return Pair.of(postsaleOrder, postSaleRecord);
    }

    /**
     * 获取退款时间
     *
     * @author liuqiuyi
     * @date 2024/4/23 14:41
     */
    private LocalDateTime getRefundAt(String refundAt, String combineOrderSn, String orderSn) {
        // 1.先看主表中是否存在退款时间
        if (StrUtil.isNotBlank(refundAt)) {
            return DateUtils.strToDate(refundAt);
        }
        // 2.再根据虚拟父订单号查询
        LambdaQueryWrapper<ServiceRefundInfo> queryWrapper = new LambdaQueryWrapper<ServiceRefundInfo>()
                .eq(ServiceRefundInfo::getCombineOrderSn, combineOrderSn)
                .eq(ServiceRefundInfo::getStatus, 2)
                .orderByDesc(ServiceRefundInfo::getId).last("limit 1");
        ServiceRefundInfo serviceRefundInfo = serviceRefundInfoMapper.selectOne(queryWrapper);
        if (ObjectUtil.isNotNull(serviceRefundInfo)) {
            return DateUtils.dateToLocalDateTime(serviceRefundInfo.getChangedAt());
        }
        // 3.在根据订单号查询退款信息
        LambdaQueryWrapper<ServiceRefundInfo> orderQueryWrapper = new LambdaQueryWrapper<ServiceRefundInfo>()
                .eq(ServiceRefundInfo::getOrderSn, orderSn)
                .eq(ServiceRefundInfo::getStatus, 2)
                .orderByDesc(ServiceRefundInfo::getId).last("limit 1");
        return Optional.ofNullable(serviceRefundInfoMapper.selectOne(orderQueryWrapper)).map(dto -> DateUtils.dateToLocalDateTime(dto.getChangedAt()))
                .orElse(null);
    }

    /**
     * 获取退款单号
     * 优先从service_refund_info表查询，没有再查询payment_refund_info
     *
     * @param combineOrderSn
     * @param orderSn
     * @return
     */
    private String getRefundTransactionId(String combineOrderSn, String orderSn) {
        //根据虚拟父订单号查询
        if (StrUtil.isNotBlank(combineOrderSn)) {
            LambdaQueryWrapper<ServiceRefundInfo> queryWrapper = new LambdaQueryWrapper<ServiceRefundInfo>()
                    .eq(ServiceRefundInfo::getCombineOrderSn, combineOrderSn)
                    .eq(ServiceRefundInfo::getStatus, 2)
                    .orderByDesc(ServiceRefundInfo::getId).last("limit 1");
            ServiceRefundInfo serviceRefundInfo = serviceRefundInfoMapper.selectOne(queryWrapper);
            if (ObjectUtil.isNotNull(serviceRefundInfo)) {
                return serviceRefundInfo.getRefundOrderSn();
            }
        }
        //根据订单号查询退款信息
        LambdaQueryWrapper<ServiceRefundInfo> orderQueryWrapper = new LambdaQueryWrapper<ServiceRefundInfo>()
                .eq(ServiceRefundInfo::getOrderSn, orderSn)
                .eq(ServiceRefundInfo::getStatus, 2)
                .orderByDesc(ServiceRefundInfo::getId)
                .last("limit 1");
        ServiceRefundInfo serviceRefundInfo = serviceRefundInfoMapper.selectOne(orderQueryWrapper);
        if (ObjectUtil.isNotNull(serviceRefundInfo)) {
            return serviceRefundInfo.getRefundOrderSn();
        }
        LambdaQueryWrapper<PaymentRefundInfoDO> queryWrapper = new LambdaQueryWrapper<PaymentRefundInfoDO>()
                .eq(PaymentRefundInfoDO::getOrderSn, orderSn)
                .eq(PaymentRefundInfoDO::getRefundStatus, 2)
                .orderByDesc(PaymentRefundInfoDO::getId)
                .last("limit 1");
        PaymentRefundInfoDO paymentRefundInfoDO = paymentRefundInfoDOMapper.selectOne(queryWrapper);
        return ObjectUtil.isNull(paymentRefundInfoDO) ? null : paymentRefundInfoDO.getPostSaleOrderSn();
    }

    /**
     * 根据ehp的售后订单ID获取最新售后信息
     *
     * @param eSalesId
     * @return
     */
    @Override
    public PostsaleOrderDO getByESalesId(Long eSalesId) {
        LambdaQueryWrapper<PostsaleOrderDO> queryWrapper = new LambdaQueryWrapper<PostsaleOrderDO>()
                .eq(PostsaleOrderDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .eq(PostsaleOrderDO::getESalesId, eSalesId);
        return baseMapper.selectOne(queryWrapper);
    }

    public PostsaleOrderDO getByPostsaleSn(String postsaleSn) {
        LambdaQueryWrapper<PostsaleOrderDO> queryWrapper = new LambdaQueryWrapper<PostsaleOrderDO>()
                .eq(PostsaleOrderDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .eq(PostsaleOrderDO::getPostsaleSn, postsaleSn);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public void updateBatchByPostsaleId(List<Long> postsaleOrderIds) {
        LambdaQueryWrapper<PostsaleOrderDO> queryWrapper = new LambdaQueryWrapper<PostsaleOrderDO>()
                .eq(PostsaleOrderDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .in(PostsaleOrderDO::getId, postsaleOrderIds);
        List<PostsaleOrderDO> postsaleOrderDOList = baseMapper.selectList(queryWrapper);
        for (PostsaleOrderDO postsaleOrderDO : postsaleOrderDOList) {
            postsaleOrderDO.setDelFlag(DelFlagEnum.IS_DELETED.getCode());
        }
        updateBatchById(postsaleOrderDOList);
    }

    @Override
    public List<PostsaleOrderDO> getByOrderSnList(Set<String> orderSnList) {
        if (CollectionUtil.isEmpty(orderSnList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<PostsaleOrderDO> queryWrapper = new LambdaQueryWrapper<PostsaleOrderDO>()
                .eq(PostsaleOrderDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .in(PostsaleOrderDO::getOrderSn, orderSnList);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<PostsaleOrderDO> getByOrderSn(String orderSn) {
        if (StrUtil.isEmpty(orderSn)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<PostsaleOrderDO> queryWrapper = new LambdaQueryWrapper<PostsaleOrderDO>()
                .eq(PostsaleOrderDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .eq(PostsaleOrderDO::getOrderSn, orderSn)
                .orderByDesc(PostsaleOrderDO::getId);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<PostsaleOrderDO> listByPostSaleSns(Set<String> postSaleSns) {
        if (CollectionUtil.isEmpty(postSaleSns)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<PostsaleOrderDO> queryWrapper = new LambdaQueryWrapper<PostsaleOrderDO>()
                .eq(PostsaleOrderDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .in(PostsaleOrderDO::getPostsaleSn, postSaleSns);
        return baseMapper.selectList(queryWrapper);
    }
}
