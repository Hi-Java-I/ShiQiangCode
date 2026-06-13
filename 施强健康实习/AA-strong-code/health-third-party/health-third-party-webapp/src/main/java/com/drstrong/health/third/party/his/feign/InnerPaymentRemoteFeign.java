package com.drstrong.health.third.party.his.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.payment.model.request.inner.QueryTradeInfoRequest;
import com.drstrong.health.payment.model.response.inner.CommonResponse;
import com.drstrong.health.payment.model.response.inner.PayQueryResultBO;
import com.drstrong.health.payment.model.response.inner.QueryByTradeSnBO;
import com.drstrong.health.third.party.config.RouteFeignHeaderConfig;
import com.drstrong.health.third.party.model.his.request.OrderRefundConfirmRequest;
import com.drstrong.health.third.party.model.his.request.RechargeSettleRequest;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.third.party.route.parse.annotation.Route;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * mall-payment 服务的 feign 接口,第一期为了兼容蓝绿发布测试
 *
 * @author liuqiuyi
 * @date 2023/2/16 17:41
 */
//@FeignClient(name = ServiceNameConstants.HEALTH_NEW_PAYMENT, url = "${mall.payment.gateway.url}", configuration = RouteFeignHeaderConfig.class)
@FeignClient(name = ServiceNameConstants.HEALTH_NEW_PAYMENT)
public interface InnerPaymentRemoteFeign {

//	@Route(callbackType = RouteConstant.CALLBACK_TYPE_HIS_PAY_QUERY_BY_TRADESN)
	@PostMapping("/inner/payment/query/trade_sn")
	Result<QueryByTradeSnBO> queryByTradeSn(@RequestBody RouteCallbackRequest<String> routeCallbackRequest);

	@ApiOperation("根据条件查询交易信息")
//	@Route(callbackType = RouteConstant.CALLBACK_TYPE_HIS_PAY_QUERY_TRADE_INFO)
	@PostMapping("/inner/payment/list/trade_info")
	Result<List<QueryByTradeSnBO>> queryTradeInfo(@RequestBody RouteCallbackRequest<QueryTradeInfoRequest> routeCallbackRequest);

//	@Route(callbackType = RouteConstant.CALLBACK_TYPE_HIS_PAY_QUERY_PAY_RESULT)
	@PostMapping({"/inner/payment/pay-query"})
	CommonResponse<PayQueryResultBO> payQuery(@RequestBody RouteCallbackRequest<String> routeCallbackRequest);

	@ApiOperation("移动医保支付,HIS方的支付回调")
//	@Route(callbackType = RouteConstant.CALLBACK_TYPE_HIS_PAY_RECHARGESETTLE)
	@PostMapping("/inner/payment/his-callback/pay")
	Result<Void> hisPayCallback(@RequestBody RouteCallbackRequest<RechargeSettleRequest> routeCallbackRequest);

	@ApiOperation("移动医保支付,HIS方的退款回调")
//	@Route(callbackType = RouteConstant.CALLBACK_TYPE_HIS_REFUND)
	@PostMapping("/inner/payment/his-callback/refund")
	Result<Void> hisRefundCallback(@RequestBody RouteCallbackRequest<OrderRefundConfirmRequest> routeCallbackRequest);
}
