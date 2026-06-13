package com.drstrong.health.datasync.service.mall.postsale.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.dao.mongodb.OrderInfoMongoDAO;
import com.drstrong.health.datasync.dao.mybatis.ehp.PostSaleItemMapper;
import com.drstrong.health.datasync.dao.mybatis.mall.postsale.PostsaleOrderItemMapper;
import com.drstrong.health.datasync.model.ehp.entity.PostSaleItem;
import com.drstrong.health.datasync.model.mall.order.entity.OrderItemPrescriptionDO;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderDO;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderItemDO;
import com.drstrong.health.datasync.model.mall.product.StoreSkuInfoEntity;
import com.drstrong.health.datasync.service.mall.common.IncrementPrimaryKeyService;
import com.drstrong.health.datasync.service.mall.order.IOrderItemPrescriptionService;
import com.drstrong.health.datasync.service.mall.postsale.PostSaleOrderService;
import com.drstrong.health.datasync.service.mall.postsale.PostsaleOrderItemService;
import com.drstrong.health.datasync.service.mall.product.impl.StoreSkuInfoServiceImpl;
import com.drstrong.health.datasync.utils.RedisKeyUtils;
import com.drstrong.health.order.constants.enums.BuyWayEnum;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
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
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * @author huangpeng
 * @description PostsaleOrderItemServiceImpl
 * @since 2024/1/18
 */
@Slf4j
@Service
@DS(DsName.MALL_POSTSALE)
public class PostsaleOrderItemServiceImpl extends ServiceImpl<PostsaleOrderItemMapper, PostsaleOrderItemDO> implements PostsaleOrderItemService {

    @Resource
    private DataSourceTransactionManager dataSourceTransactionManager;

    @Resource
    private PostsaleOrderItemService postsaleOrderItemService;

    @Resource
    private TransactionDefinition transactionDefinition;

    @Resource
    private PostSaleItemMapper postSaleItemMapper;

    @Resource
    private PostSaleOrderService postSaleOrderService;

    @Resource
    private IOrderItemPrescriptionService iOrderItemPrescriptionService;

    @Resource
    private OrderInfoMongoDAO orderInfoMongoDAO;

    @Resource
    private StoreSkuInfoServiceImpl storeSkuInfoService;

    @Resource
    private IncrementPrimaryKeyService incrementPrimaryKeyService;

    /**
     * 获取数据迁移表主键自增ID
     *
     * @return
     */
    @Override
    public Long getIncrementValue() {
        return incrementPrimaryKeyService.getNextIdByTableName("mall_postsale_order_item");
    }

    /**
     * 新增/保存售后明细
     * postsaleSn + skuCode + recomId 确定记录唯一性
     *
     * @param postsaleOrderItemDO
     * @param postsaleSnAndSkuCodeAndRecomId
     */
    @Override
    @Dlock(prefix = RedisKeyUtils.MALL_POSTSALE_ORDER_ITEM_LOCK, name = "#postsaleSnAndSkuCodeAndRecomId", waitTime = 2, leaseTime = 3)
    public void saveOrUpdatePostsaleOrderItemInfo(PostsaleOrderItemDO postsaleOrderItemDO, String postsaleSnAndSkuCodeAndRecomId) {
        TransactionStatus transactionStatus = dataSourceTransactionManager.getTransaction(transactionDefinition);
        try {
            PostsaleOrderItemDO orderItemDO = getByPostsaleSnAndSkuCodeAndBusinessId(postsaleOrderItemDO.getPostsaleSn(), postsaleOrderItemDO.getSkuCode(), postsaleOrderItemDO.getBusinessId());
            if (Objects.isNull(orderItemDO)) {
                postsaleOrderItemDO.setId(getIncrementValue());
                baseMapper.insert(postsaleOrderItemDO);
            } else {
                postsaleOrderItemDO.setId(orderItemDO.getId());
                baseMapper.updateById(postsaleOrderItemDO);
            }
            //mongo记录
            orderInfoMongoDAO.saveOrUpdatePostsaleItemMongoDO(postsaleOrderItemDO);
        } catch (Exception e) {
            dataSourceTransactionManager.rollback(transactionStatus);
            log.error("保存或更新mall_postsale_order_item数据失败,手动回滚事务!参数为:{},异常信息为:", JSONUtil.toJsonStr(postsaleOrderItemDO), e);
            return;
        }
        dataSourceTransactionManager.commit(transactionStatus);
    }

