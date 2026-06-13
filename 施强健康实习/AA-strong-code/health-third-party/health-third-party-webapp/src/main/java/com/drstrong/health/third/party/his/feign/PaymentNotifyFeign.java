package com.drstrong.health.third.party.his.feign;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.his.request.OrderRefundConfirmRequest;
import com.drstrong.health.third.party.model.his.request.RechargeSettleRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 支付服务的回调 feign 接口
 *
 * @author liuqiuyi
 * @date 2023/2/16 17:41
 */
@FeignClient(name = "health-mall-payment", path = "/payment")
public interface PaymentNotifyFeign {
	/**
	 * 移动医保支付,HIS方的支付回调
	 *
	 * @author liuqiuyi
	 * @date 2023/2/16 17:42
	 */
	@PostMapping("/his-callback/pay")
	Result<Void> hisPayCallback(@RequestBody RechargeSettleRequest rechargeSettleRequest);

	/**
	 * 移动医保支付,HIS方的退款回调
	 *
	 * @author liuqiuyi
	 * @date 2023/2/17 14:03
	 */
	@PostMapping("/his-callback/refund")
	Result<Void> hisRefundCallback(@RequestBody OrderRefundConfirmRequest orderRefundConfirmRequest);
}
