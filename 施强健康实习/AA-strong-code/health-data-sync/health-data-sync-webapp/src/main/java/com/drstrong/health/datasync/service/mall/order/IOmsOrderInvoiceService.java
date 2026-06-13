package com.drstrong.health.datasync.service.mall.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderInvoiceDO;
import com.drstrong.health.datasync.model.mall.order.entity.OrderInvoiceItemDO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public interface IOmsOrderInvoiceService extends IService<OmsOrderInvoiceDO> {

    Long getIncrementValue();

    OmsOrderInvoiceDO queryByOrderSnAndType(String orderSn, Integer type);

    void saveOrUpdateOrderInvoiceDO(OmsOrderInvoiceDO omsOrderInvoiceDO, List<OrderInvoiceItemDO> orderInvoiceItemDOList, String nuonuoOrderSn, String typeAndNuonuoOrderSn);

    OmsOrderInvoiceDO getByOrderSnAndInvoiceTypeAndNuonuoOrderSn(String orderSn, String nuonuoOrderSn, Integer invoiceType);

    void syncOmsOrderInvoiceInfo(Long id);

    Integer selectTotalByOrderId(Long orderId);

    String doCheckData(OmsOrderInvoiceDO right);

    void deleteOrderInvoiceDO(String orderSn, Integer type);

    void updateFlagOrDeleteByOrderSn(List<String> orderSnList, DelFlagEnum delFlagEnum, Integer deleteType);

    List<OmsOrderInvoiceDO> getByOrderSnList(Set<String> orderSnList);

    List<OmsOrderInvoiceDO> getByOrderSn(String orderSn);
}
