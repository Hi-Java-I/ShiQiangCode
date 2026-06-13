package com.drstrong.health.order.remote.api.order;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.dto.OrderDTO;
import com.drstrong.health.order.model.dto.OrderInfoBeforePostsaleVO;
import com.drstrong.health.order.model.request.CmsOrderRequest;
import com.drstrong.health.order.model.request.OrderInvoiceSearchRequest;
import com.drstrong.health.order.model.request.OrderSearchRequest;
import com.drstrong.health.order.model.vo.*;
import com.drstrong.health.payment.model.response.his.PaymentHisPayDetailResponse;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 订单提供给 cms 的接口
 *
 * @author liuqiuyi
 * @date 2021/12/31 14:58
 */
@FeignClient(value = "health-mall-order", path = "/inner/order/operation/order")
public interface Order2CmsRemoteApi {

    @PostMapping("/pageQuery")
    Result<PageResult<CmsOrderInfoVO>> pageQueryOrder(@RequestBody @Valid CmsOrderRequest cmsOrderRequest);

    @PostMapping("/queryList")
    Result<List<CmsOrderInfoVO>> queryOrderList(@RequestBody @Valid CmsOrderRequest cmsOrderRequest);

    @GetMapping("/queryDetail")
    Result<CmsOrderDetailVO> queryOrderDetail(@ApiParam("订单号") @NotBlank(message = "订单编号不能为空") @RequestParam("orderSn") String orderSn);

    @GetMapping("/getOrderInfoBeforePostsale")
    Result<OrderInfoBeforePostsaleVO> getOrderInfoBeforePostsale(@NotBlank(message = "订单编号不能为空") @RequestParam("orderSn") String orderSn);

    @GetMapping("/getOrderTypeList")
    Result<List<OrderTypeVO>> getOrderTypeList();

    @GetMapping("/queryOrderListByRecomId")
    Result<List<CmsOrderInfoVO>> queryOrderListByRecomId(@ApiParam("处方ID") @NotNull(message = "处方ID不能为空") @RequestParam("recomId") Long recomId);

    /**
     * 运营后台订单列表搜查接口
     *
     * @return
     */
    @ApiOperation("运营后台订单列表搜查接口")
    @PostMapping("/search")
    Result<PageResult<CmsOrderBaseInfoVO>> searchOrders(@RequestBody @Valid OrderSearchRequest orderSearchRequest);

    /**
     * 运营后台订单列表搜查接口
     * <p> 不分页查询,用于 cms 导出时使用 </>
     *
     * @return
     */
    @ApiOperation("运营后台订单列表搜查接口")
    @PostMapping("/search/all")
    Result<List<CmsOrderBaseInfoVO>> searchAllOrders(@RequestBody @Valid OrderSearchRequest orderSearchRequest);

    /**
     * 运营后台订单详情接口
     *
     * @return
     */
    @ApiOperation("运营后台订单详情接口")
    @GetMapping("/detail")
    Result<CmsOrderDetailInfoVO> orderDetailSearch(@ApiParam("订单号") @NotBlank(message = "订单编号不能为空") @RequestParam("orderSn") String orderSn,
                                                   @ApiParam("是否为老订单,1-是,0-否") @RequestParam("oldOrderFlag") Integer oldOrderFlag);

    @ApiOperation("运营后台:客服手动取消接口")
    @GetMapping("/cancel")
    Result<String> cancelOrder(@RequestParam("orderSn") String orderSn, @RequestParam("operateType") Integer operateType, @RequestParam("userId") Long userId);

    @ApiOperation("运营后台:订单子状态列表获取")
    @GetMapping("/status/list")
    Result<List<StatusVO>> getSubOrderStatusList();

    @ApiOperation("运营后台:订单父状态列表获取")
    @GetMapping("/parent/status/list")
    Result<List<StatusVO>> getOrderStatusList();


    @ApiOperation("运营后台:发票状态获取")
    @GetMapping("/invoice/status/list")
    Result<List<StatusVO>> getOrderInvoiceStatusList();

    @ApiOperation("运营后台:修改收货地址信息")
    @PostMapping("/address/update")
    Result<Boolean> updateAddress(@RequestBody @Valid OrderAddressVO orderAddressVO);

    @ApiOperation("后门接口：手动点击自动审核")
    @GetMapping("/autoCheck")
    Result<String> autoCheck(@RequestParam("orderSn") String orderSn);

    @ApiOperation("后门接口：手动点击自动取消")
    @GetMapping("/autoCancel")
    Result<String> autoCancel(@RequestParam("orderSn") String orderSn);

    @ApiOperation("根据健康辅助id获取商品订单列表")
    @GetMapping("/health/order/list")
    Result<List<ContainHealthOrderVO>> getByHealthId(@RequestParam("healthId") Long healthId);

    @ApiOperation("获取发起售后页面订单数据")
    @GetMapping("/getPostsaleOrderInfo")
    Result<OrderDTO> getPostsaleOrderInfo(@RequestParam("orderSn") String orderSn);

    @ApiOperation("运营后台订单发票列表分页搜索")
    @PostMapping("/searchInvoice")
    Result<PageResult<CmsOrderInvoiceBaseInfoVO>> pageSearchInvoiceOrders(@RequestBody @Valid OrderInvoiceSearchRequest request);

    @ApiOperation("运营后台订单发票列表搜索")
    @PostMapping("/searchInvoiceAll")
    Result<List<CmsOrderInvoiceBaseInfoVO>> listSearchInvoiceOrders(OrderInvoiceSearchRequest request);

    @ApiOperation("获取医保支付明细")
    @PostMapping("/getPaymentHisPayDetail")
    Result<List<PaymentHisPayDetailResponse>> getPaymentHisPayDetail(@RequestParam("orderSn") String orderSn);
}
