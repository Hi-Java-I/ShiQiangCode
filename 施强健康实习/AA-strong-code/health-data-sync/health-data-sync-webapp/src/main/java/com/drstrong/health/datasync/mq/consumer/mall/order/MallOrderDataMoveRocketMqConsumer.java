package com.drstrong.health.datasync.mq.consumer.mall.order;

import com.drstrong.health.datasync.mq.model.CloudCanalMqBaseModel;
import com.drstrong.health.datasync.service.data.CanalDataOperationHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQListener;

import javax.annotation.Resource;

/**
 * 商城订单的消息处理类
 *
 * @author liuqiuyi
 * @date 2022/11/11 09:57
 */
// TODO 暂时不使用 cloudCanal
//@Service
@Slf4j
//@RocketMQMessageListener(topic = "${mall.order.canal.topic}", consumerGroup = "${mall.order.canal.group}")
public class MallOrderDataMoveRocketMqConsumer implements RocketMQListener<CloudCanalMqBaseModel> {
	@Resource
    CanalDataOperationHandler canalDataOperationHandler;

	@Override
	public void onMessage(CloudCanalMqBaseModel message) {
		canalDataOperationHandler.doMessage(message);
	}
}
