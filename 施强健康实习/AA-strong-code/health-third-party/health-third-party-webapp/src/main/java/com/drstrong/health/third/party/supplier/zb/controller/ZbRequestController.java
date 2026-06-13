package com.drstrong.health.third.party.supplier.zb.controller;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.third.party.model.deposit.*;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.third.party.remote.api.supplier.zb.ZbRemoteApi;
import com.drstrong.health.third.party.supplier.zb.dto.response.ZbResult;
import com.drstrong.health.third.party.supplier.zb.service.IZbService;
import com.drstrong.health.third.party.wanliniu.service.WanLiNiuService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * huangpeng
 * 2023/6/13 10:59
 */
@Slf4j
@Api(tags = "中宝三方请求入口")
@RestController
@RequestMapping("/zb/request")
public class ZbRequestController implements ZbRemoteApi {

    @Resource
    private IZbService iZbService;

    @Resource
    private WanLiNiuService wanLiNiuService;

    @Override
    public Result<ZbMedicineInventoryBody> getMedicineInventory(@RequestParam("storeId") String storeId, @RequestParam("page") Integer page, @RequestParam("zbType") Integer zbType) {
        ZbResult<ZbMedicineInventoryBody> zbResult = iZbService.getMedicineInventoryRequest(storeId, page, zbType);
        if (zbResult.isSuccess() && zbResult.getBody() != null) {
            ZbMedicineInventoryBody body = zbResult.getBody();
            body.setErrorCode(zbResult.getErrorCode());
            return Result.success(body);
        }
        return Result.failed(zbResult.getErrorDescription());
    }

    @Override
    public Result<ZbMedicineListBody> getMedicineList(@RequestBody List<String> medicineIds, @RequestParam("zbType") Integer zbType) {
        ZbResult<ZbMedicineListBody> zbResult = iZbService.getMedicineListRequest(medicineIds, zbType);
        if (zbResult.isSuccess()) {
            return Result.success(zbResult.getBody());
        }
        return Result.failed(zbResult.getErrorDescription());
    }

    @Override
    public Result<ZbOrderDetailFeedbackBody> cancelOrder(@RequestParam("orderId") String orderId, @RequestParam("zbType") Integer zbType) {
        ZbResult<ZbOrderDetailFeedbackBody> zbResult = iZbService.cancelOrderRequest(orderId, zbType);
        if (zbResult.isSuccess()) {
            return Result.success(zbResult.getBody());
        }
        return Result.failed(zbResult.getErrorDescription());
    }

    @Override
    public Result<ZbOrderDetailFeedbackBody> cancelOrderDetail(@RequestBody List<ZbCancelOrderDetailVo> detailVo, @RequestParam("orderId") String orderId, @RequestParam("zbType") Integer zbType) {
        ZbResult<ZbOrderDetailFeedbackBody> zbResult = iZbService.cancelOrderDetailRequest(detailVo, orderId, zbType);
        if (zbResult.isSuccess()) {
            return Result.success(zbResult.getBody());
        }
        return Result.failed(zbResult.getErrorDescription());
    }

    @Override
    public Result<ZbMedicineListBody> getMedicalDetail(@RequestParam("queryStr") String queryStr, @RequestParam("zbType") Integer zbType) {
        ZbResult<ZbMedicineListBody> medicalDetail = iZbService.getMedicalDetail(queryStr, zbType);
        if (medicalDetail.isSuccess()) {
            return Result.success(medicalDetail.getBody());
        }
        return Result.failed(medicalDetail.getErrorDescription());
    }

