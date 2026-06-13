package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author lx
 * @date 2022/4/15 16:44
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConsultRemindMqMsg extends BaseMessage {
    /**
     * 提醒id
     */
    private Long remindId;
    /**
     * 医生用户中心id
     */
    private Long doctorId;

    /**
     * 患者用户中心id
     */
    private Long patientId;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 患者姓名
     */
    private String patientName;

    /**
     * 提醒时间
     */
    private Date remindTime;

    @Override
    public String getSerialNumber() {
        return this.remindId + "";
    }
}
