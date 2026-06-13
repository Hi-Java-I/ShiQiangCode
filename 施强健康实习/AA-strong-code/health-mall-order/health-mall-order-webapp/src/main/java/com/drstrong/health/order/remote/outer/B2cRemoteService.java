package com.drstrong.health.order.remote.outer;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.BdShippingInfoParamVO;
import com.drstrong.health.common.vo.ShippingInfoResponseVO;
import com.drstrong.health.order.model.old.*;
import com.drstrong.health.order.model.old.order.ChineseOrderLiteVO;
import com.drstrong.health.order.model.old.order.PaymentByOthersDetailInfoVO;
import com.drstrong.health.order.model.old.order.SpliteOrderInfoVO;
import com.drstrong.health.order.model.old.prescription.MallPrescriptionDTO;
import com.drstrong.health.order.model.request.OrderSearchRequest;
import com.drstrong.health.order.model.request.cart.UpdateB2cPrecisionAndCartRequest;
import com.drstrong.health.order.model.request.invoice.InvoiceBuildRequest;
import com.drstrong.health.order.model.request.invoice.InvoiceRequest;
import com.drstrong.health.order.model.request.invoice.MaycurInvoiceCallBackRequest;
import com.drstrong.health.order.model.response.invoice.InvoiceBuildResponse;
import com.drstrong.health.order.model.response.invoice.MaycurCallbackResponse;
import com.drstrong.health.order.model.response.order.RecommDetailResponse;
import com.drstrong.health.order.model.vo.*;
import com.drstrong.health.user.vo.ShippingInfoVO;
import com.naiterui.ehp.bp.bo.b2c.ShippingInfoBO;
import com.naiterui.ehp.bp.bo.b2c.mall.B2cCartVO;
import com.naiterui.ehp.bp.bo.b2c.mall.OrderNumVO;
import com.naiterui.ehp.bp.bo.payment.NotifyBusinessPayBO;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @ClassName: AddressRemoteService
 * @Author:fant
 * @Description: b2c提供的
 * @Date:Create in 9:44 2021/12/15
 * @version: v1.0
 */
@FeignClient(name = "${feign.b2c.service.name}")
public interface B2cRemoteService {

	@GetMapping("/echo.jsp")
	String echo();

	/**
	 * 获取收货地址信息
	 * @param userId
	 * @param shippingInfoId
	 * @return
	 */
	@GetMapping("inner/address/get")
	ShippingInfoBO getAddress(@RequestParam("userId") Long userId, @RequestParam("shippingInfoId") Long shippingInfoId);

	/**
	 * 获取该患者的所有收货地址
	 * @param ucPatientId
	 * @return
	 */
	@GetMapping("inner/address/getMyAddress")
	Result<List<ShippingInfoBO>> getMyAddressOrderByChangeAt(@RequestParam Long ucPatientId);

	/**
	 * 获取中 西药购物车信息
	 *
	 * @param userId 用户 id
	 * @return 购物车信息
	 * @author liuqiuyi
	 * @date 2021/12/29 10:28
	 */
	@GetMapping("inner/cart/list")
	B2cCartVO cartList(@RequestParam("userId") Long userId);

	/**
	 * 计算购物车选中处方总金额
	 *
	 * @param itemIdsStr 购物车id ,拼接
	 * @return 金额
	 * @author liuqiuyi
	 * @date 2021/12/31 09:29
	 */
	@GetMapping("inner/cart/calculate")
	BigDecimal calCartAmount(@RequestParam("itemIdsStr") String itemIdsStr);

	/**
	 * 批量删除健康辅助方
	 *
	 * @param ids    健康辅助方 id
	 * @param userId 用户 id
	 * @author liuqiuyi
	 * @date 2022/1/5 11:44
	 */
	@GetMapping("inner/cart/batch-remove")
	void batchDelHealth(@RequestParam("ids") List<Long> ids, @RequestParam("userId") Long userId);

	/**
	 * 批量标记健康辅助方为购买状态
	 *
	 * @param ids    健康辅助方 id
	 * @param userId 用户 id
	 * @author liuqiuyi
	 * @date 2022/1/5 11:44
	 */
	@GetMapping("inner/cart/batch-buy")
	void batchBuyHealth(@RequestParam("ids") List<Long> ids, @RequestParam("userId") Long userId);

	/**
	 * 健康辅助方待支付改为支付
	 *
	 * @param ids    健康辅助方 id
	 * @param userId 用户 id
	 * @author liuqiuyi
	 * @date 2022/1/5 11:44
	 */
	@GetMapping("inner/cart/pay-buy")
	void batchPayBuyHealth(@RequestParam("ids") List<Long> ids, @RequestParam("userId") Long userId);

