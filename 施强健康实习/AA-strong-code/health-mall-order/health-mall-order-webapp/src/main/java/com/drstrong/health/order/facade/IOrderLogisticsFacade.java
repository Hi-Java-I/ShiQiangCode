package com.drstrong.health.order.facade;

import com.drstrong.health.order.model.response.order.ManualReceiveOrderResponse;
import com.drstrong.health.order.model.vo.OrderLogisticsInfoVO;
import com.drstrong.health.order.model.vo.OrderLogisticsVO;

import java.util.List;
import java.util.Map;

/**
 * @description: 物流相关接口
 * @author: Mars
 * @date: 2021/12/27 20:02
 */
public interface IOrderLogisticsFacade {

    List<OrderLogisticsInfoVO> getLogisticsDetailByOrderSnList(List<String> orderSnList);

    OrderLogisticsVO getLogisticsDetail(String orderSn);

    /**
     * 校验是否可以手动确认收货
     *
     * @param orderSn 子订单编号
     * @param userId  用户id
     * @author liuqiuyi
     * @date 2023/11/13 16:45
     */
    ManualReceiveOrderResponse checkManualReceiveOrder(String orderSn, Long userId);

    /**
     * 手动确认收货
     *
     * @param orderSn 子订单编号
     * @param userId  用户id
     * @author liuqiuyi
     * @date 2023/11/14 9:36
     */
    ManualReceiveOrderResponse manualReceiveOrder(String orderSn, Long userId);

    Map<Long,String> getOrderTraceInfo(List<Long> orderIdList);

    List<OrderLogisticsInfoVO> getOrderlogisticsDetailInfoList(List<Long> orderIdList);

}
