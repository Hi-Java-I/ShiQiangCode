package com.drstrong.health.datasync.service.mall.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.datasync.model.mall.order.entity.OrderPrescriptionDO;

import java.util.List;
import java.util.Set;

public interface IOrderPrescriptionService extends IService<OrderPrescriptionDO> {

	Long getIncrementValue();

	void saveOrUpdateOrderPrescriptionDO(OrderPrescriptionDO saveOrderPrescriptionDO, String orderParentSn);

	OrderPrescriptionDO queryByOrderParentSnAndBusinessId(String orderParentSn, Long businessId);

	List<OrderPrescriptionDO> listByBusinessIds(Set<Long> businessIds, Integer businessType);
}
