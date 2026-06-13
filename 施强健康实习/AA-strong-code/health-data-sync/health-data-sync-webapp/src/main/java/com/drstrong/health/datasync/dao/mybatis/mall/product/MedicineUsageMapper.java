package com.drstrong.health.datasync.dao.mybatis.mall.product;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.mall.product.MedicineUsageEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 药品规格用法用量 Mapper 接口
 * </p>
 *
 * @author zzw
 * @since 2023-06-07
 */
@Mapper
@DS(DsName.MALL_PRODUCT)
public interface MedicineUsageMapper extends BaseMapper<MedicineUsageEntity> {

}
