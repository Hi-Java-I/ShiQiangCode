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
public class ConsultRemindEventMqMsg extends BaseMessage {
    /**
     * 问诊id
     */
    private Long consultId;

    /**
     * 医生用户中心id
     */
    private Long doctorId;

    /**
     * 患者用户中心id
     */
    private Long patientId;

    /**
     * 提醒时间
     */
    private Date remindTime;

    /**
     * 提醒秒数
     */
    private Long delaySeconds;

    /**
     * 设置人
     */
    private Long createBy;

    /**
     * 提醒类型：1医助处理工单时设置，2医生拒诊时设置
     */
    private Integer remindType;

    @Override
    public String getSerialNumber() {
        return String.valueOf(this.consultId);
    }
}
