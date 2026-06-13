package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 复诊提醒失效工单工单消息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReminderCreateEventMqMsg extends BaseMessage {

    private Long ucDoctorId;

    private Long ucPatientId;

    private Long ucBDId;

    private Long prescriptionId;

    /**
     * 处方类型:   0:线上处方，1:线下处方
     */
    private Integer prescriptionType;

    /**
     * 1：患者提交在线问诊或预约挂号   传 ucPatientId，ucDoctorId
     * 2：新增大于原用药结束时间的用药计划 传 ucPatientId，ucDoctorId，medicationEndTime
     * 3：处方全部退货 传 prescriptionId
     */
    private Integer invalidType;

    private Date medicationEndTime;

    private Long follUpPlanId;
}
