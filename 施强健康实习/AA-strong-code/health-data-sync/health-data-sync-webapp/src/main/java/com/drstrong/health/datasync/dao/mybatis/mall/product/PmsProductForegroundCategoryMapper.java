package com.drstrong.health.datasync.dao.mybatis.mall.product;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.product.model.entity.category.v4.PmsProductForegroundCategoryEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
@DS(DsName.MALL_PRODUCT)
public interface PmsProductForegroundCategoryMapper extends BaseMapper<PmsProductForegroundCategoryEntity> {
}
