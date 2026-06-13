package com.drstrong.health.common.mq;

import lombok.Data;

/**
 * 定时任务发送门诊预约公众号提醒
 * @Author: zsy
 * @Date: 2024/11/14 17:51
 */
@Data
public class SendOfficialAccountMqMsg {

    private Long ucDoctorId;

    private Long ucPatientId;

    private String reserveDate;

    private Long reserveId;

    private Integer retryCount;
}
