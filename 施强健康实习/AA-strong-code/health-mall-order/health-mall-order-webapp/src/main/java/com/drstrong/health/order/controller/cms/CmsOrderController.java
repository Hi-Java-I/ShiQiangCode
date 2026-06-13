package com.drstrong.health.order.controller.cms;

import cn.hutool.core.util.PhoneUtil;
import cn.strong.common.exception.ParamValiateException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.StringUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.order.facade.ICmsOperationFacade;
import com.drstrong.health.order.facade.ICmsOrderFacade;
import com.drstrong.health.order.model.dto.OrderDTO;
import com.drstrong.health.order.model.dto.OrderInfoBeforePostsaleVO;
import com.drstrong.health.order.model.dto.SkuPrescriptionDTO;
import com.drstrong.health.order.model.request.CmsOrderRequest;
import com.drstrong.health.order.model.request.OrderInvoiceSearchRequest;
import com.drstrong.health.order.model.request.OrderSearchRequest;
import com.drstrong.health.order.model.vo.*;
import com.drstrong.health.order.remote.api.order.Order2CmsRemoteApi;
import com.drstrong.health.order.service.IOrderItemPrescriptionService;
import com.drstrong.health.order.service.IOrderReceiverService;
import com.drstrong.health.order.service.IOrderService;
import com.drstrong.health.payment.model.response.his.PaymentHisPayDetailResponse;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * CMS订单相关远程接口
 */
@RestController
@Slf4j
@RequestMapping("/inner/order/operation/order")
public class CmsOrderController implements Order2CmsRemoteApi {

    @Resource
    private ICmsOrderFacade cmsOrderFacade;

    @Resource
    private IOrderService orderService;

    @Resource
    private IOrderReceiverService orderReceiverService;

    @Resource
    private IOrderItemPrescriptionService prescriptionService;

    @Resource
    private ICmsOperationFacade cmsOperationFacade;

    /**
     * CMS订单列表搜索接口(兼容中西药+健康药品)
     *
     * @return
     */
    @Override
    public Result<PageResult<CmsOrderInfoVO>> pageQueryOrder(CmsOrderRequest cmsOrderRequest) {
        PageResult<CmsOrderInfoVO> result = cmsOperationFacade.pageQueryOrder(cmsOrderRequest);
        return Result.success(result);
    }

    /**
     * 订单列表查询
     *
     * @param cmsOrderRequest
     * @return
     */
    @Override
    public Result<List<CmsOrderInfoVO>> queryOrderList(CmsOrderRequest cmsOrderRequest) {
        List<CmsOrderInfoVO> result = cmsOperationFacade.queryOrderList(cmsOrderRequest);
        return Result.success(result);
    }

    /**
     * 根据处方ID查询订单信息
     *
     * @param recomId
     * @return
     */
    @Override
    public Result<List<CmsOrderInfoVO>> queryOrderListByRecomId(Long recomId) {
        List<CmsOrderInfoVO> result = cmsOperationFacade.queryOrderListByRecomId(recomId);
        return Result.success(result);
    }

    /**
     * CMS订单详情接口
     *
     * @return
     */
    @Override
    public Result<CmsOrderDetailVO> queryOrderDetail(String orderSn) {
        return Result.success(cmsOperationFacade.queryOrderDetail(orderSn));
    }

    /**
     * 发起售后前获取订单信息
     *
     * @param orderSn
     * @return
     * @see
     */
    @Override
    public Result<OrderInfoBeforePostsaleVO> getOrderInfoBeforePostsale(String orderSn) {
        return Result.success(cmsOperationFacade.getOrderInfoBeforePostsale(orderSn));
    }

    /**
     * 订单取消
     *
     * @param orderSn
     * @param operateType
     * @param userId
     * @return
     */
    @Override
    public Result<String> cancelOrder(@RequestParam("orderSn") String orderSn, @RequestParam("operateType") Integer operateType, @RequestParam("userId") Long userId) {
        log.info("invoke CMS cancelOrder orderSn:{},operateType:{},userId:{}", orderSn, operateType, userId);
        cmsOrderFacade.cancelOrder(orderSn, operateType, userId);
        return Result.success();
    }

    /**
     * 获取CMS页面展示的订单状态
     *
     * @return
     */
    @Override
    public Result<List<StatusVO>> getSubOrderStatusList() {
        return Result.success(cmsOrderFacade.getSubOrderStatusList());
    }

    /**
     * 获取订单状态枚举值
     *
     * @return
     */
    @Override
    public Result<List<StatusVO>> getOrderStatusList() {
        List<StatusVO> orderStatusList = cmsOrderFacade.getOrderStatusList();
        return Result.success(orderStatusList);
    }

    /**
     * 订单类型枚举值集合
     *
     * @return
     */
    @Override
    public Result<List<OrderTypeVO>> getOrderTypeList() {
        return Result.success(cmsOperationFacade.getOrderTypeList());
    }

