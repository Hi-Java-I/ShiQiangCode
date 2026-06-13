package com.drstrong.health.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.order.model.entity.LogisticsOrderDO;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
public interface ILogisticsOrderService extends IService<LogisticsOrderDO> {

    void saveOrUpdateLogisticsOrder(LogisticsOrderDO logisticsOrder, Boolean buildDefault);

    LogisticsOrderDO getLogisticsOrderByOrderSn(String orderSn);

    List<LogisticsOrderDO> getLogisticsOrderByOrderSnList(List<String> orderSnList);

    List<LogisticsOrderDO> getLogisticsOrderListByOrderIds(List<Long> orderIds);

}
