package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author liping
 * @since 2023/8/21
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReserveDoctorAdviceRemindMqMsg extends BaseMessage {

    private static final long serialVersionUID = 5447868602896007848L;

    /**
     * 复诊预约单id
     */
    private Long cureReserveId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 业务发生时间
     */
    private Date businessTime;

}
