package com.drstrong.health.datasync.service.mall.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.datasync.model.mall.order.dto.OrderDataCheckRequest;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderDO;
import com.drstrong.health.datasync.model.mall.order.entity.OrderOperateHistoryDO;
import com.drstrong.health.datasync.model.mall.order.entity.OrderPrescriptionDO;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderDO;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface IOmsOrderService extends IService<OmsOrderDO> {

    Long getIncrementValue();

    void saveOrUpdateOmsOrderAndPrescription(List<OmsOrderDO> omsOrderDOList, List<OrderPrescriptionDO> orderPrescriptionDOList, List<OrderOperateHistoryDO> orderOperateHistoryDOList, String orderSn);

    void syncOmsOrderInfo(Long eOrderId);

    OmsOrderDO getOmsOrderDoByEorderId(Long eOrderId);

    OmsOrderDO getParentOmsOrderDoByEorderId(Long eOrderId);

    OmsOrderDO getOmsOrderDoByOrderSn(String orderSn);

    List<OmsOrderDO> getOmsOrderDoByParentOrderSn(String parentOrderSn);

    Boolean checkHasParentOrderSn(String parentOrderSn);

    Boolean checkIsWesternOrder(OmsOrderDO omsOrderDO);

    List<OmsOrderDO> queryWesternOrder(OrderDataCheckRequest orderDataCheckRequest);

    List<OmsOrderDO> queryOmsOrderByOrderSnList(Set<String> orderSnList);

    List<String> queryOrderSnByOrderTypeList(Set<Integer> orderTypeList);

    OmsOrderDO queryOmsOrderByOrdeId(Long id);

    Set<String> queryNeedSyncSkuCode();

    /**
     * 查询预占库存数
     *
     * @return key=supplier_id  value=预占库存数
     * @author liuqiuyi
     * @date 2024/2/7 16:21
     */
    Map<Long, Long> queryWillQuantity(String skuCode);


    /**
     * 查询占用库存数
     *
     * @return key=supplier_id  value=占用库存数
     * @author liuqiuyi
     * @date 2024/2/7 16:21
     */
    Map<Long, Long> queryTakeUpQuantity(String skuCode);
}
