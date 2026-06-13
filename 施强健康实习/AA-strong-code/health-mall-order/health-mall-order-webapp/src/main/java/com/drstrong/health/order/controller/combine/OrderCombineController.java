package com.drstrong.health.order.controller.combine;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.IPUtil;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.order.facade.order.IOrderBusinessFacade;
import com.drstrong.health.order.model.old.order.OrderPaidByOthersInfoVO;
import com.drstrong.health.order.model.request.CreateOrderRequest;
import com.drstrong.health.order.model.request.OrderListRequest;
import com.drstrong.health.order.model.request.UpdateOrderAddressRequest;
import com.drstrong.health.order.model.request.invoice.InvoiceBuildRequest;
import com.drstrong.health.order.model.request.order.OrderConfirmReq;
import com.drstrong.health.order.model.response.UpdateOrderAddressResp;
import com.drstrong.health.order.model.response.invoice.InvoiceBuildResponse;
import com.drstrong.health.order.model.response.order.OrderInfoDetailResponse;
import com.drstrong.health.order.model.response.order.OrderListInfoResponse;
import com.drstrong.health.order.model.response.order.UpdateOrderAddressResponse;
import com.drstrong.health.order.model.vo.*;
import com.drstrong.health.order.service.IOrderCombineService;
import com.drstrong.health.ware.model.result.ResultVO;
import io.swagger.annotations.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @ClassName: OrderCombineController
 * @Author:fant
 * @Description: 合并下单相关接口
 * @Date:Create in 16:35 2022/8/1
 * @version: v2.0
 */
@RestController
@Slf4j
@Api(tags = {"v2.0", "combineOrder"}, value = "合并下单相关接口")
@RequestMapping("/auth/combine/order")
public class OrderCombineController {

    @Resource
    private IOrderCombineService orderCombineService;

    @Resource
    private IOrderBusinessFacade iOrderBusinessFacade;

    @ApiOperation(value = "确认订单接口", notes = "西药+健康辅助方+中药合并下单确认接口")
    @PostMapping("/confirm_v2")
    public Result<OrderConfirmResultVO> orderConfirm(@Valid @RequestBody OrderConfirmReq orderConfirmReq) {
        return Result.success(iOrderBusinessFacade.orderConfirm(orderConfirmReq, Boolean.TRUE));
    }

    @ApiOperation(value = "创建订单")
    @PostMapping("/create")
    public Result<String> createOrder(@Valid @RequestBody CreateOrderRequest createOrderRequest) {
        return Result.success(iOrderBusinessFacade.createOrder(createOrderRequest), null);
    }

    @ApiOperation("订单列表")
    @PostMapping("/list")
    public Result<Page<OrderListInfoResponse>> combineOrderList(@RequestBody OrderListRequest orderListRequest) {
        orderListRequest.setUserId(UserUtil.getUserId());
        return Result.success(orderCombineService.combineOrderList(orderListRequest));
    }

    @ApiOperation(value = "订单详情")
    @GetMapping("/detailInfo")
    public Result<OrderInfoDetailResponse> getOrderDetail(@ApiParam("订单编号") @NotBlank(message = "订单编号不能为空") @RequestParam("orderSn") String orderSn) {
        return Result.success(orderCombineService.getOrderDetail(orderSn));
    }

    @ApiOperation(value = "订单审核控制", notes = "b2c西药，健康辅助方及商城中药订单控制")
    @PostMapping("/audit/control")
    public ResultVO<Void> auditControl(@Valid @RequestBody OrderAuditControlVO orderAuditControl) {
        log.info("订单审核控制请求参数 ->{}", JsonUtils.toJSONString(orderAuditControl));
        try {
            orderCombineService.auditControl(orderAuditControl);
            return ResultVO.success();
        } catch (BusinessException e) {
            return ResultVO.failed(e.getMessage());
        }
    }

    @ApiOperation(value = "订单点评回调", notes = "西药，健康辅助方及中药订单点评")
    @PostMapping("/zb/review/callback")
    public ResultVO<Void> reviewOrder(@Valid @RequestBody OrderReviewVO orderReviewVO) {
        log.info("中宝回调订单点评请求参数 ->{}", JsonUtils.toJSONString(orderReviewVO));
        try {
            orderCombineService.reviewOrder(orderReviewVO);
            return ResultVO.success();
        } catch (BusinessException e) {
            return ResultVO.failed(e.getMessage());
        }
    }

    @ApiOperation(value = "订单合并：立即支付", notes = "b2c西药，健康辅助方及商城中药合并下单确认接口")
    @GetMapping("/payNowOrder")
    public Result<OrderSubmitResultVO> combinePayNowOrder(@ApiParam("订单编号") @NotBlank(message = "订单编号不能为空") String orderSn,
                                                          @ApiParam("来源类型") Integer originType,
                                                          @ApiParam("支付宝医保支付时，需要传入插件中获取到的token") @RequestParam(value = "psnToken", required = false) String psnToken,
                                                          HttpServletRequest httpServletRequest) {
        String ip = IPUtil.getIp(httpServletRequest);
        String token = httpServletRequest.getHeader(GlobalConstant.TOKEN_HEADER);
        return Result.success(orderCombineService.combinePayNowOrder(orderSn, originType, ip, token, psnToken));
    }

