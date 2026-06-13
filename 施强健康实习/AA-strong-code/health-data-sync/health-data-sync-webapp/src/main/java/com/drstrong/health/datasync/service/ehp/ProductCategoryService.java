package com.drstrong.health.datasync.service.ehp;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.datasync.model.ehp.entity.ProductCategory;

/**
 * <p>
 * 商品分类 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-10
 */
public interface ProductCategoryService extends IService<ProductCategory> {

    ProductCategory queryByProductIdAndStatus(Long productId);
}
