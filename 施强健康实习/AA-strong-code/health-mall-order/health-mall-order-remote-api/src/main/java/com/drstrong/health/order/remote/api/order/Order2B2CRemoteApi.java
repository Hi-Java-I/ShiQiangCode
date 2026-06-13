package com.drstrong.health.order.remote.api.order;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.dto.OrderCombinePayDTO;
import com.drstrong.health.order.model.order.OrderDeptDTO;
import com.drstrong.health.order.model.request.invoice.InvoiceCallbackRequest;
import com.drstrong.health.order.model.response.invoice.NuonuoResponse;
import com.drstrong.health.order.model.vo.ContainHealthOrderVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;

/**
 * @ClassName: Order2B2CRemoteApi
 * @Author:fant
 * @Description: 订单服务给b2c提供服务
 * @Date:Create in 15:41 2022/1/13
 * @version: v1.0
 */
@FeignClient(value = "health-mall-order", path = "/inner/order/b2c")
public interface Order2B2CRemoteApi {

    @ApiOperation("根据健康辅助id列表获取最新的订单列表数据")
    @GetMapping("/health/order/list")
    Result<List<ContainHealthOrderVO>> getByHealthIds(@RequestParam("healthIds") List<Long> healthIds);

    @ApiOperation("批量保存维表数据")
    @PostMapping("/save/order/dept")
    Result<String> batchSaveOrderDept(@RequestBody @Valid List<OrderDeptDTO> orderDeptList);

    @ApiOperation("获取虚拟订单支付信息")
    @GetMapping("/combine/order/pay")
    Result<OrderCombinePayDTO> getOrderCombinePayDTO(@RequestParam("orderSn") String orderSn);

    @ApiOperation("诺诺发票回调")
    @PostMapping("/health/order/invoice/callback")
    Result<NuonuoResponse> nuonuoInvoiceCallback(@RequestBody InvoiceCallbackRequest request);

}
