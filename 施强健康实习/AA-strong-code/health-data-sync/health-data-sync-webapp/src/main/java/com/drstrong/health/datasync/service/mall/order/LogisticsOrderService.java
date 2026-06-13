package com.drstrong.health.datasync.service.mall.order;

import com.drstrong.health.datasync.model.mall.order.entity.LogisticsOrderDO;

import java.util.List;
import java.util.Set;

/**
 * @author huangpeng
 * @description LogisticsOrderService
 * @since 2024/2/4
 */

public interface LogisticsOrderService {

    Long getIncrementValue();

    void syncLogisticsOrderDOInfo(Long id);

    void saveOrUpdateLogisticsOrderDO(LogisticsOrderDO logisticsOrderDO, String orderSn);

    LogisticsOrderDO getByOrderSn(String orderSn);

    List<LogisticsOrderDO> getByOrderSnList(Set<String> orderSnList);
}