    /**
     * 数据同步
     *
     * @param id
     */
    @Override
    public void syncPostsaleOrderItemInfo(Long id) {
        //获取最新数据
        PostSaleItem postSaleItem = postSaleItemMapper.selectById(id);
        if (ObjectUtil.isNull(postSaleItem)) {
            log.error("保存mall_postsale_order_item数据失败,老数据库中未查到相关信息,id:{}", id);
            return;
        }
        //售后信息
        PostsaleOrderDO postsaleOrderDO = postSaleOrderService.getByESalesId(postSaleItem.getSalesId());
        if (Objects.isNull(postsaleOrderDO)) {
            // 如果这里为null，可能是依赖的数据还没有插入导致，触发同步，然后在查询
            postSaleOrderService.syncPostSaleOrderInfo(postSaleItem.getSalesId());
            postsaleOrderDO = postSaleOrderService.getByESalesId(postSaleItem.getSalesId());
            if (ObjectUtil.isNull(postsaleOrderDO)) {
                log.error("未找到最新的售后单主表,老的salesId为:{}", postSaleItem.getSalesId());
                return;
            }
        }
        StoreSkuInfoEntity storeSkuInfoEntity = storeSkuInfoService.getByOldSkuIdAndStoreId(postSaleItem.getSkuId(), postsaleOrderDO.getStoreId());
        if (Objects.isNull(storeSkuInfoEntity)) {
            log.error("未找到最新的sku信息,oldSkuId:{},postSaleItem主键id:{}", postSaleItem.getSkuId(), postSaleItem.getSalesId());
            return;
        }
        PostsaleOrderItemDO postsaleOrderItemDO = buildDataInfo(postsaleOrderDO, postSaleItem, storeSkuInfoEntity);
        if (ObjectUtil.isNull(postsaleOrderItemDO)) {
            return;
        }
        String key = postsaleOrderItemDO.getPostsaleSn() + StrUtil.COLON + postsaleOrderItemDO.getSkuCode() + StrUtil.COLON + postsaleOrderItemDO.getBusinessId();
        postsaleOrderItemService.saveOrUpdatePostsaleOrderItemInfo(postsaleOrderItemDO, key);
    }

    /**
     * 构建数据
     *
     * @param postSaleItem
     * @return
     */
    public PostsaleOrderItemDO buildDataInfo(PostsaleOrderDO postsaleOrderDO, PostSaleItem postSaleItem, StoreSkuInfoEntity storeSkuInfoEntity) {
        PostsaleOrderItemDO postsaleOrderItemDO = new PostsaleOrderItemDO();
        OrderItemPrescriptionDO orderItemPrescriptionDO = iOrderItemPrescriptionService.queryByOrderSnAndSkuCodeAndBusinessId(postsaleOrderDO.getOrderSn(), storeSkuInfoEntity.getSkuCode(), postSaleItem.getRecomId());
        if (ObjectUtil.isNull(orderItemPrescriptionDO)) {
            log.warn("根据订单和处方id未找到对应的oms_order_item_prescription表信息，可能是历史脏数据，订单编号为：{}，skuCode:{},recomId:{}", postsaleOrderDO.getOrderSn(), storeSkuInfoEntity.getSkuCode(), postSaleItem.getRecomId());
            return null;
        }
        postsaleOrderItemDO.setPostsaleId(postsaleOrderDO.getId());
        postsaleOrderItemDO.setPostsaleSn(postsaleOrderDO.getPostsaleSn());
        postsaleOrderItemDO.setSkuId(storeSkuInfoEntity.getId());
        postsaleOrderItemDO.setSkuName(postSaleItem.getSkuName());
        postsaleOrderItemDO.setBuyQuantity(new BigDecimal(postSaleItem.getQuantity()));
        postsaleOrderItemDO.setSalePrice(postSaleItem.getSalePrice());
        postsaleOrderItemDO.setRealAmount(postSaleItem.getSalePrice() * postSaleItem.getReturnQuantity().intValue());
        postsaleOrderItemDO.setReturnShould(postSaleItem.getShouldRefund());
        postsaleOrderItemDO.setReturnQuantity(postSaleItem.getReturnQuantity());
        postsaleOrderItemDO.setCreatedAt(postsaleOrderItemDO.getCreatedAt());
        postsaleOrderItemDO.setCreatedBy(postsaleOrderDO.getCreatedBy());
        postsaleOrderItemDO.setChangedAt(postsaleOrderItemDO.getChangedAt());
        postsaleOrderItemDO.setChangedBy(postsaleOrderDO.getChangedBy());
        postsaleOrderItemDO.setSkuCode(storeSkuInfoEntity.getSkuCode());
        postsaleOrderItemDO.setProductType(storeSkuInfoEntity.getSkuType());
        postsaleOrderItemDO.setBuyWay(getBuyWay(postsaleOrderDO));
        postsaleOrderItemDO.setPackValue(postSaleItem.getSpecification());
        if (2 == postsaleOrderDO.getPostsaleStatus() || 4 == postsaleOrderDO.getPostsaleStatus()) {
            //已退款
            postsaleOrderItemDO.setReturnPrice(postsaleOrderItemDO.getReturnShould());
        }
        postsaleOrderItemDO.setBusinessId(orderItemPrescriptionDO.getBusinessId());
        postsaleOrderItemDO.setBusinessType(orderItemPrescriptionDO.getBusinessType());
        postsaleOrderItemDO.setBusinessSn(orderItemPrescriptionDO.getBusinessSn());
        return postsaleOrderItemDO;
    }

