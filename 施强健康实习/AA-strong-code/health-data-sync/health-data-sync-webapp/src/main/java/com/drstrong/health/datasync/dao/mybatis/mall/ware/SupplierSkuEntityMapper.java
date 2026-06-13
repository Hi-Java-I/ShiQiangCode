package com.drstrong.health.datasync.dao.mybatis.mall.ware;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.mall.ware.SupplierSkuEntity;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author huangpeng
 * @description SupplierSkuEntityMapper
 * @since 2024/2/5
 */
@DS(DsName.MALL_WARE)
public interface SupplierSkuEntityMapper extends BaseMapper<SupplierSkuEntity> {

    void updateBackstageCategoryId(@Param("specCodeList") List<String> specCodeList, @Param("backstageCategoryId") Long backstageCategoryId);
}
