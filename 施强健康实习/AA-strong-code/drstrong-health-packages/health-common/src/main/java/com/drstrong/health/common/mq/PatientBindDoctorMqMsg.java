package com.drstrong.health.common.mq;

import com.drstrong.health.common.mq.workOrder.base.CommonCreateWorkOrderMqMsg;
import lombok.*;

import java.util.Date;

/**
 * @author huangpeng
 * @description PatientBindDoctorMqMsg
 * @since 2024/12/5
 */
@Builder
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatientBindDoctorMqMsg extends CommonCreateWorkOrderMqMsg {

    private Long ucPatientId;

    private Long ucDoctorId;

    private Integer bindSource;

    private Date dateTimeNow;

}