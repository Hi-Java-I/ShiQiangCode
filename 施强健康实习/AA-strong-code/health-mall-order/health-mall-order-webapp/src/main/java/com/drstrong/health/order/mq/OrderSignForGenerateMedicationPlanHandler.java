package com.drstrong.health.order.mq;

import com.drstrong.health.common.mq.MedicationPlanMqMsg;
import com.drstrong.health.order.config.MqTopicConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

@Slf4j
@Service
public class OrderSignForGenerateMedicationPlanHandler extends BaseMqMessageHandler {

    @Resource
    private MqTopicConfig mqTopicConfig;

    public void generateMedicationPlan(Long recomId, Integer recomType) {
        MedicationPlanMqMsg msg = new MedicationPlanMqMsg();
        msg.setRecomId(recomId);
        msg.setRecomType(recomType);
        msg.setSignOrUploadDate(new Date());
        log.info("订单签收时，签收发送MQ创建用药计划:{}", msg);
        this.sendMsg(mqTopicConfig.getGenerateMedicationPlanTopic(), mqTopicConfig.getSignForGenerateMedicationPlanTag(), msg);
    }

}
