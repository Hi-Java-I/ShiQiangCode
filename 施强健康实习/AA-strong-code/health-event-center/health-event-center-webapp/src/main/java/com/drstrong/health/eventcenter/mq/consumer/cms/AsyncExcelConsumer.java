package com.drstrong.health.eventcenter.mq.consumer.cms;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ExportTaskMqMsg;
import com.drstrong.health.eventcenter.feign.cms.CmsFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @Author: liuyi
 * @CreateTime: 2024-09-02
 * @Description: 异步导出excel消费者
 * @Version: 1.0
 */
@Component
@Slf4j
@ConditionalOnProperty(prefix = "rocketMq", name = "cms", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${cms.async.export.topic}",
        consumerGroup = "${cms.async.export.consumer.group}")
public class AsyncExcelConsumer implements RocketMQListener<ExportTaskMqMsg> {

    @Resource
    private CmsFeignClient cmsFeignClient;

    @Override
    public void onMessage(ExportTaskMqMsg exportTaskMqMsg) {
        log.info("【{}】---【cms服务】---【异步处理表格】---请求体：{}", exportTaskMqMsg.getMessageId(), JSON.toJSONString(exportTaskMqMsg));
        cmsFeignClient.executeExportTask(exportTaskMqMsg);
        log.info("【{}】---【cms服务】---【异步处理表格】---消费成功：{}", exportTaskMqMsg.getMessageId(), JSON.toJSONString(exportTaskMqMsg));
    }
}
