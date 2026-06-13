package com.drstrong.health.datasync.dao.mybatis.mall.product;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.product.model.entity.activty.ActivityPackageInfoEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * huangpeng
 * 2023/7/7 12:00
 */
@Mapper
@DS(DsName.MALL_PRODUCT)
public interface ActivityPackageInfoMapper extends BaseMapper<ActivityPackageInfoEntity> {

    void updateBackstageCategoryId(@Param("packageCodeList") List<String> packageCodeList, @Param("backstageCategoryId") Long backstageCategoryId);

}
