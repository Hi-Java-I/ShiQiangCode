package com.drstrong.health.order.config;

import lombok.Data;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.Objects;

/**
 * @author huangpeng
 * @description 协定方专用:订单列表提示时间和对应文案
 * @since 2024/6/22
 */
@Data
@Configuration
public class AgreementPredictDeliveryConfig {

    @Value("#{${agreement.predict.delivery.time}}")
    public Map<String, String> predictDeliveryTime;

    @Value("#{${agreement.predict.delivery.message}}")
    private Map<String, String> predictDeliveryMessage;

    @Value("#{${agreement.predict.delivery.detail.message}}")
    private Map<String, String> predictDeliveryDetailMessage;

    /**
     * @param prescriptionSn 协定方编码
     * @return
     */
    public Pair<String, String> getAgreementPredictDeliveryMsg(String prescriptionSn, Integer dosageType) {
        String agreementPredictDeliveryTime = Objects.nonNull(predictDeliveryTime.get(prescriptionSn)) ? predictDeliveryTime.get(prescriptionSn) : predictDeliveryTime.get("default");
        String agreementPredictDeliveryMessage = Objects.nonNull(predictDeliveryMessage.get(dosageType)) ? predictDeliveryMessage.get(dosageType) : predictDeliveryMessage.get("default");
        String agreementPredictDeliveryDetailMessage = Objects.nonNull(predictDeliveryDetailMessage.get(dosageType)) ? predictDeliveryDetailMessage.get(dosageType) : predictDeliveryDetailMessage.get("default");
        return Pair.of(String.format(agreementPredictDeliveryMessage, agreementPredictDeliveryTime), String.format(agreementPredictDeliveryDetailMessage, agreementPredictDeliveryTime));
    }

    public String getAgreementPredictTime(String prescriptionSn) {
        return Objects.nonNull(predictDeliveryTime.get(prescriptionSn)) ? predictDeliveryTime.get(prescriptionSn) : predictDeliveryTime.get("default");
    }
}
