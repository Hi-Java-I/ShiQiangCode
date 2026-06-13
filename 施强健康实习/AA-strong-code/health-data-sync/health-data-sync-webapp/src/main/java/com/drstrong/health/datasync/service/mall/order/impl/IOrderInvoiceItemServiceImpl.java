package com.drstrong.health.datasync.service.mall.order.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.dao.mybatis.mall.OrderInvoiceItemMapper;
import com.drstrong.health.datasync.model.mall.order.entity.OrderInvoiceItemDO;
import com.drstrong.health.datasync.service.mall.common.IncrementPrimaryKeyService;
import com.drstrong.health.datasync.service.mall.order.IOrderInvoiceItemService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @author huangpeng
 * @description IOrderInvoiceItemServiceImpl
 * @since 2024/2/2
 */
@Slf4j
@Service
@DS(DsName.MALL_ORDER)
public class IOrderInvoiceItemServiceImpl extends ServiceImpl<OrderInvoiceItemMapper, OrderInvoiceItemDO> implements IOrderInvoiceItemService {

    @Resource
    private IncrementPrimaryKeyService incrementPrimaryKeyService;

    /**
     * 获取数据迁移表主键自增ID
     *
     * @return
     */
    @Override
    public Long getIncrementValue() {
        return incrementPrimaryKeyService.getNextIdByTableName("oms_order_invoice_item");
    }

    /**
     * 保存发票明细
     *
     * @param orderInvoiceItemDOList
     */
    @Override
    public void saveOrderInvoiceItemDO(List<OrderInvoiceItemDO> orderInvoiceItemDOList) {
        for (OrderInvoiceItemDO orderInvoiceItemDO : orderInvoiceItemDOList) {
            OrderInvoiceItemDO invoiceItemDO = lambdaQuery().eq(OrderInvoiceItemDO::getOrderSn, orderInvoiceItemDO.getOrderSn())
                    .eq(OrderInvoiceItemDO::getSkuCode, orderInvoiceItemDO.getSkuCode())
                    .eq(OrderInvoiceItemDO::getDelFlag, DelFlagEnum.NO.getValue())
                    .select(OrderInvoiceItemDO::getId)
                    .one();
            if (Objects.isNull(invoiceItemDO)) {
                orderInvoiceItemDO.setId(getIncrementValue());
                baseMapper.insert(orderInvoiceItemDO);
            } else {
                orderInvoiceItemDO.setId(invoiceItemDO.getId());
                baseMapper.updateById(orderInvoiceItemDO);
            }
        }
    }
}
