package com.drstrong.health.datasync.dao.mybatis.mall.product;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.mall.product.PatientSpuBlacklistEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 健康用品 Mapper 接口
 * </p>
 *
 * @author zzw
 * @since 2023-06-07
 */
@Mapper
@DS(DsName.MALL_PRODUCT)
public interface PatientSpuBlacklistMapper extends BaseMapper<PatientSpuBlacklistEntity> {

}


