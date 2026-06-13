package com.drstrong.health.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.order.model.dto.OrderItemDTO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderItemDO;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * <p>
 * 订单中的单个商品明细表，保存下单商品快照信息 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
public interface IOrderItemService extends IService<OrderItemDO> {


    /**
     * 根据订单编号查询订单Item列表
     * @param orderSn 订单编号
     * @return
     */
    List<OrderItemDO> findItemsByOrderSn(String orderSn);

    /**
     * 根据订单编号批量查询订单Item列表
     * @param subOrderSns
     * @return
     */
    List<OrderItemDO> findItemsByOrderSns(List<String> subOrderSns);

    /**
     * 根据子订单列表获取子订单item信息
     * @param subOrderList 子订单列表
     * @return Map<String, List<OrderItemDO>> key:orderSn    value:orderItemList
     */
    Map<String, List<OrderItemDO>> getOrderSnAndOrderItemListMap(List<OrderDO> subOrderList);


    List<OrderItemDTO> findOrderItemDTOByOrderSn(String orderSn);

    List<OrderItemDO> findItemsByBusinessIds(Set<Long> businessIds);

}
