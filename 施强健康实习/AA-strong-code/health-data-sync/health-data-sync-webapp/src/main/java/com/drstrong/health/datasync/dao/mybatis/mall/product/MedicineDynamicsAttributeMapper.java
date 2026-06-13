package com.drstrong.health.datasync.dao.mybatis.mall.product;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.product.model.entity.medication.MedicineDynamicsAttributeEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author huangpeng
 * @description MedicineDynamicsAttributeMapper
 * @since 2023/10/9
 */
@Mapper
@DS(DsName.MALL_PRODUCT)
public interface MedicineDynamicsAttributeMapper extends BaseMapper<MedicineDynamicsAttributeEntity> {
}
