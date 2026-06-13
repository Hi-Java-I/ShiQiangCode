package com.drstrong.health.datasync.service.ehp;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.datasync.model.ehp.entity.PharmacyGoodsEntity;

import java.util.List;

/**
 * <p>
 * 药品表 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-10
 */
public interface PharmacyGoodsService extends IService<PharmacyGoodsEntity> {
    PharmacyGoodsEntity queryById(Long id);

    List<PharmacyGoodsEntity> queryBySkuId(Long skuId);
}
