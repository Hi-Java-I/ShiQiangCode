package com.drstrong.health.order.service;

import com.drstrong.health.order.mq.model.prescription.PrescriptionInvalidMqMsg;

/**
 *
 * @author zkp
 */
public interface IOrderInvalidPrescriptionService {


    /**
     *
     * @param message
     */
    void invalidPrescription(PrescriptionInvalidMqMsg message);

}
