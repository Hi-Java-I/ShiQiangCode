package com.drstrong.health.datasync.mq.consumer.uc;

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

@Component
@Slf4j
public class PatientInfoChangeKafkaConsumer {
    @Resource
    CanalDataOperationHandler canalDataOperationHandler;

    @KafkaListener(topics = "${patient.profile.change.kafka.topic}", groupId = "${patient.profile.change.kafka.group}", concurrency = "${patient.profile.change.kafka.thread.num}")
    public void processMessage(ConsumerRecord<?, ?> record, Acknowledgment ack) {
        long startTime = System.currentTimeMillis();
        String uniqueId = IdUtil.simpleUUID();
        log.info("patient表数据变更开始监听处理,trade_id为：{}", uniqueId);
        // 数据非空校验
        String message = canalDataOperationHandler.maxwellKafkaMessageDataCheck(record);
        if (StringUtils.isBlank(message)) {
            ack.acknowledge();
            return;
        }
        // 执行业务逻辑
        CloudCanalMqBaseModel cloudCanalMqBaseModel = BinLogDataConverterUtils.maxwellConverterToCanal(message, uniqueId);
        cloudCanalMqBaseModel.setBusinessUniqueType(BaseConstant.PATIENT_CHANGE_HANDLE);
        canalDataOperationHandler.doMessage(cloudCanalMqBaseModel);
        // 手动响应kafka
        ack.acknowledge();
        log.info("patient表数据变更开始监听处理完成,trade_id为：{},数据处理耗时:{} ms", uniqueId, (System.currentTimeMillis() - startTime));
    }
}
