package com.drstrong.health.datasync.service.mall.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderItemDO;
import com.drstrong.health.datasync.model.mall.order.entity.OrderItemPrescriptionDO;

import java.util.List;
import java.util.Set;

public interface IOrderItemService extends IService<OmsOrderItemDO> {

    Long getIncrementValue();

    void syncOmsOrderItemInfo(Long id);

    OmsOrderItemDO getByOldOrderItemId(Long oldOrderItemId);

    void saveOrUpdateOrderItemAndPrescription(OmsOrderItemDO saveOmsOrderItemDO, OrderItemPrescriptionDO saveOrderItemPrescriptionDO, String orderSn);

    List<OmsOrderItemDO> getByOrderSn(String orderSn);

    List<OmsOrderItemDO> getByOrderSnList(Set<String> orderSns);

    OmsOrderItemDO getByOrderSnAndSkuCode(String orderSn, String skuCode);

}
