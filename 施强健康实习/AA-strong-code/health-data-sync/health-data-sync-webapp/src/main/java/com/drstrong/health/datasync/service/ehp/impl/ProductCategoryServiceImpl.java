package com.drstrong.health.datasync.service.ehp.impl;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.text.StrFormatter;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.datasync.dao.mybatis.ehp.ProductCategoryMapper;
import com.drstrong.health.datasync.model.ehp.entity.ProductCategory;
import com.drstrong.health.datasync.service.ehp.ProductCategoryService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 商品主表 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-10
 */
@Service
public class ProductCategoryServiceImpl extends ServiceImpl<ProductCategoryMapper, ProductCategory> implements ProductCategoryService {

    @Override
    public ProductCategory queryByProductIdAndStatus(Long productId) {
        Assert.notNull(productId, () -> new BusinessException("查询分类参数不能为空"));
        ProductCategory productCategory = lambdaQuery().eq(ProductCategory::getProductId, productId)
                .eq(ProductCategory::getStatus, 1)
                .one();
        Assert.notNull(productCategory, () -> new BusinessException(StrFormatter.format("{}未查询到分类信息，可能是脏数据，请关注", productId)));
        return productCategory;
    }
}
