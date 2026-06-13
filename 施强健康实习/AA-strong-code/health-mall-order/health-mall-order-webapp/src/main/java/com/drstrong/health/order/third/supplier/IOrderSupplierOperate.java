package com.drstrong.health.order.third.supplier;

import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.ware.enums.SupplierNewEnum;
import com.drstrong.health.ware.model.result.ResultVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;

import java.util.List;
import java.util.Map;

/**
 * 订单对于供应商操作定义的接口
 *
 * @author liuqiuyi
 * @date 2022/8/19 17:35
 */
public interface IOrderSupplierOperate {

    /**
     * @return 供应商类型
     */
    SupplierNewEnum getSupplierEnum();

    /**
     * 订单推送三方
     */
    void uploadOrder(List<OrderDO> orderDOList);

    /**
     * 执行订单推送三方的流程
     *
     * @author liuqiuyi
     * @date 2024/3/27 20:32
     */
    void sendOrderRequest(OrderDO orderDO, Map<Long, Long> storeAgencyMap) throws BusinessException;

    /**
     * 同步三方订单状态
     */
    void syncOrderStatus(List<OrderDO> orderDOList);

    /**
     * 手动更新物流信息
     */
    ResultVO<Void> manualUpdateOrderLogistics(OrderDO order, Long userId, String userName);

    /**
     * 重新同步订单到供应商,忽略订单状态,用于极端场景下数据推送,例如
     *
     * @author liuqiuyi
     * @date 2025/2/3 15:42
     */
    default void rePushOrderIgnoreStatus(List<OrderDO> orderDOList) {
    }
}