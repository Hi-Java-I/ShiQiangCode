package com.drstrong.health.order.mq;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.order.config.MqTopicConfig;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.model.dto.OrderStatusDTO;
import com.drstrong.health.order.model.dto.SubOrdersAndItemsCombineDTO;
import com.drstrong.health.order.model.entity.OrderCombineDO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.mq.model.event.OrderOperateEvent;
import com.drstrong.health.order.service.IOrderService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static java.util.stream.Collectors.toMap;

/**
 * 订单操作 MQ 记录
 *
 * @author liuqiuyi
 * @date 2022/1/4 15:55
 */
@Slf4j
@Service
public class OrderOperateHandler extends BaseMqMessageHandler {
	@Resource
	private MqTopicConfig mqTopicConfig;

	@Resource
	IOrderService orderService;

	/**
	 * 发送订单提交操作记录
	 *
	 * @author liuqiuyi
	 * @date 2022/1/4 16:02
	 */
	public void sendOrderSubmitOperate(OrderCombineDO orderCombineDO, Integer orderCombineBeforeStatus, Integer orderCombineAfterStatus, OrderDO orderParent, SubOrdersAndItemsCombineDTO subOrdersAndItemsCombineDTO) {
		if (log.isDebugEnabled()) {
			log.debug("invoke sendOrderSubmitOperate param print! orderCombineDO:{},orderParent:{},subOrdersAndItemsCombineDTO:{}", JSONUtil.toJsonStr(orderCombineDO),JSONUtil.toJsonStr(orderParent),JSONUtil.toJsonStr(subOrdersAndItemsCombineDTO));
		}
		List<OrderOperateEvent.OrderOperateDTO> orderOperateDTOList = Lists.newArrayList();
		// 1.组装虚拟父订单的操作对象
		if (Objects.nonNull(orderCombineDO)) {
			OrderOperateEvent.OrderOperateDTO orderCombineDTO = OrderOperateEvent.OrderOperateDTO.builder()
					.orderSn(orderCombineDO.getOrderSn()).operateUserId(orderCombineDO.getUserId())
					.beforeOrderStatus(orderCombineBeforeStatus)
					.afterOrderStatus(orderCombineAfterStatus).orderType(OrderTypeEnum.COMBINE_PARENT_ORDER_TYPE.getCode())
					.build();
			orderOperateDTOList.add(orderCombineDTO);
		}
		// 2.组装父订单操作参数
		if (Objects.nonNull(orderParent)) {
			OrderOperateEvent.OrderOperateDTO parentOperateDTO = OrderOperateEvent.OrderOperateDTO.builder()
					.orderSn(orderParent.getOrderSn()).operateUserId(orderParent.getUserId()).afterOrderStatus(orderParent.getOrderStatus()).orderType(orderParent.getOrderType())
					.build();
			orderOperateDTOList.add(parentOperateDTO);
		}
		// 2.组装子订单的操作参数
		if (Objects.nonNull(subOrdersAndItemsCombineDTO) && CollectionUtils.isNotEmpty(subOrdersAndItemsCombineDTO.getSubOrderDOList())) {
			subOrdersAndItemsCombineDTO.getSubOrderDOList().forEach(subOrderDO -> {
				OrderOperateEvent.OrderOperateDTO subOperateDTO = OrderOperateEvent.OrderOperateDTO.builder()
						.orderSn(subOrderDO.getOrderSn()).operateUserId(subOrderDO.getUserId())
						.afterOrderSubStatus(subOrderDO.getOrderStatus()).afterOrderStatus(orderParent.getOrderStatus()).orderType(subOrderDO.getOrderType())
						.build();
				orderOperateDTOList.add(subOperateDTO);
			});
		}
		// 3.发送 MQ
		OrderOperateEvent orderOperateEvent = new OrderOperateEvent();
		orderOperateEvent.setOrderOperateDTOList(orderOperateDTOList);
		this.sendMsg(mqTopicConfig.getOrderOperateTopic(), mqTopicConfig.getOrderOperateTag(), orderOperateEvent);
	}

	/**
	 * 订单状态变更,保存操作记录
	 *
	 * @author liuqiuyi
	 * @date 2022/1/4 20:34
	 */
	public void sendOperateAfterEvent(OrderStatusDTO order) {
		if (CollectionUtils.isEmpty(order.getOrderSns())) {
			log.error("invoke com.drstrong.health.order.mq.OrderOperateHandler.sendOperateAfterEventOperate() param is null. param:{}", order);
			return;
		}
		// 1.查询一下 orderType
		Map<String, Integer> orderSnAndTypeMap = orderService.findByOrderSnList(order.getOrderSns()).stream().collect(toMap(OrderDO::getOrderSn, OrderDO::getOrderType, (v1, v2) -> v1));
		// 2.组装发送参数
		List<OrderOperateEvent.OrderOperateDTO> orderOperateDTOList = Lists.newArrayListWithCapacity(order.getOrderSns().size());
		for (String orderSn : order.getOrderSns()) {
			OrderOperateEvent.OrderOperateDTO operateDTO = OrderOperateEvent.OrderOperateDTO.builder()
					.orderType(orderSnAndTypeMap.get(orderSn))
					.orderSn(orderSn)
					.operateUserType(order.getOperateUserType())
					.operateUserId(order.getChangedBy())
					.content(order.getContent())
					.beforeOrderStatus(Optional.ofNullable(order.getBeforeOrderParentStatus()).map(OrderStatusEnum::getCode).orElse(null))
					.beforeOrderSubStatus(Optional.ofNullable(order.getBeforeOrderSubStatus()).map(OrderStatusEnum::getCode).orElse(null))
					.afterOrderStatus(Optional.ofNullable(order.getAfterOrderParentStatus()).map(OrderStatusEnum::getCode).orElse(null))
					.afterOrderSubStatus(Optional.ofNullable(order.getAfterOrderSubStatus()).map(OrderStatusEnum::getCode).orElse(null))
					.build();
			orderOperateDTOList.add(operateDTO);
		}
		OrderOperateEvent orderOperateEvent = new OrderOperateEvent();
		orderOperateEvent.setOrderOperateDTOList(orderOperateDTOList);
		this.sendMsg(mqTopicConfig.getOrderOperateTopic(), mqTopicConfig.getOrderOperateTag(), orderOperateEvent);
		if (log.isDebugEnabled()) {
			log.debug("invoke sendOperateAfterEvent param print! param:{}", JSONUtil.toJsonStr(orderOperateEvent));
		}
	}
}
