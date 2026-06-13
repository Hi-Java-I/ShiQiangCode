package com.drstrong.health.order.facade;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.order.model.request.OrderInvoiceSearchRequest;
import com.drstrong.health.order.model.vo.CmsOrderInvoiceBaseInfoVO;
import com.drstrong.health.order.model.vo.ContainHealthOrderVO;
import com.drstrong.health.order.model.vo.StatusVO;

import java.util.List;

/**
 * @ClassName: ICmsOrderOperationFacade
 * @Author:fant
 * @Description: 运营后台管理：订单操作
 * @Date:Create in 21:00 2021/12/20
 * @version: v1.0
 */
public interface ICmsOrderFacade {
    /**
     * 客服手动取消订单，提供给售后远程接口，退款的操作由售后处理
     *
     * @param operateType 操作人：0：用户；2：系统；3：后台管理员
     * @param orderSn     订单编号
     */
    void cancelOrder(String orderSn, Integer operateType, Long userId);

    /**
     * 获取订单子状态列表
     * @return
     */
    List<StatusVO> getSubOrderStatusList();

    List<StatusVO> getOrderInvoiceStatusList();

    List<StatusVO> getOrderStatusList();

    /**
     * 根据健康辅助方id查询对应的订单列表数据
     * @param healthId
     * @return
     */
    List<ContainHealthOrderVO> getByHealthId(Long healthId);


    PageResult<CmsOrderInvoiceBaseInfoVO> pageSearchInvoiceOrders(OrderInvoiceSearchRequest request);

    List<CmsOrderInvoiceBaseInfoVO> listSearchInvoiceOrders(OrderInvoiceSearchRequest request);
}
