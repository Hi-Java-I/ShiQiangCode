package com.drstrong.health.third.party.remote.api.supplier.zb;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.deposit.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * huangpeng
 * 2023/6/13 11:15
 */
@Api(tags = "中宝三方调用API")
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/zb/request")
public interface ZbRemoteApi {

    @ApiOperation(value = "批量库存同步", notes = "库存同步", httpMethod = "GET")
    @GetMapping("/getMedicineInventory")
    Result<ZbMedicineInventoryBody> getMedicineInventory(@RequestParam("storeId")  String storeId, @RequestParam("page") Integer page, @RequestParam("zbType") Integer zbType);

    @ApiOperation(value = "少量库存同步", notes = "库存同步", httpMethod = "GET")
    @GetMapping("/getMedicineList")
    Result<ZbMedicineListBody> getMedicineList(@RequestBody List<String> medicineIds, @RequestParam("zbType") Integer zbType);

    @PostMapping("/cancelOrder")
    @ApiOperation(value = "取消订单", notes = "取消订单", httpMethod = "POST")
    Result<ZbOrderDetailFeedbackBody> cancelOrder(@RequestParam("orderId") String orderId, @RequestParam("zbType") Integer zbType);

    @PostMapping("/cancelOrderDetail")
    @ApiOperation(value = "取消订单", notes = "取消订单", httpMethod = "POST")
    Result<ZbOrderDetailFeedbackBody> cancelOrderDetail(@RequestBody List<ZbCancelOrderDetailVo> detailVo, @RequestParam("orderId") String orderId, @RequestParam("zbType") Integer zbType);

    @ApiOperation("查询药品明细")
    @PostMapping("/getMedicalDetail")
    Result<ZbMedicineListBody> getMedicalDetail(@RequestParam("queryStr") String queryStr, @RequestParam("zbType") Integer zbType);

    @ApiOperation("开处方订单")
    @PostMapping("/sendOrderRequest")
    Result<OrderFeedbackBody> sendOrderRequest(@RequestBody DepositOrder order, @RequestParam("zbType") Integer zbType);

    @ApiOperation("推送三方订单")
    @PostMapping("/sendThirdOrderRequest")
    Result<Void> sendThirdOrderRequest(@RequestBody List<ThirdDepositOrder> orderList, @RequestParam("zbType") Integer zbType);

    @ApiOperation("推送三方售后订单")
    @PostMapping("/sendThirdPostSaleOrderRequest")
    Result<Void> sendThirdPostSaleOrderRequest(@RequestBody List<ThirdPostSaleOrder> postSaleOrderList, @RequestParam("zbType") Integer zbType);

    @ApiOperation("获取订单状态")
    @PostMapping("/getOrderState")
    Result<OrderFeedbackBody> getOrderState(@RequestParam("ids") String ids, @RequestParam("zbType") Integer zbType);

    @ApiOperation("同步药品信息")
    @PostMapping("/syncMedicine")
    Result<Boolean> syncMedicine(@RequestBody List<DepositMedicine> depositMedicineList, @RequestParam("zbType") Integer zbType);
}
