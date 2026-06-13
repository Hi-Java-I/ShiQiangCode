package com.drstrong.health.datasync.mq.consumer.mall.order;

import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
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
import java.util.Objects;
import java.util.Optional;

/**
 * 修复订单明细后台分类ID信息的消息处理类
 *
 * @author liuqiuyi
 * @date 2022/11/11 09:57
 */
//@Component
@Slf4j
public class MallOrderFixOrderCategoryIdConsumer {
    @Resource
    private CanalDataOperationHandler canalDataOperationHandler;

//    @KafkaListener(topics = "${mall.order.fix.categoryId.kafka.topic}", groupId = "${mall.order.kafka.group}", concurrency = "${mall.order.kafka.thread.num}")
    public void processMessage(ConsumerRecord<?, ?> record, Acknowledgment ack) {
        long startTime = System.currentTimeMillis();
        String uniqueId = IdUtil.simpleUUID();
        log.info("修复数据binlog数据开始处理,trade_id为：{}", uniqueId);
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
        CloudCanalMqBaseModel cloudCanalMqBaseModel = BinLogDataConverterUtils.maxwellConverterToCanal(message, uniqueId);
        cloudCanalMqBaseModel.setBusinessUniqueType(BaseConstant.MALL_FIX_ORDER_CATEGORY);
        canalDataOperationHandler.doMessage(cloudCanalMqBaseModel);
        // 手动响应kafka
        ack.acknowledge();
        log.info("修复数据binlog数据处理完成,trade_id为：{},数据处理耗时:{} ms", uniqueId, (System.currentTimeMillis() - startTime));
    }
}