    /**
     * 用户：取消接口
     *
     * @return
     */
    @ApiOperation("用户取消订单")
    @PostMapping("/cancel")
    public Result<String> combineCancel(@ApiParam("订单编号") @NotBlank(message = "订单编号不能为空!") String combineOrderSn) {
        Long userId = UserUtil.getUserId();
        orderCombineService.combineCustomerCancel(combineOrderSn, userId);
        return Result.success("取消成功!");
    }

    /**
     * 手动批量取消订单接口
     *
     * @param instanceSnList 治疗方案编号
     * @return
     */
    @ApiOperation("批量取消订单")
    @PostMapping("/batchCancel")
    public Result<String> batchCancelOrder(@RequestParam("instanceSnList") List<String> instanceSnList) {
        orderCombineService.batchCancelOrder(instanceSnList);
        return Result.success("取消成功!");
    }

    /**
     * 订单他人代付
     *
     * @param orderSn
     * @return
     */
    @GetMapping("/order-paid-byOthers/detail")
    public Result<OrderPaidByOthersInfoVO> orderPaidByOthers(@RequestParam("orderSn") String orderSn) {
        return Result.success(orderCombineService.orderPaidByOthers(orderSn));
    }

    @ApiOperation(value = "患者删除订单")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "orderSn", value = "订单orderSn", paramType = "query", dataType = "String")
    })
    @GetMapping("/remove")
    public Result removeOrder(@RequestParam("orderSn") String orderSn) {
        return orderCombineService.combineRemoveOrder(orderSn);
    }

    @ApiOperation(value = "患者端订单物流")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "orderSn", value = "订单orderSn", paramType = "query", dataType = "String")
    })
    @GetMapping("/logistics")
    public Result<OrderLogisticsVO> getOrderLogistics(@RequestParam("orderSn") String orderSn) {
        return orderCombineService.getOrderLogistics(orderSn);
    }

    @ApiOperation(value = "根据订单号获得查看发票url地址")
    @GetMapping("/getInvoiceQueryUrl")
    public Result<String> getInvoiceQueryUrl(@RequestParam("order_sn") String orderSn) {
        return Result.success(orderCombineService.combineGetInvoiceQueryUrl(orderSn), "");
    }

    @ApiOperation(value = "根据订单号开红票")
    @RequestMapping(value = "/refundInvoice", method = {RequestMethod.GET, RequestMethod.POST})
    public Result<Void> refundInvoice(@RequestParam("order_sn") String orderSn) {
        orderCombineService.combineRefundInvoice(orderSn);
        return Result.success();
    }

    @ApiOperation(value = "发票按钮显示")
    @GetMapping("/button")
    public Result<InvoiceButtonVO> button(@RequestParam("order_sn") String orderSn) {
        return Result.success(orderCombineService.combineButton(orderSn));
    }

    @ApiOperation(value = "申请开票信息查询")
    @RequestMapping(value = "/buildInvoiceInfo", method = {RequestMethod.GET})
    public Result<InvoiceBuildResponse> meiKebuildInvoiceInfo(@RequestParam("orderSn") String orderSn) {
        InvoiceBuildResponse invoiceBuildResponse = orderCombineService.combineMeiKeBuildInvoiceInfo(orderSn);
        return Result.success(invoiceBuildResponse);
    }

    @ApiOperation(value = "申请开票")
    @RequestMapping(value = "/buildInvoice", method = {RequestMethod.GET, RequestMethod.POST})
    public Result<String> meiKebuildInvoice(@Valid @RequestBody InvoiceBuildRequest invoiceBuildRequest) {
        orderCombineService.combineMeiKeBuildInvoice(invoiceBuildRequest);
        return Result.success();
    }

    @ApiOperation(value = "重新申请开票")
    @RequestMapping(value = "/reApplyMaycurInvoice", method = {RequestMethod.GET})
    public Result<InvoiceBuildResponse> reApplyMaycurInvoice(@RequestParam("orderSn") String orderSn) {
        return Result.success(orderCombineService.reApplyMaycurInvoice(orderSn));
    }

    @ApiOperation(value = "修改订单收货地址（患者端）")
    @PostMapping("/updatePatientEndAddress")
    public Result<UpdateOrderAddressResp> updatePatientEndAddress(@RequestBody UpdateOrderAddressRequest request) {
        return Result.success(orderCombineService.updatePatientEndAddress(request));
    }

    @ApiOperation(value = "修改订单收货地址列表页（患者端）")
    @GetMapping("/addressList")
    public Result<UpdateOrderAddressResponse> updateAddressList(@RequestParam("orderSn") String orderSn) {
        return Result.success(orderCombineService.updateAddressList(orderSn));
    }
}
