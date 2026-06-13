package com.drstrong.health.datasync.dao.mybatis.mall.product;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.product.model.entity.label.LabelInfoEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author liuqiuyi
 * @date 2023/6/7 11:25
 */
@Mapper
@DS(DsName.MALL_PRODUCT)
public interface LabelInfoMapper extends BaseMapper<LabelInfoEntity> {
}
