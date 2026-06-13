package com.drstrong.health.datasync.service.mall.product.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.datasync.dao.mybatis.mall.product.ProductInvoiceConfigMapper;
import com.drstrong.health.datasync.model.mall.product.ProductInvoiceConfigEntity;
import com.drstrong.health.datasync.service.mall.common.IncrementPrimaryKeyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @author zzw
 * @since 2023-06-07
 */
@Service
@Slf4j
public class ProductInvoiceConfigServiceImpl extends ServiceImpl<ProductInvoiceConfigMapper, ProductInvoiceConfigEntity> {
    @Resource
    private IncrementPrimaryKeyService incrementPrimaryKeyService;

    public void saveOrUpdateEntity(ProductInvoiceConfigEntity invoiceConfigEntity) {
        if (Objects.isNull(invoiceConfigEntity)) {
            throw new BusinessException("保存或者更新商品税率配置时参数为空");
        }
        ProductInvoiceConfigEntity productInvoiceConfigEntity = lambdaQuery()
                .eq(ProductInvoiceConfigEntity::getSpecCode, invoiceConfigEntity.getSpecCode())
                .eq(ProductInvoiceConfigEntity::getDelFlag, 0)
                .one();
        if (Objects.isNull(productInvoiceConfigEntity)) {
            invoiceConfigEntity.setId(getIncrementValue());
            save(invoiceConfigEntity);
        } else {
            invoiceConfigEntity.setId(productInvoiceConfigEntity.getId());
            updateById(invoiceConfigEntity);
        }
    }


    public Long getIncrementValue() {
        return incrementPrimaryKeyService.getNextIdByTableName("pms_product_invoice_config");
    }
}
