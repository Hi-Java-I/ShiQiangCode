package com.drstrong.health.eventcenter.mq.consumer.recommend;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.mq.RecomStatusJudgeMqMsg;
import com.drstrong.health.eventcenter.feign.recommend.RecommendFeignClient;
import com.drstrong.health.eventcenter.services.MqMessageHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author liping
 * @since 2022/11/25
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${recommend.recom.24h.stauts.judge.topic}",
        consumerGroup = "${recommend.recom.24h.stauts.judge.group}")
public class Recom24hStatusJudgeConsumer implements RocketMQListener<RecomStatusJudgeMqMsg> {

    @Autowired
    private RecommendFeignClient recommendFeignClient;

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Value(value = "${doctor.assistant.work.order.event.topic}")
    private String workOrderEventTopic;

    @Value(value = "${doctor.assistant.order.status.change.event.tag}")
    private String orderStatusChangeEventTag;

    @Override
    public void onMessage(RecomStatusJudgeMqMsg mqMsg) {
        log.info("【{}】---【recommend服务】---【处方24h状态判断处理】---请求体：{}", mqMsg.getMessageId(), JSON.toJSONString(mqMsg));
        boolean sendFlag = recommendFeignClient.checkIsSendInvalidEvent(mqMsg);
        if (sendFlag) {
            //处方没有被购买，认定为失效 处方状态: 0:未购,已全部购买,已下单,部分购买,已取消 1:已作废,已失效
            RecomStatusJudgeMqMsg recomStatusJudgeMqMsg = new RecomStatusJudgeMqMsg();
            recomStatusJudgeMqMsg.setRecomId(mqMsg.getRecomId());
            recomStatusJudgeMqMsg.setRecomSerialNumber(mqMsg.getRecomSerialNumber());
            recomStatusJudgeMqMsg.setPatientId(mqMsg.getPatientId());
            recomStatusJudgeMqMsg.setDoctorId(mqMsg.getDoctorId());
            recomStatusJudgeMqMsg.setPrescriptionStatus(PrescriptionConstant.EVENT_INVALID);
            recomStatusJudgeMqMsg.setReason(mqMsg.getReason());
            if (StrUtil.isEmpty(mqMsg.getReason())) {
                recomStatusJudgeMqMsg.setReason(WorkOrderConstant.AutoCompleteReason.TO_PURCHASE_RECOMMEND_STATUS_CHANGE);
            }
            mqMessageHandler.sendMsg(workOrderEventTopic, orderStatusChangeEventTag, recomStatusJudgeMqMsg);
        }
        log.info("【{}】---【处方24h状态判断处理】---消费成功", mqMsg.getMessageId());
    }

}
