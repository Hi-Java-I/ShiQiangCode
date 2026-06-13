package com.drstrong.health.order.remote.api.order;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.request.OrderInfoByRecomIdReq;
import com.drstrong.health.order.model.response.order.AssistantOrderInfoResponse;
import com.drstrong.health.order.model.vo.OrderStatusVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;
import java.util.Set;

/**
 * 提供给销售端调用的远程接口
 *
 * @author liuqiuyi
 * @date 2022/8/23 15:05
 */
@FeignClient(value = "health-mall-order", path = "/inner/order/assistant/order")
public interface Order2AssistantRemoteApi {

	@ApiOperation("销售端查询订单信息")
	@PostMapping("/list/orderSn")
	Result<List<AssistantOrderInfoResponse>> listByBusinessIds(@RequestBody @NotNull(message = "入参不能为空") @Size(max = 200, message = "入参大小不能超过 200") Set<Long> businessIds);

	@ApiOperation("销售端查询订单信息")
	@PostMapping("/list/orderSn-recommendSn")
	Result<List<AssistantOrderInfoResponse>> listByBusinessSnList(@RequestBody Set<String> businessSnList);

	@ApiOperation("根据 id 获取订单信息,之前的老接口中需要进行转换")
	@GetMapping("/get/id")
	Result<AssistantOrderInfoResponse> getOrderInfoByOrderId(@RequestParam("orderId") @NotNull(message = "入参不能为空") Long orderId);

	@ApiOperation("根据 id 获取订单信息,之前的老接口中需要进行转换")
	@PostMapping("/list/ids")
	Result<List<AssistantOrderInfoResponse>> listOrderInfoByOrderIds(@RequestBody Set<Long> orderIds);

	@ApiOperation("getOrderInfoByRecomId")
	@GetMapping("/getOrderInfoByRecomId")
	Result<List<OrderStatusVO>> getOrderInfoByRecomId(@RequestParam("recomIds") Set<Long> recomIds, @RequestParam(value = "bussinessType", required = false) Integer bussinessType);

	@PostMapping("/getOrderInfoByRecomIdList")
	Result<List<OrderStatusVO>> getOrderInfoByRecomIdList(@RequestBody OrderInfoByRecomIdReq orderInfoByRecomIdReq);

	@PostMapping("/listOrderInfoByRecomSn")
	Result<List<OrderStatusVO>> listOrderInfoByRecomSn(@RequestBody Set<String> recomSnList);

	@ApiOperation("根据处方编号集合+订单类型获取订单状态")
	@GetMapping("/getOrderInfoByRecomIdAndBussType")
	Result<List<OrderStatusVO>> getOrderInfoByRecomIdAndBussType(@RequestParam("recomSns") List<String> recomSns, @RequestParam(value = "bussinessType", required = false) List<Integer> bussinessTypeList);

}
