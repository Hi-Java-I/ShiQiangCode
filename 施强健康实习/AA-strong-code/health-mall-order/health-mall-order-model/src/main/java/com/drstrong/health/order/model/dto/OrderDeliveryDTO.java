package com.drstrong.health.order.model.dto;


import lombok.Data;

import java.util.Date;

@Data
public class OrderDeliveryDTO {

    private Long ucDoctorId;

    private Long ucPatientId;

    private Long doctorId;

    private Long patientId;

    private Date receiverTime;

    /**
     * 处方ID
     */
    private Long recomId;

    /**
     * 处方编号
     */
    private String serialNumber;

}
