package com.drstrong.health.datasync.dao.mybatis.mall.product;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.product.model.entity.dict.DictEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * huangpeng
 * 2023/6/9 10:58
 */
@Mapper
@DS(DsName.MALL_PRODUCT)
public interface DictMapper extends BaseMapper<DictEntity> {

}
