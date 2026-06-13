package com.drstrong.health.common.mq;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Objects;

/**
 * 复诊提醒失效工单工单消息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReminderInvalidEventMqMsg extends BaseMessage {

    private Long ucDoctorId;

    private Long ucPatientId;

    private Long doctorId;

    private Long patientId;

    private Long prescriptionId;

    /**
     * 处方类型:   0:线上处方，1:线下处方
     */
    private Integer prescriptionType;

    /**
     * 1：患者提交在线问诊或预约挂号   传 ucPatientId，ucDoctorId
     * 2：新增大于原用药结束时间的用药计划 传 ucPatientId，ucDoctorId，medicationEndTime
     * 3：处方全部退货 传 prescriptionId
     * 4: 通过IM消息失效
     * 5: 通过虚拟电话失效
     */
    private Integer invalidType;

    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date medicationEndTime;

    @Override
    public String getSerialNumber() {
        String serialNumber;
        if(Objects.isNull(prescriptionId)){
            serialNumber = ucDoctorId.toString() + ucPatientId.toString() + invalidType.toString();
        }else {
            serialNumber = prescriptionId.toString() + invalidType.toString();
        }
        return serialNumber;
    }
}
