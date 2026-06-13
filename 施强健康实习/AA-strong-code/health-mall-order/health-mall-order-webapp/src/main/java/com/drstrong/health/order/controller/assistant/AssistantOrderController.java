package com.drstrong.health.order.controller.assistant;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.facade.AssistantOrderFacade;
import com.drstrong.health.order.model.request.OrderInfoByRecomIdReq;
import com.drstrong.health.order.model.response.order.AssistantOrderInfoResponse;
import com.drstrong.health.order.model.vo.OrderStatusVO;
import com.drstrong.health.order.remote.api.order.Order2AssistantRemoteApi;
import com.drstrong.health.order.service.IOrderService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;
import java.util.Set;

/**
 * 提供给销售端调用的远程接口
 *
 * @author liuqiuyi
 * @date 2022/8/23 14:51
 */
@Api(tags = {"v1.0", "assistant"}, value = "销售端调用")
@Slf4j
@Validated
@RestController
@RequestMapping("/inner/order/assistant/order")
public class AssistantOrderController implements Order2AssistantRemoteApi {

	@Resource
	AssistantOrderFacade assistantOrderFacade;

	@Resource
	IOrderService orderService;


	@Override
	public Result<List<AssistantOrderInfoResponse>> listByBusinessIds(@NotNull(message = "入参不能为空") @Size(max = 200, message = "入参大小不能超过 200") Set<Long> businessIds) {
		return Result.success(assistantOrderFacade.listByBusinessIds(businessIds));
	}

	@Override
	public Result<List<AssistantOrderInfoResponse>> listByBusinessSnList(Set<String> businessSnList) {
		return Result.success(assistantOrderFacade.listByBusinessSnList(businessSnList));
	}

	@Override
	public Result<AssistantOrderInfoResponse> getOrderInfoByOrderId(@NotNull(message = "入参不能为空") Long orderId) {
		return Result.success(assistantOrderFacade.getOrderInfoByOrderId(orderId));
	}

	@Override
	public Result<List<AssistantOrderInfoResponse>> listOrderInfoByOrderIds(Set<Long> orderIds) {
		return Result.success(assistantOrderFacade.listOrderInfoByOrderIds(orderIds));
	}

	/**
	 * 根据处方ID获取订单状态信息
	 * 废弃,使用下面的
	 * @param recomIds
	 * @return
	 */
	@Deprecated
	@Override
	public Result<List<OrderStatusVO>> getOrderInfoByRecomId(Set<Long> recomIds, Integer bussinessType) {
		return Result.success(orderService.getOrderInfoByRecomId(recomIds, bussinessType));
	}

	@Override
	public Result<List<OrderStatusVO>> getOrderInfoByRecomIdList(OrderInfoByRecomIdReq orderInfoByRecomIdReq) {
		return Result.success(orderService.getOrderInfoByRecomIdList(orderInfoByRecomIdReq));
	}

	@Override
	public Result<List<OrderStatusVO>> listOrderInfoByRecomSn(Set<String> recomSnList) {
		return Result.success(orderService.listOrderInfoByRecomSn(recomSnList));
	}

	@Override
	public Result<List<OrderStatusVO>> getOrderInfoByRecomIdAndBussType(List<String> recomSns, List<Integer> bussinessTypeList) {
		return Result.success(orderService.getOrderInfoByRecomIdAndBussType(recomSns, bussinessTypeList));
	}
}
