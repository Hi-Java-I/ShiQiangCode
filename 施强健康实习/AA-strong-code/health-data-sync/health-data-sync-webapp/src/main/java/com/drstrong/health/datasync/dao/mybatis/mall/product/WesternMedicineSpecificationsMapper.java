package com.drstrong.health.datasync.dao.mybatis.mall.product;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.mall.product.WesternMedicineSpecificationsEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 西药药品规格 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-06-07
 */
@Mapper
@DS(DsName.MALL_PRODUCT)
public interface WesternMedicineSpecificationsMapper extends BaseMapper<WesternMedicineSpecificationsEntity> {

}
