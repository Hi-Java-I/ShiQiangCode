package com.drstrong.health.datasync.dao.mybatis.mall.product;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.product.model.entity.activty.ActivityPackageSkuInfoEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * huangpeng
 * 2023/7/7 13:53
 */
@Mapper
@DS(DsName.MALL_PRODUCT)
public interface ActivityPackageSkuInfoMapper extends BaseMapper<ActivityPackageSkuInfoEntity> {

}
