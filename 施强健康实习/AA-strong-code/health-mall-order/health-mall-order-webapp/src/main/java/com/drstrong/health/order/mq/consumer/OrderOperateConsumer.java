package com.drstrong.health.order.mq.consumer;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.order.constants.enums.OrderOperateTypeEnum;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.dao.mysql.OrderOperateHistoryDO;
import com.drstrong.health.order.mq.OrderOperateHandler;
import com.drstrong.health.order.mq.model.event.OrderOperateEvent;
import com.drstrong.health.order.service.IOrderOperateHistoryService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.BeanUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 订单操作事件消费者
 *
 * @see OrderOperateHandler
 * @author liuqiuyi
 * @date 2022/1/4 16:31
 */
@Deprecated
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.operate.topic}", consumerGroup = "${order.operate.consumer.group}")
@Slf4j
public class OrderOperateConsumer implements RocketMQListener<OrderOperateEvent> {
	@Resource
	IOrderOperateHistoryService orderOperateHistoryService;

	/**
	 * 记录订单操作事件
	 *
	 * @author liuqiuyi
	 * @date 2022/1/4 16:36
	 */
	@Override
	public void onMessage(OrderOperateEvent orderOperateEvent) {
		log.info("invoke com.drstrong.health.order.mq.consumer.OrderOperateConsumer.onMessage() param:{}", JSONUtil.toJsonStr(orderOperateEvent));
		if (Objects.isNull(orderOperateEvent) || CollectionUtils.isEmpty(orderOperateEvent.getOrderOperateDTOList())) {
			return;
		}
		List<OrderOperateHistoryDO> operateHistoryDOList = Lists.newArrayListWithCapacity(orderOperateEvent.getOrderOperateDTOList().size());
		for (OrderOperateEvent.OrderOperateDTO orderOperateDTO : orderOperateEvent.getOrderOperateDTOList()) {
			OrderOperateHistoryDO historyDO = new OrderOperateHistoryDO();
			BeanUtils.copyProperties(orderOperateDTO, historyDO);
			Integer orderType = Optional.ofNullable(OrderTypeEnum.getEnumByOrderSn(orderOperateDTO.getOrderSn())).map(OrderTypeEnum::getCode).orElse(-1);
			historyDO.setOrderType(orderType);
			long operateUserId = Objects.isNull(orderOperateDTO.getOperateUserId()) ? 0L : orderOperateDTO.getOperateUserId();
			historyDO.setOperateType(orderOperateDTO.getOperateUserType());
			historyDO.setOperateUserId(operateUserId);
			historyDO.setCreatedBy(operateUserId);
			historyDO.setChangedBy(operateUserId);
			historyDO.setRemark(orderOperateDTO.getContent());
			LocalDateTime dateTime = LocalDateTime.now();
			historyDO.setCreatedAt(dateTime);
			historyDO.setChangedAt(dateTime);
			historyDO.setDelFlag(Boolean.FALSE);
			operateHistoryDOList.add(historyDO);
		}
		orderOperateHistoryService.saveBatch(operateHistoryDOList);
		log.info("invoke com.drstrong.health.order.mq.consumer.OrderOperateConsumer.onMessage() success!");
	}
}
