package com.drstrong.health.order.remote.api.order;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.dto.BuildOrderContentResultMapDTO;
import com.drstrong.health.order.model.dto.OrderDTO;
import com.drstrong.health.order.model.dto.OrderInfoDTO;
import com.drstrong.health.order.model.dto.SkuPrescriptionDTO;
import com.drstrong.health.order.model.entity.OmsOrderSkuIncentivePolicyDO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderItemDO;
import com.drstrong.health.order.model.entity.OrderItemPrescriptionDO;
import com.drstrong.health.order.model.request.dept.OrderDeptRequest;
import com.drstrong.health.order.model.request.financial.FinancialRequest;
import com.drstrong.health.order.model.response.dept.OrderDeptResponse;
import com.drstrong.health.order.model.response.financial.FinancialResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author lsx
 * @projectName health-mall-order
 * @desc 订单给售后提供的接口
 * @createTime 2021/12/31 15:44
 * @since v1.0
 */
@FeignClient(value = "health-mall-order", path = "/inner/order/postsale")
public interface OrderPostSaleRemoteApi {
    @GetMapping("/getOrderDTO")
    Result<OrderDTO> getOrderDTO(@RequestParam("orderSn") String orderSn);

    /**
     * 获取订单详情信息[发起售后单获取订单信息]
     * <p/>这个接口需要兼容供应链四期的历史数据，中药房之前的数据是没有虚拟父订单的，所以需要忽略这部分数据，不能报错影响售后查询
     * <p/>新业务不要使用这个接口，统一使用上面的 com.drstrong.health.order.remote.api.order.OrderPostSaleRemoteApi#getOrderDTO(java.lang.String)
     *
     * @author liuqiuyi
     * @date 2024/4/25 9:57
     */
    @GetMapping("/get-order-ignoreOrderCombineError")
    Result<OrderDTO> getOrderIgnoreOrderCombineError(@RequestParam("orderSn") String orderSn);

    @GetMapping("/getOrderDTOWithAgreement")
    Result<OrderDTO> getOrderDTOWithAgreement(@RequestParam("orderSn") String orderSn, @RequestParam("isDealAgreement") Boolean isDealAgreement);

    /**
     * 取消订单
     *
     * @param operateType 操作人：0：用户；2：系统；3：后台管理员
     * @param orderSn     订单编号
     * @author liuqiuyi
     * @date 2022/10/14 10:28
     */
    @GetMapping("/cancel")
    Result<String> cancelOrder(@RequestParam("orderSn") String orderSn, @RequestParam("operateType") Integer operateType, @RequestParam("userId") Long userId);

    @GetMapping("/getSkuPrescriptionByPrescriptionSnList")
    List<SkuPrescriptionDTO> getSkuPrescriptionByPrescriptionSnList(@RequestParam("prescriptionSnList") List<String> prescriptionSnList);

    @GetMapping("/getFinancialResponseByFinancialRequestAndOrderSns")
    List<FinancialResponse> getFinancialResponseByFinancialRequestAndOrderSet(@RequestBody FinancialRequest request);

    @GetMapping("/getOrderItemPrescriptionListByOrderSn")
    List<OrderItemPrescriptionDO> getOrderItemPrescriptionListByOrderSn(@RequestParam("orderSns") Set<String> orderSns);

    @GetMapping("/getOrderItemDOByOrderSn")
    List<OrderItemDO> findItemsByOrderSn(@RequestParam("orderSn") String orderSn);

    @GetMapping("/getOrderDOByOrderSn")
    OrderDO findByOrderSn(@RequestParam("orderSn") String orderSn);

    @GetMapping("/findSkuIncentivePolicyDOByOrderSn")
    List<OmsOrderSkuIncentivePolicyDO> findSkuIncentivePolicyDOByOrderSn(@RequestParam("orderSn") String orderSn);

    @GetMapping("/buildOrderContentResultMap")
    Map<String, String> buildOrderContentResultMap(@RequestBody BuildOrderContentResultMapDTO buildOrderContentResultMapDTO);

    @PostMapping("/getOrderDeptResponseByOrderDeptRequestAndOrderSns")
    List<OrderDeptResponse> getOrderDeptResponseByOrderDeptRequestAndOrderSns(@RequestBody OrderDeptRequest request);

}
