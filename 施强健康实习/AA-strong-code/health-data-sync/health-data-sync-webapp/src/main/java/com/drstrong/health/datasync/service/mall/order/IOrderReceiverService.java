package com.drstrong.health.datasync.service.mall.order;


import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.datasync.model.mall.order.entity.OrderReceiverDO;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 订单扩展表：收货人信息存储 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
public interface IOrderReceiverService extends IService<OrderReceiverDO> {

	Long getIncrementValue();

	OrderReceiverDO queryByOrderSnAndOrderType(String orderSn, Integer orderType);

	void saveOrUpdateOrderReceiver(OrderReceiverDO orderReceiverDO, String orderParentSn);

	void syncOmsOrderReceiverInfo(Long id);

	List<OrderReceiverDO> queryByOrderSnList(Set<String> orderSnList);

	OrderReceiverDO queryByOrderSn(String parentOrderSn);
}
