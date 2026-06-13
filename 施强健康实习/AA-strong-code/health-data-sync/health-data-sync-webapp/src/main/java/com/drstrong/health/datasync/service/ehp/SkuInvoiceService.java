package com.drstrong.health.datasync.service.ehp;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.datasync.model.ehp.entity.SkuInvoiceEntity;

import java.util.List;
import java.util.Set;

/**
 * @author mybatis plus generator
 * @since 2022-11-10
 */
public interface SkuInvoiceService extends IService<SkuInvoiceEntity> {

    SkuInvoiceEntity queryBySkuId(Long skuId);

    List<SkuInvoiceEntity> listBySkuIds(Set<Long> oldSkuIds);
}
