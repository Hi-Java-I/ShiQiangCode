package com.drstrong.health.datasync.service.mall.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.datasync.model.mall.order.entity.OrderOperateHistoryDO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单历史操作记录表 服务类
 */
public interface IOrderOperateHistoryService extends IService<OrderOperateHistoryDO> {

    Long getIncrementValue();

    void saveOrderOperateHistory(OrderOperateHistoryDO orderOperateHistoryDO);

    Integer selectTotalByOrderSn(String orderSn);

}
