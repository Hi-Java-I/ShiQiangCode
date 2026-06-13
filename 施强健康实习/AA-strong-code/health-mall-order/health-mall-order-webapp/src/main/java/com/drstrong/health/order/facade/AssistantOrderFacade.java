package com.drstrong.health.order.facade;

import com.drstrong.health.order.model.response.order.AssistantOrderInfoResponse;

import java.util.List;
import java.util.Set;

/**
 * 提供给销售端调用的远程接口
 *
 * @author liuqiuyi
 * @date 2022/8/23 15:22
 */
public interface AssistantOrderFacade {

	/**
	 * 根据处方编号查询销售端订单基本信息
	 *
	 * @return 订单基本信息
	 * @author liuqiuyi
	 * @date 2022/8/23 15:23
	 */
	@Deprecated
	List<AssistantOrderInfoResponse> listByBusinessIds(Set<Long> businessIds);

	List<AssistantOrderInfoResponse> listByBusinessSnList(Set<String> businessSnList);

	/**
	 * 根据订单 id 获取订单信息
	 *
	 * @param orderId 订单 id
	 * @return 订单基本信息
	 * @author liuqiuyi
	 * @date 2022/8/25 10:20
	 */
	AssistantOrderInfoResponse getOrderInfoByOrderId(Long orderId);

	/**
	 * 根据订单 id 获取订单信息
	 * <p/>一些老业务中需要使用订单id查询，新业务建议使用 orderSn
	 *
	 * @author liuqiuyi
	 * @date 2024/4/9 10:10
	 */
	List<AssistantOrderInfoResponse> listOrderInfoByOrderIds(Set<Long> orderIds);
}