	/**
	 * 恢复健康辅助方
	 *
	 * @param userId           用户 id
	 * @param prescriptionIds  辅助方 id
	 * @param prescriptionType 处方类型 1-西药 2-中药 3-辅助方
	 * @author liuqiuyi
	 * @date 2022/1/5 14:36
	 */
	@GetMapping("inner/cart/recovery")
	void recovery(@RequestParam("userId") Long userId, @RequestParam("prescriptionIds") Set<Long> prescriptionIds, @RequestParam("prescriptionType") Integer prescriptionType);



	/**
	 * 获取当前人待付款、待发货订单数量
	 *
	 * @param userId           用户 id
	 * @author fant
	 * @date 2022/1/5 14:36
	 */
	@GetMapping("inner/order/num")
	OrderNumVO getOrderNum(@RequestParam("userId") Long userId);





	@ApiOperation(value = "远程结算接口")
	@GetMapping("inner/order/settle")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "userId", value = "患者用户中心", paramType = "query", dataType = "long"),
			@ApiImplicitParam(name = "shippingInfoId", value = "收货地址ID(不传返回默认地址)", paramType = "query", dataType = "long"),
			@ApiImplicitParam(name = "cartItemIdStr", value = "购物车id 多个用逗号分隔", paramType = "query", dataType = "String"),
	})
	Result<SettlementHealthPharmacyVO> settle(@RequestParam("userId") Long userId, @RequestParam("shippingInfoId") Long shippingInfoId, @RequestParam("cartItemIdStr") String cartItemIdStr);




	@ApiOperation(value = "远程下单接口")
	@PostMapping("inner/order/create")
	Result<MallPlaceOrderVO> create(@RequestBody MergeOrderParamVO param);


	@GetMapping("inner/order/cancel")
	@ApiOperation(value = "取消订单远程接口")
	Result cancel(@RequestParam("orderId") Long orderId, @RequestParam("userId") Long userId);


	@GetMapping("inner/order/pay/{orderId}")
	@ApiOperation(value = "支付远程接口")
	UnifiedOrderResultVO payOrder(@PathVariable("orderId") Long orderId,
								  HttpServletRequest request);






	@PostMapping("inner/order/list")
	@ApiOperation(value = "订单列表远程接口")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "ucUserId", value = "患者用户中心id", paramType = "query", dataType = "long"),
			@ApiImplicitParam(name = "status", value = "订单状态(0:全部,1:待付款, 2:待发货, 3:待收货, 4:已完成)", paramType = "query", dataType = "int"),
			@ApiImplicitParam(name = "type", value = "订单类型 1-西药+辅助方 2-中药", paramType = "query", dataType = "int")
	})
	List<ChineseOrderLiteVO> orderList(@RequestParam("ucUserId") Long ucUserId, @RequestParam(value = "status") Integer status, @RequestParam("type") Integer type);



	@ApiOperation(value = "订单查看详情远程接", notes = "订单详情(未发货时承运人为空、未支付时支付信息为空、不开发票时发票信息为空)")
	@GetMapping("inner/order/detail")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "type", value = "类型( 0 我的订单进入 1支付后进入)", paramType = "query", dataType = "int")
	})
    SpliteOrderInfoVO getOrderDetail(@RequestParam("ucUserId") Long ucUserId,@RequestParam("orderId") Long orderId, @RequestParam("type") Integer type);

	@ApiOperation(value = "订单查看详情远程接口 【商城二期】", notes = "订单详情(未发货时承运人为空、未支付时支付信息为空、不开发票时发票信息为空)")
	@GetMapping("inner/order/detailByOrderSn")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "type", value = "类型( 0 我的订单进入 1支付后进入)", paramType = "query", dataType = "int")
	})
	SpliteOrderInfoVO getOrderDetailByOrderSn(@RequestParam("ucUserId") Long ucUserId, @RequestParam("orderSn") String orderSn, @RequestParam("type") Integer type);


	@ApiOperation(value = "订单查看详情远程接口 【商城二期】", notes = "订单详情(未发货时承运人为空、未支付时支付信息为空、不开发票时发票信息为空)")
	@GetMapping("inner/order/detail-sn")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "type", value = "类型( 0 我的订单进入 1支付后进入)", paramType = "query", dataType = "int")
	})
	Result<SpliteOrderInfoVO> getOrderDetailBySn(@RequestParam("ucUserId") Long ucUserId, @RequestParam("orderSn") String orderSn, @RequestParam("type") Integer type);


	@ApiOperation(value = "根据订单获取待付款订单商品信息")
	@GetMapping("inner/order/pending/detail")
	ChineseOrderLiteVO getPendingOrderById(@RequestParam("orderId") Long orderId);


	@ApiOperation(value = "他人代付商品详情 ", notes = "订单详情(未发货时承运人为空、未支付时支付信息为空、不开发票时发票信息为空)")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "orderId", value = "订单id", paramType = "query", dataType = "long")
	})
	@GetMapping("inner/order/payment-by-others/detail/{orderId}")
	PaymentByOthersDetailInfoVO paymentByOthersDetail(@PathVariable("orderId") Long orderId);


	@ApiOperation(value = "支付回调")
	@PostMapping("inner/order/notify")
	Result notifyPostPay(@RequestBody NotifyBusinessPayBO request);


	@ApiOperation(value = "患者删除订单")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "orderSn", value = "订单id", paramType = "query", dataType = "String")
	})
	@GetMapping("inner/order/remove")
	Result removeOrder(@RequestParam("orderSn") String orderSn);

	@ApiOperation(value = "患者删除订单")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "orderSn", value = "订单id", paramType = "query", dataType = "String")
	})
	@GetMapping("inner/order/removeOrderByUserId")
	Result removeOrderByUserId(@RequestParam("orderSn") String orderSn, @RequestParam("ucUserId") Long ucUserId);

	@GetMapping("inner/order/logistics")
	@ApiOperation(value = "b2c 获取物流信息")
	Result<OrderLogisticsVO> getOrderLogistics(@RequestParam("orderSn")  String orderSn);

	@GetMapping("inner/order/free-shipping-price")
	@ApiOperation(value = "获取全场包邮金额")
	Integer getTotalOrderShippingPrice();


	@ApiOperation("cms-中药订单 页面查询订单信息(分页)")
	@PostMapping("/inner/order/cms/search/page")
	Result<Page<CmsOrderBaseInfoVO>> pageSearchOrders(@RequestBody OrderSearchRequest orderSearchRequest);

	@ApiOperation("cms-中药订单 页面查询订单信息(不分页,用于导出)")
	@PostMapping("/inner/order/cms/search")
	Result<List<CmsOrderBaseInfoVO>> listSearchOrders(@RequestBody OrderSearchRequest orderSearchRequest);

	@ApiOperation("cms-中药订单 查询订单详情")
	@GetMapping("/inner/order/cms/detail/orderSn")
	Result<CmsOrderDetailInfoVO> orderDetailSearch(@RequestParam("orderSn") String orderSn);

	@ApiOperation(value = "根据购物车id获取待付款西药处方、辅助方信息")
	@PostMapping("inner/order/cart/getPrescription")
	List<MallPrescriptionDTO> getMallPrescriptionByCartId(@RequestBody Set<Long> cartIds);


	@ApiOperation(value = "更新处方辅助方信息及购物车信息")
	@PostMapping("/cart/updatePrecisionAndCart")
	void updatePrecisionAndCart(@RequestBody UpdateB2cPrecisionAndCartRequest request);

	/**
	 * 每刻根据订单号西药、商品的申请开票信息
	 * @param orderSn
	 * @return
	 */
	@GetMapping("inner/order/mall/invoice/getMeiKeInvoiceInfo")
	@ApiOperation(value = "每刻根据订单号西药、商品的申请开票信息")
	Result<InvoiceBuildResponse> getMeiKeInvoiceInfo(@RequestParam("orderSn") String orderSn);

	/**
	 * 每刻申请开票信息保存及申请开票
	 * @param invoiceBuildRequest
	 * @return
	 */
	@PostMapping("inner/order/mall/invoice/buildMeiKeInvoice")
	@ApiOperation(value = "每刻申请开票信息保存及申请开票")
	Result<Void> buildMeiKeInvoice(@Valid @RequestBody InvoiceBuildRequest invoiceBuildRequest);


	@GetMapping("inner/order/mall/invoice/getInvoiceUrl")
	@ApiOperation(value = "根据订单号获得开票url地址")
	Result<String> getInvoiceUrl(@RequestParam("orderSn") String orderSn);

	@GetMapping("inner/order/mall/invoice/getInvoiceQueryUrl")
	@ApiOperation(value = "根据订单号获得查看发票url地址")
	Result<String> getInvoiceQueryUrl(@RequestParam("orderSn") String orderSn);

	@GetMapping("inner/order/mall/invoice/refundInvoice")
	@ApiOperation(value = "根据订单号获得开票url地址")
	Result<Void> refundInvoice(@RequestParam("orderSn") String orderSn);

	@GetMapping("inner/order/mall/invoice/checkBeforeRefundInvoice")
	@ApiOperation(value = "开红票前校验")
	Result<String> checkBeforeRefundInvoice(@RequestParam("orderSn") String orderSn);

	@GetMapping("inner/order/mall/invoice/button")
	@ApiOperation(value = "发票按钮显示")
	Result<InvoiceButtonVO> button(@RequestParam("orderSn") String orderSn);

	@GetMapping("inner/order/mall/invoice/sendNuoNuo")
	@ApiOperation(value = "b2c发送发票信息到诺诺")
	Result<String> sendNuoNuo(@RequestBody InvoiceRequest request);

	@GetMapping("inner/order/mall/invoice/getAppToken")
	@ApiOperation(value = "b2c获取token")
	Result<String> getAppToken(@RequestParam("agencyId")  Integer agencyId);

	@PostMapping("inner/cms/postsale/invalidRecomCancelRefund")
	@ApiOperation(value = "取消B2C处方 生成售后单")
	ResponseVO<Void> invalidRecomCancelRefund(@RequestParam("parentOrderSn")String parentOrderSn, @RequestParam("operator")String operator);

	@ApiOperation(value = "根据 orderSn 查询订单信息")
	@GetMapping("inner/order/query/order")
	Result<OrderVO> queryOrderBySn(@RequestParam("orderSn") String orderSn);

	@ApiOperation(value = "修改订单收货地址")
	@PostMapping("inner/order/update/address")
	Result<Object> updateOrderAddress(@RequestBody OrderAddressVO orderAddressVO);

	@ApiOperation(value = "查询b2c中西药订单详情(对接医保需要)")
	@PostMapping("/inner/order/western/recomm/detail")
	Result<List<RecommDetailResponse>> queryWesternRecommDetail(@RequestBody Set<String> orderSnList);

	@ApiOperation(value = "每刻申请开票回调b2c")
	@PostMapping("/inner/order/maycur/invoice/callback")
	Result<MaycurCallbackResponse> maycurInvoiceCallbackToB2c(@RequestBody MaycurInvoiceCallBackRequest request);

	/**
	 * 重新申请提交发票
	 * @param orderSn
	 * @return
	 */
	@GetMapping("inner/order/maycur/invoice/reApplyMaycurInvoice")
	@ApiOperation(value = "重新申请提交发票")
	Result<Void> reApplyMaycurInvoice(@RequestParam("orderSn") String orderSn);


	/**
	 * 根据时间、状态查询发票订单号
	 * @param status
	 * @param dateTime
	 * @return
	 */
	@GetMapping(value = "inner/order/invoice/queryInvoiceOrderSn", produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiOperation(value = "根据时间、状态查询发票订单号")
	Result<Set<String>> getInvoiceOrderSn(@RequestParam("status") Integer status, @RequestParam("dateTime") String dateTime);

	@ApiOperation(value = "查询BD添加的地址信息")
	@GetMapping("inner/address/getFromBD")
	Result<ShippingInfoBO> getAddressFromBD(@RequestParam("userId") Long userId);

	@ApiOperation(value = "陪诊保存患者地址")
	@PostMapping("/inner/address/saveShippingInfo")
	ResponseVO<ShippingInfoVO> saveShippingInfo(BdShippingInfoParamVO newAddress);

	@ApiOperation(value = "批量获取患者的所有地址")
	@PostMapping("/inner/address/getPatientAddressMap")
	Result<Map<Long, List<ShippingInfoVO>>> getPatientAddressMap(@RequestBody List<Long> ucPatientIdList);

	/**
	 * 获取合作医院收货地址
	 *
	 * @param ucPatientId 缓存ucId
	 * @param hospitalId  医院id
	 * @param type        医院ID类型  1-合作医院id 2-实体医院id（dr_hospital表的id）
	 * @return
	 */
	@ApiOperation(value = "获取合作医院收货地址")
	@GetMapping("/inner/address/getHospitalAddress")
	Result<ShippingInfoBO> getHospitalAddress(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("hospitalId") Long hospitalId, @RequestParam("type") Integer type);

	//通过orderReceiverDO的shippingInfoId去远程查询p_shipping_info表里对应的add_source字段，通过该字段去判断是否是合作医院下单（添加地址来源 0患者 1BD 2合作医院）
	@ApiOperation(value = "通过orderReceiverDO的shippingInfoId去远程查询p_shipping_info表里对应的add_source字段，通过该字段去判断是否是合作医院下单")
	@GetMapping("/inner/address/getShippingInfoResponseVO")
	Result<ShippingInfoResponseVO> getShippingInfoResponseVO(@RequestParam("shippingInfoId") Long shippingInfoId);

}
