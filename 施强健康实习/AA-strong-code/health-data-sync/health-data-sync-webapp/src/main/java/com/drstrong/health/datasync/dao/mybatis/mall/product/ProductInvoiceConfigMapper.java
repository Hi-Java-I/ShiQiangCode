package com.drstrong.health.datasync.dao.mybatis.mall.product;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.mall.product.ProductInvoiceConfigEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author huangpeng
 * @since 2023/11/29
 */
@Mapper
@DS(DsName.MALL_PRODUCT)
public interface ProductInvoiceConfigMapper extends BaseMapper<ProductInvoiceConfigEntity> {

    void updateBackstageCategoryId(@Param("specCodeList") List<String> specCodeList, @Param("backstageCategoryId") Long backstageCategoryId);
}