    private Integer getBuyWay(PostsaleOrderDO postsaleOrderDO) {
        if (OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode().equals(postsaleOrderDO.getOrderType())) {
            return BuyWayEnum.WESTERN_PRESCRIPTION_BUY_WAY.getCode();
        } else if (OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode().equals(postsaleOrderDO.getOrderType())) {
            return BuyWayEnum.CHINESE_PRESCRIPTION_BUY_WAY.getCode();
        } else if (OrderTypeEnum.HEALTH_MEDICINE_TYPE.getCode().equals(postsaleOrderDO.getOrderType())) {
            return BuyWayEnum.HEALTH_BUY_WAY.getCode();
        } else if (OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(postsaleOrderDO.getOrderType())) {
            return BuyWayEnum.AGREEMENT_PRESCRIPTION_BUY_WAY.getCode();
        } else if (OrderTypeEnum.VIRTUAL_ORDER.getCode().equals(postsaleOrderDO.getOrderType())) {
            return BuyWayEnum.CONSULTATION_FEE_BUY_WAY.getCode();
        }
        return -1;
    }

    public PostsaleOrderItemDO getByPostsaleSnAndSkuCodeAndBusinessId(String postsaleSn, String skuCode, Long businessId) {
        LambdaQueryWrapper<PostsaleOrderItemDO> queryWrapper = new LambdaQueryWrapper<PostsaleOrderItemDO>()
                .eq(PostsaleOrderItemDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .eq(PostsaleOrderItemDO::getPostsaleSn, postsaleSn)
                .eq(PostsaleOrderItemDO::getBusinessId, businessId)
                .eq(PostsaleOrderItemDO::getSkuCode, skuCode);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public void updateBatchByPostsaleId(List<Long> postsaleOrderIds) {
        LambdaQueryWrapper<PostsaleOrderItemDO> queryWrapper = new LambdaQueryWrapper<PostsaleOrderItemDO>()
                .eq(PostsaleOrderItemDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .in(PostsaleOrderItemDO::getPostsaleId, postsaleOrderIds);
        List<PostsaleOrderItemDO> postsaleOrderItemDOList = baseMapper.selectList(queryWrapper);
        for (PostsaleOrderItemDO postsaleOrderItemDO : postsaleOrderItemDOList) {
            postsaleOrderItemDO.setDelFlag(DelFlagEnum.IS_DELETED.getCode());
        }
        updateBatchById(postsaleOrderItemDOList);
    }

    @Override
    public List<PostsaleOrderItemDO> getByPostsaleSnList(Set<String> postsaleSnList) {
        if (CollectionUtil.isEmpty(postsaleSnList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<PostsaleOrderItemDO> queryWrapper = new LambdaQueryWrapper<PostsaleOrderItemDO>()
                .eq(PostsaleOrderItemDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .in(PostsaleOrderItemDO::getPostsaleSn, postsaleSnList);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<PostsaleOrderItemDO> getByPostsaleSn(String postsaleSn) {
        if (StrUtil.isEmpty(postsaleSn)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<PostsaleOrderItemDO> queryWrapper = new LambdaQueryWrapper<PostsaleOrderItemDO>()
                .eq(PostsaleOrderItemDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .eq(PostsaleOrderItemDO::getPostsaleSn, postsaleSn);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public void saveBatch(List<PostsaleOrderItemDO> postsaleOrderItemDoList) {
        if (CollectionUtil.isEmpty(postsaleOrderItemDoList)) {
            return;
        }
        postsaleOrderItemDoList.forEach(postsaleOrderItemDO -> baseMapper.insert(postsaleOrderItemDO));
    }
}
