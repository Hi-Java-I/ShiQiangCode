package com.drstrong.health.datasync.mq.consumer.his;

import cn.hutool.core.util.IdUtil;
import com.drstrong.health.datasync.constants.constant.BaseConstant;
import com.drstrong.health.datasync.mq.model.CloudCanalMqBaseModel;
import com.drstrong.health.datasync.service.data.CanalDataOperationHandler;
import com.drstrong.health.datasync.utils.BinLogDataConverterUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 移动医保支付对接 - 需要将部分数据同步到 HIS 方
 *
 * @author liuqiuyi
 * @date 2023/1/18 15:34
 */
@Component
@Slf4j
public class HisPayDataSyncKafkaConsumer {
	@Resource
	CanalDataOperationHandler canalDataOperationHandler;

	@KafkaListener(topics = "${his_pay.data.sync.kafka.topic}", groupId = "${his_pay.data.sync.kafka.group}", concurrency = "${his_pay.data.sync.kafka.thread.num}")
	public void processMessage(ConsumerRecord<?, ?> record, Acknowledgment ack) {
		long startTime = System.currentTimeMillis();
		String uniqueId = IdUtil.simpleUUID();
		log.info("HIS移动医保支付数据开始同步,trade_id为：{}", uniqueId);
		// 数据非空校验
		String message = canalDataOperationHandler.maxwellKafkaMessageDataCheck(record);
		if (StringUtils.isBlank(message)) {
			ack.acknowledge();
			return;
		}
		// 执行业务逻辑
		CloudCanalMqBaseModel cloudCanalMqBaseModel = BinLogDataConverterUtils.maxwellConverterToCanal(message, uniqueId);
		cloudCanalMqBaseModel.setBusinessUniqueType(BaseConstant.HIS_DATA_SYNC);
		canalDataOperationHandler.doMessage(cloudCanalMqBaseModel);
		// 手动响应kafka
		ack.acknowledge();
		log.info("HIS移动医保支付数据同步完成,trade_id为：{},数据处理耗时:{} ms", uniqueId, (System.currentTimeMillis() - startTime));
	}
}
