package com.drstrong.health.datasync.service.ehp.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.dao.mybatis.ehp.ProductApplyMapper;
import com.drstrong.health.datasync.model.ehp.entity.ProductApply;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author liuqiuyi
 * @date 2024/2/1 14:58
 */
@Slf4j
@Service
public class ProductApplyServiceImpl extends ServiceImpl<ProductApplyMapper, ProductApply> {

    public ProductApply getByProductId(Long productId) {
        LambdaQueryWrapper<ProductApply> queryWrapper = new LambdaQueryWrapper<ProductApply>()
                .eq(ProductApply::getProductId, productId).orderByDesc(ProductApply::getId).last("limit 1");
        return baseMapper.selectOne(queryWrapper);
    }
}
