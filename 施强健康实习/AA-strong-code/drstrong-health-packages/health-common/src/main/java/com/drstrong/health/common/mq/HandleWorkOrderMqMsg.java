package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HandleWorkOrderMqMsg extends BaseMessage {

    /**
     * 推荐ID
     */
    private Long recomId;

    /**
     * 处方编号
     */
    private String serialNumber;

    /**
     * 处方类型
     */
    private Integer recomType;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 工单类型
     */
    private Integer workOrderType;

    @Override
    public String getSerialNumber() {
        return String.valueOf(this.recomId);
    }
}
