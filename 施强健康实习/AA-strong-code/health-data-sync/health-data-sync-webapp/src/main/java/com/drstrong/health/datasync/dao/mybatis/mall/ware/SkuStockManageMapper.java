package com.drstrong.health.datasync.dao.mybatis.mall.ware;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.mall.ware.SkuStockManageEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author huangpeng
 * @description SupplierSkuEntityMapper
 * @since 2024/2/5
 */
@Mapper
@DS(DsName.MALL_WARE)
public interface SkuStockManageMapper extends BaseMapper<SkuStockManageEntity> {
}
