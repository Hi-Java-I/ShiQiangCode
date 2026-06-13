package com.drstrong.health.order.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.order.model.old.OldCartItem;
import com.drstrong.health.order.model.old.UserVO;
import com.drstrong.health.order.model.vo.OrderAuditControlVO;
import com.drstrong.health.order.model.vo.OrderReviewVO;
import com.drstrong.health.ware.model.result.ResultVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * b2c 远程接口
 *
 * @author lsx
 * @date 2022/10/12 15:24
 */
@FeignClient(name = ServiceNameConstants.B2C)
public interface IB2cFeignClient {

	@PostMapping("inner/cms/orders/audit/control")
	ResultVO<Void> auditControl(@RequestBody OrderAuditControlVO orderAuditControlVO);

	@PostMapping("inner/cms/orders/order/review")
	ResultVO<Void> reviewOrder(@RequestBody OrderReviewVO orderReviewVO);

	@GetMapping("inner/cms/orders/order/agencyName")
	ResultVO<String> getAgencyName(@RequestParam("agencyId") Integer agencyId);

	@GetMapping("/inner/cms/orders/old/cart/query")
	ResultVO<List<OldCartItem>> queryOldCartItem(@RequestParam("recomType") Integer recomType, @RequestParam("pageIndex") Integer pageIndex);
}
