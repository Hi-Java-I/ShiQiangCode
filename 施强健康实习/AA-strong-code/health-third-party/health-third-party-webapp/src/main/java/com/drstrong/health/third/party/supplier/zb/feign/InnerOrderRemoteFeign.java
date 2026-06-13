package com.drstrong.health.third.party.supplier.zb.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.third.party.config.RouteFeignHeaderConfig;
import com.drstrong.health.third.party.model.deposit.OrderFeedbackSingleResult;
import com.drstrong.health.third.party.model.deposit.ZbFeedBackDetailVo;
import com.drstrong.health.third.party.model.deposit.ZbLogisticsCallBackVo;
import com.drstrong.health.third.party.model.deposit.ZbReturnConfirmation;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.third.party.route.parse.annotation.Route;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * huangpeng
 * 2023/6/15 10:27
 */
@FeignClient(name = ServiceNameConstants.B2C, url = "${feign.url.b2c}", configuration = RouteFeignHeaderConfig.class)
public interface InnerOrderRemoteFeign {

    @Route(callbackType = RouteConstant.CALLBACK_TYPE_CANCEL_ORDER_DETAIL)
    @ApiOperation("GSP取消订单回调")
    @PostMapping("inner/cms/orders/zb/returnConfirmation")
    OrderFeedbackSingleResult returnConfirmation(@RequestBody RouteCallbackRequest routeCallbackRequest);

    @ApiOperation("GSP物流更新的回调")
    @PostMapping("/gsp/logistics/change/company")
    void logisticsCallBack(ZbLogisticsCallBackVo zbLogisticsCallBackVo);
}
