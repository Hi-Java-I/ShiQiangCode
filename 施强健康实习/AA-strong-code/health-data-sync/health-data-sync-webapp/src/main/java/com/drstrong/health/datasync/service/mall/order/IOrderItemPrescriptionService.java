package com.drstrong.health.datasync.service.mall.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.datasync.model.mall.order.entity.OrderItemPrescriptionDO;

import java.util.List;
import java.util.Set;

public interface IOrderItemPrescriptionService extends IService<OrderItemPrescriptionDO> {

	Long getIncrementValue();

	void saveOrUpdateOrderItemPrescription(OrderItemPrescriptionDO orderItemPrescriptionDO);

    OrderItemPrescriptionDO queryByOrderSnAndSkuCodeAndBusinessId(String orderSn, String skuCode, Long recomId);

	List<OrderItemPrescriptionDO> getByOrderSnList(Set<String> orderSnList);

	OrderItemPrescriptionDO getChineseOrderItemPrescription(String orderSn);
}
