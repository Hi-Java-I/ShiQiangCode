package com.drstrong.health.datasync.service.mall.product.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.dao.mybatis.mall.product.StoreSkuRecommendMapper;
import com.drstrong.health.datasync.utils.RedisKeyUtils;
import com.drstrong.health.product.model.entity.sku.StoreSkuRecommendEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.klock.annotation.Dlock;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;

import javax.annotation.Resource;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author liuqiuyi
 * @date 2023/6/8 15:20
 */
@Slf4j
@Service
@DS(DsName.MALL_PRODUCT)
public class StoreSkuRecommendServiceImpl extends ServiceImpl<StoreSkuRecommendMapper, StoreSkuRecommendEntity> {
    @Resource
    private DataSourceTransactionManager dataSourceTransactionManager;

    @Resource
    private TransactionDefinition transactionDefinition;

    @Dlock(prefix = RedisKeyUtils.MALL_SKU_LOCK, name = "#skuCode", waitTime = 2, leaseTime = 3)
    public void saveOrUpdateSkuRecommend(StoreSkuRecommendEntity storeSkuRecommendEntity, String skuCode) {
        TransactionStatus transactionStatus = dataSourceTransactionManager.getTransaction(transactionDefinition);

        try {
            StoreSkuRecommendEntity dbSkuRecommendEntity = lambdaQuery().eq(StoreSkuRecommendEntity::getSkuCode, skuCode).eq(StoreSkuRecommendEntity::getDelFlag, 0).one();
            if (ObjectUtil.isNull(dbSkuRecommendEntity)) {
                save(storeSkuRecommendEntity);
            } else {
                // 已有的关键字,不存在的才添加
                Set<String> keywordList = dbSkuRecommendEntity.getRecommendDetailInfoList().stream().map(StoreSkuRecommendEntity.RecommendDetailInfoEntity::getKeyword).collect(Collectors.toSet());
                storeSkuRecommendEntity.getRecommendDetailInfoList().forEach(recommendDetailInfoEntity -> {
                    if (!keywordList.contains(recommendDetailInfoEntity.getKeyword())) {
                        dbSkuRecommendEntity.getRecommendDetailInfoList().add(recommendDetailInfoEntity);
                    }
                });
                updateById(dbSkuRecommendEntity);
            }
        } catch (Exception e) {
            dataSourceTransactionManager.rollback(transactionStatus);
            log.error("保存或更新pms_store_sku_recommend数据失败,手动回滚事务，sku参数为:{},异常信息为:", skuCode, e);
            return;
        }
        dataSourceTransactionManager.commit(transactionStatus);
    }
}
