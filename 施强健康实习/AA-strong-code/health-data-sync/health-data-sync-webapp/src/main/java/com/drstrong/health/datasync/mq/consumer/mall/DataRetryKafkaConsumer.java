package com.drstrong.health.datasync.mq.consumer.mall;

import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.datasync.service.data.CanalDataOperationHandler;
import com.drstrong.health.datasync.utils.BinLogDataConverterUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.Optional;

/**
 * 数据重试的消息入口
 *
 * @author liuqiuyi
 * @date 2024/1/19 14:21
 */
// TODO 暂时用不上,先注释掉
//@Component
@Slf4j
public class DataRetryKafkaConsumer {

    @Resource
    CanalDataOperationHandler canalDataOperationHandler;

//    @KafkaListener(topics = "${mall.data.retry.kafka.topic}", groupId = "${mall.data.retry.kafka.group}", concurrency = "${mall.data.retry.kafka.thread.num}")
    public void processMessage(ConsumerRecord<?, ?> record, Acknowledgment ack) {
        StopWatch sw = new StopWatch();
        sw.start("数据重试");
        String uniqueId = IdUtil.simpleUUID();
        // 入参判断
        log.info("数据重试消息开始处理,trade_id为：{}", uniqueId);
        if (Objects.isNull(record)) {
            log.error("kafka接收到的record为null");
            ack.acknowledge();
            return;
        }
        String message = Optional.ofNullable(record.value()).map(Object::toString).orElse(null);
        if (StringUtils.isBlank(message)) {
            log.error("kafka接收到的value为null,传入的参数为:{}", JSONUtil.toJsonStr(record));
            ack.acknowledge();
            return;
        }
        // 执行业务逻辑
        canalDataOperationHandler.doRetryMessage(BinLogDataConverterUtils.retryMqMessageConverter(message, uniqueId));
        // 手动响应kafka
        ack.acknowledge();
        sw.stop();
        log.info("数据重试消息处理完成,trade_id为：{},数据处理耗时:{} ms", uniqueId, sw.getTotalTimeMillis());
    }
}
