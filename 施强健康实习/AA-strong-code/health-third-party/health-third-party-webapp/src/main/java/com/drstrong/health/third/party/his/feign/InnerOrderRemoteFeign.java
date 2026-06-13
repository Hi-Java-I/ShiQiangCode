package com.drstrong.health.third.party.his.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.request.order.QueryOrderExtendRequest;
import com.drstrong.health.order.model.response.order.OrderExtendResponse;
import com.drstrong.health.third.party.config.RouteFeignHeaderConfig;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.third.party.route.parse.annotation.Route;
import com.drstrong.health.third.party.supplier.zb.model.bo.LogisticsZbCallBackBO;
import com.drstrong.health.ware.model.result.ResultVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * mall-order 服务的 feign 接口,第一期为了兼容蓝绿发布测试
 *
 * @author liuqiuyi
 * @date 2023/2/16 17:41
 */
//@FeignClient(name = ServiceNameConstants.ORDER, url = "${mall.order.gateway.url}", configuration = RouteFeignHeaderConfig.class)
@FeignClient(name = ServiceNameConstants.ORDER)
public interface InnerOrderRemoteFeign {

//	@Route(callbackType = RouteConstant.CALLBACK_TYPE_HIS_PAY_QUERY_ORDER_EXTEND)
	@PostMapping({"/inner/order/public/query/order/extend/blue-green"})
	Result<OrderExtendResponse> blueGreenQueryOrderExtend(@RequestBody RouteCallbackRequest<QueryOrderExtendRequest> callbackRequest);

	/**
	 * GSP回调更新物流信息
	 */
	@PostMapping("/inner/cms/orders/gsp/logistcsCallBack")
	ResultVO<Void> callBack(@RequestBody LogisticsZbCallBackBO logisticsZbCallBackBO);


}
