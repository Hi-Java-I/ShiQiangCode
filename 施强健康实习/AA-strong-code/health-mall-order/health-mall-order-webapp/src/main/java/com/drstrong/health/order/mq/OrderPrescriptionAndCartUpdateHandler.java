package com.drstrong.health.order.mq;

import com.drstrong.health.order.config.MqTopicConfig;
import com.drstrong.health.order.mq.model.prescription.PrescriptionAndCartUpdateMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;
import java.util.Set;


/**
 * 购物车、处方更新
 *
 * @author zkp
 * @date 2022/8/18 21:55
 */
@Slf4j
@Service
public class OrderPrescriptionAndCartUpdateHandler extends BaseMqMessageHandler {
    @Resource
    private MqTopicConfig mqTopicConfig;


    public void sendPrescriptionAndCartUpdateMessage(PrescriptionAndCartUpdateMqMsg.PrescriptionInfo prescriptionInfo, Integer operateType) {
        log.info("Sending prescription and cart message operateType:{}, prescriptionInfo:{}", prescriptionInfo, operateType);
        if(Objects.isNull(prescriptionInfo) || Objects.isNull(operateType)){
            log.warn("PrescriptionAndCartHandler sendPrescriptionAndCartMessage param is empty!");
            return;
        }
        PrescriptionAndCartUpdateMqMsg mqMsg = PrescriptionAndCartUpdateMqMsg.builder().operateType(operateType).prescriptionInfo(prescriptionInfo).build();
        this.sendMsg(mqTopicConfig.getOrderPrescriptionCartUpdateTopic(), null, mqMsg);
    }



}
