package com.drstrong.health.order.facade;

import com.drstrong.health.order.model.dto.OrderCombinePayDTO;
import com.drstrong.health.order.model.order.OrderDeptDTO;
import com.drstrong.health.order.model.request.invoice.InvoiceCallbackRequest;
import com.drstrong.health.order.model.response.invoice.NuonuoResponse;
import com.drstrong.health.order.model.vo.ContainHealthOrderVO;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @ClassName: IB2COrderFacade
 * @Author:fant
 * @Description: 订单给b2c提供的远程接口
 * @Date:Create in 15:53 2022/1/13
 * @version: v1.0
 */
public interface IB2COrderFacade {

    /**
     * 根据健康辅助方id获取最新的订单信息
     * @param healthIds
     * @return
     */
    List<ContainHealthOrderVO> getByHealthIds(List<Long> healthIds);

    /**
     * 批量保存订单部门维表数据
     * @param orderDeptList
     */
    void batchSaveOrderDept(List<OrderDeptDTO> orderDeptList, String key);

    /**
     * 获取虚拟订单支付信息
     * @param orderSn b2c 父子订单
     */
    OrderCombinePayDTO getOrderCombinePayDTO(@RequestParam("orderSn") String orderSn);

    NuonuoResponse nuonuoInvoiceCallback(InvoiceCallbackRequest request);

}
