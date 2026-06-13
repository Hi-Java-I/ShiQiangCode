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

/**
 * 支付宝小程序一期 - uc_user 表的 union_id 迁移到新表中
 *
 * @author liuqiuyi
 * @date 2023/1/18 15:34
 */
@Component
@Slf4j
public class UcUserUnionIdMoveKafkaConsumer {
    @Resource
    CanalDataOperationHandler canalDataOperationHandler;

    @KafkaListener(topics = "${uc_user.union_id.move.kafka.topic}", groupId = "${uc_user.union_id.move.kafka.group}", concurrency = "${uc_user.union_id.move.kafka.thread.num}")
    public void processMessage(ConsumerRecord<?, ?> record, Acknowledgment ack) {
        long startTime = System.currentTimeMillis();
        String uniqueId = IdUtil.simpleUUID();
        log.info("用户union_id迁移binlog数据开始处理,trade_id为：{}", uniqueId);
        // 数据非空校验
        String message = canalDataOperationHandler.maxwellKafkaMessageDataCheck(record);
        if (StringUtils.isBlank(message)) {
            ack.acknowledge();
            return;
        }
        // 执行业务逻辑
        CloudCanalMqBaseModel cloudCanalMqBaseModel = BinLogDataConverterUtils.maxwellConverterToCanal(message, uniqueId);
        cloudCanalMqBaseModel.setBusinessUniqueType(BaseConstant.UC_USER_UNION_ID_MOVE);
        canalDataOperationHandler.doMessage(cloudCanalMqBaseModel);
        // 手动响应kafka
        ack.acknowledge();
        log.info("用户union_id迁移binlog数据处理完成,trade_id为：{},数据处理耗时:{} ms", uniqueId, (System.currentTimeMillis() - startTime));
    }
}