    @ApiOperation("取消订单的回调")
    @PostMapping("/cancelOrderDetail/returnConfirmation")
    public OrderFeedbackSingleResult returnConfirmation(@RequestBody ZbReturnConfirmation<List<ZbFeedBackDetailVo>> confirmationInfo) {
        log.info("取消订单的回调：confirmationInfo:{}", confirmationInfo.toString());
        if (confirmationInfo == null || CollectionUtils.isEmpty(confirmationInfo.getOrderdetail())) {
            return null;
        }
        OrderFeedbackSingleResult result;
        try {
            RouteCallbackRequest routeCallbackRequest = new RouteCallbackRequest();
            routeCallbackRequest.setRequest(confirmationInfo);
            routeCallbackRequest.setCallbackType(RouteConstant.CALLBACK_TYPE_CANCEL_ORDER_DETAIL);
            result = iZbService.returnConfirmation(routeCallbackRequest);
        } catch (Exception e) {
            log.error("invoke ZbRequestController.returnConfirmation() an error occurred!", e);
            throw new BusinessException("系统异常");
        }
        return result;
    }

    @ApiOperation("关闭三方售后订单的回调")
    @PostMapping("/closeThirdPostSale/callback")
    public OrderFeedbackSingleResult closeThirdPostSale(@RequestBody ZbClosePostSaleOrderReq closePostSaleOrderReq) {
        log.info("三方取消订单的回调:closePostSaleOrderReq:{}", closePostSaleOrderReq.toString());
        return wanLiNiuService.closeThirdPostSale(closePostSaleOrderReq);
    }

    @Override
    public Result<OrderFeedbackBody> sendOrderRequest(@RequestBody DepositOrder order, @RequestParam("zbType") Integer zbType) {
        ZbResult<OrderFeedbackBody> zbResult = iZbService.sendOrderRequest(order, zbType);
        if (zbResult.isSuccess()) {
            return Result.success(zbResult.getBody());
        }
        return Result.failed(zbResult.getErrorDescription());
    }

    @Override
    public Result<Void> sendThirdOrderRequest(@RequestBody List<ThirdDepositOrder> orderList, @RequestParam("zbType") Integer zbType) {
        ZbResult<Void> zbResult = iZbService.sendThirdOrderRequest(orderList, zbType);
        if (zbResult.isSuccess()) {
            return Result.success(zbResult.getBody());
        }
        return Result.failed(zbResult.getErrorDescription());
    }

    @Override
    public Result<Void> sendThirdPostSaleOrderRequest(@RequestBody List<ThirdPostSaleOrder> postSaleOrderList, @RequestParam("zbType") Integer zbType) {
        ZbResult<Void> zbResult = iZbService.sendThirdPostSaleOrderRequest(postSaleOrderList, zbType);
        if (zbResult.isSuccess()) {
            return Result.success(zbResult.getBody());
        }
        return Result.failed(zbResult.getErrorDescription());
    }

    @Override
    public Result<OrderFeedbackBody> getOrderState(@RequestParam("ids") String ids, @RequestParam("zbType") Integer zbType) {
        ZbResult<OrderFeedbackBody> zbResult = iZbService.getOrderState(ids, zbType);
        if (zbResult.isSuccess()) {
            return Result.success(zbResult.getBody());
        }
        return Result.failed(zbResult.getErrorDescription());

    }

    @ApiOperation(value = "GSP回调更新物流信息")
    @PostMapping("/gsp/logistics/change/company")
    public Result<Void> logisticsCallBack(@RequestBody ZbLogisticsCallBackVo zbLogisticsCallBackVo) {
        log.info("GSP回调更新物流信息参数 -> {}", JsonUtils.toJSONString(zbLogisticsCallBackVo));
        if (zbLogisticsCallBackVo == null) {
            return null;
        }
        iZbService.logisticsCallBack(zbLogisticsCallBackVo);
        return Result.success();
    }

    @Override
    public Result<Boolean> syncMedicine(@RequestBody List<DepositMedicine> depositMedicineList, @RequestParam("zbType") Integer zbType) {
        ZbResult<Void> zbResult = iZbService.sendMedicineList(depositMedicineList, zbType);
        if (zbResult.isSuccess()) {
            return Result.success(Boolean.TRUE);
        }
        return Result.failed(Boolean.FALSE);
    }
}
