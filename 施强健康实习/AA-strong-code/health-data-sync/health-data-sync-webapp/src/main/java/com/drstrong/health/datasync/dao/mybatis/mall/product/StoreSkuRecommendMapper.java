package com.drstrong.health.datasync.dao.mybatis.mall.product;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.product.model.entity.sku.StoreSkuRecommendEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author liuqiuyi
 * @date 2023/6/8 14:42
 */
@Mapper
public interface StoreSkuRecommendMapper extends BaseMapper<StoreSkuRecommendEntity> {
}
