package com.drstrong.health.datasync.dao.mybatis.mall.product;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.mall.product.WesternMedicineInstructionsEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 西/成药品说明 Mapper 接口
 * </p>
 *
 * @author zzw
 * @since 2023-06-07
 */
@Mapper
@DS(DsName.MALL_PRODUCT)
public interface WesternMedicineInstructionsMapper extends BaseMapper<WesternMedicineInstructionsEntity> {

}
