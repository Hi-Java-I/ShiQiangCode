package com.drstrong.health.datasync.dao.mybatis.mall.product;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.mall.product.MedicineClassificationEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author liuqiuyi
 * @date 2024/3/13 17:28
 */
@Mapper
@DS(DsName.MALL_PRODUCT)
public interface MedicineClassificationMapper extends BaseMapper<MedicineClassificationEntity> {
}
