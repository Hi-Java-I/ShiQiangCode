package com.drstrong.health.datasync.service.mall.order;

import com.drstrong.health.datasync.model.mall.order.entity.OrderInvoiceItemDO;

import java.util.List;

/**
 * @author huangpeng
 * @description IOrderInvoiceItemService
 * @since 2024/2/2
 */

public interface IOrderInvoiceItemService {
    Long getIncrementValue();

    void saveOrderInvoiceItemDO(List<OrderInvoiceItemDO> orderInvoiceItemDOList);
}