    /**
     * 获取发票状态枚举值
     *
     * @return
     */
    @Override
    public Result<List<StatusVO>> getOrderInvoiceStatusList() {
        List<StatusVO> orderInvoiceStatusList = cmsOrderFacade.getOrderInvoiceStatusList();
        return Result.success(orderInvoiceStatusList);
    }

    /**
     * 更新订单收货地址
     *
     * @return
     */
    @Override
    public Result<Boolean> updateAddress(@RequestBody @Valid OrderAddressVO orderAddressVO) {
        if (StringUtils.isEmpty(orderAddressVO.getReceiverName())) {
            throw new ParamValiateException("收货人姓名不能为空!");
        }
        if (StringUtils.isEmpty(orderAddressVO.getPhone())) {
            throw new ParamValiateException("手机号码不能为空!");
        }
        if (!PhoneUtil.isMobile(orderAddressVO.getPhone())) {
            throw new ParamValiateException("手机号码格式错误!");
        }
        if (StringUtils.isEmpty(orderAddressVO.getProvince(), orderAddressVO.getCity(), orderAddressVO.getCounty())) {
            throw new ParamValiateException("请选择对应的省市区!");
        }
        if (null == orderAddressVO.getCityId()) {
            throw new ParamValiateException("cityId不能为空!");
        }
        if (StringUtils.isEmpty(orderAddressVO.getOrderSn())) {
            throw new ParamValiateException("修改订单地址，订单编号不能为空!");
        }
        return Result.success(orderReceiverService.updateByOrderSnAndSyncToMongo(orderAddressVO));
    }

    /**
     * CMS手动审核订单
     * <p/>看cms注释是个后门接口。。。目前前端未使用
     *
     * @return
     */
    @Override
    @Deprecated
    public Result<String> autoCheck(String orderSn) {
        orderService.autoCheck(orderSn, UserUtil.getUserId());
        return Result.success("审核成功");
    }

    /**
     * CMS手动取消订单
     *
     * @return
     */
    @Override
    public Result<String> autoCancel(String orderSn) {
        orderService.autoCancel(orderSn, UserUtil.getUserId());
        return Result.success("取消成功");
    }

    /**
     * 获取健康辅助方信息
     *
     * @return
     */
    @Override
    public Result<List<ContainHealthOrderVO>> getByHealthId(Long healthId) {
        List<ContainHealthOrderVO> resultList = cmsOrderFacade.getByHealthId(healthId);
        return Result.success(resultList);
    }

    @GetMapping("/getSkuPrescriptionByPrescriptionSnList")
    public List<SkuPrescriptionDTO> getSkuPrescriptionByPrescriptionSnList(@RequestParam("prescriptionSnList") List<String> prescriptionSnList) {
        return prescriptionService.getSkuPrescriptionByPrescriptionSnList(prescriptionSnList);
    }

    /**
     * 运营后台发票列表
     *
     * @return
     */
    @Override
    public Result<PageResult<CmsOrderInvoiceBaseInfoVO>> pageSearchInvoiceOrders(@RequestBody @Valid OrderInvoiceSearchRequest request) {
        PageResult<CmsOrderInvoiceBaseInfoVO> result = cmsOrderFacade.pageSearchInvoiceOrders(request);
        return Result.success(result);
    }

    @Override
    public Result<List<CmsOrderInvoiceBaseInfoVO>> listSearchInvoiceOrders(@RequestBody @Valid OrderInvoiceSearchRequest request) {
        List<CmsOrderInvoiceBaseInfoVO> result = cmsOrderFacade.listSearchInvoiceOrders(request);
        return Result.success(result);
    }

    /**
     * 获取医保支付明细
     */
    @Override
    public Result<List<PaymentHisPayDetailResponse>> getPaymentHisPayDetail(@RequestParam("orderSn") String orderSn) {
        return Result.success(orderService.getPaymentHisPayDetail(orderSn));
    }

    /* 以下接口供应商四期上线后进行废弃删除  ------ start-----------------*/

    @Override
    @Deprecated
    public Result<PageResult<CmsOrderBaseInfoVO>> searchOrders(@RequestBody @Valid OrderSearchRequest orderSearchRequest) {
        return Result.success();
    }

    @Override
    @Deprecated
    public Result<List<CmsOrderBaseInfoVO>> searchAllOrders(@RequestBody @Valid OrderSearchRequest orderSearchRequest) {
        return Result.success();
    }

    @Override
    @Deprecated
    public Result<CmsOrderDetailInfoVO> orderDetailSearch(@ApiParam("订单号") @NotBlank(message = "订单编号不能为空") @RequestParam("orderSn") String orderSn, @ApiParam("是否为老订单,1-是,0-否") @RequestParam("oldOrderFlag") Integer oldOrderFlag) {
        return Result.success();
    }

    @Override
    @Deprecated
    public Result<OrderDTO> getPostsaleOrderInfo(@RequestParam("orderSn") String orderSn) {
        return Result.success();
    }
    /* ------------------- end -----------------*/
}
