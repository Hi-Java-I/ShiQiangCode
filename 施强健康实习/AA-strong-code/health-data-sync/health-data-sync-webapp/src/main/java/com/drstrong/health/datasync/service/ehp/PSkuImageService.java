package com.drstrong.health.datasync.service.ehp;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.datasync.model.ehp.entity.SkuImageEntity;

import java.util.List;

/**
 * <p>
 * 单品表 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-10
 */
public interface PSkuImageService extends IService<SkuImageEntity> {
    /**
     * 根据 skuId 查询图片信息
     *
     * @author liuqiuyi
     * @date 2024/1/29 16:08
     */
    List<SkuImageEntity> listBySkuId(Long skuId);
}
