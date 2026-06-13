package com.drstrong.health.datasync.service.ehp.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.dao.mybatis.ehp.PSkuImageMapper;
import com.drstrong.health.datasync.model.ehp.entity.SkuImageEntity;
import com.drstrong.health.datasync.service.ehp.PSkuImageService;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 商品主表 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-10
 */
@Service
public class PSkuImageServiceImpl extends ServiceImpl<PSkuImageMapper, SkuImageEntity> implements PSkuImageService {

    /**
     * 根据 skuId 查询图片信息
     *
     * @param skuId
     * @author liuqiuyi
     * @date 2024/1/29 16:08
     */
    @Override
    public List<SkuImageEntity> listBySkuId(Long skuId) {
        if (ObjectUtil.isNull(skuId)) {
            return Lists.newArrayList();
        }
        return lambdaQuery().eq(SkuImageEntity::getSkuId, skuId).list();
    }
}
