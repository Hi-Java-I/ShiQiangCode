package com.drstrong.health.order.controller.customer;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.facade.IOrderLogisticsFacade;
import com.drstrong.health.order.model.vo.OrderLogisticsInfoVO;
import com.drstrong.health.order.model.vo.OrderLogisticsVO;
import com.drstrong.health.order.remote.api.order.OrderLogisticsRemoteApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @ClassName: OrderLogisticsController
 * @Author:fant
 * @Description: 订单物流相关接口
 * @Date:Create in 20:21 2021/12/2
 * @version: v1.0
 */
@RestController
@RequestMapping("/inner/order/logistics")
public class InnerOrderLogisticsController implements OrderLogisticsRemoteApi {

    @Autowired
    private IOrderLogisticsFacade orderLogisticsFacade;

    @Override
    public Result<OrderLogisticsVO> logisticsDetail(String orderSn) {
        return Result.success(orderLogisticsFacade.getLogisticsDetail(orderSn));
    }

    @Override
    public Result<List<OrderLogisticsInfoVO>> getOrderlogisticsDetailInfoList(List<Long> orderIdList) {
        return Result.success(orderLogisticsFacade.getOrderlogisticsDetailInfoList(orderIdList));
    }

    /**
     * 获取最新物流状态
     *
     * @return
     */
    @Override
    public Result<Map<Long, String>> getOrderTraceInfo(List<Long> orderIdList) {
        return Result.success(orderLogisticsFacade.getOrderTraceInfo(orderIdList));
    }
}
